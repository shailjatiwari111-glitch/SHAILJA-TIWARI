package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.text.format.DateFormat
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ai.AiChatMessage
import com.example.ai.AiChatUiState
import com.example.ai.AudioTranscriptionState
import com.example.ai.ChatRole
import com.example.ai.LegalAiChatViewModel
import com.example.ai.LiveVoiceState
import com.example.ai.SavedLegalNote
import com.example.ai.VoiceAudioRecorder
import com.example.data.local.AppDateTimeFormatter
import com.example.ui.components.GroundedSourcesAndSearchSuggestionsCard
import com.example.ui.components.LiveVoiceTutorDialog
import com.example.ui.theme.AppStrings
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.InfoAccentDark
import com.example.ui.theme.LanguagePreferences
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import com.example.ui.theme.accessibleFocusRing
import com.example.ui.theme.appScreenBackground

private enum class PendingAudioAction {
  NONE,
  TRANSCRIBE_MIC,
  LIVE_VOICE_CALL
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LegalAiChatScreen(
  messages: List<AiChatMessage>,
  uiState: AiChatUiState,
  savedNotes: List<SavedLegalNote> = emptyList(),
  useGoogleSearch: Boolean = false,
  transcriptionState: AudioTranscriptionState = AudioTranscriptionState.Idle,
  liveVoiceState: LiveVoiceState = LiveVoiceState.Idle,
  onToggleGoogleSearch: (Boolean) -> Unit = {},
  onSendMessage: (String) -> Unit,
  onRetryLast: () -> Unit,
  onClearConversation: () -> Unit,
  onToggleSaveNote: (AiChatMessage) -> Unit = {},
  onDeleteSavedNote: (String) -> Unit = {},
  onRecordingStarted: () -> Unit = {},
  onTranscribeAudioBytes: (ByteArray, String) -> Unit = { _, _ -> },
  onTranscriptionError: (String) -> Unit = {},
  onClearTranscriptionState: () -> Unit = {},
  onStartLiveVoice: () -> Unit = {},
  onStopLiveVoice: () -> Unit = {},
  onCancelRequest: () -> Unit = {},
  onNavigateBack: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  var inputText by remember { mutableStateOf("") }
  var isLiveDialogOpen by remember { mutableStateOf(false) }
  var showSavedNotesDialog by remember { mutableStateOf(false) }
  var pendingAudioAction by remember { mutableStateOf(PendingAudioAction.NONE) }
  var emptyValidationError by remember { mutableStateOf(false) }
  val listState = rememberLazyListState()
  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current
  val recorder = remember(context) { VoiceAudioRecorder(context.applicationContext) }

  val isBusy = uiState is AiChatUiState.Loading || uiState is AiChatUiState.Streaming
  val isRecording = transcriptionState is AudioTranscriptionState.Recording
  val isTranscribing = transcriptionState is AudioTranscriptionState.Transcribing

  DisposableEffect(Unit) {
    onDispose {
      recorder.cancelAndCleanup()
    }
  }

  LaunchedEffect(transcriptionState) {
    if (transcriptionState is AudioTranscriptionState.Transcribed) {
      val joined = if (inputText.isBlank()) transcriptionState.text else "${inputText.trim()} ${transcriptionState.text}"
      inputText = joined
      emptyValidationError = false
      onClearTranscriptionState()
    }
  }

  fun beginMicCapture() {
    try {
      recorder.startRecording()
      onRecordingStarted()
    } catch (e: Exception) {
      onTranscriptionError(
        e.localizedMessage ?: AppStrings.get(context, R.string.ai_audio_record_failed)
      )
    }
  }

  fun finishMicCaptureAndTranscribe() {
    val result = recorder.stopAndReadBytes()
    result.onSuccess { bytes ->
      onTranscribeAudioBytes(bytes, VoiceAudioRecorder.MIME_TYPE)
    }.onFailure { err ->
      onTranscriptionError(
        err.localizedMessage ?: AppStrings.get(context, R.string.ai_record_fail_msg)
      )
    }
  }

  val micPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    val action = pendingAudioAction
    pendingAudioAction = PendingAudioAction.NONE
    if (granted) {
      when (action) {
        PendingAudioAction.TRANSCRIBE_MIC -> beginMicCapture()
        PendingAudioAction.LIVE_VOICE_CALL -> {
          isLiveDialogOpen = true
          onStartLiveVoice()
        }
        PendingAudioAction.NONE -> Unit
      }
    } else {
      Toast.makeText(
        context,
        AppStrings.get(context, R.string.ai_mic_permission_needed),
        Toast.LENGTH_LONG
      ).show()
    }
  }

