package com.example

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiChatMessage
import com.example.ai.AiChatUiState
import com.example.ai.ChatRole
import com.example.ai.LegalAiChatViewModel
import com.example.auth.findActivity
import com.example.data.local.AppPersistenceCoordinator
import com.example.data.local.MsAttorneyDatabase
import com.example.data.model.HabitTimeSlot
import com.example.data.model.LegalCategory
import com.example.data.model.PostType
import com.example.data.repository.LegalRepository
import com.example.data.repository.SocialRepository
import com.example.ui.screens.LegalAiChatScreen
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Ms. Attorney", appName)
  }

  @Test
  fun `room database persists and restores profile habits social gem ledger and question history`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, MsAttorneyDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    try {
      val coordinator = AppPersistenceCoordinator(db.dao())
      val repo1 = LegalRepository()
      val social1 = SocialRepository()

      // Seed DB and mutate state
      coordinator.loadOrSeedAll(repo1, social1, emptyList())
      repo1.updateProfile("Adv. Priya Sharma", "Judicial Services", "priya@bar.in")
      val q = repo1.getQuestionsByCategory(LegalCategory.CONSTITUTION).first()
      repo1.submitAnswer(q, q.correctAnswerIndex, isRetryFromMistakes = false)
      repo1.addCustomHabit("Bare Act Flashcards", "Review 5 sections", HabitTimeSlot.EVENING)
      social1.createPost(
        postType = PostType.HIGH_SCORE,
        content = "Scored 100% on Constitutional Writs!",
        highlightStat = "100% Accuracy",
        targetPlatform = null,
        authorName = "Adv. Priya Sharma",
        authorId = "uid_priya"
      )
      coordinator.saveAll(repo1, social1, emptyList())

      val exportedJson = coordinator.exportAllUserDataJson(repo1, social1)
      assertTrue(exportedJson.contains("Adv. Priya Sharma"))
      assertTrue(exportedJson.contains("gemTransactions"))
      assertTrue(exportedJson.contains("questionHistory"))

      // Restore into fresh repository instances (simulating app restart)
      val repo2 = LegalRepository()
      val social2 = SocialRepository()
      coordinator.loadOrSeedAll(repo2, social2, emptyList())

      assertEquals("Adv. Priya Sharma", repo2.userProfile.value.displayName)
      assertEquals("priya@bar.in", repo2.userProfile.value.email)
      assertTrue(repo2.completedQuestionIds.value.contains(q.id))
      assertTrue(repo2.habits.value.any { it.title == "Bare Act Flashcards" })
      assertTrue(repo2.gemTransactions.value.isNotEmpty())
      assertTrue(repo2.questionHistory.value.any { it.questionId == q.id && it.isCorrect })
      assertTrue(social2.socialPosts.value.any { it.content.contains("Constitutional Writs") })

      // Verify full transactional wipe clears accounts and rows
      coordinator.wipeAllData()
      assertEquals(null, db.dao().getProfile())
      assertTrue(db.dao().getAllHabits().isEmpty())
      assertTrue(db.dao().getAllGemTransactions().isEmpty())
      assertTrue(db.dao().getAllQuestionHistory().isEmpty())
    } finally {
      db.close()
    }
  }

  @Test
  fun `legal repository starts with zeroed real stats`() {
    val repo = LegalRepository()
    assertEquals(0, repo.totalAnswersAttempted.value)
    assertEquals(0, repo.totalAnswersCorrect.value)
    assertEquals(0, repo.userProfile.value.totalPoints)
    assertEquals(0, repo.userProfile.value.streakDays)
    assertTrue(repo.mistakes.value.isEmpty())
    assertTrue(repo.gemTransactions.value.isEmpty())
    assertTrue(repo.questionHistory.value.isEmpty())
  }

  @Test
  fun `sm2 spaced repetition requires two consecutive correct retries to master mistake`() {
    val repo = LegalRepository()
    val question = repo.getQuestionsByCategory(LegalCategory.CONSTITUTION).first()
    val wrongIndex = (question.correctAnswerIndex + 1) % question.options.size
    val dayOneMs = 1_700_000_000_000L

    // 1. Miss the question initially
    val firstResult = repo.submitAnswer(question, wrongIndex, isRetryFromMistakes = false, nowMs = dayOneMs)
    assertFalse(firstResult)
    val initialMistake = repo.mistakes.value.first { it.question.id == question.id }
    assertEquals(0, initialMistake.consecutiveCorrect)
    assertFalse(initialMistake.isMastered)
    assertEquals(1, initialMistake.intervalDays)

    // 2. First correct retry increments streak to 1/2 but does NOT master yet
    val retryOne = repo.submitAnswer(question, question.correctAnswerIndex, isRetryFromMistakes = true, nowMs = dayOneMs + 60_000L)
    assertTrue(retryOne)
    val afterRetryOne = repo.mistakes.value.first { it.question.id == question.id }
    assertEquals(1, afterRetryOne.consecutiveCorrect)
    assertFalse(afterRetryOne.isMastered)

    // 3. Second consecutive correct retry reaches 2/2 and marks mastered with SM-2 interval 6d
    val retryTwo = repo.submitAnswer(question, question.correctAnswerIndex, isRetryFromMistakes = true, nowMs = dayOneMs + 120_000L)
    assertTrue(retryTwo)
    val afterRetryTwo = repo.mistakes.value.first { it.question.id == question.id }
    assertEquals(2, afterRetryTwo.consecutiveCorrect)
    assertTrue(afterRetryTwo.isMastered)
    assertEquals(6, afterRetryTwo.intervalDays)
  }

  @Test
  fun `daily scratch card cooldown enforces once per calendar day`() {
    val repo = LegalRepository()
    val day1Ms = 1_700_000_000_000L
    val sameDayLaterMs = day1Ms + 3_600_000L
    val nextDayMs = day1Ms + 86_400_000L

    assertTrue("First deal on day 1 should refresh", repo.refreshDailyScratchCardsIfNeeded(day1Ms))
    assertFalse("Same day later check should not re-deal", repo.refreshDailyScratchCardsIfNeeded(sameDayLaterMs))
    assertTrue("Next calendar day should allow fresh deal", repo.refreshDailyScratchCardsIfNeeded(nextDayMs))
  }

  @Test
  fun `customer care contact configuration excludes hypothetical placeholders`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val name = BuildConfig.CUSTOMER_CARE_NAME.ifBlank { context.getString(R.string.customer_care_name) }
    val email = BuildConfig.CUSTOMER_CARE_EMAIL.ifBlank { context.getString(R.string.customer_care_email) }
    val addressNotice = BuildConfig.CUSTOMER_CARE_ADDRESS.ifBlank {
      context.getString(R.string.customer_care_address_fallback)
    }

    assertEquals("Shailja Tiwari", name)
    assertEquals("shailjatiwari111@gmail.com", email)
    assertFalse(name.contains("Redressal Officer", ignoreCase = true))
    assertFalse(email.contains("msattorney.legal", ignoreCase = true))
    assertFalse(addressNotice.contains("New Delhi", ignoreCase = true))
  }

  @Test
  fun `ms attorney screen renders greeting prompts empty validation and error retry`() {
    var sentPrompt: String? = null
    var retryCount = 0
    var clearCount = 0
    val sampleMessages = listOf(
      AiChatMessage(
        id = "u1",
        role = ChatRole.USER,
        text = "How do I play?"
      ),
      AiChatMessage(
        id = "m1",
        role = ChatRole.MODEL,
        text = "Welcome to Ms. Attorney! Pick any of the 9 legal domains in Arena."
      )
    )

    val showConversation = mutableStateOf(false)

    composeTestRule.setContent {
      MyApplicationTheme {
        val activeMessages = if (showConversation.value) sampleMessages else emptyList()
        val activeUiState = if (showConversation.value) {
          AiChatUiState.Error("Simulated connection failure")
        } else {
          AiChatUiState.Idle
        }
        LegalAiChatScreen(
          messages = activeMessages,
          uiState = activeUiState,
          onSendMessage = { sentPrompt = it },
          onRetryLast = { retryCount++ },
          onClearConversation = {
            clearCount++
            showConversation.value = false
          },
          onNavigateBack = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ai_opening_message").assertIsDisplayed()
    composeTestRule.onNodeWithText("MS. ATTORNEY").assertIsDisplayed()
    composeTestRule.onNodeWithText("Think Sharp. Play Smart. Know the Law.").assertIsDisplayed()

    // Empty message validation blocks blank send and shows validation error
    composeTestRule.onNodeWithTag("ai_chat_send_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(null, sentPrompt)
    composeTestRule.onNodeWithText("Please type a question before sending.").assertIsDisplayed()

    // All 5 suggested prompts exist and are clickable
    LegalAiChatViewModel.SUGGESTED_PROMPTS.indices.forEach { idx ->
      composeTestRule.onNodeWithTag("ai_chat_messages_list")
        .performScrollToNode(hasTestTag("ai_starter_chip_$idx"))
      composeTestRule.onNodeWithTag("ai_starter_chip_$idx").assertIsDisplayed()
    }

    // Tapping a suggested prompt triggers real onSendMessage callback
    composeTestRule.onNodeWithTag("ai_chat_messages_list")
      .performScrollToNode(hasTestTag("ai_starter_chip_0"))
    composeTestRule.onNodeWithTag("ai_starter_chip_0").performClick()
    composeTestRule.waitForIdle()
    assertEquals("How do I play?", sentPrompt)

    // Conversation + Error + Retry + Clear flow
    showConversation.value = true
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ai_chat_error_banner").assertIsDisplayed()
    composeTestRule.onNodeWithTag("ai_chat_retry_button").performClick()
    assertEquals(1, retryCount)

    composeTestRule.onNodeWithTag("ai_chat_clear_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(1, clearCount)
  }

  @Test
  fun `credential manager tracks explicit sign out vs persistent sign in and unwraps activity`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.google.firebase.FirebaseApp.initializeApp(context)

    // Initially neither signed in nor explicitly signed out
    assertFalse(com.example.auth.CredentialManagerHelper.isExplicitlySignedOut(context))
    assertFalse(com.example.auth.CredentialManagerHelper.hasSignedInBefore(context))

    // Marking sign-in sets persistent history & clears explicit sign-out flag
    com.example.auth.CredentialManagerHelper.markSignedIn(context)
    assertTrue(com.example.auth.CredentialManagerHelper.hasSignedInBefore(context))
    assertFalse(com.example.auth.CredentialManagerHelper.isExplicitlySignedOut(context))

    // Explicit sign-out sets guard so attemptAutoSignIn does not hijack sign-out screen
    com.example.auth.CredentialManagerHelper.markExplicitSignOut(context)
    assertTrue(com.example.auth.CredentialManagerHelper.isExplicitlySignedOut(context))
    val autoSignInResult = com.example.auth.CredentialManagerHelper.attemptAutoSignIn(context)
    assertTrue(autoSignInResult is com.example.auth.GoogleSignInResult.Cancelled)

    // Activity unwrapping handles nested ContextWrappers safely
    val activityController = org.robolectric.Robolectric.buildActivity(MainActivity::class.java)
    val wrapped = android.content.ContextWrapper(android.content.ContextWrapper(activityController.get()))
    assertEquals(activityController.get(), wrapped.findActivity())
  }

  @Test
  fun `merged manifest excludes deprecated adservices permissions`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val packageInfo = context.packageManager.getPackageInfo(
      context.packageName,
      android.content.pm.PackageManager.GET_PERMISSIONS
    )
    val requested = packageInfo.requestedPermissions?.toSet().orEmpty()
    assertFalse(requested.contains("android.permission.ACCESS_ADSERVICES_ATTRIBUTION"))
    assertFalse(requested.contains("android.permission.ACCESS_ADSERVICES_TOPICS"))
    assertFalse(requested.contains("android.permission.ACCESS_ADSERVICES_AD_ID"))
  }

  @Test
  fun `sign in screen keeps continue with google enabled while probing sign in with ease`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.google.firebase.FirebaseApp.initializeApp(context)
    var privacyClicks = 0

    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.screens.SignInScreen(
          onOpenPrivacyTerms = { privacyClicks++ }
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("google_sign_in_button").assertIsEnabled()
    composeTestRule.onNodeWithTag("signin_privacy_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(1, privacyClicks)
  }

  @Test
  fun `attemptAutoSignIn handles unauthenticated robolectric environment without hanging or crashing`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.google.firebase.FirebaseApp.initializeApp(context)
    com.example.auth.CredentialManagerHelper.markSignedIn(context)

    // With explicit sign-out cleared, attemptAutoSignIn runs Step 1 & Step 2 and settles cleanly
    val result = com.example.auth.CredentialManagerHelper.attemptAutoSignIn(context)
    assertFalse(result is com.example.auth.GoogleSignInResult.Success)
  }

  @Test
  fun `ms attorney loading state shows cancel button and invokes cancel callback`() {
    var cancelled = 0
    val pendingMessages = listOf(
      AiChatMessage(id = "u_loading", role = ChatRole.USER, text = "Give me a legal challenge.")
    )
    composeTestRule.setContent {
      MyApplicationTheme {
        LegalAiChatScreen(
          messages = pendingMessages,
          uiState = AiChatUiState.Loading,
          onSendMessage = {},
          onRetryLast = {},
          onClearConversation = {},
          onCancelRequest = { cancelled++ },
          onNavigateBack = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ai_chat_messages_list")
      .performScrollToNode(hasTestTag("ai_chat_loading"))
    composeTestRule.onNodeWithTag("ai_chat_loading").assertIsDisplayed()
    composeTestRule.onNodeWithTag("ai_chat_cancel_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(1, cancelled)
  }

  @Test
  fun `grounded sources card renders extracted search pills without blank webview bars`() {
    val htmlWithLinks = """
      <style>.chip{color:blue}</style>
      <div class="container">
        <a href="https://www.google.com/search?q=Article+21+India">Article 21 Right to Life</a>
      </div>
    """.trimIndent()
    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.components.GroundedSourcesAndSearchSuggestionsCard(
          sources = emptyList(),
          searchEntryPointHtml = htmlWithLinks
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ai_search_suggestion_0").assertIsDisplayed()
    composeTestRule.onNodeWithText("Article 21 Right to Life").assertIsDisplayed()
  }

  @Test
  fun `ms attorney renders tappable challenge choices and persists saved study notes`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.google.firebase.FirebaseApp.initializeApp(context)

    val firstVm = com.example.ai.LegalAiChatViewModel()
    firstVm.attachPersistence(context, "test_counselor_notes")
    val sampleChallenge = AiChatMessage(
      id = "msg_chal_1",
      role = ChatRole.MODEL,
      text = """
        Which Article abolishes untouchability under the Constitution of India?
        A) Article 15
        B) Article 17
        C) Article 18
        D) Article 23
      """.trimIndent()
    )
    firstVm.toggleSaveNote(sampleChallenge)
    assertEquals(1, firstVm.savedNotes.value.size)

    val restoredVm = com.example.ai.LegalAiChatViewModel()
    restoredVm.attachPersistence(context, "test_counselor_notes")
    assertEquals(1, restoredVm.savedNotes.value.size)
    assertEquals("msg_chal_1", restoredVm.savedNotes.value.first().id)

    var submittedReply = ""
    composeTestRule.setContent {
      MyApplicationTheme {
        LegalAiChatScreen(
          messages = listOf(sampleChallenge),
          uiState = AiChatUiState.Idle,
          savedNotes = restoredVm.savedNotes.value,
          onSendMessage = { submittedReply = it },
          onRetryLast = {},
          onClearConversation = {},
          onNavigateBack = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ai_chat_messages_list")
      .performScrollToNode(hasTestTag("ai_challenge_option_B"))
    composeTestRule.onNodeWithTag("ai_challenge_option_B")
      .performScrollTo()
      .assertIsDisplayed()
      .performClick()
    composeTestRule.waitForIdle()
    assertEquals("My answer is B: Article 17", submittedReply)

    composeTestRule.onNodeWithTag("ai_chat_notes_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ai_saved_notes_dialog").assertIsDisplayed()
  }

  @Test
  fun `simplified bottom bar renders only Play Review and Me tabs`() {
    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.components.AppBottomBar(
          currentTab = com.example.ui.viewmodel.AppTab.HOME,
          onTabSelected = {},
          unmasteredMistakesCount = 2
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Play").assertIsDisplayed()
    composeTestRule.onNodeWithText("Review").assertIsDisplayed()
    composeTestRule.onNodeWithText("Me").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_item_games").assertDoesNotExist()
    composeTestRule.onNodeWithTag("nav_item_friends").assertDoesNotExist()
    composeTestRule.onNodeWithTag("nav_item_social_hub").assertDoesNotExist()
  }

  @Test
  fun `simplified top bar renders only streak theme toggle and profile icons`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.ui.theme.ThemePreferences.reset(context)
    val repo = LegalRepository()

    composeTestRule.setContent {
      val mode = com.example.ui.theme.ThemePreferences.themeModeFlow(context).collectAsState().value
      val isDark = com.example.ui.theme.ThemePreferences.resolveDarkTheme(mode, systemInDarkTheme = false)
      MyApplicationTheme(darkTheme = isDark) {
        com.example.ui.components.AppTopBar(
          userProfile = repo.userProfile.value,
          onProfileClick = {},
          onStreakClick = {},
          onToggleThemeClick = {
            com.example.ui.theme.ThemePreferences.toggleDayNight(context, isDark)
          }
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("top_bar_streak_chip").assertIsDisplayed()
    composeTestRule.onNodeWithTag("top_bar_theme_toggle_button").assertIsDisplayed()
    composeTestRule.onNodeWithContentDescription("Switch to dark mode").assertIsDisplayed()
    composeTestRule.onNodeWithTag("top_bar_profile_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("top_bar_gems_chip").assertDoesNotExist()
    composeTestRule.onNodeWithTag("top_bar_hearts_chip").assertDoesNotExist()
    composeTestRule.onNodeWithTag("top_bar_ai_chat_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("top_bar_notifications_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("top_bar_trust_button").assertDoesNotExist()

    // Tapping Moon switches to Dark Mode and shows Sun icon for Light Mode
    composeTestRule.onNodeWithTag("top_bar_theme_toggle_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithContentDescription("Switch to light mode").assertIsDisplayed()
  }

  @Test
  fun `simplified play tab renders greeting streak five minute drill CTA and learning path`() {
    val repo = LegalRepository()
    var drillClicks = 0
    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.screens.HomeScreen(
          userProfile = repo.userProfile.value,
          greeting = com.example.data.datasource.AttorneyWishes.getGreetingForNow("Advocate"),
          scratchCards = emptyList(),
          learningUnits = repo.learningUnits.value,
          dailyQuests = repo.dailyQuests.value,
          habits = repo.habits.value,
          challenges = repo.challenges.value,
          unmasteredMistakesCount = 0,
          totalAttempted = 0,
          totalCorrect = 0,
          onNavigateTab = {},
          onStartTodayChallenge = { drillClicks++ },
          onStartQuizCategory = {},
          onStartLessonNode = {},
          onClaimQuest = {},
          onToggleHabit = {},
          onScratchCardClick = {},
          onResetScratchCards = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_greeting_streak_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_streak_pill").assertIsDisplayed()
    composeTestRule.onNodeWithText("Start today's 5-minute drill").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Your Learning Path").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_hero_banner").assertDoesNotExist()
    composeTestRule.onNodeWithText("Quick Access Hub").assertDoesNotExist()
    composeTestRule.onNodeWithText("Today's Wellness & Study Routine").assertDoesNotExist()
    composeTestRule.onNodeWithText("Explore Legal Domains").assertDoesNotExist()

    composeTestRule.onNodeWithTag("start_today_challenge_button").performClick()
    assertEquals(1, drillClicks)
  }

  @Test
  fun `me tab renders profile progress summary privacy and settings without flagged social or gem UI`() {
    val repo = LegalRepository()
    val socialRepo = SocialRepository()
    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.screens.GamerProfileScreen(
          userProfile = repo.userProfile.value,
          gamerTag = socialRepo.currentUserGamerTag.value,
          bio = socialRepo.currentUserBio.value,
          interests = socialRepo.currentUserInterests.value,
          achievements = repo.achievements.value,
          connectedAccounts = socialRepo.connectedAccounts.value,
          privacySettings = socialRepo.privacySettings.value,
          totalAttempted = 4,
          totalCorrect = 3,
          dailyActivities = repo.dailyActivities.value,
          categoryStats = repo.categoryStats.value,
          mistakes = repo.mistakes.value,
          questionHistory = repo.questionHistory.value,
          onOpenEditProfile = {},
          onOpenSocialConnect = {},
          onOpenNotifications = {},
          onOpenTrustCompliance = {},
          onShareAchievement = { _, _, _, _ -> },
          onUpdateVisibility = {},
          onToggleOnline = {},
          onToggleAllowChallenges = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Me").assertIsDisplayed()
    composeTestRule.onNodeWithText("Total XP").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("me_progress_summary_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Privacy & data").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("open_trust_compliance_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("gamer_profile_signout_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Study Gems").assertDoesNotExist()
    composeTestRule.onNodeWithText("Public Player Profile Link").assertDoesNotExist()
    composeTestRule.onNodeWithText("Show Online Status to Friends").assertDoesNotExist()
  }

  @Test
  fun `first time onboarding walks through welcome role focus sample drill save progress and guest mode`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.auth.OnboardingPreferences.resetAll(context)
    com.example.auth.OnboardingPreferences.clearPendingGuestSync(context)
    AppPersistenceCoordinator(MsAttorneyDatabase.getInstance(context).dao()).wipeAllData()

    var enteredGuestMode = 0
    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.screens.FirstTimeOnboardingFlow(
          onEnterGuestMode = { enteredGuestMode++ },
          onAlreadyHaveAccount = {},
          onOpenPrivacyTerms = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_welcome_screen").assertIsDisplayed()
    composeTestRule.onNodeWithText("Learn the law you meet every day, 5 minutes at a time")
      .assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_start_button").performScrollTo().performClick()

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_role_focus_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_role_junior_advocate").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("onboarding_focus_criminal").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("onboarding_start_drill_button").performScrollTo().performClick()

    // Play 3 sample drill questions without an account
    repeat(3) {
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("onboarding_sample_drill_screen").assertIsDisplayed()
      composeTestRule.onNodeWithTag("sample_drill_option_0").performScrollTo().performClick()
      composeTestRule.onNodeWithTag("sample_drill_submit_button").performScrollTo().performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("sample_drill_next_button").performScrollTo().performClick()
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_save_progress_screen").assertIsDisplayed()
    composeTestRule.onNodeWithText("Save your progress").assertIsDisplayed()
    composeTestRule.onNodeWithTag("save_progress_google_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("save_progress_maybe_later_button").performScrollTo().performClick()

    composeTestRule.waitUntil(timeoutMillis = 5_000L) { enteredGuestMode == 1 }
    val state = com.example.auth.OnboardingPreferences.readState(context)
    assertTrue(state.isGuestModeActive)
    assertTrue(state.hasCompletedOnboarding)
    assertTrue(state.hasCompletedSampleDrill)
    assertEquals(com.example.auth.OnboardingRole.JUNIOR_ADVOCATE, state.selectedRole)
    assertEquals(com.example.auth.OnboardingFocus.CRIMINAL, state.selectedFocus)

    val persistedRepo = LegalRepository()
    val persistedSocial = SocialRepository()
    AppPersistenceCoordinator(MsAttorneyDatabase.getInstance(context).dao())
      .loadOrSeedAll(persistedRepo, persistedSocial, emptyList())
    assertTrue("Sample drill completion XP must be saved locally", persistedRepo.userProfile.value.totalPoints >= 20)
    assertTrue(persistedRepo.userProfile.value.isGuest)
    assertEquals("Bar Council & High Court Litigation", persistedRepo.userProfile.value.goal)
    assertTrue(persistedSocial.currentUserInterests.value.contains("Criminal Law"))
  }

  @Test
  fun `guest progress is preserved in room when upgrading to authenticated google uid`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.google.firebase.FirebaseApp.initializeApp(context)
    com.example.auth.OnboardingPreferences.resetAll(context)
    kotlinx.coroutines.runBlocking {
      AppPersistenceCoordinator(MsAttorneyDatabase.getInstance(context).dao()).wipeAllData()

      val sampleQuestion = com.example.data.datasource.LegalDataSeed.questions.first()
      com.example.auth.OnboardingPreferences.persistSampleDrillProgressLocally(
        context = context,
        role = com.example.auth.OnboardingRole.LAW_STUDENT,
        focus = com.example.auth.OnboardingFocus.CONTRACTS,
        answers = listOf(
          com.example.auth.SampleDrillAnswer(
            question = sampleQuestion,
            selectedOptionIndex = sampleQuestion.correctAnswerIndex
          )
        ),
        completionBonusXp = 20
      )
    }

    val signedInVm = com.example.ui.viewmodel.LegalViewModel(
      firestoreSyncRepository = null,
      currentUserId = "firebase_uid_upgrade_test",
      initialDisplayName = "Adv. Shailja",
      initialEmail = "shailja@law.in"
    )
    signedInVm.initDatabase(context)

    val deadline = System.currentTimeMillis() + 5_000L
    while (System.currentTimeMillis() < deadline &&
      (signedInVm.userProfile.value.totalPoints < 30 ||
        signedInVm.userProfile.value.displayName != "Adv. Shailja")
    ) {
      org.robolectric.shadows.ShadowLooper.shadowMainLooper().idle()
      Thread.sleep(30)
    }
    org.robolectric.shadows.ShadowLooper.shadowMainLooper().idle()

    assertFalse(signedInVm.isGuestSession)
    assertTrue(
      "Guest XP must survive transition to signed-in UID, actual=${signedInVm.userProfile.value.totalPoints}",
      signedInVm.userProfile.value.totalPoints >= 30
    )
    assertEquals("Adv. Shailja", signedInVm.userProfile.value.displayName)
    assertEquals("shailja@law.in", signedInVm.userProfile.value.email)
    assertEquals("LL.B / Law Student Semester Mastery", signedInVm.userProfile.value.goal)
    assertTrue(com.example.auth.OnboardingPreferences.hasPendingGuestSync(context))
  }

  @Test
  fun `gamer profile screen in guest mode renders sync google button and guest badge`() {
    val repo = LegalRepository().apply { setGuestIdentity() }
    val socialRepo = SocialRepository()
    var googleSyncClicks = 0

    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.screens.GamerProfileScreen(
          userProfile = repo.userProfile.value,
          gamerTag = socialRepo.currentUserGamerTag.value,
          bio = socialRepo.currentUserBio.value,
          interests = socialRepo.currentUserInterests.value,
          achievements = repo.achievements.value,
          connectedAccounts = socialRepo.connectedAccounts.value,
          privacySettings = socialRepo.privacySettings.value,
          onOpenEditProfile = {},
          onOpenSocialConnect = {},
          onOpenNotifications = {},
          onOpenTrustCompliance = {},
          onShareAchievement = { _, _, _, _ -> },
          onUpdateVisibility = {},
          onToggleOnline = {},
          onToggleAllowChallenges = {},
          isGuestSession = true,
          onSignInWithGoogle = { googleSyncClicks++ }
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("guest_mode_badge").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("guest_sync_google_button").performScrollTo().assertIsDisplayed().performClick()
    assertEquals(1, googleSyncClicks)
    composeTestRule.onNodeWithTag("gamer_profile_signout_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Open Sign-In Screen").assertIsDisplayed()
  }

  @Test
  fun `spot the risk card on play tab triggers session launch`() {
    val repo = LegalRepository()
    var spotRiskClicks = 0

    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.screens.HomeScreen(
          userProfile = repo.userProfile.value,
          greeting = com.example.data.datasource.AttorneyWishes.getGreetingForNow("Advocate"),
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
          onStartSpotTheRisk = { spotRiskClicks++ }
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("start_spot_the_risk_button").performScrollTo().assertIsDisplayed().performClick()
    assertEquals(1, spotRiskClicks)
  }

  @Test
  fun `spot the risk interactive screen completes 5 drills with risky tap rewrite choice and 2 line explanation`() {
    val vm = com.example.ui.viewmodel.LegalViewModel()
    vm.startSpotTheRiskSession()

    composeTestRule.setContent {
      MyApplicationTheme {
        val state = vm.spotTheRiskState.collectAsState().value
        com.example.ui.screens.SpotTheRiskScreen(
          state = state,
          onTapClauseSegment = { vm.tapRiskyClauseSegment(it) },
          onSelectRewrite = { vm.selectSpotTheRiskRewrite(it) },
          onSubmitRewrite = { vm.submitSpotTheRiskRewrite() },
          onNextDrill = { vm.nextSpotTheRiskDrill() },
          onPlayAgain = { vm.startSpotTheRiskSession() },
          onBackToPlay = { vm.selectTab(com.example.ui.viewmodel.AppTab.HOME) }
        )
      }
    }

    repeat(5) { idx ->
      composeTestRule.waitForIdle()
      val activeDrill = vm.spotTheRiskState.value.currentDrill!!
      composeTestRule.onNodeWithTag("spot_the_risk_screen").assertIsDisplayed()
      composeTestRule.onNodeWithText("Drill ${idx + 1} of 5 • ${activeDrill.title}").assertIsDisplayed()

      // Tap risky clause segment
      composeTestRule.onNodeWithTag("spot_risk_segment_${activeDrill.riskySegmentIndex}")
        .performScrollTo()
        .performClick()

      composeTestRule.waitForIdle()
      // Pick the safer rewrite out of the 3 options and submit
      composeTestRule.onNodeWithTag("spot_risk_rewrite_${activeDrill.saferRewriteIndex}")
        .performScrollTo()
        .performClick()
      composeTestRule.onNodeWithTag("spot_risk_submit_button")
        .performScrollTo()
        .performClick()

      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("spot_risk_explanation_card").performScrollTo().assertIsDisplayed()
      composeTestRule.onNodeWithTag("spot_risk_explanation_text").assertIsDisplayed()
      composeTestRule.onNodeWithTag("spot_risk_next_button").performScrollTo().performClick()
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("spot_risk_completion_screen").assertIsDisplayed()
    composeTestRule.onNodeWithText("Spot the Risk Complete!").assertIsDisplayed()
    composeTestRule.onNodeWithText("+90 XP").assertIsDisplayed()
  }

  @Test
  fun `spot the risk renders topic chip and home renders greeting and path in dark theme`() {
    val vm = com.example.ui.viewmodel.LegalViewModel()
    vm.startSpotTheRiskSession()

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = true) {
        val state = vm.spotTheRiskState.collectAsState().value
        com.example.ui.screens.SpotTheRiskScreen(
          state = state,
          onTapClauseSegment = { vm.tapRiskyClauseSegment(it) },
          onSelectRewrite = { vm.selectSpotTheRiskRewrite(it) },
          onSubmitRewrite = { vm.submitSpotTheRiskRewrite() },
          onNextDrill = { vm.nextSpotTheRiskDrill() },
          onPlayAgain = { vm.startSpotTheRiskSession() },
          onBackToPlay = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("spot_the_risk_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("spot_risk_topic_chip").assertIsDisplayed()
    composeTestRule.onNodeWithText("Contract Law").assertIsDisplayed()
  }

  @Test
  fun `home screen and quiz screen render cleanly in dark theme`() {
    val repo = LegalRepository()
    val darkMode = mutableStateOf(true)
    val showQuiz = mutableStateOf(false)
    val quizVm = com.example.ui.viewmodel.LegalViewModel(repo).apply {
      startQuizForCategory(LegalCategory.CONSTITUTION)
    }

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = darkMode.value) {
        if (!showQuiz.value) {
          com.example.ui.screens.HomeScreen(
            userProfile = repo.userProfile.value,
            greeting = com.example.data.datasource.AttorneyWishes.getGreetingForNow("Advocate"),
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
            onStartSpotTheRisk = {}
          )
        } else {
          val qState = quizVm.quizState.collectAsState().value
          com.example.ui.screens.QuizScreen(
            quizState = qState,
            onSelectOption = { quizVm.selectOption(it) },
            onSubmitAnswer = { quizVm.submitAnswer() },
            onNextQuestion = { quizVm.nextQuestion() },
            onToggleHint = {},
            onRestartQuiz = {},
            onNavigateToMistakes = {}
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_greeting_streak_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("start_today_challenge_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("start_spot_the_risk_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Your Learning Path").performScrollTo().assertIsDisplayed()

    showQuiz.value = true
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText(LegalCategory.CONSTITUTION.title).assertIsDisplayed()
    composeTestRule.onNodeWithTag("quiz_option_0").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("submit_answer_button").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `first time onboarding allows skipping sample drill from role and focus`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.auth.OnboardingPreferences.resetAll(context)
    com.example.auth.OnboardingPreferences.clearPendingGuestSync(context)
    AppPersistenceCoordinator(MsAttorneyDatabase.getInstance(context).dao()).wipeAllData()

    var enteredGuestMode = 0
    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.screens.FirstTimeOnboardingFlow(
          onEnterGuestMode = { enteredGuestMode++ },
          onAlreadyHaveAccount = {},
          onOpenPrivacyTerms = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_start_button").performScrollTo().performClick()

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_role_law_student").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("onboarding_focus_contracts").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("onboarding_skip_drill_button").performScrollTo().performClick()

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_save_progress_screen").assertIsDisplayed()
    composeTestRule.onNodeWithText("Ready for your first 5-minute drill").assertIsDisplayed()
    composeTestRule.onNodeWithTag("save_progress_maybe_later_button").performScrollTo().performClick()

    composeTestRule.waitUntil(timeoutMillis = 5_000L) { enteredGuestMode == 1 }
    val state = com.example.auth.OnboardingPreferences.readState(context)
    assertTrue(state.isGuestModeActive)
    assertTrue(state.hasCompletedOnboarding)
    assertFalse(state.hasCompletedSampleDrill)
    assertEquals(com.example.auth.OnboardingRole.LAW_STUDENT, state.selectedRole)
    assertEquals(com.example.auth.OnboardingFocus.CONTRACTS, state.selectedFocus)

    val persistedRepo = LegalRepository()
    val persistedSocial = SocialRepository()
    AppPersistenceCoordinator(MsAttorneyDatabase.getInstance(context).dao())
      .loadOrSeedAll(persistedRepo, persistedSocial, emptyList())
    assertEquals(0, persistedRepo.userProfile.value.totalPoints)
  }

  @Test
  fun `first time onboarding allows skipping mid sample drill or from welcome`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.auth.OnboardingPreferences.resetAll(context)
    com.example.auth.OnboardingPreferences.clearPendingGuestSync(context)
    AppPersistenceCoordinator(MsAttorneyDatabase.getInstance(context).dao()).wipeAllData()

    var enteredGuestMode = 0
    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.screens.FirstTimeOnboardingFlow(
          onEnterGuestMode = { enteredGuestMode++ },
          onAlreadyHaveAccount = {},
          onOpenPrivacyTerms = {}
        )
      }
    }

    // Can skip straight from Welcome screen
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_welcome_skip_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_save_progress_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("save_progress_maybe_later_button").performScrollTo().performClick()

    composeTestRule.waitUntil(timeoutMillis = 5_000L) { enteredGuestMode == 1 }
    val state = com.example.auth.OnboardingPreferences.readState(context)
    assertTrue(state.isGuestModeActive)
    assertTrue(state.hasCompletedOnboarding)
    assertFalse(state.hasCompletedSampleDrill)
  }

  @Test
  fun `first time onboarding allows skipping from inside sample drill screen`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.auth.OnboardingPreferences.resetAll(context)
    com.example.auth.OnboardingPreferences.clearPendingGuestSync(context)
    AppPersistenceCoordinator(MsAttorneyDatabase.getInstance(context).dao()).wipeAllData()

    var enteredGuestMode = 0
    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.screens.FirstTimeOnboardingFlow(
          onEnterGuestMode = { enteredGuestMode++ },
          onAlreadyHaveAccount = {},
          onOpenPrivacyTerms = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_start_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_role_other").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("onboarding_focus_litigation").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("onboarding_start_drill_button").performScrollTo().performClick()

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_sample_drill_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("sample_drill_skip_button").performClick()

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_save_progress_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("save_progress_maybe_later_button").performScrollTo().performClick()

    composeTestRule.waitUntil(timeoutMillis = 5_000L) { enteredGuestMode == 1 }
    val state = com.example.auth.OnboardingPreferences.readState(context)
    assertTrue(state.isGuestModeActive)
    assertTrue(state.hasCompletedOnboarding)
    assertFalse(state.hasCompletedSampleDrill)
  }

  @Test
  fun `me tab switches between day night and auto theme modes and persists choice`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.ui.theme.ThemePreferences.reset(context)

    val repo = LegalRepository()
    val socialRepo = SocialRepository()
    var resolvedDarkFlag = false

    composeTestRule.setContent {
      val mode = com.example.ui.theme.ThemePreferences.themeModeFlow(context).collectAsState().value
      val isDark = com.example.ui.theme.ThemePreferences.resolveDarkTheme(mode, systemInDarkTheme = false)
      resolvedDarkFlag = isDark
      MyApplicationTheme(darkTheme = isDark) {
        com.example.ui.screens.GamerProfileScreen(
          userProfile = repo.userProfile.value,
          gamerTag = socialRepo.currentUserGamerTag.value,
          bio = socialRepo.currentUserBio.value,
          interests = socialRepo.currentUserInterests.value,
          achievements = repo.achievements.value,
          connectedAccounts = socialRepo.connectedAccounts.value,
          privacySettings = socialRepo.privacySettings.value,
          onOpenEditProfile = {},
          onOpenSocialConnect = {},
          onOpenNotifications = {},
          onOpenTrustCompliance = {},
          onShareAchievement = { _, _, _, _ -> },
          onUpdateVisibility = {},
          onToggleOnline = {},
          onToggleAllowChallenges = {},
          currentThemeMode = mode,
          onSelectThemeMode = { selected ->
            com.example.ui.theme.ThemePreferences.setThemeMode(context, selected)
          }
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("theme_mode_card").performScrollTo().assertIsDisplayed()
    assertFalse(resolvedDarkFlag)

    composeTestRule.onNodeWithTag("theme_mode_dark").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(resolvedDarkFlag)
    assertEquals(
      com.example.ui.theme.AppThemeMode.DARK,
      com.example.ui.theme.ThemePreferences.readThemeMode(context)
    )
    composeTestRule.onNodeWithText("Night Mode (Deep Navy)").assertIsDisplayed()

    composeTestRule.onNodeWithTag("theme_mode_light").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertFalse(resolvedDarkFlag)
    assertEquals(
      com.example.ui.theme.AppThemeMode.LIGHT,
      com.example.ui.theme.ThemePreferences.readThemeMode(context)
    )
    composeTestRule.onNodeWithText("Day Mode (Warm Ivory)").assertIsDisplayed()

    composeTestRule.onNodeWithTag("theme_mode_system").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(
      com.example.ui.theme.AppThemeMode.SYSTEM,
      com.example.ui.theme.ThemePreferences.readThemeMode(context)
    )
    composeTestRule.onNodeWithText("Auto (Follows Device)").assertIsDisplayed()
  }

  @Test
  fun `welcome onboarding screen quick theme toggle switches between day and night mode`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.ui.theme.ThemePreferences.reset(context)

    var currentIsDark = false
    composeTestRule.setContent {
      val mode = com.example.ui.theme.ThemePreferences.themeModeFlow(context).collectAsState().value
      val isDark = com.example.ui.theme.ThemePreferences.resolveDarkTheme(mode, systemInDarkTheme = false)
      currentIsDark = isDark
      MyApplicationTheme(darkTheme = isDark) {
        com.example.ui.screens.FirstTimeOnboardingFlow(
          onEnterGuestMode = {},
          onAlreadyHaveAccount = {},
          onOpenPrivacyTerms = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    assertFalse(currentIsDark)
    composeTestRule.onNodeWithTag("quick_theme_toggle_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertTrue(currentIsDark)
    assertEquals(
      com.example.ui.theme.AppThemeMode.DARK,
      com.example.ui.theme.ThemePreferences.readThemeMode(context)
    )

    composeTestRule.onNodeWithTag("quick_theme_toggle_button").performClick()
    composeTestRule.waitForIdle()
    assertFalse(currentIsDark)
    assertEquals(
      com.example.ui.theme.AppThemeMode.LIGHT,
      com.example.ui.theme.ThemePreferences.readThemeMode(context)
    )
  }
}
