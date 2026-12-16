package com.example.ui

import android.content.Intent
import android.text.format.DateFormat
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.FeatureFlags
import com.example.R
import com.example.ads.AdManager
import com.example.ads.RewardedVideoAdDialog
import com.example.ai.LegalAiChatViewModel
import com.example.ai.PlayerCompanionContext
import com.example.auth.AuthSessionState
import com.example.auth.CredentialManagerHelper
import com.example.auth.GoogleSignInResult
import com.example.auth.OnboardingPreferences
import com.example.auth.OnboardingRole
import com.example.data.model.DailyHabit
import com.example.data.model.FriendshipStatus
import com.example.data.model.LegalCategory
import com.example.data.model.PostType
import com.example.data.remote.FirestoreSyncRepository
import com.example.ui.components.AddHabitDialog
import com.example.ui.components.AppBottomBar
import com.example.ui.components.AppNavigationRail
import com.example.ui.components.AppTopBar
import com.example.ui.components.ComingSoonLessonSheet
import com.example.ui.components.CreatePostDialog
import com.example.ui.components.FriendChallengeDialog
import com.example.ui.components.GemShopDialog
import com.example.ui.components.HeartsDialog
import com.example.ui.components.LessonBriefSheet
import com.example.ui.components.NotificationsDialog
import com.example.ui.components.PlayerProfileDialog
import com.example.ui.components.ScratchCardInteractiveDialog
import com.example.ui.components.ShareAchievementDialog
import com.example.ui.components.SocialConnectDialog
import com.example.ui.components.TrustAndComplianceDialog
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.FirstTimeOnboardingFlow
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.GamerProfileScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HelpSafetyScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LegalAiChatScreen
import com.example.ui.screens.MistakesScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SignInScreen
import com.example.ui.screens.SocialHubScreen
import com.example.ui.screens.SpotTheRiskScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.game.CourtroomObjectionGame
import com.example.ui.theme.AppStrings
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LanguagePreferences
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.ProvideAppLanguage
import com.example.ui.theme.SystemBarAppearanceEffect
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.appScreenBackground
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.LegalViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@Composable
fun MsAttorneyApp() {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  val authSessionFlow = remember(context.applicationContext) {
    CredentialManagerHelper.authSessionStateFlow(context.applicationContext)
  }
  val initialSession = remember(context.applicationContext) {
    val appCtx = context.applicationContext
    if (com.google.firebase.FirebaseApp.getApps(appCtx).isEmpty()) {
      runCatching { com.google.firebase.FirebaseApp.initializeApp(appCtx) }
    }
    runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
      ?.let { AuthSessionState.Authenticated(it) }
      ?: AuthSessionState.Restoring
  }
  val authSession by authSessionFlow.collectAsStateWithLifecycle(initialValue = initialSession)
  val appScope = rememberCoroutineScope()
  var showSignInPrivacyDialog by remember { mutableStateOf(false) }
  var onboardingState by remember { mutableStateOf(OnboardingPreferences.readState(context)) }
  var showSignInFromOnboarding by rememberSaveable { mutableStateOf(false) }
  var isGuestGoogleSigningIn by remember { mutableStateOf(false) }
  val currentThemeMode by ThemePreferences.themeModeFlow(context).collectAsStateWithLifecycle()
  val currentLanguage by LanguagePreferences.languageFlow(context).collectAsStateWithLifecycle()

  val defaultAdvocateName = stringResource(R.string.common_advocate)
  val guestAdvocateName = stringResource(R.string.common_guest_advocate)

  ProvideAppLanguage(currentLanguage) {
  when (val session = authSession) {
    AuthSessionState.Restoring -> {
      SystemBarAppearanceEffect(
        lightStatusBars = !colors.isDark,
        lightNavigationBars = !colors.isDark
      )
      Scaffold(containerColor = Color.Transparent) { innerPadding ->
        Column(
          modifier = Modifier
            .fillMaxSize()
            .appScreenBackground()
            .padding(innerPadding),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          CircularProgressIndicator(
            modifier = Modifier.size(36.dp),
            color = colors.infoAccent
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = stringResource(R.string.app_restoring_session),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
          )
        }
      }
    }

    AuthSessionState.Unauthenticated -> {
      val shouldShowFirstTimeOnboarding =
        !onboardingState.isGuestModeActive &&
          !onboardingState.hasCompletedOnboarding &&
          !showSignInFromOnboarding &&
          !CredentialManagerHelper.hasSignedInBefore(context) &&
          !CredentialManagerHelper.isExplicitlySignedOut(context)

      if (onboardingState.isGuestModeActive) {
        SystemBarAppearanceEffect(lightStatusBars = false)
        key(OnboardingPreferences.GUEST_OWNER_UID) {
          val guestViewModel: LegalViewModel = viewModel(
            key = OnboardingPreferences.GUEST_OWNER_UID,
            factory = viewModelFactory {
              initializer {
                LegalViewModel(
                  firestoreSyncRepository = null,
                  currentUserId = OnboardingPreferences.GUEST_OWNER_UID,
                  initialDisplayName = guestAdvocateName,
                  initialEmail = ""
                )
              }
            }
          )
          val guestAiViewModel: LegalAiChatViewModel = viewModel(
            key = "ai_${OnboardingPreferences.GUEST_OWNER_UID}"
          )
          MsAttorneyMainContent(
            viewModel = guestViewModel,
            aiViewModel = guestAiViewModel,
            isGuestSession = true,
            isSigningInWithGoogle = isGuestGoogleSigningIn,
            onSignInWithGoogle = {
              if (!isGuestGoogleSigningIn) {
                isGuestGoogleSigningIn = true
                appScope.launch {
                  try {
                    when (val result = CredentialManagerHelper.signInWithGoogle(context)) {
                      is GoogleSignInResult.Success -> {
                        onboardingState = OnboardingPreferences.completeOnboardingForSignedInUser(context)
                        Toast.makeText(
                          context,
                          AppStrings.get(context, R.string.app_guest_signed_in_sync),
                          Toast.LENGTH_SHORT
                        ).show()
                      }
                      is GoogleSignInResult.Cancelled -> {
                        Toast.makeText(
                          context,
                          AppStrings.get(context, R.string.app_google_signin_cancelled),
                          Toast.LENGTH_SHORT
                        ).show()
                      }
                      is GoogleSignInResult.NoCredential -> {
                        Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
                      }
                      is GoogleSignInResult.Error -> {
                        Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
                      }
                    }
                  } finally {
                    isGuestGoogleSigningIn = false
                  }
                }
              }
            },
            onSignOut = {
              OnboardingPreferences.exitGuestMode(context)
              showSignInFromOnboarding = true
              onboardingState = OnboardingPreferences.readState(context)
            },
            onDataWiped = {
              OnboardingPreferences.resetAll(context)
              showSignInFromOnboarding = false
              onboardingState = OnboardingPreferences.readState(context)
            },
            currentThemeMode = currentThemeMode,
            onSelectThemeMode = { mode -> ThemePreferences.setThemeMode(context, mode) },
            selectedRole = onboardingState.selectedRole,
            onOnboardingStateChanged = { onboardingState = OnboardingPreferences.readState(context) }
          )
        }
      } else if (shouldShowFirstTimeOnboarding) {
        SystemBarAppearanceEffect(
          lightStatusBars = !colors.isDark,
          lightNavigationBars = !colors.isDark
        )
        FirstTimeOnboardingFlow(
          initialRole = onboardingState.selectedRole,
          initialFocus = onboardingState.selectedFocus,
          onEnterGuestMode = {
            onboardingState = OnboardingPreferences.readState(context)
          },
          onAlreadyHaveAccount = {
            showSignInFromOnboarding = true
          },
          onOpenPrivacyTerms = { showSignInPrivacyDialog = true }
        )
        TrustAndComplianceDialog(
          isVisible = showSignInPrivacyDialog,
          onDismiss = { showSignInPrivacyDialog = false },
          onResetAndDeleteData = {
            OnboardingPreferences.resetAll(context)
            onboardingState = OnboardingPreferences.readState(context)
            showSignInPrivacyDialog = false
          },
          onExportDataJson = {},
          userDisplayName = defaultAdvocateName
        )
      } else {
        SystemBarAppearanceEffect(
          lightStatusBars = !colors.isDark,
          lightNavigationBars = !colors.isDark
        )
        SignInScreen(
          onOpenPrivacyTerms = { showSignInPrivacyDialog = true },
          onContinueAsGuest = {
            onboardingState = OnboardingPreferences.enterGuestMode(context)
          },
          onTakeSampleDrill = if (!onboardingState.hasCompletedSampleDrill) {
            {
              showSignInFromOnboarding = false
              onboardingState = OnboardingPreferences.readState(context)
            }
          } else {
            null
          }
        )
        TrustAndComplianceDialog(
          isVisible = showSignInPrivacyDialog,
          onDismiss = { showSignInPrivacyDialog = false },
          onResetAndDeleteData = {
            OnboardingPreferences.resetAll(context)
            onboardingState = OnboardingPreferences.readState(context)
            showSignInPrivacyDialog = false
          },
          onExportDataJson = {},
          userDisplayName = defaultAdvocateName
        )
      }
    }

    is AuthSessionState.Authenticated -> {
      SystemBarAppearanceEffect(lightStatusBars = false)
      val user = session.user
      LaunchedEffect(user.uid) {
        onboardingState = OnboardingPreferences.completeOnboardingForSignedInUser(context)
        showSignInFromOnboarding = false
      }
      key(user.uid) {
        val dbId = context.getString(R.string.firestore_database_id)
        val firestore = remember(dbId) { FirebaseFirestore.getInstance(dbId) }
        val viewModel: LegalViewModel = viewModel(
          key = user.uid,
          factory = viewModelFactory {
            initializer {
              LegalViewModel(
                firestoreSyncRepository = FirestoreSyncRepository(firestore),
                currentUserId = user.uid,
                initialDisplayName = user.displayName?.takeIf { it.isNotBlank() } ?: defaultAdvocateName,
                initialEmail = user.email.orEmpty()
              )
            }
          }
        )
        val aiViewModel: LegalAiChatViewModel = viewModel(
          key = "ai_${user.uid}"
        )
        MsAttorneyMainContent(
          viewModel = viewModel,
          aiViewModel = aiViewModel,
          isGuestSession = false,
          isSigningInWithGoogle = false,
          onSignInWithGoogle = {},
          onSignOut = {
            appScope.launch { CredentialManagerHelper.signOut(context) }
          },
          onDataWiped = {
            OnboardingPreferences.resetAll(context)
            onboardingState = OnboardingPreferences.readState(context)
            appScope.launch { CredentialManagerHelper.signOut(context) }
          },
          currentThemeMode = currentThemeMode,
          onSelectThemeMode = { mode -> ThemePreferences.setThemeMode(context, mode) },
          selectedRole = onboardingState.selectedRole,
          onOnboardingStateChanged = { onboardingState = OnboardingPreferences.readState(context) }
        )
      }
    }
  }
  }
}