  fun ensureMicPermissionAndRun(action: PendingAudioAction) {
    val hasPerm = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED
    if (hasPerm) {
      when (action) {
        PendingAudioAction.TRANSCRIBE_MIC -> beginMicCapture()
        PendingAudioAction.LIVE_VOICE_CALL -> {
          isLiveDialogOpen = true
          onStartLiveVoice()
        }
        PendingAudioAction.NONE -> Unit
      }
    } else {
      pendingAudioAction = action
      micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
  }

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.lastIndex)
    }
  }

  LaunchedEffect(messages.lastOrNull()?.text?.length) {
    if (messages.isNotEmpty() && isBusy) {
      listState.scrollToItem(messages.lastIndex)
    }
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .appScreenBackground()
      .testTag("ai_legal_chat_screen"),
    contentAlignment = Alignment.TopCenter
  ) {
    val isWideViewport = maxWidth >= 680.dp

    Column(
      modifier = Modifier
        .widthIn(max = 780.dp)
        .fillMaxWidth()
        .fillMaxHeight()
    ) {
      // 1. Deep Navy & Antique Gold Header
      Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.navContainer,
        tonalElevation = 0.dp
      ) {
        Column(
          modifier = Modifier
            .statusBarsPadding()
            .padding(bottom = 8.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              IconButton(
                onClick = onNavigateBack,
                modifier = Modifier
                  .size(48.dp)
                  .testTag("ai_chat_back_button")
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = stringResource(R.string.ai_back_to_game_cd),
                  tint = WarmIvory
                )
              }

              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(colors.streakChipBg)
                  .border(1.dp, colors.borderSubtle, CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Balance,
                  contentDescription = null,
                  tint = InfoAccentDark,
                  modifier = Modifier.size(20.dp)
                )
              }

              Spacer(modifier = Modifier.width(10.dp))

              Column {
                Text(
                  text = stringResource(R.string.ai_opening_header),
                  fontSize = 15.sp,
                  fontWeight = FontWeight.ExtraBold,
                  letterSpacing = 0.6.sp,
                  color = WarmIvory
                )
                Text(
                  text = stringResource(R.string.ai_brand_tagline),
                  fontSize = 11.sp,
                  fontStyle = FontStyle.Italic,
                  color = WarmIvoryMuted
                )
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = { showSavedNotesDialog = true },
                modifier = Modifier
                  .size(48.dp)
                  .testTag("ai_chat_notes_button")
              ) {
                Icon(
                  imageVector = if (savedNotes.isNotEmpty()) Icons.Default.Bookmarks else Icons.Default.BookmarkBorder,
                  contentDescription = stringResource(R.string.ai_saved_notes_cd_count, savedNotes.size),
                  tint = WarmIvory
                )
              }

              if (messages.isNotEmpty()) {
                IconButton(
                  onClick = {
                    emptyValidationError = false
                    onClearConversation()
                  },
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("ai_chat_clear_button")
                ) {
                  Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = stringResource(R.string.ai_clear_conversation_cd),
                    tint = WarmIvory
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            FilterChip(
              selected = useGoogleSearch,
              onClick = { onToggleGoogleSearch(!useGoogleSearch) },
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("ai_google_search_chip"),
              label = {
                Text(
                  text = stringResource(if (useGoogleSearch) R.string.ai_live_web_on else R.string.ai_live_web_off),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.Public,
                  contentDescription = null,
                  modifier = Modifier.size(15.dp)
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = colors.streakChipBg,
                labelColor = WarmIvory,
                iconColor = InfoAccentDark,
                selectedContainerColor = WarmIvory,
                selectedLabelColor = DeepNavy,
                selectedLeadingIconColor = DeepNavy
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = useGoogleSearch,
                borderColor = colors.borderSubtle
              )
            )

            Surface(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, colors.borderSubtle, RoundedCornerShape(8.dp))
                .clickable { ensureMicPermissionAndRun(PendingAudioAction.LIVE_VOICE_CALL) }
                .testTag("ai_live_voice_button"),
              color = colors.streakChipBg
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.RecordVoiceOver,
                  contentDescription = stringResource(R.string.ai_voice_dialogue_cd),
                  tint = InfoAccentDark,
                  modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.ai_voice_mode_short),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = WarmIvory
                )
              }
            }
          }
        }
      }

      // 2. Concise Responsible Legal Notice
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 6.dp)
          .testTag("ai_chat_legal_disclaimer"),
        shape = RoundedCornerShape(10.dp),
        color = colors.infoContainer,
        border = BorderStroke(1.dp, colors.borderSubtle)
      ) {
        Text(
          text = stringResource(R.string.ai_header_disclaimer),
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
          color = colors.onInfoContainer,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
      }

      // 3. Conversation Stream
      LazyColumn(
        state = listState,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .testTag("ai_chat_messages_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        item(key = "opening_greeting") {
          OpeningCompanionCard(
            isWideViewport = isWideViewport,
            modifier = Modifier.testTag("ai_opening_message")
          )
        }

        if (messages.isEmpty()) {
          item(key = "suggested_prompts") {
            val starterPrompts = listOf(
              stringResource(R.string.ai_starter_prompt_0),
              stringResource(R.string.ai_starter_prompt_1),
              stringResource(R.string.ai_starter_prompt_2),
              stringResource(R.string.ai_starter_prompt_3),
              stringResource(R.string.ai_starter_prompt_4)
            )
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(
                text = stringResource(R.string.ai_ask_banner_caps),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = colors.infoAccent
              )
              FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                starterPrompts.forEachIndexed { idx, promptText ->
                  Surface(
                    modifier = Modifier
                      .heightIn(min = 48.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .border(1.dp, colors.borderSubtle, RoundedCornerShape(14.dp))
                      .clickable(enabled = !isBusy) {
                        emptyValidationError = false
                        onSendMessage(promptText)
                      }
                      .testTag("ai_starter_chip_$idx"),
                    color = colors.surface,
                    tonalElevation = 1.dp
                  ) {
                    Text(
                      text = promptText,
                      fontSize = 13.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = colors.textPrimary,
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                  }
                }
              }
            }
          }
        }

        items(messages, key = { it.id }) { msg ->
          val isBookmarked = savedNotes.any { it.id == msg.id }
          AiChatBubble(
            message = msg,
            isBookmarked = isBookmarked,
            canAnswerChallenge = !isBusy && msg.id == messages.lastOrNull()?.id,
            maxBubbleWidthDp = if (isWideViewport) 540 else 335,
            onCopyText = { textToCopy ->
              clipboardManager.setText(AnnotatedString(textToCopy))
              Toast.makeText(
                context,
                AppStrings.get(context, R.string.ai_copied_toast),
                Toast.LENGTH_SHORT
              ).show()
            },
            onToggleBookmark = { onToggleSaveNote(msg) },
            onSelectChallengeChoice = { choice ->
              onSendMessage(AppStrings.get(context, R.string.ai_my_answer_is, choice.letter, choice.text))
            }
          )
        }

        if (uiState is AiChatUiState.Loading) {
          item(key = "loading_indicator") {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .testTag("ai_chat_loading"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
              ) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = colors.infoAccent
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = stringResource(
                    if (useGoogleSearch) R.string.ai_checking_live_sources else R.string.ai_preparing_brief
                  ),
                  fontSize = 12.sp,
                  color = colors.textSecondary
                )
              }
              TextButton(
                onClick = onCancelRequest,
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("ai_chat_cancel_button")
              ) {
                Text(
                  text = stringResource(R.string.common_cancel),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = colors.textPrimary
                )
              }
            }
          }
        }
      }

      when (transcriptionState) {
        AudioTranscriptionState.Recording -> {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 4.dp)
              .testTag("ai_audio_recording_banner"),
            shape = RoundedCornerShape(10.dp),
            color = colors.surfaceRaised,
            border = BorderStroke(1.dp, colors.infoAccent)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = stringResource(R.string.ai_recording_voice_note),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
              )
              TextButton(
                onClick = { finishMicCaptureAndTranscribe() },
                modifier = Modifier.heightIn(min = 48.dp)
              ) {
                Text(
                  text = stringResource(R.string.ai_stop_transcribe_btn),
                  fontWeight = FontWeight.Bold,
                  color = colors.infoAccent
                )
              }
            }
          }
        }

        AudioTranscriptionState.Transcribing -> {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 4.dp),
            shape = RoundedCornerShape(10.dp),
            color = colors.infoContainer,
            border = BorderStroke(1.dp, colors.borderSubtle)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = colors.infoAccent)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                stringResource(R.string.ai_transcribing_note),
                fontSize = 12.sp,
                color = colors.onInfoContainer
              )
            }
          }
        }

        is AudioTranscriptionState.Error -> {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 4.dp),
            shape = RoundedCornerShape(10.dp),
            color = colors.warningContainer
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = transcriptionState.message,
                fontSize = 11.sp,
                color = colors.onWarningContainer,
                modifier = Modifier.weight(1f)
              )
              TextButton(
                onClick = onClearTranscriptionState,
                modifier = Modifier.heightIn(min = 48.dp)
              ) {
                Text(stringResource(R.string.ai_dismiss), fontSize = 11.sp, color = colors.onWarningContainer)
              }
            }
          }
        }

        else -> Unit
      }

      if (uiState is AiChatUiState.Error) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .testTag("ai_chat_error_banner"),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = colors.warningContainer),
          border = BorderStroke(1.dp, colors.onWarningContainer.copy(alpha = 0.5f))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = stringResource(R.string.ai_error_title),
                tint = colors.onWarningContainer,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = uiState.message,
                fontSize = 12.sp,
                color = colors.onWarningContainer,
                lineHeight = 16.sp
              )
            }
            TextButton(
              onClick = onRetryLast,
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("ai_chat_retry_button")
            ) {
              Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                tint = colors.onWarningContainer,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(stringResource(R.string.ai_retry), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.onWarningContainer)
            }
          }
        }
      }

      if (messages.isNotEmpty() && !isBusy) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          listOf(
            stringResource(R.string.ai_followup_progressive_hint),
            stringResource(R.string.ai_starter_prompt_2),
            stringResource(R.string.ai_followup_compare_india)
          ).forEach { followUp ->
            Surface(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, colors.borderSubtle, RoundedCornerShape(16.dp))
                .clickable { onSendMessage(followUp) },
              color = colors.surface
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = followUp,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = colors.textPrimary,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
              }
            }
          }
        }
      }

      // 5. Minimal Composer
      Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.surface,
        tonalElevation = 2.dp
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(
              WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom)
            )
        ) {
          if (emptyValidationError) {
            Text(
              text = stringResource(R.string.ai_error_empty_input),
              fontSize = 11.sp,
              color = colors.onErrorContainer,
              modifier = Modifier.padding(start = 14.dp, top = 6.dp)
            )
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = inputText,
              onValueChange = {
                inputText = it
                if (emptyValidationError && it.isNotBlank()) {
                  emptyValidationError = false
                }
              },
              placeholder = { Text(stringResource(R.string.ai_input_hint_full), fontSize = 13.sp) },
              maxLines = 4,
              enabled = !isBusy && !isTranscribing,
              isError = emptyValidationError,
              modifier = Modifier
                .weight(1f)
                .accessibleFocusRing(RoundedCornerShape(16.dp))
                .testTag("ai_chat_input"),
              shape = RoundedCornerShape(16.dp),
              colors = MsAttorneyTheme.outlinedFieldColors()
            )

            Spacer(modifier = Modifier.width(6.dp))

            Button(
              onClick = {
                if (isRecording) {
                  finishMicCaptureAndTranscribe()
                } else {
                  ensureMicPermissionAndRun(PendingAudioAction.TRANSCRIBE_MIC)
                }
              },
              enabled = !isBusy && !isTranscribing,
              modifier = Modifier
                .size(48.dp)
                .testTag("ai_chat_mic_button"),
              contentPadding = PaddingValues(0.dp),
              shape = CircleShape,
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isRecording) colors.warning else colors.surfaceRaised,
                contentColor = if (isRecording) colors.onWarning else colors.textPrimary,
                disabledContainerColor = colors.disabledContainer,
                disabledContentColor = colors.disabledContent
              )
            ) {
              Icon(
                imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                contentDescription = stringResource(
                  if (isRecording) R.string.ai_stop_rec_transcribe_cd else R.string.ai_voice_note_input_cd
                ),
                modifier = Modifier.size(20.dp)
              )
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Primary Send Action: Gold Fill + Deep Navy icon
            Button(
              onClick = {
                val trimmed = inputText.trim()
                if (trimmed.isEmpty()) {
                  emptyValidationError = true
                } else {
                  emptyValidationError = false
                  inputText = ""
                  onSendMessage(trimmed)
                }
              },
              enabled = !isBusy && !isRecording,
              modifier = Modifier
                .size(48.dp)
                .accessibleFocusRing(CircleShape)
                .testTag("ai_chat_send_button"),
              contentPadding = PaddingValues(0.dp),
              shape = CircleShape,
              colors = MsAttorneyTheme.primaryButtonColors()
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = stringResource(R.string.ai_send_to_ms_attorney_cd),
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }
      }
    }
  }

  LiveVoiceTutorDialog(
    isVisible = isLiveDialogOpen,
    liveState = liveVoiceState,
    onRetryConnect = { ensureMicPermissionAndRun(PendingAudioAction.LIVE_VOICE_CALL) },
    onEndSession = {
      isLiveDialogOpen = false
      onStopLiveVoice()
    }
  )

  if (showSavedNotesDialog) {
    SavedStudyNotesDialog(
      notes = savedNotes,
      onCopyNote = { text ->
        clipboardManager.setText(AnnotatedString(text))
        Toast.makeText(
          context,
          AppStrings.get(context, R.string.ai_study_note_copied_toast),
          Toast.LENGTH_SHORT
        ).show()
      },
      onDeleteNote = onDeleteSavedNote,
      onDismiss = { showSavedNotesDialog = false }
    )
  }
}

