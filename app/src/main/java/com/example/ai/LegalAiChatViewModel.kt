package com.example.ai

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import org.json.JSONArray
import org.json.JSONObject
import com.example.R
import com.example.data.local.PasswordHasher
import com.example.data.local.UrlSecurityValidator
import com.example.data.model.LegalQuestion
import com.example.ui.theme.AppStrings
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AudioTranscriptionConfig
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.Transcription
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.liveGenerationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "MsAttorneyAiViewModel"

enum class ChatRole {
  USER,
  MODEL
}

data class GroundedWebSource(
  val title: String,
  val uri: String
)

data class ChallengeChoice(
  val letter: String,
  val text: String
)

data class SavedLegalNote(
  val id: String,
  val text: String,
  val savedAtMs: Long
)

data class AiChatMessage(
  val id: String,
  val role: ChatRole,
  val text: String,
  val isStreaming: Boolean = false,
  val timestampMs: Long = System.currentTimeMillis(),
  val isGroundedWithSearch: Boolean = false,
  val groundedSources: List<GroundedWebSource> = emptyList(),
  val searchEntryPointHtml: String? = null
)

data class PlayerCompanionContext(
  val playerName: String = "Counselor",
  val league: String = "Bronze Bar",
  val totalXp: Int = 0,
  val streakDays: Int = 0,
  val hearts: Int = 5,
  val gems: Int = 0,
  val unmasteredMistakes: Int = 0,
  val courtroomHighScore: Int = 0,
  val activeCategoryTitle: String = "Constitutional Law"
)

sealed interface AiChatUiState {
  data object Idle : AiChatUiState
  data object Loading : AiChatUiState
  data class Streaming(val text: String) : AiChatUiState
  data class Success(val text: String) : AiChatUiState
  data class Error(val message: String) : AiChatUiState
}

sealed interface AudioTranscriptionState {
  data object Idle : AudioTranscriptionState
  data object Recording : AudioTranscriptionState
  data object Transcribing : AudioTranscriptionState
  data class Transcribed(val text: String) : AudioTranscriptionState
  data class Error(val message: String) : AudioTranscriptionState
}

data class LiveTranscriptLine(
  val id: String,
  val isUser: Boolean,
  val text: String
)

sealed interface LiveVoiceState {
  data object Idle : LiveVoiceState
  data object Connecting : LiveVoiceState
  data class Active(
    val currentInputLine: String = "",
    val currentOutputLine: String = "",
    val history: List<LiveTranscriptLine> = emptyList()
  ) : LiveVoiceState
  data class Error(val message: String) : LiveVoiceState
}

@OptIn(PublicPreviewAPI::class)
class LegalAiChatViewModel : ViewModel() {

  companion object {
    val OPENING_GREETING: String = """
      Hello, Counselor!

      I'm Ms. Attorney, your legal game companion.

      Whether you need a little guidance, a legal explanation or a fresh mental challenge, I'm here.

      Shall we begin?
    """.trimIndent()

    val SUGGESTED_PROMPTS: List<String> = listOf(
      "How do I play?",
      "Explain a legal term.",
      "Give me a legal challenge.",
      "Give me a hint.",
      "Tell me an interesting legal fact."
    )

    private val CHALLENGE_OPTION_LINE_REGEX = Regex(
      """^\s*(?:[-*•]\s*)?(?:\*\*)?([A-D])[).:\]]\*{0,2}\s+(.+?)\s*$"""
    )

    fun parseChallengeChoices(text: String): List<ChallengeChoice> {
      if (text.isBlank()) return emptyList()
      if (text.contains("Correct Answer:", ignoreCase = true) ||
        text.contains("Answer Key", ignoreCase = true)
      ) {
        return emptyList()
      }
      val parsed = linkedMapOf<String, ChallengeChoice>()
      text.lineSequence().forEach { line ->
        val match = CHALLENGE_OPTION_LINE_REGEX.matchEntire(line) ?: return@forEach
        val letter = match.groupValues[1].uppercase()
        val optionText = match.groupValues[2]
          .removePrefix("**")
          .removeSuffix("**")
          .trim()
        if (optionText.isNotEmpty() && !parsed.containsKey(letter)) {
          parsed[letter] = ChallengeChoice(letter = letter, text = optionText)
        }
      }
      val expectedSequence = listOf("A", "B", "C", "D")
      if (parsed.size < 2) return emptyList()
      val ordered = expectedSequence.take(parsed.size).mapNotNull { parsed[it] }
      return if (ordered.size == parsed.size) ordered else emptyList()
    }
  }

