package com.example

import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.datasource.AttorneyWishes
import com.example.data.datasource.LegalDataSeed
import com.example.data.model.ChallengeStatus
import com.example.data.model.FriendlyChallenge
import com.example.data.model.LegalCategory
import com.example.data.model.PathTrack
import com.example.data.model.ScratchCard
import com.example.data.model.localizedChallengeCategory
import com.example.data.model.localizedGemReason
import com.example.data.model.localizedQuizModeLabel
import com.example.data.repository.LegalRepository
import com.example.data.repository.SocialRepository
import com.example.ui.components.GemShopDialog
import com.example.ui.components.ScratchCardInteractiveDialog
import com.example.ui.screens.FirstTimeOnboardingFlow
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.GamerProfileScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.LanguagePreferences
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ProvideAppLanguage
import com.example.ui.viewmodel.LegalViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LocalizationRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @After
  fun tearDown() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    LanguagePreferences.reset(context)
  }

  @Test
  fun `onboarding welcome language toggle switches between English and Hindi live`() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    LanguagePreferences.reset(context)

    composeTestRule.setContent {
      val ctx = LocalContext.current
      val lang = LanguagePreferences.languageFlow(ctx).collectAsState().value
      ProvideAppLanguage(lang) {
        MyApplicationTheme {
          FirstTimeOnboardingFlow(
            initialRole = null,
            initialFocus = null,
            onEnterGuestMode = {},
            onAlreadyHaveAccount = {},
            onOpenPrivacyTerms = {}
          )
        }
      }
    }

    composeTestRule.onNodeWithTag("welcome_lang_hindi").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertEquals(AppLanguage.HINDI, LanguagePreferences.readLanguage(context))
    composeTestRule
      .onNodeWithText("हर दिन मिलने वाले कानून को समझें, बस 5 मिनट में")
      .assertIsDisplayed()

    composeTestRule.onNodeWithTag("welcome_lang_english").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertEquals(AppLanguage.ENGLISH, LanguagePreferences.readLanguage(context))
    composeTestRule
      .onNodeWithText(context.getString(R.string.onboarding_welcome_headline))
      .assertIsDisplayed()
  }

  @Test
  fun `home and me screens render Hindi resources via ProvideAppLanguage`() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    LanguagePreferences.setLanguage(context, AppLanguage.HINDI)
    val repo = LegalRepository()
    val socialRepo = SocialRepository()
    val hindiCtx = LanguagePreferences.localizedContext(context, AppLanguage.HINDI)

    composeTestRule.setContent {
      ProvideAppLanguage(AppLanguage.HINDI) {
        MyApplicationTheme {
          HomeScreen(
            userProfile = repo.userProfile.value,
            greeting = AttorneyWishes.getGreetingForNow(context, repo.userProfile.value.displayName),
            scratchCards = emptyList(),
            learningUnits = repo.learningUnits.value,
            dailyQuests = repo.dailyQuests.value,
            habits = repo.habits.value,
            challenges = repo.challenges.value,
            unmasteredMistakesCount = 0,
            totalAttempted = 0,
            totalCorrect = 0,
            onNavigateTab = {},
            onStartTodayChallenge = {},
            onStartQuizCategory = {},
            onStartLessonNode = {},
            onClaimQuest = {},
            onToggleHabit = {},
            onScratchCardClick = {},
            onResetScratchCards = {},
            onOpenGemShop = {},
            onOpenHeartsDialog = {},
            selectedTrack = PathTrack.KNOW_YOUR_LAW,
            canSeeChambers = true,
            onSelectTrack = {},
            playableLessonIds = repo.playableLessonIds.value
          )
        }
      }
    }

    composeTestRule.onNodeWithText(hindiCtx.getString(R.string.track_know_your_law)).performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText(hindiCtx.getString(R.string.track_chambers)).performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_help_safety_row").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText(hindiCtx.getString(R.string.home_help_safety_row)).assertIsDisplayed()
  }

  @Test
  fun `profile screen renders Hindi labels cleanly`() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    LanguagePreferences.setLanguage(context, AppLanguage.HINDI)
    val repo = LegalRepository()
    val socialRepo = SocialRepository()
    val hindiCtx = LanguagePreferences.localizedContext(context, AppLanguage.HINDI)

    composeTestRule.setContent {
      ProvideAppLanguage(AppLanguage.HINDI) {
        MyApplicationTheme {
          GamerProfileScreen(
            userProfile = repo.userProfile.value,
            gamerTag = socialRepo.currentUserGamerTag.value,
            bio = socialRepo.currentUserBio.value,
            interests = socialRepo.currentUserInterests.value,
            achievements = repo.achievements.value,
            connectedAccounts = socialRepo.connectedAccounts.value,
            privacySettings = socialRepo.privacySettings.value,
            blockedPlayers = emptyList(),
            totalAttempted = 0,
            totalCorrect = 0,
            dailyActivities = emptyList(),
            categoryStats = emptyMap(),
            mistakes = emptyList(),
            questionHistory = emptyList(),
            onOpenEditProfile = {},
            onOpenSocialConnect = {},
            onOpenNotifications = {},
            onOpenTrustCompliance = {},
            onShareAchievement = { _, _, _, _ -> },
            onUpdateVisibility = {},
            onToggleOnline = {},
            onToggleAllowChallenges = {},
            onUpdateGamerIdentity = { _, _, _, _ -> },
            onUpdateAvatarUri = { true },
            onUnblockPlayer = {},
            onSignOut = {},
            onDeleteMyData = {},
            isGuestSession = true
          )
        }
      }
    }

    composeTestRule
      .onNodeWithText(hindiCtx.getString(R.string.me_learning_mode_title))
      .performScrollTo()
      .assertIsDisplayed()
    composeTestRule
      .onNodeWithTag("toggle_chambers_track")
      .performScrollTo()
      .assertIsDisplayed()
  }

  @Test
  fun `viewModel localizes daily drill title when initialized with context in Hindi`() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    LanguagePreferences.setLanguage(context, AppLanguage.HINDI)
    val vm = LegalViewModel()
    vm.initDatabase(context)
    vm.startTodayFiveMinuteDrill()

    assertEquals("5-मिनट दैनिक अभ्यास", vm.quizState.value.activeCategoryTitle)
    assertTrue(vm.attorneyGreeting.value.dayWish.isNotBlank())
  }

  @Test
  fun `progress screen renders Hindi labels and localized gem ledger`() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    LanguagePreferences.setLanguage(context, AppLanguage.HINDI)
    val repo = LegalRepository()
    val hindiCtx = LanguagePreferences.localizedContext(context, AppLanguage.HINDI)

    composeTestRule.setContent {
      ProvideAppLanguage(AppLanguage.HINDI) {
        MyApplicationTheme {
          ProgressScreen(
            userProfile = repo.userProfile.value,
            totalAttempted = 5,
            totalCorrect = 4,
            habits = repo.habits.value,
            mistakes = emptyList(),
            achievements = repo.achievements.value,
            leaderboard = emptyList(),
            leaderboardPeriod = "All-Time",
            onPeriodSelected = {}
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText(hindiCtx.getString(R.string.progress_header_title)).assertIsDisplayed()
    assertEquals(
      hindiCtx.getString(R.string.vm_courtroom_blitz_title, 5),
      localizedGemReason(hindiCtx, "Objection! Courtroom Blitz (5 dockets)")
    )
    assertEquals(
      hindiCtx.getString(R.string.gem_reason_scratch_card),
      localizedQuizModeLabel(hindiCtx, "Daily Scratch Card")
    )
  }

  @Test
  fun `friends screen renders Hindi challenges and social repository localizes notifications`() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    LanguagePreferences.setLanguage(context, AppLanguage.HINDI)
    val hindiCtx = LanguagePreferences.localizedContext(context, AppLanguage.HINDI)
    val repo = LegalRepository()
    val socialRepo = SocialRepository().apply { attachContext(context) }

    val duel = FriendlyChallenge(
      id = "chal_hi_1",
      challengerId = "peer_1",
      challengerName = "Adv. Meera",
      challengerAvatar = "⚖️",
      challengeeId = repo.userProfile.value.id,
      challengeeName = repo.userProfile.value.displayName,
      challengeeAvatar = "👩‍⚖️",
      gameCategory = "Constitutional Blitz (5 Qs)",
      challengerScore = 80,
      status = ChallengeStatus.PENDING
    )
    socialRepo.restoreFromDatabase(
      gamerTag = "@advocate",
      bio = "",
      interests = listOf("Constitutional Law"),
      players = emptyList(),
      posts = emptyList(),
      challenges = listOf(duel),
      connectedAccounts = emptyList(),
      notifications = emptyList(),
      privacySettings = socialRepo.privacySettings.value,
      notificationPreferences = socialRepo.notificationPreferences.value
    )
    socialRepo.acceptAndCompleteChallenge("chal_hi_1", 100, "Adv. Ritu")
    val notif = socialRepo.notifications.value.first()
    assertEquals(hindiCtx.getString(R.string.duel_notif_title), notif.title)
    assertEquals(
      hindiCtx.getString(R.string.friend_challenge_cat_const),
      localizedChallengeCategory(hindiCtx, "Constitutional Blitz (5 Qs)")
    )

    composeTestRule.setContent {
      ProvideAppLanguage(AppLanguage.HINDI) {
        MyApplicationTheme {
          FriendsScreen(
            userProfile = repo.userProfile.value,
            players = emptyList(),
            challenges = listOf(duel),
            onSendFriendRequest = {},
            onAcceptFriendRequest = {},
            onDeclineFriendRequest = {},
            onToggleFollow = {},
            onSelectPlayer = {},
            onChallengePlayer = {},
            onAcceptChallenge = {}
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText(hindiCtx.getString(R.string.friends_header_title)).assertIsDisplayed()
  }

  @Test
  fun `gem shop dialog renders in Hindi`() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    LanguagePreferences.setLanguage(context, AppLanguage.HINDI)
    val hindiCtx = LanguagePreferences.localizedContext(context, AppLanguage.HINDI)
    val repo = LegalRepository()

    composeTestRule.setContent {
      ProvideAppLanguage(AppLanguage.HINDI) {
        MyApplicationTheme {
          GemShopDialog(
            isVisible = true,
            userProfile = repo.userProfile.value,
            shopItems = LegalDataSeed.defaultGemShopItems,
            onDismiss = {},
            onBuyItem = {},
            onWatchRewardedAd = {}
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText(hindiCtx.getString(R.string.gem_shop_title)).assertIsDisplayed()
    composeTestRule.onNodeWithText(hindiCtx.getString(R.string.gem_shop_watch_ad)).performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `scratch card English-only badge renders in Hindi`() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    LanguagePreferences.setLanguage(context, AppLanguage.HINDI)
    val repo = LegalRepository()
    val englishQuestion = repo.questions.value.first().copy(questionTextHi = null)
    val card = ScratchCard(
      id = 1,
      cardName = "Card #1: Constitutional Enigma",
      mysteryTitle = "Basic Structure",
      iconEmoji = "⚖️",
      category = LegalCategory.CONSTITUTION,
      question = englishQuestion,
      isScratched = true,
      isAnswered = false
    )

    composeTestRule.setContent {
      ProvideAppLanguage(AppLanguage.HINDI) {
        MyApplicationTheme {
          ScratchCardInteractiveDialog(
            card = card,
            onDismiss = {},
            onScratch = {},
            onSubmitAnswer = { _, _ -> },
            onCheckLeaderboard = {},
            onNextScratchCard = {}
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hindi_english_only_chip").assertIsDisplayed()
  }
}