@Composable
private fun OpeningCompanionCard(
  isWideViewport: Boolean,
  modifier: Modifier = Modifier
) {
  val colors = MsAttorneyTheme.colors
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.Start
  ) {
    Surface(
      modifier = Modifier
        .widthIn(max = if (isWideViewport) 540.dp else 340.dp)
        .clip(
          RoundedCornerShape(
            topStart = 18.dp,
            topEnd = 18.dp,
            bottomStart = 4.dp,
            bottomEnd = 18.dp
          )
        )
        .border(
          width = 1.dp,
          color = colors.borderSubtle,
          shape = RoundedCornerShape(
            topStart = 18.dp,
            topEnd = 18.dp,
            bottomStart = 4.dp,
            bottomEnd = 18.dp
          )
        ),
      color = colors.surface,
      tonalElevation = 1.dp
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Balance,
            contentDescription = null,
            tint = colors.infoAccent,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.app_name),
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.ai_companion_role_tag),
            fontSize = 11.sp,
            color = colors.textSecondary
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = stringResource(R.string.ai_chat_opening_greeting),
          fontSize = 14.sp,
          lineHeight = 21.sp,
          color = colors.textPrimary
        )
      }
    }
  }
}

@Composable
private fun AiChatBubble(
  message: AiChatMessage,
  isBookmarked: Boolean,
  canAnswerChallenge: Boolean,
  maxBubbleWidthDp: Int,
  onCopyText: (String) -> Unit,
  onToggleBookmark: () -> Unit,
  onSelectChallengeChoice: (com.example.ai.ChallengeChoice) -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val isUser = message.role == ChatRole.USER
  val currentLanguage = LocalAppLanguage.current
  val locale = remember(currentLanguage) { LanguagePreferences.localeFor(currentLanguage) }
  val is24Hour = DateFormat.is24HourFormat(LocalContext.current)
  val formattedTime = AppDateTimeFormatter.formatTimeOnly(message.timestampMs, is24Hour, locale = locale)
  val challengeChoices = remember(message.text, message.isStreaming) {
    if (!isUser && !message.isStreaming) {
      LegalAiChatViewModel.parseChallengeChoices(message.text)
    } else {
      emptyList()
    }
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
  ) {
    Surface(
      modifier = Modifier
        .widthIn(max = maxBubbleWidthDp.dp)
        .clip(
          RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = if (isUser) 16.dp else 4.dp,
            bottomEnd = if (isUser) 4.dp else 16.dp
          )
        )
        .border(
          width = 1.dp,
          color = colors.borderSubtle,
          shape = RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = if (isUser) 16.dp else 4.dp,
            bottomEnd = if (isUser) 4.dp else 16.dp
          )
        ),
      color = if (isUser) colors.surfaceRaised else colors.surface,
      tonalElevation = if (isUser) 0.dp else 1.dp
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        if (!isUser) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(
                imageVector = if (message.isGroundedWithSearch) Icons.Default.Public else Icons.Default.Balance,
                contentDescription = null,
                tint = colors.infoAccent,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = when {
                  message.isStreaming -> stringResource(R.string.ai_typing_status)
                  message.isGroundedWithSearch -> stringResource(R.string.ai_web_sources_badge)
                  else -> stringResource(R.string.app_name)
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
            }
            if (!message.isStreaming) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = onToggleBookmark,
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("ai_msg_bookmark_${message.id}")
                ) {
                  Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = stringResource(
                      if (isBookmarked) R.string.ai_remove_bookmark_cd else R.string.ai_save_study_note_cd
                    ),
                    tint = if (isBookmarked) colors.infoAccent else colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                  )
                }
                IconButton(
                  onClick = { onCopyText(message.text) },
                  modifier = Modifier.size(48.dp)
                ) {
                  Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = stringResource(R.string.ai_copy_response_cd),
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
        }

        Text(
          text = message.text,
          fontSize = 13.sp,
          lineHeight = 20.sp,
          color = if (isUser && !colors.isDark) WarmIvory else colors.textPrimary
        )

        if (challengeChoices.isNotEmpty() && canAnswerChallenge) {
          Spacer(modifier = Modifier.height(10.dp))
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            challengeChoices.forEach { choice ->
              Surface(
                onClick = { onSelectChallengeChoice(choice) },
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("ai_challenge_option_${choice.letter}"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, colors.borderSubtle),
                color = colors.surfaceRaised
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(
                    modifier = Modifier
                      .size(24.dp)
                      .clip(CircleShape)
                      .background(DeepNavy),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = choice.letter,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = WarmIvory
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = choice.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                    lineHeight = 16.sp
                  )
                }
              }
            }
          }
        }

        if (!isUser && !message.isStreaming) {
          GroundedSourcesAndSearchSuggestionsCard(
            sources = message.groundedSources,
            searchEntryPointHtml = message.searchEntryPointHtml
          )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = formattedTime,
          fontSize = 10.sp,
          color = if (isUser && !colors.isDark) WarmIvoryMuted else colors.textSecondary,
          modifier = Modifier.align(Alignment.End)
        )
      }
    }
  }
}