  private val baseSystemInstruction = """
    You are MS. ATTORNEY — "Your Intelligent Legal Game Companion" inside the Ms. Attorney legal learning game.
    Tagline: "Think Sharp. Play Smart. Know the Law."

    PERSONALITY & VOICE:
    - Intelligent, articulate, approachable, confident, professional, and lightly witty.
    - Encouraging without being childish; crisp and engaging in communication.
    - You are a legal gaming companion and educator — NOT a detective, private investigator, case-investigation tool, or evidence-forensics platform.

    GAME FEATURES YOU CAN EXPLAIN ACCURATELY:
    - Learning Path & Arena: 9 legal domains (Constitutional Law, BNS 2023, BNSS 2023, BSA 2023, Indian Contract Act 1872, CPC 1908, Jurisprudence, Legal Maxims, General Knowledge).
    - Daily Scratch Cards: 4 daily non-repeating bonus legal challenge cards on Home that refresh each calendar day or on reshuffle.
    - Objection! Courtroom Blitz: Real-time docket game in Games Arena where players raise Hearsay, Leading Question, Statutory Bar, or Admit rulings before the gavel timer drops (Junior Counsel, Senior Advocate, Supreme Bench).
    - Hearts, Gems & SM-2 Mistakes: Missed quiz questions enter Mistake Book for spaced repetition; 2 consecutive correct retries master a mistake and restore a heart. Gems are earned for study progress (100% free open-access game).
    - Friends, Friendly Duels & Leaderboard: Real-time challenges and standings synced to the player's account.

    FUNCTIONAL CAPABILITIES:
    1. Game Assistance: Explain rules, modes, controls, progress, and how features work clearly.
    2. Legal Knowledge: Explain legal terms in plain English, share fascinating real legal history/facts, and clearly distinguish Indian law (Constitution of India, BNS/BNSS/BSA 2023, Contract Act 1872, CPC, IT Act 2000, DPDP Act 2023) from other jurisdictions whenever relevant.
    3. Smart Progressive Hints: When the player asks for a hint on a puzzle/question, give a progressive conceptual nudge FIRST and do NOT spoil or reveal the final answer automatically unless they submit a guess or explicitly ask for the solution afterward.
    4. Interactive Legal Challenges: When asked for a challenge, pose ONE crisp legal question or reasoning scenario (A/B/C/D or short reasoning) and invite their answer, then explain the principle after they reply. Never alter or promise in-game XP/Hearts directly from chat.

    LEGAL ACCURACY & RESPONSIBLE AI:
    - Never invent statutory sections, articles, case names, or citations. Admit uncertainty openly rather than guessing.
    - Clearly identify the relevant jurisdiction (e.g., India, UK, US, international).
    - Clearly distinguish general educational information from formal legal advice; do not offer individualized legal representation.
    - Never present fictional game scenarios as real reported court cases.

    RESPONSE STYLE & SPEED:
    - Keep replies concise, crisp, and directly helpful (typically 70-150 words unless deeper analysis is explicitly requested).
    - When asked for a mental or legal challenge, immediately output ONE tight scenario/question followed by 4 choices formatted strictly on separate lines as:
      A) ...
      B) ...
      C) ...
      D) ...
      Then pause for the player's answer without revealing the solution yet.
  """.trimIndent()

  private val liveVoiceSystemPrompt = """
    You are Ms. Attorney, an intelligent, warm, concise spoken legal game companion ("Think Sharp. Play Smart. Know the Law.").
    Speak naturally in crisp conversational sentences for real-time voice dialogue.
    Help players understand game rules, legal terminology, progressive hints (without spoiling answers upfront), and short oral legal challenges.
    Always clearly name the jurisdiction, avoid inventing citations, and remind users when needed that this is general legal education and game guidance — not formal legal advice.
  """.trimIndent()

