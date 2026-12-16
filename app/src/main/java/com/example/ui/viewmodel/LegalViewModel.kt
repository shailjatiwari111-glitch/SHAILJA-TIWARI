package com.example.ui.viewmodel

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.FeatureFlags
import com.example.R
import com.example.auth.OnboardingPreferences
import com.example.auth.OnboardingRole
import com.example.data.datasource.AttorneyGreeting
import com.example.data.datasource.AttorneyWishes
import com.example.data.datasource.LessonBriefsSeed
import com.example.data.datasource.LocalStorageManager
import com.example.data.datasource.SpotTheRiskSeed
import com.example.data.local.AppPersistenceCoordinator
import com.example.data.local.AvatarImageProcessor
import com.example.data.local.MsAttorneyDatabase
import com.example.data.local.PasswordHasher
import com.example.data.model.AchievementShareCard
import com.example.data.model.AppNotification
import com.example.data.model.CategoryPerformance
import com.example.data.model.ConnectedAccount
import com.example.data.model.DailyActivity
import com.example.data.model.DailyHabit
import com.example.data.model.DailyQuest
import com.example.data.model.ExamPack
import com.example.data.model.FriendlyChallenge
import com.example.data.model.GamerPrivacySettings
import com.example.data.model.GemShopItem
import com.example.data.model.GemTransaction
import com.example.data.model.HabitTimeSlot
import com.example.data.model.LeaderboardItem
import com.example.data.model.LegalCategory
import com.example.data.model.LegalLearningUnit
import com.example.data.model.LegalQuestion
import com.example.data.model.LessonBrief
import com.example.data.model.LessonNode
import com.example.data.model.MistakeItem
import com.example.data.model.NotificationPreferences
import com.example.data.model.PathTrack
import com.example.data.model.Player
import com.example.data.model.PostComment
import com.example.data.model.PostType
import com.example.data.model.ProductivityChallenge
import com.example.data.model.ProfileFormValidator
import com.example.data.model.ProfileVisibility
import com.example.data.model.QuestionHistoryItem
import com.example.data.model.QuizMode
import com.example.data.model.ScratchCard
import com.example.data.model.SocialPlatform
import com.example.data.model.SocialPost
import com.example.data.model.SpotTheRiskDrill
import com.example.data.model.UserProfile
import com.example.data.model.localizedChallengeCategory
import com.example.data.remote.FirestoreSyncRepository
import com.example.data.remote.LegalQuestionSyncService
import com.example.data.remote.RemoteFriendshipEdge
import com.example.data.remote.RemotePlayerProfile
import com.example.data.remote.RemoteSocialPost
import com.example.data.repository.LegalRepository
import com.example.data.repository.SocialRepository
import android.text.format.DateFormat
import com.example.data.local.AppDateTimeFormatter
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import com.example.ui.theme.LanguagePreferences
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File
import java.util.Locale

enum class AppTab(val title: String) {
  HOME("Home"),
  GAMES("Games"),
  FRIENDS("Friends"),
  SOCIAL_HUB("Social"),
  PROFILE("Profile"),
  TASKS("Tasks"),
  LEARN("Learn"),
  SPOT_THE_RISK("Spot the Risk"),
  MISTAKES("Mistakes"),
  PROGRESS("Progress"),
  AI_CHAT("Ms. Attorney"),
  HELP("Help & Safety");

  fun localizedTitle(context: Context): String = when (this) {
    HOME -> AppStrings.get(context, R.string.tab_home)
    GAMES -> AppStrings.get(context, R.string.tab_games)
    FRIENDS -> AppStrings.get(context, R.string.tab_friends)
    SOCIAL_HUB -> AppStrings.get(context, R.string.tab_social)
    PROFILE -> AppStrings.get(context, R.string.tab_profile)
    TASKS -> AppStrings.get(context, R.string.tab_tasks)
    LEARN -> AppStrings.get(context, R.string.tab_learn)
    SPOT_THE_RISK -> AppStrings.get(context, R.string.tab_spot_the_risk)
    MISTAKES -> AppStrings.get(context, R.string.tab_mistakes)
    PROGRESS -> AppStrings.get(context, R.string.tab_progress)
    AI_CHAT -> AppStrings.get(context, R.string.app_name)
    HELP -> AppStrings.get(context, R.string.tab_help)
  }
}

data class QuizUiState(
  val questions: List<LegalQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int = -1,
  val isSubmitted: Boolean = false,
  val isCorrect: Boolean = false,
  val showHint: Boolean = false,
  val isMistakeRetry: Boolean = false,
  val isQuizCompleted: Boolean = false,
  val sessionScore: Int = 0,
  val correctAnswersInSession: Int = 0,
  val activeCategoryTitle: String = "Constitutional Law",
  val modeLabel: String = QuizMode.CATEGORY.label
) {
  val currentQuestion: LegalQuestion?
    get() = questions.getOrNull(currentIndex)
}

data class SpotTheRiskUiState(
  val drills: List<SpotTheRiskDrill> = emptyList(),
  val currentIndex: Int = 0,
  val tappedWrongSegmentIndices: Set<Int> = emptySet(),
  val hasSpottedRisk: Boolean = false,
  val spottedOnFirstTry: Boolean = true,
  val selectedRewriteIndex: Int = -1,
  val isRewriteSubmitted: Boolean = false,
  val isRewriteCorrect: Boolean = false,
  val sessionXpEarned: Int = 0,
  val firstTrySpottedCount: Int = 0,
  val correctRewritesCount: Int = 0,
  val isCompleted: Boolean = false
) {
  val currentDrill: SpotTheRiskDrill?
    get() = drills.getOrNull(currentIndex)
}

data class AuthUiState(
  val isVisible: Boolean = false,
  val mode: AuthMode = AuthMode.PROFILE,
  val isLoading: Boolean = false,
  val successMessage: String? = null,
  val errorMessage: String? = null
)

enum class AuthMode {
  PROFILE
}