@Composable
private fun SavedStudyNotesDialog(
  notes: List<SavedLegalNote>,
  onCopyNote: (String) -> Unit,
  onDeleteNote: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val currentLanguage = LocalAppLanguage.current
  val locale = remember(currentLanguage) { LanguagePreferences.localeFor(currentLanguage) }
  val is24Hour = DateFormat.is24HourFormat(LocalContext.current)
  LocalizedDialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = colors.surface,
      border = BorderStroke(1.dp, colors.borderSubtle),
      tonalElevation = 4.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ai_saved_notes_dialog")
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Default.Bookmarks,
              contentDescription = null,
              tint = colors.infoAccent,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.ai_saved_legal_notes_title, notes.size),
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = stringResource(R.string.ai_close_saved_notes_cd),
              tint = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (notes.isEmpty()) {
          Text(
            text = stringResource(R.string.ai_notes_empty),
            fontSize = 13.sp,
            color = colors.textSecondary,
            modifier = Modifier.padding(vertical = 16.dp)
          )
        } else {
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .height(320.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            items(notes, key = { it.id }) { note ->
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceRaised,
                border = BorderStroke(1.dp, colors.borderSubtle)
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Text(
                    text = note.text,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = colors.textPrimary,
                    maxLines = 8,
                    overflow = TextOverflow.Ellipsis
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = AppDateTimeFormatter.formatLiveDateTime(note.savedAtMs, is24Hour, locale = locale),
                      fontSize = 10.sp,
                      color = colors.textSecondary,
                      modifier = Modifier.weight(1f)
                    )
                    Row {
                      IconButton(
                        onClick = { onCopyNote(note.text) },
                        modifier = Modifier.size(48.dp)
                      ) {
                        Icon(
                          imageVector = Icons.Default.ContentCopy,
                          contentDescription = stringResource(R.string.ai_copy_saved_note_cd),
                          tint = colors.textPrimary,
                          modifier = Modifier.size(16.dp)
                        )
                      }
                      IconButton(
                        onClick = { onDeleteNote(note.id) },
                        modifier = Modifier.size(48.dp)
                      ) {
                        Icon(
                          imageVector = Icons.Default.DeleteOutline,
                          contentDescription = stringResource(R.string.ai_delete_saved_note_cd),
                          tint = colors.textSecondary,
                          modifier = Modifier.size(18.dp)
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