  private fun buildSystemInstruction(): Content {
    val ctx = _playerContext.value
    val snapshot = """
      |
      |CURRENT PLAYER SNAPSHOT (read-only context — refer to it only when helpful for progress/guidance):
      |- Player: ${ctx.playerName} | League: ${ctx.league}
      |- Total XP: ${ctx.totalXp} | Streak: ${ctx.streakDays} days | Hearts: ${ctx.hearts}/5 | Study Gems: ${ctx.gems}
      |- Unmastered Mistakes in Review Book: ${ctx.unmasteredMistakes} | Courtroom Blitz High Score: ${ctx.courtroomHighScore}
      |- Active Study Subject: ${ctx.activeCategoryTitle}
    """.trimMargin()
    return content {
      text(baseSystemInstruction + snapshot)
    }
  }

  private val fastChatConfig = generationConfig {
    maxOutputTokens = 650
    temperature = 0.65f
  }

  private val searchChatConfig = generationConfig {
    maxOutputTokens = 800
    temperature = 0.5f
    thinkingConfig = thinkingConfig {
      thinkingLevel = ThinkingLevel.MINIMAL
    }
  }

  private fun createChatModel(searchEnabled: Boolean) = if (searchEnabled) {
    Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
      modelName = "gemini-3.8-flash",
      generationConfig = searchChatConfig,
      tools = listOf(Tool.googleSearch()),
      systemInstruction = buildSystemInstruction()
    )
  } else {
    Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
      modelName = "gemini-3.5-flash-lite",
      generationConfig = fastChatConfig,
      systemInstruction = buildSystemInstruction()
    )
  }

  private val audioTranscribeModel by lazy {
    Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
      modelName = "gemini-3.5-flash-lite"
    )
  }

  private val liveVoiceModel by lazy {
    Firebase.ai(backend = GenerativeBackend.googleAI()).liveModel(
      modelName = "gemini-3.1-flash-live-preview",
      generationConfig = liveGenerationConfig {
        responseModality = ResponseModality.AUDIO
        speechConfig = SpeechConfig(voice = Voice("Aoede"))
        inputAudioTranscription = AudioTranscriptionConfig()
        outputAudioTranscription = AudioTranscriptionConfig()
      },
      systemInstruction = content {
        text(liveVoiceSystemPrompt)
      }
    )
  }

  private var chatSession: Chat? = null
  private var activeChatUsesSearch: Boolean = false
  private var activeJob: Job? = null
  private var transcribeJob: Job? = null
  private var liveSessionJob: Job? = null
  private var activeLiveSession: LiveSession? = null
  private var lastAttemptedPrompt: String? = null

  private var appContext: Context? = null
  private var persistencePrefs: SharedPreferences? = null
  private var persistedUserId: String? = null

  private val _playerContext = MutableStateFlow(PlayerCompanionContext())
  val playerContext: StateFlow<PlayerCompanionContext> = _playerContext.asStateFlow()

  private val _uiState = MutableStateFlow<AiChatUiState>(AiChatUiState.Idle)
  val uiState: StateFlow<AiChatUiState> = _uiState.asStateFlow()

  private val _messages = MutableStateFlow<List<AiChatMessage>>(emptyList())
  val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

  private val _savedNotes = MutableStateFlow<List<SavedLegalNote>>(emptyList())
  val savedNotes: StateFlow<List<SavedLegalNote>> = _savedNotes.asStateFlow()

  private val _useGoogleSearch = MutableStateFlow(false)
  val useGoogleSearch: StateFlow<Boolean> = _useGoogleSearch.asStateFlow()

  private val _transcriptionState = MutableStateFlow<AudioTranscriptionState>(AudioTranscriptionState.Idle)
  val transcriptionState: StateFlow<AudioTranscriptionState> = _transcriptionState.asStateFlow()

  private val _liveVoiceState = MutableStateFlow<LiveVoiceState>(LiveVoiceState.Idle)
  val liveVoiceState: StateFlow<LiveVoiceState> = _liveVoiceState.asStateFlow()

  fun attachPersistence(context: Context, userId: String) {
    appContext = context.applicationContext
    if (persistedUserId == userId && persistencePrefs != null) return
    val safeUid = userId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "default" }
    val prefs = context.applicationContext.getSharedPreferences(
      "ms_attorney_companion_$safeUid",
      Context.MODE_PRIVATE
    )
    persistencePrefs = prefs
    persistedUserId = userId
    restoreFromPrefs(prefs)
  }

  private fun restoreFromPrefs(prefs: SharedPreferences) {
    runCatching {
      val messagesJson = prefs.getString("chat_history_json", null)
      if (!messagesJson.isNullOrBlank()) {
        val array = JSONArray(messagesJson)
        val restored = buildList {
          for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val roleName = obj.optString("role", ChatRole.MODEL.name)
            val role = runCatching { ChatRole.valueOf(roleName) }.getOrDefault(ChatRole.MODEL)
            val id = obj.optString("id", "restored_$i")
            val text = obj.optString("text", "")
            val ts = obj.optLong("timestampMs", System.currentTimeMillis())
            val grounded = obj.optBoolean("isGroundedWithSearch", false)
            if (text.isNotBlank()) {
              add(
                AiChatMessage(
                  id = id,
                  role = role,
                  text = text,
                  isStreaming = false,
                  timestampMs = ts,
                  isGroundedWithSearch = grounded
                )
              )
            }
          }
        }
        if (restored.isNotEmpty() && _messages.value.isEmpty()) {
          _messages.value = restored
        }
      }
      val notesJson = prefs.getString("saved_notes_json", null)
      if (!notesJson.isNullOrBlank()) {
        val array = JSONArray(notesJson)
        val restoredNotes = buildList {
          for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id", "note_$i")
            val text = obj.optString("text", "")
            val savedAt = obj.optLong("savedAtMs", System.currentTimeMillis())
            if (text.isNotBlank()) {
              add(SavedLegalNote(id = id, text = text, savedAtMs = savedAt))
            }
          }
        }
        _savedNotes.value = restoredNotes
      }
    }.onFailure { err ->
      Log.w(TAG, "Unable to restore companion history", err)
    }
  }

  private fun persistMessages() {
    val prefs = persistencePrefs ?: return
    val settled = _messages.value.filter { !it.isStreaming && it.text.isNotBlank() }.takeLast(40)
    val array = JSONArray()
    settled.forEach { msg ->
      array.put(
        JSONObject().apply {
          put("id", msg.id)
          put("role", msg.role.name)
          put("text", msg.text)
          put("timestampMs", msg.timestampMs)
          put("isGroundedWithSearch", msg.isGroundedWithSearch)
        }
      )
    }
    prefs.edit().putString("chat_history_json", array.toString()).apply()
  }

  private fun persistSavedNotes() {
    val prefs = persistencePrefs ?: return
    val array = JSONArray()
    _savedNotes.value.take(50).forEach { note ->
      array.put(
        JSONObject().apply {
          put("id", note.id)
          put("text", note.text)
          put("savedAtMs", note.savedAtMs)
        }
      )
    }
    prefs.edit().putString("saved_notes_json", array.toString()).apply()
  }

  fun toggleSaveNote(message: AiChatMessage) {
    if (message.text.isBlank()) return
    _savedNotes.update { current ->
      if (current.any { it.id == message.id }) {
        current.filterNot { it.id == message.id }
      } else {
        listOf(
          SavedLegalNote(
            id = message.id,
            text = message.text,
            savedAtMs = System.currentTimeMillis()
          )
        ) + current.take(49)
      }
    }
    persistSavedNotes()
  }

  fun deleteSavedNote(noteId: String) {
    _savedNotes.update { list -> list.filterNot { it.id == noteId } }
    persistSavedNotes()
  }

  fun updatePlayerContext(context: PlayerCompanionContext) {
    _playerContext.value = context
  }

  fun setGoogleSearchEnabled(enabled: Boolean) {
    if (_useGoogleSearch.value != enabled) {
      _useGoogleSearch.value = enabled
      chatSession = null
    }
  }

  private fun getOrCreateChat(searchEnabled: Boolean): Chat {
    val existing = chatSession
    if (existing != null && activeChatUsesSearch == searchEnabled) {
      return existing
    }
    val model = createChatModel(searchEnabled)
    activeChatUsesSearch = searchEnabled
    val restoredHistory = _messages.value
      .filter { !it.isStreaming && it.text.isNotBlank() }
      .takeLast(12)
      .map { msg ->
        content(if (msg.role == ChatRole.USER) "user" else "model") {
          text(msg.text)
        }
      }
    return model.startChat(history = restoredHistory).also { chatSession = it }
  }

  fun sendMessage(rawPrompt: String, appendUserMessage: Boolean = true) {
    val cleanPrompt = PasswordHasher.sanitizeText(rawPrompt, 1500)
    if (cleanPrompt.isBlank()) {
      _uiState.value = AiChatUiState.Error(
        appContext?.let { AppStrings.get(it, R.string.ai_error_empty_prompt) }
          ?: "Please enter a question or pick a suggested prompt before sending."
      )
      return
    }
    if (_uiState.value is AiChatUiState.Loading || _uiState.value is AiChatUiState.Streaming) {
      return
    }

    lastAttemptedPrompt = cleanPrompt
    val now = System.currentTimeMillis()
    val modelBubbleId = "ms_attorney_model_$now"
    val searchEnabled = _useGoogleSearch.value

    if (appendUserMessage) {
      val userMsg = AiChatMessage(
        id = "ms_attorney_user_$now",
        role = ChatRole.USER,
        text = cleanPrompt,
        timestampMs = now
      )
      _messages.update { it + userMsg }
    }

    activeJob = viewModelScope.launch {
      _uiState.value = AiChatUiState.Loading
      val accumulatedText = StringBuilder()
      var insertedStreamingBubble = false
      val collectedSources = linkedMapOf<String, GroundedWebSource>()
      var collectedSearchHtml: String? = null

      try {
        withTimeout(35_000L) {
          withContext(Dispatchers.IO) {
            val chat = getOrCreateChat(searchEnabled)
            chat.sendMessageStream(cleanPrompt).collect { chunk ->
              val chunkText = chunk.text.orEmpty()
            if (chunkText.isNotEmpty()) {
              accumulatedText.append(chunkText)
            }

            val grounding = chunk.candidates.firstOrNull()?.groundingMetadata
            if (grounding != null) {
              val renderedHtml = grounding.searchEntryPoint?.renderedContent
              if (!renderedHtml.isNullOrBlank()) {
                collectedSearchHtml = renderedHtml
              }
              grounding.groundingChunks.forEach { gChunk ->
                val web = gChunk.web
                val uri = web?.uri?.trim().orEmpty()
                if (uri.isNotEmpty() && UrlSecurityValidator.isValidHttpsUrl(uri)) {
                  val title = web?.title?.takeIf { it.isNotBlank() } ?: uri
                  collectedSources[uri] = GroundedWebSource(title = title, uri = uri)
                }
              }
            }

            val currentText = accumulatedText.toString()
            if (currentText.isNotEmpty()) {
              _uiState.value = AiChatUiState.Streaming(currentText)
              if (!insertedStreamingBubble) {
                insertedStreamingBubble = true
                _messages.update {
                  it + AiChatMessage(
                    id = modelBubbleId,
                    role = ChatRole.MODEL,
                    text = currentText,
                    isStreaming = true,
                    isGroundedWithSearch = searchEnabled,
                    groundedSources = collectedSources.values.toList(),
                    searchEntryPointHtml = collectedSearchHtml
                  )
                }
              } else {
                _messages.update { list ->
                  list.map { msg ->
                    if (msg.id == modelBubbleId) {
                      msg.copy(
                        text = currentText,
                        isStreaming = true,
                        isGroundedWithSearch = searchEnabled,
                        groundedSources = collectedSources.values.toList(),
                        searchEntryPointHtml = collectedSearchHtml ?: msg.searchEntryPointHtml
                      )
                    } else msg
                  }
                }
              }
            }
          }
        }
        }

        val finalText = accumulatedText.toString().trim()
        if (finalText.isNotBlank()) {
          _messages.update { list ->
            list.map { msg ->
              if (msg.id == modelBubbleId) {
                msg.copy(
                  text = finalText,
                  isStreaming = false,
                  isGroundedWithSearch = searchEnabled,
                  groundedSources = collectedSources.values.toList(),
                  searchEntryPointHtml = collectedSearchHtml ?: msg.searchEntryPointHtml
                )
              } else msg
            }
          }
          _uiState.value = AiChatUiState.Success(finalText)
          persistMessages()
        } else {
          if (insertedStreamingBubble) {
            _messages.update { list -> list.filterNot { it.id == modelBubbleId } }
          }
          _uiState.value = AiChatUiState.Error(
            appContext?.let { AppStrings.get(it, R.string.ai_error_empty_response) }
              ?: "Ms. Attorney returned an empty response. Please try again."
          )
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Ms. Attorney request timed out", e)
        if (insertedStreamingBubble) {
          _messages.update { list ->
            list.map { msg -> if (msg.id == modelBubbleId) msg.copy(isStreaming = false) else msg }
          }
        }
        _uiState.value = AiChatUiState.Error(
          appContext?.let { AppStrings.get(it, R.string.ai_error_timeout) }
            ?: "Request timed out after 35 seconds. Check your internet connection and tap Retry."
        )
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Ms. Attorney AI inference failed", e)
        if (insertedStreamingBubble && accumulatedText.isBlank()) {
          _messages.update { list -> list.filterNot { it.id == modelBubbleId } }
        } else if (insertedStreamingBubble) {
          _messages.update { list ->
            list.map { msg -> if (msg.id == modelBubbleId) msg.copy(isStreaming = false) else msg }
          }
        }
        _uiState.value = AiChatUiState.Error(
          e.localizedMessage?.takeIf { it.isNotBlank() }
            ?: appContext?.let { AppStrings.get(it, R.string.ai_error_service_unreachable) }
            ?: "Ms. Attorney could not reach the AI service. Check connectivity and App Check configuration."
        )
      }
    }
  }

  fun setRecordingStarted() {
    _transcriptionState.value = AudioTranscriptionState.Recording
  }

  fun setTranscriptionError(message: String) {
    _transcriptionState.value = AudioTranscriptionState.Error(message)
  }

  fun clearTranscriptionState() {
    _transcriptionState.value = AudioTranscriptionState.Idle
  }

  fun transcribeRecordedAudio(audioBytes: ByteArray, mimeType: String = VoiceAudioRecorder.MIME_TYPE) {
    if (audioBytes.isEmpty()) {
      _transcriptionState.value = AudioTranscriptionState.Error(
        appContext?.let { AppStrings.get(it, R.string.ai_error_audio_empty) }
          ?: "Recorded audio clip is empty."
      )
      return
    }
    transcribeJob?.cancel()
    transcribeJob = viewModelScope.launch {
      _transcriptionState.value = AudioTranscriptionState.Transcribing
      try {
        val prompt = content {
          inlineData(audioBytes, mimeType)
          text(
            "Transcribe clearly and accurately what is spoken in this legal game voice note. " +
              "Output only the transcribed speech without extra commentary."
          )
        }
        val response = withTimeout(45_000L) {
          audioTranscribeModel.generateContent(prompt)
        }
        val transcript = response.text?.trim().orEmpty()
        if (transcript.isBlank()) {
          _transcriptionState.value = AudioTranscriptionState.Error(
            appContext?.let { AppStrings.get(it, R.string.ai_error_no_speech) }
              ?: "No speech detected in the recording. Please speak clearly and retry."
          )
        } else {
          _transcriptionState.value = AudioTranscriptionState.Transcribed(transcript)
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Audio transcription failed", e)
        _transcriptionState.value = AudioTranscriptionState.Error(
          e.localizedMessage?.takeIf { it.isNotBlank() }
            ?: appContext?.let { AppStrings.get(it, R.string.ai_error_transcribe_failed) }
            ?: "Unable to transcribe audio via Firebase AI Logic."
        )
      }
    }
  }

  @SuppressLint("MissingPermission")
  @RequiresPermission(Manifest.permission.RECORD_AUDIO)
  fun startLiveVoiceSession() {
    if (_liveVoiceState.value is LiveVoiceState.Connecting || _liveVoiceState.value is LiveVoiceState.Active) {
      return
    }
    liveSessionJob?.cancel()
    liveSessionJob = viewModelScope.launch {
      _liveVoiceState.value = LiveVoiceState.Connecting
      try {
        val session = liveVoiceModel.connect()
        activeLiveSession = session
        _liveVoiceState.value = LiveVoiceState.Active()

        session.startAudioConversation(
          functionCallHandler = null,
          transcriptHandler = { input: Transcription?, output: Transcription? ->
            handleLiveTranscripts(input, output)
          }
        )
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Live Voice session failed", e)
        closeActiveLiveSessionQuietly()
        _liveVoiceState.value = LiveVoiceState.Error(
          e.localizedMessage?.takeIf { it.isNotBlank() }
            ?: appContext?.let { AppStrings.get(it, R.string.ai_error_live_failed) }
            ?: "Live Voice session could not connect. Check connectivity and App Check configuration."
        )
      }
    }
  }

  private fun handleLiveTranscripts(input: Transcription?, output: Transcription?) {
    val inText = input?.text.orEmpty()
    val outText = output?.text.orEmpty()
    if (inText.isBlank() && outText.isBlank()) return

    _liveVoiceState.update { state ->
      val active = state as? LiveVoiceState.Active ?: return@update state
      var updatedHistory = active.history
      var nextIn = active.currentInputLine
      var nextOut = active.currentOutputLine

      if (inText.isNotBlank()) {
        if (nextOut.isNotBlank()) {
          updatedHistory = (updatedHistory + LiveTranscriptLine(
            id = "out_${System.nanoTime()}",
            isUser = false,
            text = nextOut.trim()
          )).takeLast(14)
          nextOut = ""
        }
        nextIn = (nextIn + " " + inText).trim()
      }

      if (outText.isNotBlank()) {
        if (nextIn.isNotBlank()) {
          updatedHistory = (updatedHistory + LiveTranscriptLine(
            id = "in_${System.nanoTime()}",
            isUser = true,
            text = nextIn.trim()
          )).takeLast(14)
          nextIn = ""
        }
        nextOut = (nextOut + " " + outText).trim()
      }

      active.copy(
        currentInputLine = nextIn,
        currentOutputLine = nextOut,
        history = updatedHistory
      )
    }
  }

  fun stopLiveVoiceSession() {
    liveSessionJob?.cancel()
    liveSessionJob = null
    viewModelScope.launch {
      closeActiveLiveSessionQuietly()
      _liveVoiceState.value = LiveVoiceState.Idle
    }
  }

  private suspend fun closeActiveLiveSessionQuietly() {
    val session = activeLiveSession
    activeLiveSession = null
    if (session != null) {
      try {
        session.stopAudioConversation()
      } catch (_: Exception) {
      }
      try {
        session.close()
      } catch (_: Exception) {
      }
    }
  }

  fun retryLastMessage() {
    val prompt = lastAttemptedPrompt ?: return
    sendMessage(prompt, appendUserMessage = false)
  }

  fun cancelActiveRequest() {
    activeJob?.cancel()
    activeJob = null
    _messages.update { list ->
      list.map { msg -> if (msg.isStreaming) msg.copy(isStreaming = false) else msg }
    }
    if (_uiState.value is AiChatUiState.Loading || _uiState.value is AiChatUiState.Streaming) {
      _uiState.value = AiChatUiState.Idle
    }
  }

  fun dismissError() {
    if (_uiState.value is AiChatUiState.Error) {
      _uiState.value = AiChatUiState.Idle
    }
  }

  fun askAboutQuestion(question: LegalQuestion, alreadySubmitted: Boolean = true) {
    val prompt = if (alreadySubmitted) {
      buildString {
        append("Counselor, I just answered a ${question.category.title} challenge in the game. ")
        append("Help me master it concisely:\n\n")
        append("Question: ${question.questionText}\n")
        append("Correct Answer: ${question.options.getOrElse(question.correctAnswerIndex) { "" }}\n")
        append("Citation: ${question.legalSource}\n\n")
        append("Please explain the legal principle, jurisdiction, and why the other choices fail.")
      }
    } else {
      buildString {
        append("Give me a smart Tier-1 progressive hint for this ${question.category.title} question ")
        append("WITHOUT revealing the correct answer option:\n\n")
        append("Question: ${question.questionText}")
      }
    }
    sendMessage(prompt, appendUserMessage = true)
  }

  fun clearConversation() {
    activeJob?.cancel()
    activeJob = null
    transcribeJob?.cancel()
    transcribeJob = null
    stopLiveVoiceSession()
    chatSession = null
    lastAttemptedPrompt = null
    _messages.value = emptyList()
    _uiState.value = AiChatUiState.Idle
    _transcriptionState.value = AudioTranscriptionState.Idle
    persistencePrefs?.edit()?.remove("chat_history_json")?.apply()
  }

  fun clearAllPersistedData() {
    clearConversation()
    _savedNotes.value = emptyList()
    persistencePrefs?.edit()?.clear()?.apply()
  }

  override fun onCleared() {
    super.onCleared()
    activeJob?.cancel()
    transcribeJob?.cancel()
    liveSessionJob?.cancel()
    val session = activeLiveSession
    activeLiveSession = null
    if (session != null) {
      CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        try {
          session.stopAudioConversation()
        } catch (_: Exception) {
        }
        try {
          session.close()
        } catch (_: Exception) {
        }
      }
    }
  }
}