@Composable
private fun MsAttorneyMainContent(
  viewModel: LegalViewModel,
  aiViewModel: LegalAiChatViewModel,
  isGuestSession: Boolean,
  isSigningInWithGoogle: Boolean,
  onSignInWithGoogle: () -> Unit,
  onSignOut: () -> Unit,
  onDataWiped: () -> Unit,
  currentThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
  onSelectThemeMode: (AppThemeMode) -> Unit = {},
  selectedRole: OnboardingRole? = null,
  onOnboardingStateChanged: () -> Unit = {}
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()
  var editingHabit by remember { mutableStateOf<DailyHabit?>(null) }

  LaunchedEffect(viewModel.currentUserId) {
    if (FeatureFlags.isAdsEnabled) {
      AdManager.initialize(context)
    }
    viewModel.initDatabase(context)
    aiViewModel.attachPersistence(context.applicationContext, viewModel.currentUserId)
  }

  LaunchedEffect(selectedRole) {
    viewModel.refreshRoleGating(context)
  }

  DisposableEffect(lifecycleOwner, context) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.syncDeviceClock(DateFormat.is24HourFormat(context))
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val helpSituationId by viewModel.helpSituationId.collectAsStateWithLifecycle()
  val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
  val habits by viewModel.habits.collectAsStateWithLifecycle()
  val challenges by viewModel.challenges.collectAsStateWithLifecycle()
  val mistakes by viewModel.mistakes.collectAsStateWithLifecycle()
  val achievements by viewModel.achievements.collectAsStateWithLifecycle()
  val gemTransactions by viewModel.gemTransactions.collectAsStateWithLifecycle()
  val questionHistory by viewModel.questionHistory.collectAsStateWithLifecycle()
  val selectedQuizMode by viewModel.selectedQuizMode.collectAsStateWithLifecycle()
  val quizState by viewModel.quizState.collectAsStateWithLifecycle()
  val spotTheRiskState by viewModel.spotTheRiskState.collectAsStateWithLifecycle()
  val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
  val leaderboardPeriod by viewModel.leaderboardPeriod.collectAsStateWithLifecycle()
  val authUiState by viewModel.authUiState.collectAsStateWithLifecycle()
  val showAddHabitDialog by viewModel.showAddHabitDialog.collectAsStateWithLifecycle()
  val timerSeconds by viewModel.timerSeconds.collectAsStateWithLifecycle()
  val isTimerRunning by viewModel.isTimerRunning.collectAsStateWithLifecycle()
  val totalAttempted by viewModel.totalAttempted.collectAsStateWithLifecycle()
  val totalCorrect by viewModel.totalCorrect.collectAsStateWithLifecycle()
  val dailyActivities by viewModel.dailyActivities.collectAsStateWithLifecycle()
  val categoryStats by viewModel.categoryStats.collectAsStateWithLifecycle()
  val weeklyQuestionsSolved by viewModel.weeklyQuestionsSolved.collectAsStateWithLifecycle()
  val userLeaderboardRank by viewModel.currentUserLeaderboardRank.collectAsStateWithLifecycle()
  val statusBannerMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

  LaunchedEffect(statusBannerMessage) {
    statusBannerMessage?.let { msg ->
      Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
      viewModel.clearStatusBanner()
    }
  }

  // Playful Scratch Cards & Dynamic Daily Wishes
  val attorneyGreeting by viewModel.attorneyGreeting.collectAsStateWithLifecycle()
  val currentEpochDay by viewModel.currentEpochDay.collectAsStateWithLifecycle()
  val scratchCards by viewModel.scratchCards.collectAsStateWithLifecycle()
  val activeScratchCard by viewModel.activeScratchCard.collectAsStateWithLifecycle()

  // Gamification States
  val learningUnits by viewModel.learningUnits.collectAsStateWithLifecycle()
  val playableLessonIds by viewModel.playableLessonIds.collectAsStateWithLifecycle()
  val comingSoonLesson by viewModel.comingSoonLesson.collectAsStateWithLifecycle()
  val selectedRoleLive by viewModel.selectedRole.collectAsStateWithLifecycle()
  val canSeeChambers by viewModel.canSeeChambers.collectAsStateWithLifecycle()
  val selectedTrack by viewModel.selectedTrack.collectAsStateWithLifecycle()
  val showProfessionalChambers by viewModel.showProfessionalChambers.collectAsStateWithLifecycle()
  val showEditProfileScreen by viewModel.showEditProfileScreen.collectAsStateWithLifecycle()
  val lastSyncedEpochMs by viewModel.lastSyncedEpochMs.collectAsStateWithLifecycle()
  val activeLessonBrief by viewModel.activeLessonBrief.collectAsStateWithLifecycle()
  val dailyQuests by viewModel.dailyQuests.collectAsStateWithLifecycle()
  val gemShopItems by viewModel.gemShopItems.collectAsStateWithLifecycle()
  val showGemShop by viewModel.showGemShop.collectAsStateWithLifecycle()
  val showHeartsDialog by viewModel.showHeartsDialog.collectAsStateWithLifecycle()
  val isWatchingAd by viewModel.isWatchingRewardedAd.collectAsStateWithLifecycle()

  // Trust, Privacy & Compliance State
  val showTrustCompliance by viewModel.showTrustCompliance.collectAsStateWithLifecycle()

  // Social Gaming Hub States
  val players by viewModel.players.collectAsStateWithLifecycle()
  val socialPosts by viewModel.socialPosts.collectAsStateWithLifecycle()
  val friendlyChallenges by viewModel.friendlyChallenges.collectAsStateWithLifecycle()
  val connectedAccounts by viewModel.connectedAccounts.collectAsStateWithLifecycle()
  val notifications by viewModel.notifications.collectAsStateWithLifecycle()
  val notificationPreferences by viewModel.notificationPreferences.collectAsStateWithLifecycle()
  val privacySettings by viewModel.privacySettings.collectAsStateWithLifecycle()
  val currentUserGamerTag by viewModel.currentUserGamerTag.collectAsStateWithLifecycle()
  val currentUserBio by viewModel.currentUserBio.collectAsStateWithLifecycle()
  val currentUserInterests by viewModel.currentUserInterests.collectAsStateWithLifecycle()
  val blockedPlayerIds by viewModel.blockedPlayerIds.collectAsStateWithLifecycle()
  val selectedPlayerForProfile by viewModel.selectedPlayerForProfile.collectAsStateWithLifecycle()
  val selectedFriendForChallenge by viewModel.selectedFriendForChallenge.collectAsStateWithLifecycle()
  val showCreatePostDialog by viewModel.showCreatePostDialog.collectAsStateWithLifecycle()
  val showSocialConnectDialog by viewModel.showSocialConnectDialog.collectAsStateWithLifecycle()
  val showNotificationsDialog by viewModel.showNotificationsDialog.collectAsStateWithLifecycle()
  val achievementShareCard by viewModel.achievementShareCard.collectAsStateWithLifecycle()
  val aiMessages by aiViewModel.messages.collectAsStateWithLifecycle()
  val aiUiState by aiViewModel.uiState.collectAsStateWithLifecycle()
  val aiUseGoogleSearch by aiViewModel.useGoogleSearch.collectAsStateWithLifecycle()
  val aiTranscriptionState by aiViewModel.transcriptionState.collectAsStateWithLifecycle()
  val aiLiveVoiceState by aiViewModel.liveVoiceState.collectAsStateWithLifecycle()
  val aiSavedNotes by aiViewModel.savedNotes.collectAsStateWithLifecycle()
  val courtroomHighScore by viewModel.courtroomHighScore.collectAsStateWithLifecycle()
  var showCourtroomArcade by remember { mutableStateOf(false) }

  LaunchedEffect(
    userProfile,
    mistakes,
    courtroomHighScore,
    quizState.activeCategoryTitle
  ) {
    aiViewModel.updatePlayerContext(
      PlayerCompanionContext(
        playerName = userProfile.displayName,
        league = userProfile.currentLeague,
        totalXp = userProfile.totalPoints,
        streakDays = userProfile.streakDays,
        hearts = userProfile.hearts,
        gems = userProfile.gems,
        unmasteredMistakes = mistakes.count { !it.isMastered },
        courtroomHighScore = courtroomHighScore,
        activeCategoryTitle = quizState.activeCategoryTitle
      )
    )
  }

  val colors = MsAttorneyTheme.colors
  val useLightBarsOnCurrentScreen = currentTab == AppTab.AI_CHAT && !colors.isDark
  SystemBarAppearanceEffect(
    lightStatusBars = useLightBarsOnCurrentScreen,
    lightNavigationBars = useLightBarsOnCurrentScreen
  )

  // Handle system back press with history stack restoration
  BackHandler(enabled = currentTab != AppTab.HOME && !showCourtroomArcade && !showEditProfileScreen) {
    viewModel.navigateBack()
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp && currentTab != AppTab.AI_CHAT
    val unmasteredMistakesCount = mistakes.count { !it.isMastered }
    val pendingFriendRequestsCount = players.count { it.friendshipStatus == FriendshipStatus.REQUEST_RECEIVED }

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavigationRail) {
        AppNavigationRail(
          currentTab = currentTab,
          onTabSelected = { viewModel.selectTab(it) },
          unmasteredMistakesCount = unmasteredMistakesCount,
          pendingFriendRequestsCount = pendingFriendRequestsCount
        )
      }

      Scaffold(
        modifier = Modifier
          .weight(1f)
          .appScreenBackground(),
        containerColor = Color.Transparent,
        contentWindowInsets = if (currentTab == AppTab.AI_CHAT) {
          WindowInsets(0, 0, 0, 0)
        } else {
          ScaffoldDefaults.contentWindowInsets
        },
        topBar = {
          if (currentTab != AppTab.AI_CHAT) {
            AppTopBar(
              userProfile = userProfile,
              onProfileClick = { viewModel.selectTab(AppTab.PROFILE) },
              onStreakClick = {
                viewModel.selectTab(if (FeatureFlags.enableGamesHub) AppTab.GAMES else AppTab.PROFILE)
              },
              onGemShopClick = { viewModel.openGemShop() },
              onHeartsClick = { viewModel.openHeartsDialog() },
              onTrustShieldClick = { viewModel.openTrustCompliance() },
              onNotificationsClick = { viewModel.openNotifications() },
              onAiChatClick = { viewModel.selectTab(AppTab.AI_CHAT) },
              onToggleThemeClick = { ThemePreferences.toggleDayNight(context, colors.isDark) },
              onToggleLanguageClick = { LanguagePreferences.toggleLanguage(context) },
              unreadNotificationsCount = notifications.count { !it.isRead }
            )
          }
        },
        bottomBar = {
          if (currentTab != AppTab.AI_CHAT && !useNavigationRail) {
            AppBottomBar(
              currentTab = currentTab,
              onTabSelected = { viewModel.selectTab(it) },
              unmasteredMistakesCount = unmasteredMistakesCount,
              pendingFriendRequestsCount = pendingFriendRequestsCount
            )
          }
        }
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        ) {
      when (currentTab) {
        AppTab.HOME -> {
          HomeScreen(
            userProfile = userProfile,
            greeting = attorneyGreeting,
            scratchCards = scratchCards,
            learningUnits = learningUnits,
            dailyQuests = dailyQuests,
            habits = habits,
            challenges = challenges,
            unmasteredMistakesCount = mistakes.count { !it.isMastered },
            totalAttempted = totalAttempted,
            totalCorrect = totalCorrect,
            userLeaderboardRank = userLeaderboardRank,
            onNavigateTab = { viewModel.selectTab(it) },
            onStartTodayChallenge = {
              viewModel.startTodayFiveMinuteDrill()
            },
            onStartQuizCategory = { category ->
              viewModel.startQuizForCategory(category)
            },
            onStartLessonNode = { node ->
              viewModel.openLessonNode(node)
            },
            onClaimQuest = { questId ->
              viewModel.claimDailyQuest(questId)
            },
            onToggleHabit = { habitId ->
              viewModel.toggleHabit(habitId)
            },
            onScratchCardClick = { card ->
              viewModel.openScratchCard(card)
            },
            onResetScratchCards = {
              viewModel.resetAllScratchCards()
            },
            onOpenGemShop = {
              viewModel.openGemShop()
            },
            onOpenHeartsDialog = {
              viewModel.openHeartsDialog()
            },
            onStartSpotTheRisk = {
              viewModel.startSpotTheRiskSession()
            },
            selectedTrack = selectedTrack,
            canSeeChambers = canSeeChambers,
            onSelectTrack = { track ->
              viewModel.selectTrack(track)
            },
            onOpenHelpSafety = { viewModel.openHelp() },
            playableLessonIds = playableLessonIds,
            onComingSoonLessonClick = { node ->
              viewModel.showComingSoonLesson(node)
            }
          )
        }

        AppTab.GAMES -> {
          GamesScreen(
            learningUnits = learningUnits,
            habits = habits,
            challenges = challenges,
            mistakes = mistakes,
            timerSeconds = timerSeconds,
            isTimerRunning = isTimerRunning,
            selectedQuizMode = selectedQuizMode,
            courtroomHighScore = courtroomHighScore,
            onStartLessonNode = { node -> viewModel.openLessonNode(node) },
            playableLessonIds = playableLessonIds,
            onStartCategoryQuiz = { category -> viewModel.startQuizForCategory(category) },
            onStartModeQuiz = { mode -> viewModel.startQuizForMode(mode) },
            onLaunchCourtroomGame = { showCourtroomArcade = true },
            onStartChallenge = { challenge -> viewModel.startChallenge(challenge) },
            onToggleHabit = { habitId -> viewModel.toggleHabit(habitId) },
            onRetryMistake = { mistakeItem -> viewModel.retryMistakeQuestion(mistakeItem) },
            onStartTimer = { viewModel.startFocusTimer() },
            onPauseTimer = { viewModel.pauseFocusTimer() },
            onResetTimer = { viewModel.resetFocusTimer() },
            onOpenAddHabit = {
              editingHabit = null
              viewModel.showAddHabitDialog(true)
            },
            onEditHabit = { habit ->
              editingHabit = habit
              viewModel.showAddHabitDialog(true)
            },
            onDeleteHabit = { habitId -> viewModel.deleteHabit(habitId) }
          )
        }

        AppTab.FRIENDS -> {
          FriendsScreen(
            userProfile = userProfile,
            players = players,
            challenges = friendlyChallenges,
            onSendFriendRequest = { playerId -> viewModel.sendFriendRequest(playerId) },
            onAcceptFriendRequest = { playerId -> viewModel.acceptFriendRequest(playerId) },
            onDeclineFriendRequest = { playerId -> viewModel.declineFriendRequest(playerId) },
            onCancelFriendRequest = { playerId -> viewModel.cancelFriendRequestOrUnfriend(playerId) },
            onToggleFollow = { playerId -> viewModel.toggleFollow(playerId) },
            onSelectPlayer = { player -> viewModel.openPlayerProfile(player) },
            onChallengePlayer = { player -> viewModel.openChallengeDialog(player) },
            onAcceptChallenge = { challengeId -> viewModel.acceptChallenge(challengeId) },
            onDeclineChallenge = { challengeId -> viewModel.declineChallenge(challengeId) }
          )
        }

        AppTab.SOCIAL_HUB -> {
          SocialHubScreen(
            posts = socialPosts,
            currentUserId = viewModel.currentUserId,
            weeklyQuestionsSolved = weeklyQuestionsSolved,
            weeklyStudyGoal = userProfile.weeklyStudyGoalQuestions,
            onToggleLike = { postId -> viewModel.toggleLikePost(postId) },
            onAddComment = { postId, text -> viewModel.addCommentToPost(postId, text) },
            onExpandComments = { postId -> viewModel.loadCommentsForPost(postId) },
            onOpenCreatePost = { viewModel.openCreatePost() },
            onOpenShareMilestone = {
              viewModel.openAchievementShare(
                title = AppStrings.get(context, R.string.app_milestone_title),
                desc = AppStrings.get(context, R.string.app_milestone_desc, userProfile.streakDays, userProfile.totalPoints),
                badgeIcon = "⚖️",
                pointsOrScore = AppStrings.get(context, R.string.home_xp_pill, userProfile.totalPoints)
              )
            },
            onOpenSocialConnect = { viewModel.openSocialConnect() },
            onDeletePost = { postId -> viewModel.deletePost(postId) },
            onReportPost = { postId -> viewModel.reportPost(postId) }
          )
        }

        AppTab.PROFILE -> {
          val blockedList = players.filter { it.id in blockedPlayerIds || it.isBlocked }
          GamerProfileScreen(
            userProfile = userProfile,
            gamerTag = currentUserGamerTag,
            bio = currentUserBio,
            interests = currentUserInterests,
            achievements = achievements,
            connectedAccounts = connectedAccounts,
            privacySettings = privacySettings,
            blockedPlayers = blockedList,
            totalAttempted = totalAttempted,
            totalCorrect = totalCorrect,
            dailyActivities = dailyActivities,
            categoryStats = categoryStats,
            mistakes = mistakes,
            questionHistory = questionHistory,
            onOpenEditProfile = { viewModel.openEditProfile() },
            onOpenSocialConnect = { viewModel.openSocialConnect() },
            onOpenNotifications = { viewModel.openNotifications() },
            onOpenTrustCompliance = { viewModel.openTrustCompliance() },
            onShareAchievement = { title, desc, icon, points ->
              viewModel.openAchievementShare(title, desc, icon, points)
            },
            onUpdateVisibility = { vis -> viewModel.updateProfileVisibility(vis) },
            onToggleOnline = { viewModel.toggleOnlineStatus() },
            onToggleAllowChallenges = { viewModel.toggleAllowChallenges() },
            onUpdateGamerIdentity = { tag, bioText, interestList, emoji ->
              viewModel.updateGamerIdentity(tag, bioText, interestList, emoji)
            },
            onUpdateAvatarUri = { uri -> viewModel.updateAvatarUri(uri) },
            onUnblockPlayer = { playerId -> viewModel.unblockPlayer(playerId) },
            onSignOut = onSignOut,
            onDeleteMyData = {
              aiViewModel.clearAllPersistedData()
              viewModel.resetAndWipeAllUserData {
                onDataWiped()
              }
            },
            isGuestSession = isGuestSession,
            onSignInWithGoogle = onSignInWithGoogle,
            isSigningInWithGoogle = isSigningInWithGoogle,
            currentThemeMode = currentThemeMode,
            onSelectThemeMode = onSelectThemeMode,
            selectedRole = selectedRoleLive,
            onSelectRole = { role ->
              viewModel.setSelectedRole(context, role)
              onOnboardingStateChanged()
            },
            showChambersTrack = showProfessionalChambers,
            onToggleShowChambersTrack = { enabled ->
              viewModel.setShowProfessionalChambers(enabled)
            },
            onOpenHelpSafety = { viewModel.openHelp() },
            ownerUid = viewModel.currentUserId,
            lastSyncedEpochMs = lastSyncedEpochMs
          )
        }

        // Backward compatibility sub-routes
        AppTab.TASKS -> {
          TasksScreen(
            habits = habits,
            challenges = challenges,
            timerSeconds = timerSeconds,
            isTimerRunning = isTimerRunning,
            selectedQuizMode = selectedQuizMode,
            onToggleHabit = { habitId -> viewModel.toggleHabit(habitId) },
            onStartCategoryQuiz = { category -> viewModel.startQuizForCategory(category) },
            onStartModeQuiz = { mode -> viewModel.startQuizForMode(mode) },
            onStartChallenge = { challenge -> viewModel.startChallenge(challenge) },
            onOpenAddHabit = {
              editingHabit = null
              viewModel.showAddHabitDialog(true)
            },
            onEditHabit = { habit ->
              editingHabit = habit
              viewModel.showAddHabitDialog(true)
            },
            onStartTimer = { viewModel.startFocusTimer() },
            onPauseTimer = { viewModel.pauseFocusTimer() },
            onResetTimer = { viewModel.resetFocusTimer() },
            onDeleteHabit = { habitId -> viewModel.deleteHabit(habitId) }
          )
        }

        AppTab.LEARN -> {
          QuizScreen(
            quizState = quizState,
            hearts = userProfile.hearts,
            gems = userProfile.gems,
            isProUser = userProfile.isPro,
            onSelectOption = { index -> viewModel.selectOption(index) },
            onSubmitAnswer = { viewModel.submitAnswer() },
            onNextQuestion = { viewModel.nextQuestion() },
            onToggleHint = { viewModel.toggleHint() },
            onRestartQuiz = { viewModel.restartCurrentQuiz() },
            onNavigateToMistakes = { viewModel.selectTab(AppTab.MISTAKES) },
            onOpenProStore = { viewModel.openGemShop() },
            onOpenHeartsDialog = { viewModel.openHeartsDialog() },
            onAskAiBot = { question ->
              aiViewModel.askAboutQuestion(question, alreadySubmitted = quizState.isSubmitted)
              viewModel.selectTab(AppTab.AI_CHAT)
            }
          )
        }

        AppTab.SPOT_THE_RISK -> {
          SpotTheRiskScreen(
            state = spotTheRiskState,
            onTapClauseSegment = { index -> viewModel.tapRiskyClauseSegment(index) },
            onSelectRewrite = { index -> viewModel.selectSpotTheRiskRewrite(index) },
            onSubmitRewrite = { viewModel.submitSpotTheRiskRewrite() },
            onNextDrill = { viewModel.nextSpotTheRiskDrill() },
            onPlayAgain = { viewModel.startSpotTheRiskSession() },
            onBackToPlay = { viewModel.selectTab(AppTab.HOME) }
          )
        }

        AppTab.MISTAKES -> {
          MistakesScreen(
            mistakes = mistakes,
            todayEpochDay = currentEpochDay,
            onRetryMistake = { mistakeItem -> viewModel.retryMistakeQuestion(mistakeItem) },
            onExploreQuestions = { viewModel.startQuizForCategory(LegalCategory.CONSTITUTION) }
          )
        }

        AppTab.PROGRESS -> {
          ProgressScreen(
            userProfile = userProfile,
            totalAttempted = totalAttempted,
            totalCorrect = totalCorrect,
            habits = habits,
            mistakes = mistakes,
            achievements = achievements,
            leaderboard = leaderboard,
            leaderboardPeriod = leaderboardPeriod,
            onPeriodSelected = { period -> viewModel.setLeaderboardPeriod(period) },
            dailyActivities = dailyActivities,
            categoryStats = categoryStats,
            gemTransactions = gemTransactions,
            questionHistory = questionHistory
          )
        }

        AppTab.AI_CHAT -> {
          LegalAiChatScreen(
            messages = aiMessages,
            uiState = aiUiState,
            savedNotes = aiSavedNotes,
            useGoogleSearch = aiUseGoogleSearch,
            transcriptionState = aiTranscriptionState,
            liveVoiceState = aiLiveVoiceState,
            onToggleGoogleSearch = { enabled -> aiViewModel.setGoogleSearchEnabled(enabled) },
            onSendMessage = { prompt -> aiViewModel.sendMessage(prompt) },
            onRetryLast = { aiViewModel.retryLastMessage() },
            onClearConversation = { aiViewModel.clearConversation() },
            onToggleSaveNote = { msg -> aiViewModel.toggleSaveNote(msg) },
            onDeleteSavedNote = { noteId -> aiViewModel.deleteSavedNote(noteId) },
            onRecordingStarted = { aiViewModel.setRecordingStarted() },
            onTranscribeAudioBytes = { bytes, mime -> aiViewModel.transcribeRecordedAudio(bytes, mime) },
            onTranscriptionError = { msg -> aiViewModel.setTranscriptionError(msg) },
            onClearTranscriptionState = { aiViewModel.clearTranscriptionState() },
            onStartLiveVoice = { aiViewModel.startLiveVoiceSession() },
            onStopLiveVoice = { aiViewModel.stopLiveVoiceSession() },
            onCancelRequest = { aiViewModel.cancelActiveRequest() },
            onNavigateBack = { viewModel.navigateBack() }
          )
        }

        AppTab.HELP -> {
          HelpSafetyScreen(
            selectedSituationId = helpSituationId,
            onSelectSituation = { id -> viewModel.selectHelpSituation(id) },
            onNavigateBack = { viewModel.navigateBack() }
          )
        }
      }
    }
  }
    }
  }

  if (showCourtroomArcade) {
    CourtroomObjectionGame(
      initialHighScore = courtroomHighScore,
      onCompleteRewards = { xp, gems, score, rounds ->
        viewModel.awardCourtroomArcadeReward(xp, gems, score, rounds)
      },
      onExitGame = { showCourtroomArcade = false }
    )
  }

  activeLessonBrief?.let { (node, brief) ->
    val nodeTrack = learningUnits.firstOrNull { unit ->
      unit.lessons.any { it.id == node.id }
    }?.track ?: selectedTrack
    LessonBriefSheet(
      node = node,
      brief = brief,
      track = nodeTrack,
      onDismiss = { viewModel.dismissLessonBrief() },
      onStartQuiz = { viewModel.startLessonNode(node) },
      onOpenHelpSafety = { situationId ->
        viewModel.dismissLessonBrief()
        viewModel.openHelp(situationId)
      }
    )
  }

  comingSoonLesson?.let { node ->
    ComingSoonLessonSheet(
      node = node,
      onDismiss = { viewModel.dismissComingSoonLesson() }
    )
  }

  // ==========================================
  // DIALOGS & OVERLAYS
  // ==========================================

  // Trust, Privacy, Terms, Fair Play, Age Protections & Support Center
  TrustAndComplianceDialog(
    isVisible = showTrustCompliance,
    onDismiss = { viewModel.closeTrustCompliance() },
    onResetAndDeleteData = {
      aiViewModel.clearAllPersistedData()
      viewModel.resetAndWipeAllUserData {
        onDataWiped()
      }
    },
    onExportDataJson = {
      viewModel.exportUserDataJson { json ->
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
          type = "text/plain"
          putExtra(Intent.EXTRA_SUBJECT, AppStrings.get(context, R.string.app_export_subject))
          putExtra(Intent.EXTRA_TEXT, json)
        }
        context.startActivity(
          Intent.createChooser(shareIntent, AppStrings.get(context, R.string.app_export_chooser))
        )
      }
    },
    userDisplayName = userProfile.displayName
  )

  // Share Achievement Story Card Modal
  if (FeatureFlags.enableSocialHub) {
    achievementShareCard?.let { cardData ->
      ShareAchievementDialog(
        isVisible = true,
        cardData = cardData,
        onDismiss = { viewModel.closeAchievementShare() },
        onPostToCommunityFeed = { caption, platform ->
          viewModel.createPost(
            postType = PostType.ACHIEVEMENT,
            content = caption,
            highlight = cardData.scoreOrPoints,
            platform = platform
          )
        }
      )
    }
  }

  // Player Profile Inspection Sheet
  if (FeatureFlags.enableFriends || FeatureFlags.enableSocialHub) {
    PlayerProfileDialog(
      player = selectedPlayerForProfile,
      onDismiss = { viewModel.closePlayerProfile() },
      onSendFriendRequest = { playerId -> viewModel.sendFriendRequest(playerId) },
      onAcceptFriendRequest = { playerId -> viewModel.acceptFriendRequest(playerId) },
      onCancelRequestOrUnfriend = { playerId -> viewModel.cancelFriendRequestOrUnfriend(playerId) },
      onToggleFollow = { playerId -> viewModel.toggleFollow(playerId) },
      onSendChallenge = { player -> viewModel.openChallengeDialog(player) },
      onBlockPlayer = { playerId -> viewModel.blockPlayer(playerId) },
      onReportPlayer = { playerId, reason -> viewModel.reportPlayer(playerId, reason) }
    )

    // Send Friendly Challenge Modal
    FriendChallengeDialog(
      friend = selectedFriendForChallenge,
      isVisible = selectedFriendForChallenge != null,
      onDismiss = { viewModel.closeChallengeDialog() },
      onStartChallengeRound = { friend, cat ->
        viewModel.startOutgoingChallengeRound(friend, cat)
      }
    )
  }

  if (FeatureFlags.enableSocialHub) {
    // Create Social Feed Post Modal
    CreatePostDialog(
      isVisible = showCreatePostDialog,
      onDismiss = { viewModel.closeCreatePost() },
      onCreatePost = { type, content, highlight, platform ->
        viewModel.createPost(type, content, highlight, platform)
      }
    )

    // Manage Social Accounts (LinkedIn, Instagram, Facebook, X)
    SocialConnectDialog(
      isVisible = showSocialConnectDialog,
      connectedAccounts = connectedAccounts,
      gamerTag = currentUserGamerTag,
      onDismiss = { viewModel.closeSocialConnect() },
      onToggleConnection = { platform, handle ->
        viewModel.toggleSocialConnection(platform, handle)
      },
      onToggleAutoShare = { platform ->
        viewModel.toggleAutoShare(platform)
      },
      onUpdateHandle = { platform, handle ->
        viewModel.updateSocialHandle(platform, handle)
      }
    )
  }

  // Notifications Center & Alert Preferences
  if (FeatureFlags.enableNotifications) {
    NotificationsDialog(
      isVisible = showNotificationsDialog,
      notifications = notifications,
      preferences = notificationPreferences,
      onDismiss = { viewModel.closeNotifications() },
      onMarkAsRead = { id -> viewModel.markNotificationRead(id) },
      onMarkAllRead = { viewModel.markAllNotificationsRead() },
      onClearAll = { viewModel.clearAllNotifications() },
      onUpdatePref = { key, enabled -> viewModel.updateNotificationPref(key, enabled) }
    )
  }

  // Unified Full-Screen Edit Profile Screen (replaces legacy AuthDialog & Edit Identity dialog)
  if (showEditProfileScreen) {
    EditProfileScreen(
      userProfile = userProfile,
      ownerUid = viewModel.currentUserId,
      currentBio = currentUserBio,
      currentTopics = currentUserInterests,
      currentGamerTag = currentUserGamerTag,
      selectedRole = selectedRoleLive,
      isGuestSession = isGuestSession,
      lastSyncedEpochMs = lastSyncedEpochMs,
      onBack = { viewModel.closeEditProfile() },
      onSaveProfile = { displayName, bio, goal, topics, avatarEmoji, avatarUri, gamerTag ->
        viewModel.saveUnifiedProfile(
          displayName = displayName,
          bio = bio,
          goal = goal,
          topics = topics,
          avatarEmoji = avatarEmoji,
          avatarUri = avatarUri,
          gamerTag = gamerTag
        )
      }
    )
  }

  // Add / Edit Habit Dialog
  if (FeatureFlags.enableWellnessHabits) {
    AddHabitDialog(
      isVisible = showAddHabitDialog,
      initialHabit = editingHabit,
      onDismiss = {
        editingHabit = null
        viewModel.showAddHabitDialog(false)
      },
      onAddHabit = { title, desc, slot ->
        editingHabit = null
        viewModel.addCustomHabit(title, desc, slot)
      },
      onEditHabit = { habitId, title, desc, slot ->
        viewModel.editHabit(habitId, title, desc, slot)
        editingHabit = null
        viewModel.showAddHabitDialog(false)
      }
    )
  }

  // Interactive Scratch Card Dialog
  if (FeatureFlags.enableScratchCards) {
    ScratchCardInteractiveDialog(
      card = activeScratchCard,
      onDismiss = { viewModel.closeScratchCardDialog() },
      onScratch = { cardId -> viewModel.scratchCard(cardId) },
      onSubmitAnswer = { cardId, selectedOption ->
        viewModel.submitScratchCardAnswer(cardId, selectedOption)
      },
      onCheckLeaderboard = {
        viewModel.closeScratchCardDialog()
        viewModel.selectTab(AppTab.PROGRESS)
      },
      onNextScratchCard = {
        viewModel.nextScratchCard()
      },
      onAskAiBot = { question ->
        aiViewModel.askAboutQuestion(question)
        viewModel.selectTab(AppTab.AI_CHAT)
      }
    )
  }

  // 100% Free Gem Rewards Shop
  if (FeatureFlags.enableGemShop) {
    GemShopDialog(
      isVisible = showGemShop,
      userProfile = userProfile,
      shopItems = gemShopItems,
      onDismiss = { viewModel.closeGemShop() },
      onBuyItem = { itemId -> viewModel.buyWithGems(itemId) },
      onWatchRewardedAd = { viewModel.watchRewardedAdForBonusCards() }
    )
  }

  // Hearts Management & Practice Refill Dialog
  if (FeatureFlags.enableHeartsLimit) {
    HeartsDialog(
      isVisible = showHeartsDialog,
      userProfile = userProfile,
      onDismiss = { viewModel.closeHeartsDialog() },
      onPracticeMistakes = { viewModel.selectTab(AppTab.GAMES) },
      onRefillWithGems = { viewModel.refillHeartsWithGems() }
    )
  }

  // Optional Rewarded Video Ad Modal (Disclosed Funding)
  if (FeatureFlags.enableScratchCards || FeatureFlags.enableGemShop) {
    RewardedVideoAdDialog(
      isVisible = isWatchingAd,
      onAdCompleted = { viewModel.onRewardedAdCompleted() },
      onDismiss = { viewModel.cancelRewardedAd() }
    )
  }
}