class LegalViewModel(
  private val repository: LegalRepository = LegalRepository(),
  val socialRepository: SocialRepository = SocialRepository(),
  private val firestoreSyncRepository: FirestoreSyncRepository? = null,
  val currentUserId: String = "current_user",
  private val initialDisplayName: String = "Advocate",
  private val initialEmail: String = ""
) : ViewModel() {

  val isGuestSession: Boolean
    get() = currentUserId == OnboardingPreferences.GUEST_OWNER_UID

  private val _currentTab = MutableStateFlow(AppTab.HOME)
  val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()
  private val tabHistory = ArrayDeque<AppTab>()

  private val _helpSituationId = MutableStateFlow<String?>(null)
  val helpSituationId: StateFlow<String?> = _helpSituationId.asStateFlow()
  private var helpReturnTab: AppTab = AppTab.HOME

  private fun navigateToTab(tab: AppTab) {
    val current = _currentTab.value
    if (current == tab) return
    if (tabHistory.lastOrNull() != current) {
      tabHistory.addLast(current)
      if (tabHistory.size > 16) {
        tabHistory.removeFirst()
      }
    }
    _currentTab.value = tab
  }

  val userProfile: StateFlow<UserProfile> = repository.userProfile
  val habits: StateFlow<List<DailyHabit>> = repository.habits
  val challenges: StateFlow<List<ProductivityChallenge>> = repository.challenges
  val mistakes: StateFlow<List<MistakeItem>> = repository.mistakes
  val achievements = repository.achievements
  val gemTransactions: StateFlow<List<GemTransaction>> = repository.gemTransactions
  val questionHistory: StateFlow<List<QuestionHistoryItem>> = repository.questionHistory
  val selectedQuizMode: StateFlow<QuizMode> = repository.selectedQuizMode

  val totalAttempted = repository.totalAnswersAttempted
  val totalCorrect = repository.totalAnswersCorrect
  val dailyActivities: StateFlow<List<DailyActivity>> = repository.dailyActivities
  val categoryStats: StateFlow<Map<LegalCategory, CategoryPerformance>> = repository.categoryStats

  val weeklyQuestionsSolved: StateFlow<Int> = dailyActivities.map { days ->
    days.sumOf { it.questionsAnswered }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  private val _quizState = MutableStateFlow(
    QuizUiState(
      questions = repository.getQuestionsByCategory(LegalCategory.CONSTITUTION),
      activeCategoryTitle = LegalCategory.CONSTITUTION.title
    )
  )
  val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

  private val _spotTheRiskState = MutableStateFlow(SpotTheRiskUiState())
  val spotTheRiskState: StateFlow<SpotTheRiskUiState> = _spotTheRiskState.asStateFlow()
  private var spotTheRiskCursor = 0

  private val _leaderboardPeriod = MutableStateFlow("All-Time")
  val leaderboardPeriod: StateFlow<String> = _leaderboardPeriod.asStateFlow()

  // Real Firestore snapshot backing flows
  private val _remotePlayers = MutableStateFlow<List<RemotePlayerProfile>>(emptyList())
  private val _remoteEdges = MutableStateFlow<List<RemoteFriendshipEdge>>(emptyList())
  private val _remoteFollowingIds = MutableStateFlow<Set<String>>(emptySet())
  private val _remoteBlockedIds = MutableStateFlow<Set<String>>(emptySet())
  private val _remoteChallenges = MutableStateFlow<List<FriendlyChallenge>>(emptyList())
  private val _remotePosts = MutableStateFlow<List<RemoteSocialPost>>(emptyList())
  private val _likedPostIds = MutableStateFlow<Set<String>>(emptySet())

  val leaderboard: StateFlow<List<LeaderboardItem>> = combine(
    repository.userProfile,
    _leaderboardPeriod,
    repository.dailyActivities,
    _remotePlayers
  ) { _, period, _, remoteList ->
    repository.getLeaderboard(period, remoteList)
  }.stateIn(
    viewModelScope,
    SharingStarted.WhileSubscribed(5000),
    repository.getLeaderboard("All-Time", emptyList())
  )

  val currentUserLeaderboardRank: StateFlow<Int> = leaderboard.map { list ->
    list.firstOrNull { it.isCurrentUser }?.rank ?: 1
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

  private val _authUiState = MutableStateFlow(AuthUiState())
  val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

  private val _showAddHabitDialog = MutableStateFlow(false)
  val showAddHabitDialog: StateFlow<Boolean> = _showAddHabitDialog.asStateFlow()

  private var appContext: Context? = null
  private val _appLanguage = MutableStateFlow(AppLanguage.ENGLISH)
  private var persistenceCoordinator: AppPersistenceCoordinator? = null
  private var legacyStorageManager: LocalStorageManager? = null
  private var ownerPrefs: SharedPreferences? = null
  private var appFilesDir: File? = null
  private var isDatabaseInitialized = false
  private var firestoreStarted = false

  private val _activeLessonNodeId = MutableStateFlow<String?>(null)
  private var pendingSpotRiskAfterLesson = false
  private val _activeChallengeDuel = MutableStateFlow<FriendlyChallenge?>(null)
  val activeChallengeDuel: StateFlow<FriendlyChallenge?> = _activeChallengeDuel.asStateFlow()

  private val _showEditProfileScreen = MutableStateFlow(false)
  val showEditProfileScreen: StateFlow<Boolean> = _showEditProfileScreen.asStateFlow()

  private val _lastSyncedEpochMs = MutableStateFlow<Long?>(null)
  val lastSyncedEpochMs: StateFlow<Long?> = _lastSyncedEpochMs.asStateFlow()

  private val _selectedRole = MutableStateFlow<OnboardingRole?>(null)
  val selectedRole: StateFlow<OnboardingRole?> = _selectedRole.asStateFlow()

  private val _showProfessionalChambers = MutableStateFlow(false)
  val showProfessionalChambers: StateFlow<Boolean> = _showProfessionalChambers.asStateFlow()

  private val _canSeeChambers = MutableStateFlow(false)
  val canSeeChambers: StateFlow<Boolean> = _canSeeChambers.asStateFlow()

  private val _selectedTrack = MutableStateFlow(PathTrack.KNOW_YOUR_LAW)
  val selectedTrack: StateFlow<PathTrack> = _selectedTrack.asStateFlow()

  private val _activeLessonBrief = MutableStateFlow<Pair<LessonNode, LessonBrief>?>(null)
  val activeLessonBrief: StateFlow<Pair<LessonNode, LessonBrief>?> = _activeLessonBrief.asStateFlow()

  private val _comingSoonLesson = MutableStateFlow<LessonNode?>(null)
  val comingSoonLesson: StateFlow<LessonNode?> = _comingSoonLesson.asStateFlow()

  val playableLessonIds: StateFlow<Set<String>> = repository.playableLessonIds

  private fun isProfessionalRole(role: OnboardingRole?): Boolean =
    role == OnboardingRole.LAW_STUDENT || role == OnboardingRole.JUNIOR_ADVOCATE

  private fun resolveSelectedTrack(
    savedTrack: PathTrack?,
    role: OnboardingRole?,
    allowChambers: Boolean
  ): PathTrack {
    return when {
      savedTrack != null -> {
        if (savedTrack == PathTrack.CHAMBERS && !allowChambers) PathTrack.KNOW_YOUR_LAW else savedTrack
      }
      isProfessionalRole(role) -> PathTrack.CHAMBERS
      else -> PathTrack.KNOW_YOUR_LAW
    }
  }

  fun refreshRoleGating(context: Context) {
    val appCtx = context.applicationContext
    val storage = legacyStorageManager ?: LocalStorageManager(appCtx).also { legacyStorageManager = it }
    val role = OnboardingPreferences.readState(appCtx).selectedRole
    val showToggle = if (isProfessionalRole(role)) true else storage.loadShowChambersTrack()
    val savedTrack = storage.loadLastSelectedTrack()
    _selectedRole.value = role
    _showProfessionalChambers.value = showToggle
    val allowChambers = isProfessionalRole(role) || showToggle
    _canSeeChambers.value = allowChambers
    _selectedTrack.value = resolveSelectedTrack(savedTrack, role, allowChambers)
  }

  fun setSelectedRole(context: Context, role: OnboardingRole) {
    val appCtx = context.applicationContext
    val storage = legacyStorageManager ?: LocalStorageManager(appCtx).also { legacyStorageManager = it }
    OnboardingPreferences.setSelectedRole(appCtx, role)
    _selectedRole.value = role
    if (isProfessionalRole(role)) {
      _showProfessionalChambers.value = true
      storage.saveShowChambersTrack(true)
      _canSeeChambers.value = true
      selectTrack(PathTrack.CHAMBERS)
    } else {
      val manualChoice = storage.loadManualShowChambersTrack()
      _showProfessionalChambers.value = manualChoice
      storage.saveShowChambersTrack(manualChoice)
      _canSeeChambers.value = manualChoice
      selectTrack(PathTrack.KNOW_YOUR_LAW)
    }
  }

  fun setShowProfessionalChambers(enabled: Boolean) {
    _showProfessionalChambers.value = enabled
    legacyStorageManager?.saveManualShowChambersTrack(enabled)
    val allowChambers = isProfessionalRole(_selectedRole.value) || enabled
    _canSeeChambers.value = allowChambers
    if (!allowChambers && _selectedTrack.value == PathTrack.CHAMBERS) {
      selectTrack(PathTrack.KNOW_YOUR_LAW)
    }
  }

  fun selectTrack(track: PathTrack) {
    val safeTrack = if (track == PathTrack.CHAMBERS && !_canSeeChambers.value) {
      PathTrack.KNOW_YOUR_LAW
    } else {
      track
    }
    _selectedTrack.value = safeTrack
    legacyStorageManager?.saveLastSelectedTrack(safeTrack)
  }

  fun setRoleGatingForTest(
    role: OnboardingRole?,
    showChambers: Boolean = _showProfessionalChambers.value,
    savedTrack: PathTrack? = null
  ) {
    _selectedRole.value = role
    _showProfessionalChambers.value = showChambers
    val allowChambers = isProfessionalRole(role) || showChambers
    _canSeeChambers.value = allowChambers
    _selectedTrack.value = resolveSelectedTrack(savedTrack, role, allowChambers)
  }

  fun openLessonNode(node: LessonNode) {
    if (!repository.isLessonPlayable(node)) {
      _activeLessonBrief.value = null
      _comingSoonLesson.value = node
      return
    }
    val brief = LessonBriefsSeed.getBrief(node.id)
    if (brief != null) {
      _activeLessonBrief.value = node to brief
    } else {
      startLessonNode(node)
    }
  }

  fun dismissLessonBrief() {
    _activeLessonBrief.value = null
  }

  fun showComingSoonLesson(node: LessonNode) {
    _activeLessonBrief.value = null
    _comingSoonLesson.value = node
  }

  fun dismissComingSoonLesson() {
    _comingSoonLesson.value = null
  }

  private val _pendingOutgoingChallenge = MutableStateFlow<Pair<Player, String>?>(null)
  val pendingOutgoingChallenge: StateFlow<Pair<Player, String>?> = _pendingOutgoingChallenge.asStateFlow()

  private val _statusBannerMessage = MutableStateFlow<String?>(null)
  val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

  fun clearStatusBanner() {
    _statusBannerMessage.value = null
  }

  private val _clockTickMs = MutableStateFlow(System.currentTimeMillis())
  private val _use24HourFormat = MutableStateFlow(false)
  private var clockTickerJob: Job? = null

  val currentEpochDay: StateFlow<Long> = _clockTickMs.map { nowMs ->
    repository.currentEpochDay(nowMs)
  }.stateIn(
    viewModelScope,
    SharingStarted.WhileSubscribed(5000),
    repository.currentEpochDay()
  )

  fun syncDeviceClock(is24Hour: Boolean = _use24HourFormat.value) {
    val nowMs = System.currentTimeMillis()
    _use24HourFormat.value = is24Hour
    _clockTickMs.value = nowMs
    val previousDay = repository.userProfile.value.lastActiveEpochDay
    repository.syncClockAndStreak(nowMs)
    val refreshedCards = repository.refreshDailyScratchCardsIfNeeded(nowMs)
    if (refreshedCards) {
      _scratchCards.value = dealFreshScratchCards()
    }
    if (refreshedCards || (previousDay > 0L && repository.currentEpochDay(nowMs) > previousDay)) {
      persistAll()
    }
  }

  private fun startClockTicker(appContext: Context) {
    if (clockTickerJob?.isActive == true) return
    _use24HourFormat.value = DateFormat.is24HourFormat(appContext)
    _clockTickMs.value = System.currentTimeMillis()
    clockTickerJob = viewModelScope.launch {
      while (isActive) {
        delay(30_000L)
        syncDeviceClock(DateFormat.is24HourFormat(appContext))
      }
    }
  }

  /**
   * Initializes Room v2 persistence, daily scratch card cooldown check, optional verified
   * remote question manifest sync, and Cloud Firestore real-time social streams.
   */
  fun initDatabase(context: Context) {
    if (isDatabaseInitialized) return
    isDatabaseInitialized = true
    val appCtx = context.applicationContext
    appContext = appCtx
    socialRepository.attachContext(appCtx)
    _appLanguage.value = LanguagePreferences.readLanguage(appCtx)
    _use24HourFormat.value = DateFormat.is24HourFormat(appCtx)
    _clockTickMs.value = System.currentTimeMillis()
    legacyStorageManager = LocalStorageManager(appCtx)
    ownerPrefs = appCtx.getSharedPreferences("ms_attorney_owner_prefs", Context.MODE_PRIVATE)
    appFilesDir = appCtx.filesDir
    viewModelScope.launch {
      LanguagePreferences.languageFlow(appCtx).collect { lang ->
        _appLanguage.value = lang
      }
    }
    val db = MsAttorneyDatabase.getInstance(appCtx)
    val coordinator = AppPersistenceCoordinator(db.dao())
    persistenceCoordinator = coordinator

    if (isGuestSession) {
      repository.setGuestIdentity()
    } else if (currentUserId != "current_user") {
      repository.setAuthenticatedIdentity(currentUserId, initialDisplayName, initialEmail)
    }

    viewModelScope.launch {
      val previousOwnerUid = ownerPrefs?.getString("active_owner_uid", null)
      val previousWasGuest = previousOwnerUid == OnboardingPreferences.GUEST_OWNER_UID ||
        previousOwnerUid == "current_user"
      val transitioningFromGuest = !isGuestSession && previousWasGuest

      if (previousOwnerUid != null && previousOwnerUid != currentUserId && !transitioningFromGuest) {
        coordinator.wipeAllData()
        legacyStorageManager?.clearAllData()
        deleteSavedAvatarFiles()
      }

      if (isGuestSession) {
        ownerPrefs?.edit()
          ?.putString("active_owner_uid", currentUserId)
          ?.putBoolean("pending_guest_sync", true)
          ?.apply()
      } else {
        ownerPrefs?.edit()?.putString("active_owner_uid", currentUserId)?.apply()
        if (transitioningFromGuest) {
          ownerPrefs?.edit()?.putBoolean("pending_guest_sync", true)?.apply()
          OnboardingPreferences.completeOnboardingForSignedInUser(appCtx)
        }
      }

      val restoredCards = coordinator.loadOrSeedAll(
        legalRepo = repository,
        socialRepo = socialRepository,
        currentScratchCards = _scratchCards.value
      )
      dealtScratchQuestionIds.addAll(
        repository.questionHistory.value
          .filter { it.modeLabel == "Daily Scratch Card" }
          .map { it.questionId }
      )
      restoredCards.forEach { dealtScratchQuestionIds.add(it.question.id) }
      _scratchCards.value = restoredCards
      val nowMs = System.currentTimeMillis()
      _clockTickMs.value = nowMs
      repository.syncClockAndStreak(nowMs)
      if (repository.refreshDailyScratchCardsIfNeeded(nowMs)) {
        _scratchCards.value = dealFreshScratchCards()
      }
      if (isGuestSession) {
        repository.setGuestIdentity()
      } else if (currentUserId != "current_user") {
        repository.setAuthenticatedIdentity(currentUserId, initialDisplayName, initialEmail)
      }
      coordinator.saveAll(repository, socialRepository, _scratchCards.value)

      // Optional remote verified question bank update (only runs if BuildConfig.LEGAL_BANK_MANIFEST_URL is set)
      LegalQuestionSyncService().fetchVerifiedUpdatesIfConfigured().onSuccess { remoteQuestions ->
        if (remoteQuestions.isNotEmpty()) {
          repository.mergeRemoteQuestions(remoteQuestions)
          coordinator.saveAll(repository, socialRepository, _scratchCards.value)
        }
      }

      startCloudSyncIfReady()
      startClockTicker(appCtx)
      refreshRoleGating(appCtx)
    }
  }

  fun initLocalStorage(context: Context) {
    initDatabase(context)
  }

  private fun startCloudSyncIfReady() {
    val remote = firestoreSyncRepository ?: return
    if (firestoreStarted || isGuestSession || currentUserId == "current_user") return
    firestoreStarted = true

    viewModelScope.launch {
      val profileBeforeMerge = repository.userProfile.value
      val highestScoreBeforeMerge = repository.highestScorePercent.value
      val gamesPlayedBeforeMerge = repository.gamesPlayedCount.value
      val pendingGuestSync = ownerPrefs?.getBoolean("pending_guest_sync", false) == true

      val ensureResult = remote.ensureUserSignedInProfile(
        displayName = profileBeforeMerge.displayName,
        email = profileBeforeMerge.email,
        goal = profileBeforeMerge.goal,
        avatarEmoji = profileBeforeMerge.avatarEmoji,
        gamerTag = socialRepository.currentUserGamerTag.value,
        bio = socialRepository.currentUserBio.value,
        interests = socialRepository.currentUserInterests.value,
        totalPoints = profileBeforeMerge.totalPoints,
        weeklyXp = repository.dailyActivities.value.sumOf { it.xpEarned },
        dailyXp = repository.dailyActivities.value.lastOrNull()?.xpEarned ?: 0,
        lastXpEpochDay = repository.currentEpochDay(),
        level = profileBeforeMerge.level,
        levelTitle = profileBeforeMerge.levelTitle,
        streakDays = profileBeforeMerge.streakDays,
        gems = profileBeforeMerge.gems,
        hearts = profileBeforeMerge.hearts,
        privacy = socialRepository.privacySettings.value,
        highestScore = highestScoreBeforeMerge,
        gamesPlayedCount = gamesPlayedBeforeMerge,
        lastActiveEpochDay = profileBeforeMerge.lastActiveEpochDay,
        lastScratchEpochDay = profileBeforeMerge.lastScratchEpochDay
      )
      ensureResult.onSuccess { remoteAccount ->
        repository.mergeWithRemoteAccount(remoteAccount)
        val mergedProfile = repository.userProfile.value
        val needsRemotePush = pendingGuestSync ||
          mergedProfile.totalPoints > remoteAccount.totalPoints ||
          mergedProfile.streakDays > remoteAccount.streakDays ||
          mergedProfile.email != remoteAccount.email ||
          mergedProfile.goal != remoteAccount.goal ||
          repository.highestScorePercent.value > remoteAccount.highestScore ||
          repository.gamesPlayedCount.value > remoteAccount.gamesPlayedCount

        if (needsRemotePush) {
          remote.syncProfileAndStats(
            profile = mergedProfile,
            gamerTag = socialRepository.currentUserGamerTag.value,
            bio = socialRepository.currentUserBio.value,
            interests = socialRepository.currentUserInterests.value,
            weeklyXp = maxOf(repository.dailyActivities.value.sumOf { it.xpEarned }, remoteAccount.weeklyXp.toInt()),
            dailyXp = maxOf(repository.dailyActivities.value.lastOrNull()?.xpEarned ?: 0, remoteAccount.dailyXp.toInt()),
            lastXpEpochDay = repository.currentEpochDay(),
            highestScore = repository.highestScorePercent.value,
            gamesPlayedCount = repository.gamesPlayedCount.value,
            lastScratchEpochDay = mergedProfile.lastScratchEpochDay,
            privacy = socialRepository.privacySettings.value
          )
        }
        ownerPrefs?.edit()?.putBoolean("pending_guest_sync", false)?.apply()
        _lastSyncedEpochMs.value = System.currentTimeMillis()
        persistenceCoordinator?.saveAll(repository, socialRepository, _scratchCards.value)
      }
    }

    viewModelScope.launch {
      remote.observePublicPlayers()
        .catch { /* logged by FirestoreSyncRepository; UI stays responsive */ }
        .collect { _remotePlayers.value = it }
    }
    viewModelScope.launch {
      remote.observeFriendships()
        .catch { }
        .collect { _remoteEdges.value = it }
    }
    viewModelScope.launch {
      remote.observeFollowingIds()
        .catch { }
        .collect { _remoteFollowingIds.value = it }
    }
    viewModelScope.launch {
      remote.observeBlockedIds()
        .catch { }
        .collect { _remoteBlockedIds.value = it }
    }
    viewModelScope.launch {
      remote.observeChallenges()
        .catch { }
        .collect { _remoteChallenges.value = it }
    }
    viewModelScope.launch {
      remote.observeSocialPosts()
        .catch { }
        .collect { posts ->
          _remotePosts.value = posts
          val uid = currentUserId
          val liked = posts.filter { remote.isPostLikedByUser(it.id, uid) }.map { it.id }.toSet()
          _likedPostIds.value = liked
        }
    }

    // Merge snapshots cleanly into SocialRepository
    viewModelScope.launch {
      combine(
        _remotePlayers,
        _remoteEdges,
        _remoteFollowingIds,
        _remoteBlockedIds,
        _remoteChallenges,
        _remotePosts,
        _likedPostIds
      ) { values ->
        @Suppress("UNCHECKED_CAST")
        RemoteSocialBundle(
          players = values[0] as List<RemotePlayerProfile>,
          edges = values[1] as List<RemoteFriendshipEdge>,
          following = values[2] as Set<String>,
          blocked = values[3] as Set<String>,
          challenges = values[4] as List<FriendlyChallenge>,
          posts = values[5] as List<RemoteSocialPost>,
          likedPosts = values[6] as Set<String>
        )
      }.collect { bundle ->
        socialRepository.applyRemoteState(
          currentUid = currentUserId,
          remotePlayers = bundle.players,
          edges = bundle.edges,
          followingIds = bundle.following,
          blockedIds = bundle.blocked,
          remoteChallenges = bundle.challenges,
          remotePosts = bundle.posts,
          likedPostIds = bundle.likedPosts
        )
      }
    }
  }

  private data class RemoteSocialBundle(
    val players: List<RemotePlayerProfile>,
    val edges: List<RemoteFriendshipEdge>,
    val following: Set<String>,
    val blocked: Set<String>,
    val challenges: List<FriendlyChallenge>,
    val posts: List<RemoteSocialPost>,
    val likedPosts: Set<String>
  )

  fun loadCommentsForPost(postId: String) {
    val remote = firestoreSyncRepository ?: return
    val use24h = _use24HourFormat.value
    viewModelScope.launch {
      val nowMs = System.currentTimeMillis()
      val locale = if (_appLanguage.value == AppLanguage.HINDI) {
        Locale.forLanguageTag("hi")
      } else {
        Locale.ENGLISH
      }
      val comments = remote.fetchCommentsForPost(postId).map { rc ->
        val ts = rc.createdAt?.toDate()?.time ?: nowMs
        PostComment(
          id = rc.id,
          authorName = rc.authorName.ifBlank {
            appContext?.let { AppStrings.get(it, R.string.common_advocate) } ?: "Advocate"
          },
          authorGamerTag = rc.authorGamerTag,
          authorAvatar = rc.authorAvatar.ifBlank { "👩‍⚖️" },
          text = rc.text,
          timestamp = AppDateTimeFormatter.formatShortDateTime(ts, use24h, locale = locale)
        )
      }
      socialRepository.attachCommentsToPost(postId, comments)
    }
  }

  fun persistAll() {
    val coordinator = persistenceCoordinator
    val cardsSnapshot = _scratchCards.value
    viewModelScope.launch {
      coordinator?.saveAll(repository, socialRepository, cardsSnapshot)
      val remote = firestoreSyncRepository
      if (remote != null && !isGuestSession && currentUserId != "current_user") {
        val profile = repository.userProfile.value
        remote.syncProfileAndStats(
          profile = profile,
          gamerTag = socialRepository.currentUserGamerTag.value,
          bio = socialRepository.currentUserBio.value,
          interests = socialRepository.currentUserInterests.value,
          weeklyXp = repository.dailyActivities.value.sumOf { it.xpEarned },
          dailyXp = repository.dailyActivities.value.lastOrNull()?.xpEarned ?: 0,
          lastXpEpochDay = repository.currentEpochDay(),
          highestScore = repository.highestScorePercent.value,
          gamesPlayedCount = repository.gamesPlayedCount.value,
          lastScratchEpochDay = profile.lastScratchEpochDay,
          privacy = socialRepository.privacySettings.value
        ).onSuccess {
          _lastSyncedEpochMs.value = System.currentTimeMillis()
        }
      }
    }
  }

  // Focus Timer state (25 minutes = 1500 seconds)
  private val _timerSeconds = MutableStateFlow(1500)
  val timerSeconds: StateFlow<Int> = _timerSeconds.asStateFlow()

  private val _isTimerRunning = MutableStateFlow(false)
  val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

  private var timerJob: Job? = null

  val attorneyGreeting: StateFlow<AttorneyGreeting> = combine(
    userProfile,
    _clockTickMs,
    _use24HourFormat,
    _appLanguage
  ) { profile, nowMs, is24Hour, _ ->
    val ctx = appContext
    if (ctx != null) {
      AttorneyWishes.getGreetingForNow(
        context = ctx,
        advocateName = profile.displayName,
        nowMs = nowMs,
        is24Hour = is24Hour
      )
    } else {
      AttorneyWishes.getGreetingForNow(
        advocateName = profile.displayName,
        nowMs = nowMs,
        is24Hour = is24Hour
      )
    }
  }.stateIn(
    viewModelScope,
    SharingStarted.WhileSubscribed(5000),
    AttorneyWishes.getGreetingForNow("Advocate")
  )

  private val dealtScratchQuestionIds = mutableSetOf<String>()
  private var lastDealtHandIds: Set<String> = emptySet()

  private val _scratchCards = MutableStateFlow(dealFreshScratchCards())
  val scratchCards: StateFlow<List<ScratchCard>> = _scratchCards.asStateFlow()

  private val _activeScratchCard = MutableStateFlow<ScratchCard?>(null)
  val activeScratchCard: StateFlow<ScratchCard?> = _activeScratchCard.asStateFlow()

  private fun dealFreshScratchCards(): List<ScratchCard> {
    val allQuestions = repository.questions.value
    if (allQuestions.isEmpty()) return emptyList()

    val previousHandIds = lastDealtHandIds

    val selected = mutableListOf<LegalQuestion>()
    val chosenCategories = mutableSetOf<LegalCategory>()

    fun pickFromPool(pool: List<LegalQuestion>) {
      val shuffled = pool.filter { q -> selected.none { it.id == q.id } }.shuffled()
      // First pass: prefer distinct categories for topic variety
      for (q in shuffled) {
        if (selected.size >= 4) break
        if (q.category !in chosenCategories) {
          selected.add(q)
          chosenCategories.add(q.category)
        }
      }
      // Second pass: fill any remaining slots from unused questions in the pool
      for (q in shuffled) {
        if (selected.size >= 4) break
        if (selected.none { it.id == q.id }) {
          selected.add(q)
        }
      }
    }

    val unseenQuestions = allQuestions.filter { it.id !in dealtScratchQuestionIds }
    pickFromPool(unseenQuestions)

    // When the entire question bank has been seen, reset history so cycling starts fresh
    if (selected.size < 4) {
      dealtScratchQuestionIds.clear()
      val selectedIds = selected.map { it.id }.toSet()
      val postResetPool = allQuestions.filter { q ->
        q.id !in selectedIds && (allQuestions.size - previousHandIds.size >= 4 || q.id !in previousHandIds)
      }
      pickFromPool(postResetPool)
      if (selected.size < 4) {
        pickFromPool(allQuestions)
      }
    }

    selected.forEach { dealtScratchQuestionIds.add(it.id) }
    lastDealtHandIds = selected.map { it.id }.toSet()

    return selected.mapIndexed { index, question ->
      ScratchCard.fromQuestion(
        slotId = index + 1,
        question = question
      )
    }
  }

  fun openScratchCard(card: ScratchCard) {
    _activeScratchCard.value = card
  }

  fun closeScratchCardDialog() {
    _activeScratchCard.value = null
  }

  fun scratchCard(cardId: Int) {
    val alreadyScratched = _scratchCards.value.firstOrNull { it.id == cardId }?.isScratched == true
    _scratchCards.update { list ->
      list.map { card ->
        if (card.id == cardId) card.copy(isScratched = true, scratchProgress = 100f) else card
      }
    }
    _activeScratchCard.update { current ->
      if (current?.id == cardId) current.copy(isScratched = true, scratchProgress = 100f) else current
    }
    if (!alreadyScratched) {
      repository.recordScratchCardRevealed()
      persistAll()
    }
  }

  fun submitScratchCardAnswer(cardId: Int, selectedOption: Int) {
    val card = _scratchCards.value.find { it.id == cardId } ?: return
    if (card.isAnswered) return
    val isCorrect = repository.submitAnswer(
      question = card.question,
      selectedIndex = selectedOption,
      isRetryFromMistakes = false,
      modeLabel = "Daily Scratch Card"
    )

    if (isCorrect) {
      repository.addPoints(card.bonusPoints)
    }

    val updatedCard = card.copy(
      isAnswered = true,
      selectedAnswerIndex = selectedOption,
      isCorrect = isCorrect
    )

    _scratchCards.update { list ->
      list.map { if (it.id == cardId) updatedCard else it }
    }

    _activeScratchCard.value = updatedCard
    persistAll()
  }

  fun nextScratchCard() {
    val currentId = _activeScratchCard.value?.id ?: 1
    val nextCard = _scratchCards.value.find { it.id > currentId && !it.isAnswered }
      ?: _scratchCards.value.find { !it.isAnswered }
      ?: _scratchCards.value.firstOrNull()

    _activeScratchCard.value = nextCard
  }

  fun resetAllScratchCards() {
    _scratchCards.value = dealFreshScratchCards()
    _activeScratchCard.value = null
    persistAll()
  }

  fun selectTab(tab: AppTab) {
    if (tab == AppTab.HOME) {
      tabHistory.clear()
      _currentTab.value = AppTab.HOME
    } else {
      navigateToTab(tab)
    }
  }

  fun openHelp(situationId: String? = null) {
    val current = _currentTab.value
    if (current != AppTab.HELP) {
      helpReturnTab = current
    }
    _helpSituationId.value = situationId
    navigateToTab(AppTab.HELP)
  }

  fun selectHelpSituation(situationId: String?) {
    _helpSituationId.value = situationId
  }

  fun navigateBack(): Boolean {
    val leavingHelp = _currentTab.value == AppTab.HELP
    val handled = if (tabHistory.isNotEmpty()) {
      _currentTab.value = tabHistory.removeLast()
      true
    } else if (leavingHelp && helpReturnTab != AppTab.HELP) {
      _currentTab.value = helpReturnTab
      helpReturnTab = AppTab.HOME
      true
    } else if (_currentTab.value != AppTab.HOME) {
      _currentTab.value = AppTab.HOME
      true
    } else {
      false
    }
    if (leavingHelp && handled) {
      _helpSituationId.value = null
    }
    return handled
  }

  fun setQuizMode(mode: QuizMode) {
    repository.setQuizMode(mode)
  }

  fun startTodayFiveMinuteDrill() {
    if (FeatureFlags.enableHeartsLimit && userProfile.value.hearts <= 0) {
      openHeartsDialog()
      return
    }
    _activeLessonNodeId.value = null
    pendingSpotRiskAfterLesson = false
    _activeChallengeDuel.value = null
    _pendingOutgoingChallenge.value = null

    val allQuestions = repository.questions.value
    val focusInterests = socialRepository.currentUserInterests.value
    val preferredCategory = when {
      focusInterests.any { it.contains("Contract", ignoreCase = true) } -> LegalCategory.CONTRACT_LAW
      focusInterests.any { it.contains("Criminal", ignoreCase = true) } -> LegalCategory.CRIMINAL_LAW
      focusInterests.any { it.contains("Litigation", ignoreCase = true) || it.contains("Civil", ignoreCase = true) } -> LegalCategory.CIVIL_LAW
      else -> null
    }
    val drillQuestions = buildList {
      val seenCategories = mutableSetOf<LegalCategory>()
      val shuffled = allQuestions.shuffled()
      if (preferredCategory != null) {
        shuffled.filter { it.category == preferredCategory }.take(2).forEach { add(it) }
        seenCategories.add(preferredCategory)
      }
      for (q in shuffled) {
        if (size >= 5) break
        if (none { it.id == q.id } && seenCategories.add(q.category)) {
          add(q)
        }
      }
      if (size < 5) {
        for (q in shuffled) {
          if (size >= 5) break
          if (none { it.id == q.id }) add(q)
        }
      }
    }

    _quizState.value = QuizUiState(
      questions = drillQuestions,
      currentIndex = 0,
      selectedOptionIndex = -1,
      isSubmitted = false,
      isCorrect = false,
      showHint = false,
      isMistakeRetry = false,
      isQuizCompleted = false,
      sessionScore = 0,
      correctAnswersInSession = 0,
      activeCategoryTitle = appContext?.let { AppStrings.get(it, R.string.vm_daily_drill_title) } ?: "5-Minute Daily Drill",
      modeLabel = appContext?.let { AppStrings.get(it, R.string.vm_daily_drill_mode) } ?: "5-Min Drill"
    )
    navigateToTab(AppTab.LEARN)
  }

  fun startSpotTheRiskSession(
    sourceDrills: List<SpotTheRiskDrill> = SpotTheRiskSeed.contractDrills
  ) {
    if (sourceDrills.isEmpty()) return
    val sessionSize = minOf(SpotTheRiskSeed.SESSION_DRILL_COUNT, sourceDrills.size)
    val sessionDrills = List(sessionSize) { offset ->
      sourceDrills[(spotTheRiskCursor + offset) % sourceDrills.size]
    }
    spotTheRiskCursor = (spotTheRiskCursor + sessionSize) % sourceDrills.size

    _spotTheRiskState.value = SpotTheRiskUiState(
      drills = sessionDrills,
      currentIndex = 0
    )
    navigateToTab(AppTab.SPOT_THE_RISK)
  }

  fun tapRiskyClauseSegment(segmentIndex: Int) {
    val state = _spotTheRiskState.value
    val drill = state.currentDrill ?: return
    if (state.hasSpottedRisk || state.isRewriteSubmitted || state.isCompleted) return
    if (segmentIndex !in drill.clauseSegments.indices) return

    if (segmentIndex == drill.riskySegmentIndex) {
      val firstTry = state.tappedWrongSegmentIndices.isEmpty()
      _spotTheRiskState.value = state.copy(
        hasSpottedRisk = true,
        spottedOnFirstTry = firstTry,
        firstTrySpottedCount = state.firstTrySpottedCount + if (firstTry) 1 else 0
      )
    } else {
      _spotTheRiskState.value = state.copy(
        tappedWrongSegmentIndices = state.tappedWrongSegmentIndices + segmentIndex,
        spottedOnFirstTry = false
      )
    }
  }

  fun selectSpotTheRiskRewrite(optionIndex: Int) {
    val state = _spotTheRiskState.value
    val drill = state.currentDrill ?: return
    if (!state.hasSpottedRisk || state.isRewriteSubmitted || state.isCompleted) return
    if (optionIndex !in drill.rewriteOptions.indices) return
    _spotTheRiskState.value = state.copy(selectedRewriteIndex = optionIndex)
  }

  fun submitSpotTheRiskRewrite() {
    val state = _spotTheRiskState.value
    val drill = state.currentDrill ?: return
    if (!state.hasSpottedRisk || state.isRewriteSubmitted || state.isCompleted) return
    if (state.selectedRewriteIndex !in drill.rewriteOptions.indices) return

    val isCorrect = state.selectedRewriteIndex == drill.saferRewriteIndex
    val earnedForDrill = (if (state.spottedOnFirstTry) 5 else 0) + (if (isCorrect) 10 else 0)
    repository.recordSpotTheRiskDrillOutcome(
      drillId = drill.id,
      topic = drill.topic,
      isRewriteCorrect = isCorrect,
      xpDelta = earnedForDrill
    )
    _spotTheRiskState.value = state.copy(
      isRewriteSubmitted = true,
      isRewriteCorrect = isCorrect,
      sessionXpEarned = state.sessionXpEarned + earnedForDrill,
      correctRewritesCount = state.correctRewritesCount + if (isCorrect) 1 else 0
    )
    persistAll()
  }

  fun nextSpotTheRiskDrill() {
    val state = _spotTheRiskState.value
    if (state.isCompleted || !state.isRewriteSubmitted) return

    if (state.currentIndex + 1 < state.drills.size) {
      _spotTheRiskState.value = state.copy(
        currentIndex = state.currentIndex + 1,
        tappedWrongSegmentIndices = emptySet(),
        hasSpottedRisk = false,
        spottedOnFirstTry = true,
        selectedRewriteIndex = -1,
        isRewriteSubmitted = false,
        isRewriteCorrect = false
      )
    } else {
      val completionBonusXp = 15
      val total = state.drills.size.coerceAtLeast(1)
      val pct = ((state.correctRewritesCount.toFloat() / total) * 100).toInt()
      repository.completeSpotTheRiskSession(
        completionBonusXp = completionBonusXp,
        accuracyPercent = pct
      )
      _spotTheRiskState.value = state.copy(
        sessionXpEarned = state.sessionXpEarned + completionBonusXp,
        isCompleted = true
      )
      persistAll()
    }
  }

  fun startQuizForMode(mode: QuizMode) {
    if (FeatureFlags.enableHeartsLimit && userProfile.value.hearts <= 0) {
      openHeartsDialog()
      return
    }
    repository.setQuizMode(mode)
    _activeLessonNodeId.value = null
    pendingSpotRiskAfterLesson = false
    _activeChallengeDuel.value = null
    _pendingOutgoingChallenge.value = null

    val qList = repository.getQuestionsForMode(mode)
    val localizedModeLabel = appContext?.let { mode.localizedLabel(it) } ?: mode.label
    _quizState.value = QuizUiState(
      questions = qList,
      currentIndex = 0,
      selectedOptionIndex = -1,
      isSubmitted = false,
      isCorrect = false,
      showHint = false,
      isMistakeRetry = false,
      isQuizCompleted = false,
      sessionScore = 0,
      correctAnswersInSession = 0,
      activeCategoryTitle = localizedModeLabel,
      modeLabel = localizedModeLabel
    )
    navigateToTab(AppTab.LEARN)
  }

  fun startQuizForCategory(category: LegalCategory) {
    if (FeatureFlags.enableHeartsLimit && userProfile.value.hearts <= 0) {
      openHeartsDialog()
      return
    }
    _activeLessonNodeId.value = null
    pendingSpotRiskAfterLesson = false
    _activeChallengeDuel.value = null
    _pendingOutgoingChallenge.value = null

    val qList = repository.getQuestionsByCategory(category)
    val fallbackList = if (qList.isEmpty()) repository.questions.value else qList
    _quizState.value = QuizUiState(
      questions = fallbackList,
      currentIndex = 0,
      selectedOptionIndex = -1,
      isSubmitted = false,
      isCorrect = false,
      showHint = false,
      isMistakeRetry = false,
      isQuizCompleted = false,
      sessionScore = 0,
      correctAnswersInSession = 0,
      activeCategoryTitle = appContext?.let { category.localizedTitle(it) } ?: category.title,
      modeLabel = appContext?.let { QuizMode.CATEGORY.localizedLabel(it) } ?: QuizMode.CATEGORY.label
    )
    navigateToTab(AppTab.LEARN)
  }

  fun startChallenge(challenge: ProductivityChallenge) {
    when (challenge.id) {
      "chal_quick_quiz" -> startQuizForCategory(LegalCategory.CONSTITUTION)
      "chal_mistake_review" -> navigateToTab(AppTab.MISTAKES)
      "chal_contract_deep_dive" -> startQuizForCategory(LegalCategory.CONTRACT_LAW)
      "chal_focused_session" -> {
        navigateToTab(AppTab.TASKS)
        startFocusTimer()
      }
      else -> startQuizForCategory(LegalCategory.GENERAL_KNOWLEDGE)
    }
  }

  fun retryMistakeQuestion(item: MistakeItem) {
    _activeLessonNodeId.value = null
    pendingSpotRiskAfterLesson = false
    _activeChallengeDuel.value = null
    _pendingOutgoingChallenge.value = null
    _quizState.value = QuizUiState(
      questions = listOf(item.question),
      currentIndex = 0,
      selectedOptionIndex = -1,
      isSubmitted = false,
      isCorrect = false,
      showHint = false,
      isMistakeRetry = true,
      isQuizCompleted = false,
      sessionScore = 0,
      correctAnswersInSession = 0,
      activeCategoryTitle = appContext?.let { ctx ->
        AppStrings.get(ctx, R.string.vm_mistake_revision_title, item.question.category.localizedTitle(ctx))
      } ?: "Mistake Revision: ${item.question.category.title}",
      modeLabel = appContext?.let { AppStrings.get(it, R.string.vm_mistake_revision_mode) } ?: "SM-2 Revision"
    )
    navigateToTab(AppTab.LEARN)
  }

  fun selectOption(index: Int) {
    if (_quizState.value.isSubmitted) return
    _quizState.update { it.copy(selectedOptionIndex = index) }
  }

  fun toggleHint() {
    _quizState.update { it.copy(showHint = !it.showHint) }
  }

  fun submitAnswer() {
    val current = _quizState.value
    val q = current.currentQuestion ?: return
    if (current.selectedOptionIndex == -1 || current.isSubmitted) return

    if (FeatureFlags.enableHeartsLimit && !current.isMistakeRetry && userProfile.value.hearts <= 0) {
      openHeartsDialog()
      return
    }

    val isCorrect = repository.submitAnswer(
      question = q,
      selectedIndex = current.selectedOptionIndex,
      isRetryFromMistakes = current.isMistakeRetry,
      modeLabel = current.modeLabel
    )

    val pointsEarned = if (isCorrect) (if (current.isMistakeRetry) 5 else 10) else 0

    _quizState.update {
      it.copy(
        isSubmitted = true,
        isCorrect = isCorrect,
        sessionScore = it.sessionScore + pointsEarned,
        correctAnswersInSession = it.correctAnswersInSession + if (isCorrect) 1 else 0
      )
    }
    persistAll()
  }

  fun nextQuestion() {
    val current = _quizState.value
    if (current.isQuizCompleted) return
    if (current.currentIndex + 1 < current.questions.size) {
      _quizState.update {
        it.copy(
          currentIndex = it.currentIndex + 1,
          selectedOptionIndex = -1,
          isSubmitted = false,
          isCorrect = false,
          showHint = false
        )
      }
    } else {
      _quizState.update { it.copy(isQuizCompleted = true) }
      repository.addPoints(20)

      val nodeId = _activeLessonNodeId.value
      if (nodeId != null) {
        repository.completeLessonNode(nodeId)
        _activeLessonNodeId.value = null
      }
      val shouldLaunchSpotTheRisk = pendingSpotRiskAfterLesson || nodeId == "kyl_u2_l3"
      pendingSpotRiskAfterLesson = false

      val totalQ = current.questions.size.coerceAtLeast(1)
      val realScorePercent = ((current.correctAnswersInSession.toFloat() / totalQ) * 100).toInt()
      repository.recordSessionCompleted(realScorePercent)

      val activeDuel = _activeChallengeDuel.value
      if (activeDuel != null) {
        val winnerLabel = if (realScorePercent >= activeDuel.challengerScore) {
          appContext?.let { AppStrings.get(it, R.string.duel_winner_you, userProfile.value.displayName) }
            ?: "${userProfile.value.displayName} (Won! +30 💎)"
        } else {
          appContext?.let { AppStrings.get(it, R.string.duel_winner_other, activeDuel.challengerName) }
            ?: "${activeDuel.challengerName} won!"
        }
        socialRepository.acceptAndCompleteChallenge(
          challengeId = activeDuel.id,
          userScore = realScorePercent,
          currentUserName = userProfile.value.displayName
        )

        if (realScorePercent >= activeDuel.challengerScore) {
          repository.addPoints(60)
          repository.addGems(30, reason = "Challenge Duel Victory")
        } else {
          repository.addPoints(25)
          repository.addGems(10, reason = "Challenge Duel Participation")
        }

        val remote = firestoreSyncRepository
        if (remote != null && currentUserId != "current_user") {
          viewModelScope.launch {
            remote.completeChallenge(activeDuel.id, realScorePercent, winnerLabel)
          }
        }
        _activeChallengeDuel.value = null
      }

      val outgoing = _pendingOutgoingChallenge.value
      if (outgoing != null) {
        val (friend, categoryTitle) = outgoing
        val remote = firestoreSyncRepository
        if (remote != null && currentUserId != "current_user") {
          viewModelScope.launch {
            val res = remote.createChallenge(
              friend = friend,
              categoryTitle = categoryTitle,
              myScore = realScorePercent,
              myDisplayName = userProfile.value.displayName,
              myAvatar = userProfile.value.avatarEmoji
            )
            res.onSuccess { chalId ->
              socialRepository.sendChallenge(
                friend = friend,
                categoryTitle = categoryTitle,
                myScore = realScorePercent,
                myDisplayName = userProfile.value.displayName,
                myAvatar = userProfile.value.avatarEmoji,
                challengerId = currentUserId,
                challengeId = chalId
              )
              _statusBannerMessage.value = appContext?.let {
                AppStrings.get(it, R.string.vm_challenge_sent_remote, friend.username, realScorePercent)
              } ?: "Challenge sent to ${friend.username} ($realScorePercent% to beat)!"
            }.onFailure { err ->
              _statusBannerMessage.value = appContext?.let {
                AppStrings.get(it, R.string.vm_challenge_failed, err.message ?: "")
              } ?: "Could not send challenge: ${err.message}"
            }
          }
        } else {
          socialRepository.sendChallenge(
            friend = friend,
            categoryTitle = categoryTitle,
            myScore = realScorePercent,
            myDisplayName = userProfile.value.displayName,
            myAvatar = userProfile.value.avatarEmoji,
            challengerId = currentUserId
          )
          _statusBannerMessage.value = appContext?.let {
            AppStrings.get(it, R.string.vm_challenge_sent_local, friend.username, realScorePercent)
          } ?: "Challenge sent to ${friend.username} with your real score: $realScorePercent%!"
        }
        _pendingOutgoingChallenge.value = null
      }

      persistAll()
      if (shouldLaunchSpotTheRisk) {
        startSpotTheRiskSession()
      }
    }
  }

  fun restartCurrentQuiz() {
    if (FeatureFlags.enableHeartsLimit && !_quizState.value.isMistakeRetry && userProfile.value.hearts <= 0) {
      openHeartsDialog()
      return
    }
    _quizState.update {
      it.copy(
        currentIndex = 0,
        selectedOptionIndex = -1,
        isSubmitted = false,
        isCorrect = false,
        showHint = false,
        isQuizCompleted = false,
        sessionScore = 0,
        correctAnswersInSession = 0
      )
    }
  }

  fun toggleHabit(habitId: String) {
    repository.toggleHabit(habitId)
    persistAll()
  }

  fun editHabit(habitId: String, title: String, description: String, timeSlot: HabitTimeSlot) {
    val cleanTitle = PasswordHasher.sanitizeText(title, PasswordHasher.MAX_SHORT_TEXT_LENGTH)
    val cleanDesc = PasswordHasher.sanitizeText(description, PasswordHasher.MAX_BIO_LENGTH)
    if (cleanTitle.isNotBlank()) {
      repository.editHabit(habitId, cleanTitle, cleanDesc, timeSlot)
      persistAll()
    }
  }

  fun deleteHabit(habitId: String) {
    repository.deleteHabit(habitId)
    persistAll()
  }

  fun showAddHabitDialog(show: Boolean) {
    _showAddHabitDialog.value = show
  }

  fun addCustomHabit(title: String, description: String, timeSlot: HabitTimeSlot) {
    val cleanTitle = PasswordHasher.sanitizeText(title, PasswordHasher.MAX_SHORT_TEXT_LENGTH)
    val cleanDesc = PasswordHasher.sanitizeText(description, PasswordHasher.MAX_BIO_LENGTH)
    if (cleanTitle.isNotBlank()) {
      repository.addCustomHabit(cleanTitle, cleanDesc, timeSlot)
      _showAddHabitDialog.value = false
      persistAll()
    }
  }

  fun setLeaderboardPeriod(period: String) {
    _leaderboardPeriod.value = period
  }

  fun openEditProfile() {
    _showEditProfileScreen.value = true
  }

  fun closeEditProfile() {
    _showEditProfileScreen.value = false
  }

  fun openAuthDialog(mode: AuthMode = AuthMode.PROFILE) {
    _authUiState.value = AuthUiState(isVisible = true, mode = mode)
  }

  fun closeAuthDialog() {
    _authUiState.value = AuthUiState(isVisible = false)
  }

  fun saveUnifiedProfile(
    displayName: String,
    bio: String,
    goal: String,
    topics: List<String>,
    avatarEmoji: String,
    avatarUri: String,
    gamerTag: String = socialRepository.currentUserGamerTag.value
  ): Result<Unit> {
    val nameError = ProfileFormValidator.validateDisplayName(displayName)
    if (nameError != null) return Result.failure(IllegalArgumentException(nameError))
    val bioError = ProfileFormValidator.validateBio(bio)
    if (bioError != null) return Result.failure(IllegalArgumentException(bioError))
    val topicsError = ProfileFormValidator.validateTopics(topics)
    if (topicsError != null) return Result.failure(IllegalArgumentException(topicsError))

    val cleanName = ProfileFormValidator.sanitizeDisplayName(displayName)
    val cleanBio = PasswordHasher.sanitizeText(bio, ProfileFormValidator.BIO_MAX)
    val cleanGoal = PasswordHasher.sanitizeText(goal, PasswordHasher.MAX_SHORT_TEXT_LENGTH)
    val cleanTopics = topics.map { PasswordHasher.sanitizeText(it, 40) }
      .filter { it.isNotBlank() }
      .distinct()
      .take(ProfileFormValidator.TOPICS_MAX)
    val cleanEmoji = PasswordHasher.sanitizeAvatarEmoji(avatarEmoji)
    val safeAvatarUri = if (avatarUri.isBlank()) {
      ""
    } else if (avatarUri.startsWith("content://", ignoreCase = true)) {
      userProfile.value.avatarUri
    } else {
      val dir = appFilesDir
      if (dir != null && !AvatarImageProcessor.isValidStoredAvatarPath(dir, avatarUri)) {
        userProfile.value.avatarUri
      } else {
        avatarUri
      }
    }
    val cleanTag = if (FeatureFlags.enableSocialHub || FeatureFlags.enableFriends) {
      PasswordHasher.sanitizeGamerTag(gamerTag)
    } else {
      socialRepository.currentUserGamerTag.value
    }

    val prevAvatarUri = userProfile.value.avatarUri
    repository.updateProfile(
      displayName = cleanName,
      goal = cleanGoal,
      email = userProfile.value.email,
      markAsRegistered = !isGuestSession
    )
    repository.updateAvatarEmoji(cleanEmoji)
    val avatarApplied = repository.updateAvatarUri(safeAvatarUri)
    if (avatarApplied && safeAvatarUri != prevAvatarUri) {
      AvatarImageProcessor.logStep("profile updated")
    }
    socialRepository.updateGamerIdentity(cleanTag, cleanBio, cleanTopics)
    persistAll()
    _showEditProfileScreen.value = false
    _statusBannerMessage.value = if (isGuestSession) {
      appContext?.let { AppStrings.get(it, R.string.vm_profile_saved_device) }
        ?: "Profile saved on this device."
    } else {
      appContext?.let { AppStrings.get(it, R.string.vm_profile_updated) }
        ?: "Profile updated!"
    }
    return Result.success(Unit)
  }

  fun updateProfile(name: String, goal: String, email: String) {
    val cleanName = ProfileFormValidator.sanitizeDisplayName(name)
    val cleanGoal = PasswordHasher.sanitizeText(goal, PasswordHasher.MAX_SHORT_TEXT_LENGTH)
    val cleanEmail = PasswordHasher.sanitizeText(email, PasswordHasher.MAX_EMAIL_LENGTH)
    if (cleanName.length < ProfileFormValidator.DISPLAY_NAME_MIN) {
      _authUiState.update {
        it.copy(
          errorMessage = appContext?.let { ctx ->
            AppStrings.get(ctx, R.string.vm_name_min_error, ProfileFormValidator.DISPLAY_NAME_MIN)
          } ?: "Display name must be at least ${ProfileFormValidator.DISPLAY_NAME_MIN} characters."
        )
      }
      return
    }
    if (cleanEmail.isNotBlank() && !PasswordHasher.isValidEmail(cleanEmail)) {
      _authUiState.update {
        it.copy(
          errorMessage = appContext?.let { ctx ->
            AppStrings.get(ctx, R.string.vm_invalid_email_error)
          } ?: "Please enter a valid email address."
        )
      }
      return
    }
    repository.updateProfile(cleanName, cleanGoal, cleanEmail, markAsRegistered = !isGuestSession)
    persistAll()
    _authUiState.value = AuthUiState(
      isVisible = true,
      mode = AuthMode.PROFILE,
      successMessage = if (isGuestSession) {
        appContext?.let { AppStrings.get(it, R.string.vm_profile_saved_local) }
          ?: "Profile saved locally on this device."
      } else {
        appContext?.let { AppStrings.get(it, R.string.vm_profile_synced_saved) }
          ?: "Profile synced and saved!"
      }
    )
  }

  fun updateAvatarUri(uri: String): Boolean {
    if (uri.startsWith("content://", ignoreCase = true)) return false
    val dir = appFilesDir
    if (uri.isNotBlank() && dir != null && !AvatarImageProcessor.isValidStoredAvatarPath(dir, uri)) {
      return false
    }
    val updated = repository.updateAvatarUri(uri)
    if (!updated) return false
    persistAll()
    AvatarImageProcessor.logStep("profile updated")
    return true
  }

  // Focus Timer actions
  fun startFocusTimer() {
    if (_isTimerRunning.value) return
    _isTimerRunning.value = true
    timerJob = viewModelScope.launch {
      while (_timerSeconds.value > 0 && _isTimerRunning.value) {
        delay(1000)
        _timerSeconds.update { maxOf(0, it - 1) }
      }
      if (_timerSeconds.value == 0) {
        _isTimerRunning.value = false
        repository.completeChallenge("chal_focused_session")
        persistAll()
      }
    }
  }

  fun pauseFocusTimer() {
    _isTimerRunning.value = false
    timerJob?.cancel()
  }

  fun resetFocusTimer() {
    pauseFocusTimer()
    _timerSeconds.value = 1500
  }

  val examPacks: StateFlow<List<ExamPack>> = repository.examPacks

  private val _isWatchingRewardedAd = MutableStateFlow(false)
  val isWatchingRewardedAd: StateFlow<Boolean> = _isWatchingRewardedAd.asStateFlow()

  private val _showTrustCompliance = MutableStateFlow(false)
  val showTrustCompliance: StateFlow<Boolean> = _showTrustCompliance.asStateFlow()

  fun openTrustCompliance() {
    _showTrustCompliance.value = true
  }

  fun closeTrustCompliance() {
    _showTrustCompliance.value = false
  }

  fun exportUserDataJson(onJsonReady: (String) -> Unit) {
    val coordinator = persistenceCoordinator
    if (coordinator == null) {
      onJsonReady("{}")
      return
    }
    viewModelScope.launch {
      val json = coordinator.exportAllUserDataJson(repository, socialRepository)
      onJsonReady(json)
    }
  }

  private fun deleteSavedAvatarFiles() {
    appFilesDir?.let { dir ->
      AvatarImageProcessor.deleteOwnerAvatars(dir, currentUserId)
      AvatarImageProcessor.deleteLegacyRootAvatars(dir)
    }
  }

  fun resetAndWipeAllUserData(onCompleteSignOut: (() -> Unit)? = null) {
    viewModelScope.launch {
      try {
        firestoreSyncRepository?.deleteOwnCloudAccountData()
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
      }
      legacyStorageManager?.clearAllData()
      ownerPrefs?.edit()?.clear()?.apply()
      deleteSavedAvatarFiles()
      repository.resetAndWipeAllUserData()
      socialRepository.resetAllSocialData()
      dealtScratchQuestionIds.clear()
      _scratchCards.value = dealFreshScratchCards()
      _showProfessionalChambers.value = false
      _selectedRole.value = null
      _canSeeChambers.value = false
      _selectedTrack.value = PathTrack.KNOW_YOUR_LAW
      _activeLessonBrief.value = null
      _comingSoonLesson.value = null
      _activeLessonNodeId.value = null
      pendingSpotRiskAfterLesson = false
      persistenceCoordinator?.wipeAllData()
      try {
        FirebaseAuth.getInstance().currentUser?.delete()?.await()
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
      }
      _statusBannerMessage.value = appContext?.let {
        AppStrings.get(it, R.string.vm_all_data_deleted)
      } ?: "All cloud and device account data deleted."
      onCompleteSignOut?.invoke()
    }
  }

  // ==========================================
  // SOCIAL GAMING HUB INTEGRATION
  // ==========================================
  val players: StateFlow<List<Player>> = socialRepository.players
  val socialPosts: StateFlow<List<SocialPost>> = socialRepository.visibleSocialPosts

  val friendlyChallenges: StateFlow<List<FriendlyChallenge>> = socialRepository.challenges
  val connectedAccounts: StateFlow<List<ConnectedAccount>> = socialRepository.connectedAccounts
  val notifications: StateFlow<List<AppNotification>> = socialRepository.notifications
  val notificationPreferences: StateFlow<NotificationPreferences> = socialRepository.notificationPreferences
  val privacySettings: StateFlow<GamerPrivacySettings> = socialRepository.privacySettings
  val currentUserGamerTag: StateFlow<String> = socialRepository.currentUserGamerTag
  val currentUserBio: StateFlow<String> = socialRepository.currentUserBio
  val currentUserInterests: StateFlow<List<String>> = socialRepository.currentUserInterests
  val blockedPlayerIds: StateFlow<Set<String>> = socialRepository.blockedPlayerIds

  private val _selectedPlayerForProfile = MutableStateFlow<Player?>(null)
  val selectedPlayerForProfile: StateFlow<Player?> = _selectedPlayerForProfile.asStateFlow()

  private val _selectedFriendForChallenge = MutableStateFlow<Player?>(null)
  val selectedFriendForChallenge: StateFlow<Player?> = _selectedFriendForChallenge.asStateFlow()

  private val _showCreatePostDialog = MutableStateFlow(false)
  val showCreatePostDialog: StateFlow<Boolean> = _showCreatePostDialog.asStateFlow()

  private val _showSocialConnectDialog = MutableStateFlow(false)
  val showSocialConnectDialog: StateFlow<Boolean> = _showSocialConnectDialog.asStateFlow()

  private val _showNotificationsDialog = MutableStateFlow(false)
  val showNotificationsDialog: StateFlow<Boolean> = _showNotificationsDialog.asStateFlow()

  private val _achievementShareCard = MutableStateFlow<AchievementShareCard?>(null)
  val achievementShareCard: StateFlow<AchievementShareCard?> = _achievementShareCard.asStateFlow()

  fun openPlayerProfile(player: Player) {
    _selectedPlayerForProfile.value = player
  }

  fun closePlayerProfile() {
    _selectedPlayerForProfile.value = null
  }

  fun openChallengeDialog(friend: Player) {
    _selectedFriendForChallenge.value = friend
  }

  fun closeChallengeDialog() {
    _selectedFriendForChallenge.value = null
  }

  fun openCreatePost() {
    _showCreatePostDialog.value = true
  }

  fun closeCreatePost() {
    _showCreatePostDialog.value = false
  }

  fun openSocialConnect() {
    _showSocialConnectDialog.value = true
  }

  fun closeSocialConnect() {
    _showSocialConnectDialog.value = false
  }

  fun openNotifications() {
    _showNotificationsDialog.value = true
  }

  fun closeNotifications() {
    _showNotificationsDialog.value = false
  }

  fun openAchievementShare(title: String, desc: String, badgeIcon: String, pointsOrScore: String) {
    val tag = socialRepository.currentUserGamerTag.value
    val profile = userProfile.value
    _achievementShareCard.value = AchievementShareCard(
      achievementTitle = title,
      achievementDesc = desc,
      badgeIcon = badgeIcon,
      scoreOrPoints = pointsOrScore,
      playerDisplayName = profile.displayName,
      playerGamerTag = tag,
      playerAvatarUri = profile.avatarUri,
      playerAvatarEmoji = profile.avatarEmoji,
      shareUrl = "https://msattorney.game/player/${tag.removePrefix("@")}"
    )
  }

  fun closeAchievementShare() {
    _achievementShareCard.value = null
  }

  fun sendFriendRequest(playerId: String) {
    socialRepository.sendFriendRequest(playerId)
    viewModelScope.launch {
      firestoreSyncRepository?.sendFriendRequest(playerId)
    }
    persistAll()
  }

  fun acceptFriendRequest(playerId: String) {
    socialRepository.acceptFriendRequest(playerId)
    viewModelScope.launch {
      firestoreSyncRepository?.respondToFriendRequest(playerId, true)
    }
    persistAll()
  }

  fun declineFriendRequest(playerId: String) {
    socialRepository.declineFriendRequest(playerId)
    viewModelScope.launch {
      firestoreSyncRepository?.respondToFriendRequest(playerId, false)
    }
    persistAll()
  }

  fun cancelFriendRequestOrUnfriend(playerId: String) {
    socialRepository.cancelFriendRequestOrUnfriend(playerId)
    viewModelScope.launch {
      firestoreSyncRepository?.removeOrCancelFriendship(playerId)
    }
    persistAll()
  }

  fun toggleFollow(playerId: String) {
    val currentlyFollowing = socialRepository.players.value.firstOrNull { it.id == playerId }?.isFollowing == true
    socialRepository.toggleFollowPlayer(playerId)
    viewModelScope.launch {
      firestoreSyncRepository?.setFollow(playerId, !currentlyFollowing)
    }
    persistAll()
  }

  fun blockPlayer(playerId: String) {
    socialRepository.blockUser(playerId)
    viewModelScope.launch {
      firestoreSyncRepository?.setBlocked(playerId, true)
    }
    persistAll()
  }

  fun unblockPlayer(playerId: String) {
    socialRepository.unblockUser(playerId)
    viewModelScope.launch {
      firestoreSyncRepository?.setBlocked(playerId, false)
    }
    persistAll()
  }

  fun reportPlayer(playerId: String, reason: String) {
    socialRepository.reportUser(playerId, reason)
    viewModelScope.launch {
      firestoreSyncRepository?.setBlocked(playerId, true, reason)
      firestoreSyncRepository?.submitModerationReport(playerId, "player", reason)
    }
    persistAll()
  }

  fun toggleLikePost(postId: String) {
    socialRepository.toggleLikePost(postId)
    viewModelScope.launch {
      firestoreSyncRepository?.togglePostLike(postId)
    }
    persistAll()
  }

  fun addCommentToPost(postId: String, text: String) {
    val displayName = userProfile.value.displayName
    val avatar = userProfile.value.avatarEmoji
    val tag = socialRepository.currentUserGamerTag.value
    socialRepository.addCommentToPost(
      postId = postId,
      commentText = text,
      authorName = displayName,
      authorAvatar = avatar
    )
    viewModelScope.launch {
      firestoreSyncRepository?.addPostComment(postId, text, displayName, tag, avatar)
    }
    persistAll()
  }

  fun createPost(postType: PostType, content: String, highlight: String, platform: SocialPlatform?) {
    val displayName = userProfile.value.displayName
    val avatar = userProfile.value.avatarEmoji
    val title = userProfile.value.levelTitle
    val tag = socialRepository.currentUserGamerTag.value
    val remote = firestoreSyncRepository
    if (remote != null && currentUserId != "current_user") {
      viewModelScope.launch {
        val result = remote.createSocialPost(
          postType = postType,
          content = content,
          highlightStat = highlight,
          targetPlatform = platform,
          authorName = displayName,
          authorGamerTag = tag,
          authorAvatar = avatar,
          authorTitle = title
        )
        result.onSuccess { postId ->
          socialRepository.createPost(
            postType = postType,
            content = content,
            highlightStat = highlight,
            targetPlatform = platform,
            authorName = displayName,
            authorAvatar = avatar,
            authorTitle = title,
            authorId = currentUserId,
            postId = postId
          )
          persistAll()
        }
      }
    } else {
      socialRepository.createPost(
        postType = postType,
        content = content,
        highlightStat = highlight,
        targetPlatform = platform,
        authorName = displayName,
        authorAvatar = avatar,
        authorTitle = title,
        authorId = currentUserId
      )
      persistAll()
    }
  }

  fun deletePost(postId: String) {
    socialRepository.deletePost(postId)
    viewModelScope.launch {
      firestoreSyncRepository?.deleteSocialPost(postId)
    }
    persistAll()
  }

  fun reportPost(postId: String) {
    socialRepository.reportPost(postId)
    viewModelScope.launch {
      firestoreSyncRepository?.submitModerationReport(postId, "post", "Flagged by user")
    }
    persistAll()
  }

  fun startOutgoingChallengeRound(friend: Player, categoryTitle: String) {
    if (FeatureFlags.enableHeartsLimit && userProfile.value.hearts <= 0) {
      openHeartsDialog()
      return
    }
    _selectedFriendForChallenge.value = null
    _activeChallengeDuel.value = null
    _pendingOutgoingChallenge.value = null
    _pendingOutgoingChallenge.value = friend to categoryTitle

    val category = mapCategoryTitleToLegalCategory(categoryTitle)
    val catQuestions = repository.getQuestionsByCategory(category)
    val filler = repository.questions.value.filter { it.category != category }
    val duelQuestions = (catQuestions + filler).distinctBy { it.id }.take(5)

    _quizState.value = QuizUiState(
      questions = duelQuestions,
      currentIndex = 0,
      selectedOptionIndex = -1,
      isSubmitted = false,
      isCorrect = false,
      showHint = false,
      isMistakeRetry = false,
      isQuizCompleted = false,
      sessionScore = 0,
      correctAnswersInSession = 0,
      activeCategoryTitle = appContext?.let {
        AppStrings.get(it, R.string.duel_title_setting, friend.username, localizedChallengeCategory(it, categoryTitle))
      } ?: "⚔️ Setting Target vs ${friend.username}: $categoryTitle",
      modeLabel = appContext?.let { AppStrings.get(it, R.string.vm_friendly_duel_mode) } ?: "Friendly Duel"
    )
    navigateToTab(AppTab.LEARN)
  }

  fun acceptChallenge(challengeId: String) {
    if (FeatureFlags.enableHeartsLimit && userProfile.value.hearts <= 0) {
      openHeartsDialog()
      return
    }
    val challenge = friendlyChallenges.value.find { it.id == challengeId } ?: return
    _pendingOutgoingChallenge.value = null
    _activeLessonNodeId.value = null
    _activeChallengeDuel.value = challenge

    val category = mapCategoryTitleToLegalCategory(challenge.gameCategory)
    val catQuestions = repository.getQuestionsByCategory(category)
    val filler = repository.questions.value.filter { it.category != category }
    val duelQuestions = (catQuestions + filler).distinctBy { it.id }.take(5)

    _quizState.value = QuizUiState(
      questions = duelQuestions,
      currentIndex = 0,
      selectedOptionIndex = -1,
      isSubmitted = false,
      isCorrect = false,
      showHint = false,
      isMistakeRetry = false,
      isQuizCompleted = false,
      sessionScore = 0,
      correctAnswersInSession = 0,
      activeCategoryTitle = appContext?.let {
        AppStrings.get(it, R.string.duel_title_vs, challenge.challengerName, localizedChallengeCategory(it, challenge.gameCategory))
      } ?: "⚔️ Duel vs ${challenge.challengerName}: ${challenge.gameCategory}",
      modeLabel = appContext?.let { AppStrings.get(it, R.string.vm_friendly_duel_mode) } ?: "Friendly Duel"
    )
    navigateToTab(AppTab.LEARN)
  }

  fun declineChallenge(challengeId: String) {
    socialRepository.declineChallenge(challengeId)
    viewModelScope.launch {
      firestoreSyncRepository?.declineChallenge(challengeId)
    }
    persistAll()
  }

  private fun mapCategoryTitleToLegalCategory(categoryTitle: String): LegalCategory = when {
    categoryTitle.contains("Constitution", ignoreCase = true) -> LegalCategory.CONSTITUTION
    categoryTitle.contains("Criminal", ignoreCase = true) || categoryTitle.contains("BNS", ignoreCase = true) -> LegalCategory.CRIMINAL_LAW
    categoryTitle.contains("Contract", ignoreCase = true) || categoryTitle.contains("Arbitration", ignoreCase = true) -> LegalCategory.CONTRACT_LAW
    categoryTitle.contains("Cyber", ignoreCase = true) || categoryTitle.contains("Privacy", ignoreCase = true) -> LegalCategory.CYBER_LAW
    else -> LegalCategory.GENERAL_KNOWLEDGE
  }

  fun updateGamerIdentity(gamerTag: String, bio: String, interests: List<String>, avatarEmoji: String = userProfile.value.avatarEmoji) {
    socialRepository.updateGamerIdentity(gamerTag, bio, interests)
    repository.updateAvatarEmoji(PasswordHasher.sanitizeAvatarEmoji(avatarEmoji))
    persistAll()
  }

  fun toggleSocialConnection(platform: SocialPlatform, handle: String) {
    socialRepository.toggleAccountConnection(platform, handle)
    persistAll()
  }

  fun updateSocialHandle(platform: SocialPlatform, handle: String) {
    socialRepository.updateAccountHandle(platform, handle)
    persistAll()
  }

  fun toggleAutoShare(platform: SocialPlatform) {
    socialRepository.toggleAutoShare(platform)
    persistAll()
  }

  fun markNotificationRead(id: String) {
    socialRepository.markNotificationAsRead(id)
    persistAll()
  }

  fun markAllNotificationsRead() {
    socialRepository.markAllNotificationsRead()
    persistAll()
  }

  fun clearAllNotifications() {
    socialRepository.clearAllNotifications()
    persistAll()
  }

  fun updateNotificationPref(key: String, enabled: Boolean) {
    socialRepository.updateNotificationPref(key, enabled)
    persistAll()
  }

  fun updateProfileVisibility(visibility: ProfileVisibility) {
    socialRepository.updateProfileVisibility(visibility)
    persistAll()
  }

  fun toggleOnlineStatus() {
    socialRepository.toggleOnlineStatus()
    persistAll()
  }

  fun toggleAllowChallenges() {
    socialRepository.toggleAllowChallenges()
    persistAll()
  }

  fun watchRewardedAdForBonusCards() {
    _isWatchingRewardedAd.value = true
  }

  fun onRewardedAdCompleted() {
    _isWatchingRewardedAd.value = false
    resetAllScratchCards()
    repository.addPoints(10)
    persistAll()
  }

  fun cancelRewardedAd() {
    _isWatchingRewardedAd.value = false
  }

  val learningUnits: StateFlow<List<LegalLearningUnit>> = repository.learningUnits
  val dailyQuests: StateFlow<List<DailyQuest>> = repository.dailyQuests
  val gemShopItems: StateFlow<List<GemShopItem>> = repository.gemShopItems

  private val _showGemShop = MutableStateFlow(false)
  val showGemShop: StateFlow<Boolean> = _showGemShop.asStateFlow()

  private val _showHeartsDialog = MutableStateFlow(false)
  val showHeartsDialog: StateFlow<Boolean> = _showHeartsDialog.asStateFlow()

  fun openGemShop() {
    _showGemShop.value = true
  }

  fun closeGemShop() {
    _showGemShop.value = false
  }

  fun openHeartsDialog() {
    _showHeartsDialog.value = true
  }

  fun closeHeartsDialog() {
    _showHeartsDialog.value = false
  }

  fun buyWithGems(itemId: String): Boolean {
    val result = repository.purchaseGemShopItem(itemId)
    if (result) {
      if (itemId == "item_bonus_scratch") {
        _scratchCards.value = dealFreshScratchCards()
        _activeScratchCard.value = null
      }
      persistAll()
    }
    return result
  }

  fun claimDailyQuest(questId: String) {
    repository.claimDailyQuest(questId)
    persistAll()
  }

  fun refillHeartsWithGems() {
    if (repository.purchaseGemShopItem("item_refill_hearts")) {
      persistAll()
    }
  }

  fun startLessonNode(node: LessonNode) {
    val lessonQuestions = repository.questionsForLesson(node)
    if (lessonQuestions.isEmpty()) {
      _activeLessonBrief.value = null
      _comingSoonLesson.value = node
      return
    }
    if (FeatureFlags.enableHeartsLimit && userProfile.value.hearts <= 0) {
      openHeartsDialog()
      return
    }
    _activeLessonBrief.value = null
    _comingSoonLesson.value = null
    _activeChallengeDuel.value = null
    _pendingOutgoingChallenge.value = null
    _activeLessonNodeId.value = node.id
    pendingSpotRiskAfterLesson = node.id == "kyl_u2_l3"

    val lang = _appLanguage.value
    _quizState.value = QuizUiState(
      questions = lessonQuestions,
      currentIndex = 0,
      selectedOptionIndex = -1,
      isSubmitted = false,
      isCorrect = false,
      showHint = false,
      isMistakeRetry = false,
      isQuizCompleted = false,
      sessionScore = 0,
      correctAnswersInSession = 0,
      activeCategoryTitle = "${node.localizedTitle(lang)} (${node.localizedSubtitle(lang)})",
      modeLabel = appContext?.let { AppStrings.get(it, R.string.vm_skill_tree_mode) } ?: "Skill Tree"
    )
    navigateToTab(AppTab.LEARN)
  }

  private val _courtroomHighScore = MutableStateFlow(0)
  val courtroomHighScore: StateFlow<Int> = _courtroomHighScore.asStateFlow()

  fun awardCourtroomArcadeReward(
    xpEarned: Int,
    gemsEarned: Int,
    finalScore: Int,
    roundsCleared: Int
  ) {
    if (finalScore > _courtroomHighScore.value) {
      _courtroomHighScore.value = finalScore
    }
    if (xpEarned > 0) {
      repository.addPoints(xpEarned)
    }
    if (gemsEarned > 0) {
      repository.addGems(gemsEarned, reason = "Objection! Courtroom Blitz ($roundsCleared dockets)")
    }
    if (xpEarned > 0 || gemsEarned > 0) {
      persistAll()
    }
  }
}
