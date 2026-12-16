package com.example

import com.example.data.datasource.AttorneyWishes
import com.example.data.datasource.LegalDataSeed
import com.example.data.model.HabitTimeSlot
import com.example.data.model.LegalCategory
import com.example.data.model.ScratchCard
import com.example.data.repository.LegalRepository
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.LegalViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ExampleUnitTest {

  private lateinit var repository: LegalRepository
  private lateinit var viewModel: LegalViewModel

  @Before
  fun setUp() {
    repository = LegalRepository()
    viewModel = LegalViewModel(repository)
  }

  @Test
  fun testCorrectAnswerAwardsPointsAndMarksCompleted() {
    val initialPoints = repository.userProfile.value.totalPoints
    val question = repository.getQuestionsByCategory(LegalCategory.CONSTITUTION).first()

    val isCorrect = repository.submitAnswer(
      question = question,
      selectedIndex = question.correctAnswerIndex,
      isRetryFromMistakes = false
    )

    assertTrue("Answer should be correct", isCorrect)
    assertEquals("Should award 10 XP + 15 XP First Verdict achievement", initialPoints + 25, repository.userProfile.value.totalPoints)
    assertTrue("Question should be marked completed", repository.completedQuestionIds.value.contains(question.id))
  }

  @Test
  fun testIncorrectAnswerRecordedInMistakes() {
    val question = repository.getQuestionsByCategory(LegalCategory.CONTRACT_LAW).first()
    val wrongIndex = if (question.correctAnswerIndex == 0) 1 else 0

    val isCorrect = repository.submitAnswer(
      question = question,
      selectedIndex = wrongIndex,
      isRetryFromMistakes = false
    )

    assertFalse("Answer should be incorrect", isCorrect)
    val mistake = repository.mistakes.value.find { it.question.id == question.id }
    assertTrue("Question must be recorded in mistakes list", mistake != null)
    assertFalse("Newly missed question should not be mastered", mistake!!.isMastered)
  }

  @Test
  fun testHabitToggleAndAddCustomHabit() {
    val habits = repository.habits.value
    val firstHabit = habits.first()
    val initialState = firstHabit.isCompleted

    repository.toggleHabit(firstHabit.id)
    val updatedHabit = repository.habits.value.first { it.id == firstHabit.id }
    assertEquals("Habit completion state should toggle", !initialState, updatedHabit.isCompleted)

    // Add custom habit
    val initialCount = repository.habits.value.size
    repository.addCustomHabit("Evening Case Law Notes", "Read 1 SC headnote", HabitTimeSlot.EVENING)
    assertEquals("Habits list count should increment", initialCount + 1, repository.habits.value.size)
  }

  @Test
  fun testLeaderboardContainsCurrentUser() {
    val leaderboard = repository.getLeaderboard("All-Time")
    assertTrue("Leaderboard must not be empty", leaderboard.isNotEmpty())
    val currentUser = leaderboard.find { it.isCurrentUser }
    assertTrue("Leaderboard must include the current user", currentUser != null)
  }

  @Test
  fun testAttorneyWishesAndMoralSupport() {
    val greeting = AttorneyWishes.getGreetingForNow("Adv. Shailja")
    assertTrue("Greeting title must not be empty", greeting.greetingTitle.isNotBlank())
    assertTrue("Day wish must not be empty", greeting.dayWish.isNotBlank())
    assertTrue("Attorney quote must not be empty", greeting.attorneyQuote.isNotBlank())

    val question = repository.questions.value.first()
    val correctCard = ScratchCard(
      id = 1,
      cardName = "Card #1: Constitutional Enigma",
      mysteryTitle = "Basic Structure",
      iconEmoji = "⚖️",
      category = LegalCategory.CONSTITUTION,
      question = question,
      isScratched = true,
      isAnswered = true,
      selectedAnswerIndex = question.correctAnswerIndex,
      isCorrect = true
    )
    assertTrue("Correct scratch card has uplifting moral support", correctCard.moralSupportMessage.isNotBlank())

    val incorrectCard = correctCard.copy(isCorrect = false)
    assertTrue("Incorrect scratch card has compassionate moral support", incorrectCard.moralSupportMessage.isNotBlank())
  }

  @Test
  fun testScratchCardInteractiveFlow() {
    val cards = viewModel.scratchCards.value
    assertEquals("Should have exactly 4 scratch cards", 4, cards.size)

    val firstCard = cards[0]
    viewModel.openScratchCard(firstCard)
    assertEquals("Active scratch card should be set", firstCard.id, viewModel.activeScratchCard.value?.id)

    viewModel.scratchCard(firstCard.id)
    val scratchedCard = viewModel.scratchCards.value.first { it.id == firstCard.id }
    assertTrue("Card must be marked scratched", scratchedCard.isScratched)

    val initialPoints = viewModel.userProfile.value.totalPoints
    val correctOption = firstCard.question.correctAnswerIndex
    viewModel.submitScratchCardAnswer(firstCard.id, correctOption)

    val answeredCard = viewModel.scratchCards.value.first { it.id == firstCard.id }
    assertTrue("Card must be marked answered", answeredCard.isAnswered)
    assertTrue("Card must be marked correct", answeredCard.isCorrect)
    assertTrue("User should receive bonus points", viewModel.userProfile.value.totalPoints > initialPoints)

    // Close and reshuffle
    viewModel.closeScratchCardDialog()
    assertEquals(null, viewModel.activeScratchCard.value)

    viewModel.resetAllScratchCards()
    assertEquals("Reshuffled cards must have 4 items", 4, viewModel.scratchCards.value.size)
    assertFalse("Reshuffled card should be fresh/unscratched", viewModel.scratchCards.value[0].isScratched)
  }

  @Test
  fun testAllNineLegalCategoriesPresent() {
    val categories = LegalCategory.values()
    assertEquals("Must support all 9 legal domains", 9, categories.size)
    for (category in categories) {
      val questions = repository.getQuestionsByCategory(category)
      assertTrue("Category ${category.title} must have questions", questions.isNotEmpty())
      assertNotNull("Legal source citation must be present", questions[0].legalSource)
      assertTrue("Legal source citation must be non-empty", questions[0].legalSource.isNotBlank())
    }
  }

  @Test
  fun testNavigationTabSelection() {
    viewModel.selectTab(AppTab.TASKS)
    assertEquals(AppTab.TASKS, viewModel.currentTab.value)

    viewModel.selectTab(AppTab.LEARN)
    assertEquals(AppTab.LEARN, viewModel.currentTab.value)

    viewModel.selectTab(AppTab.MISTAKES)
    assertEquals(AppTab.MISTAKES, viewModel.currentTab.value)

    viewModel.selectTab(AppTab.PROGRESS)
    assertEquals(AppTab.PROGRESS, viewModel.currentTab.value)

    viewModel.selectTab(AppTab.HOME)
    assertEquals(AppTab.HOME, viewModel.currentTab.value)
  }

  @Test
  fun testUserProfileAndGoalUpdate() {
    viewModel.updateProfile("Adv. Shailja Tiwari", "Supreme Court Advocacy & Judiciary", "shailja@test.com")
    val profile = viewModel.userProfile.value
    assertEquals("Adv. Shailja Tiwari", profile.displayName)
    assertEquals("Supreme Court Advocacy & Judiciary", profile.goal)
    assertEquals("shailja@test.com", profile.email)
    assertFalse("Should not be guest", profile.isGuest)
  }

  @Test
  fun testPasswordHashingVerificationAndValidation() {
    val salt = com.example.data.local.PasswordHasher.generateSalt()
    val hash = com.example.data.local.PasswordHasher.hashPassword("Advocate#2025", salt)

    assertTrue("Should use PBKDF2-HMAC-SHA256 format", hash.startsWith("pbkdf2_sha256$"))
    assertFalse("New PBKDF2 hash does not need upgrade", com.example.data.local.PasswordHasher.needsHashUpgrade(hash))
    assertTrue("Valid password must verify", com.example.data.local.PasswordHasher.verifyPassword("Advocate#2025", salt, hash))
    assertFalse("Wrong password must fail verification", com.example.data.local.PasswordHasher.verifyPassword("WrongPass", salt, hash))
    assertTrue("Valid email passes", com.example.data.local.PasswordHasher.isValidEmail("shailja@law.in"))
    assertFalse("Invalid email fails", com.example.data.local.PasswordHasher.isValidEmail("not-an-email"))
    assertFalse("Control characters in password rejected", com.example.data.local.PasswordHasher.isValidPassword("Pass\u0000word"))
    assertEquals("Clean Text", com.example.data.local.PasswordHasher.sanitizeText("  Clean\u0007 Text  ", 40))
    assertEquals("⚖️", com.example.data.local.PasswordHasher.sanitizeAvatarEmoji("🦉"))
    assertEquals("@adv_shailja", com.example.data.local.PasswordHasher.sanitizeGamerTag("Adv Shailja!"))
  }

  @Test
  fun testUrlSecurityValidatorBlocksUnsafeSchemesAndUntrustedHosts() {
    val linkedIn = com.example.data.model.SocialPlatform.LINKEDIN
    assertEquals(
      "https://www.linkedin.com/in/shailja_adv",
      com.example.data.local.UrlSecurityValidator.resolveSafeSocialProfileUrl(linkedIn, "@shailja_adv")
    )
    assertEquals(
      "https://www.linkedin.com/in/shailja",
      com.example.data.local.UrlSecurityValidator.resolveSafeSocialProfileUrl(linkedIn, "https://www.linkedin.com/in/shailja")
    )
    assertEquals(
      "https://in.linkedin.com/in/shailja",
      com.example.data.local.UrlSecurityValidator.resolveSafeSocialProfileUrl(linkedIn, "https://in.linkedin.com/in/shailja")
    )
    assertEquals(
      "https://in.linkedin.com/in/shailja",
      com.example.data.local.UrlSecurityValidator.resolveSafeSocialProfileUrl(linkedIn, "in.linkedin.com/in/shailja")
    )
    assertEquals(null, com.example.data.local.UrlSecurityValidator.resolveSafeSocialProfileUrl(linkedIn, "https://evil-linkedin.com/in/shailja"))
    assertEquals(null, com.example.data.local.UrlSecurityValidator.resolveSafeSocialProfileUrl(linkedIn, "http://linkedin.com/in/shailja"))
    assertEquals(null, com.example.data.local.UrlSecurityValidator.resolveSafeSocialProfileUrl(linkedIn, "javascript:alert(1)"))
    assertEquals(null, com.example.data.local.UrlSecurityValidator.resolveSafeSocialProfileUrl(linkedIn, "file:///etc/passwd"))
    assertEquals(null, com.example.data.local.UrlSecurityValidator.resolveSafeSocialProfileUrl(linkedIn, "https://evil.example.com/in/shailja"))
    assertEquals(null, com.example.data.local.UrlSecurityValidator.resolveSafeSocialProfileUrl(linkedIn, "https://user:pass@linkedin.com/in/shailja"))
    assertEquals(
      "https://msattorney.game/player/shailja",
      com.example.data.local.UrlSecurityValidator.validateHttpsUrl("https://msattorney.game/player/shailja")
    )
    assertEquals(null, com.example.data.local.UrlSecurityValidator.validateHttpsUrl("http://msattorney.game/player/shailja"))
  }

  @Test
  fun testUnlimitedPracticeDoesNotDeductOrBlockOnHeartsWhenHeartsLimitDisabled() {
    assertFalse("Hearts limit should be disabled in simplified mode", FeatureFlags.enableHeartsLimit)
    val wrongQ = repository.getQuestionsByCategory(LegalCategory.CONSTITUTION).first()
    val wrongIdx = if (wrongQ.correctAnswerIndex == 0) 1 else 0

    // Submitting wrong answers records mistakes without deducting hearts
    repeat(6) {
      repository.submitAnswer(wrongQ, wrongIdx, isRetryFromMistakes = false)
    }
    assertEquals(5, viewModel.userProfile.value.hearts)

    // Starting a category quiz succeeds without opening HeartsDialog
    viewModel.startQuizForCategory(LegalCategory.CONTRACT_LAW)
    assertFalse("HeartsDialog must not block practice when hearts limit is disabled", viewModel.showHeartsDialog.value)
    assertEquals(AppTab.LEARN, viewModel.currentTab.value)

    // Mistake revision succeeds cleanly
    val mistake = repository.mistakes.value.first { !it.isMastered }
    viewModel.retryMistakeQuestion(mistake)
    viewModel.selectOption(mistake.question.correctAnswerIndex)
    viewModel.submitAnswer()
    assertEquals(1, repository.mistakes.value.first { it.question.id == mistake.question.id }.consecutiveCorrect)
  }

  @Test
  fun testDailyActivityCategoryStatsAndQuestProgress() {
    val beforeAttempted = repository.categoryStats.value[LegalCategory.CONSTITUTION]?.attempted ?: 0
    val beforeCorrect = repository.categoryStats.value[LegalCategory.CONSTITUTION]?.correct ?: 0
    val constQ = repository.getQuestionsByCategory(LegalCategory.CONSTITUTION).first()
    repository.submitAnswer(constQ, constQ.correctAnswerIndex, isRetryFromMistakes = false)

    val todayStats = repository.dailyActivities.value.last()
    assertTrue("Today's DailyActivity must record >= 10 XP", todayStats.xpEarned >= 10)
    assertEquals(1, todayStats.questionsAnswered)

    val catPerf = repository.categoryStats.value[LegalCategory.CONSTITUTION]
    assertNotNull(catPerf)
    assertEquals(beforeAttempted + 1, catPerf!!.attempted)
    assertEquals(beforeCorrect + 1, catPerf.correct)
    assertEquals(100, catPerf.accuracyPercent)

    val solveQuest = repository.dailyQuests.value.first { it.id == "quest_solve_5" }
    assertEquals(1, solveQuest.currentProgress)
  }

  @Test
  fun testLessonNodeCompletionUnlocksSequentialNode() {
    val firstUnit = repository.learningUnits.value.first()
    val activeNode = firstUnit.lessons[0] // u1_l1
    val lockedNextNode = firstUnit.lessons[1] // u1_l2
    assertFalse("Active node u1_l1 starts unlocked", activeNode.isLocked)
    assertTrue("Next node u1_l2 starts locked", lockedNextNode.isLocked)

    repository.completeLessonNode(activeNode.id)
    val updatedUnit = repository.learningUnits.value.first()
    assertTrue("Completed node u1_l1 should be completed", updatedUnit.lessons[0].isCompleted)
    assertFalse("Next node u1_l2 must unlock sequentially", updatedUnit.lessons[1].isLocked)
  }

  @Test
  fun testCustomHabitDeletionAndBlockUnblockFiltering() {
    repository.addCustomHabit("Mock Viva Drill", "Practice oral arguments", HabitTimeSlot.MORNING)
    val custom = repository.habits.value.firstOrNull { it.title == "Mock Viva Drill" }
    assertNotNull("Custom habit should exist", custom)

    viewModel.deleteHabit(custom!!.id)
    assertFalse("Deleted habit must be removed", repository.habits.value.any { it.id == custom.id })

    val peerUid = "peer_test_1"
    viewModel.socialRepository.applyRemoteState(
      currentUid = "current_user",
      remotePlayers = listOf(
        com.example.data.remote.RemotePlayerProfile(
          id = peerUid,
          userId = peerUid,
          displayName = "Adv. Test Peer",
          gamerTag = "@test_peer"
        )
      ),
      edges = emptyList(),
      followingIds = emptySet(),
      blockedIds = emptySet(),
      remoteChallenges = emptyList(),
      remotePosts = emptyList(),
      likedPostIds = emptySet()
    )
    val targetPlayer = viewModel.players.value.first()
    viewModel.blockPlayer(targetPlayer.id)
    assertTrue(viewModel.blockedPlayerIds.value.contains(targetPlayer.id))
    assertTrue("Blocked player posts must be filtered", viewModel.socialPosts.value.none { it.authorId == targetPlayer.id })

    viewModel.unblockPlayer(targetPlayer.id)
    assertFalse(viewModel.blockedPlayerIds.value.contains(targetPlayer.id))
  }

  @Test
  fun testOutgoingChallengeRoundComputesRealPercentageScore() {
    viewModel.socialRepository.applyRemoteState(
      currentUid = "current_user",
      remotePlayers = listOf(
        com.example.data.remote.RemotePlayerProfile(
          id = "peer_duel_1",
          userId = "peer_duel_1",
          displayName = "Adv. Duel Partner",
          gamerTag = "@duel_partner"
        )
      ),
      edges = emptyList(),
      followingIds = emptySet(),
      blockedIds = emptySet(),
      remoteChallenges = emptyList(),
      remotePosts = emptyList(),
      likedPostIds = emptySet()
    )
    val friend = viewModel.players.value.first()
    val initialChallenges = viewModel.friendlyChallenges.value.size

    viewModel.startOutgoingChallengeRound(friend, "Constitutional Blitz (5 Qs)")
    assertEquals(AppTab.LEARN, viewModel.currentTab.value)
    assertEquals(5, viewModel.quizState.value.questions.size)

    // Answer all 5 questions (first 4 correct, 5th wrong -> 80%)
    repeat(5) { idx ->
      val q = viewModel.quizState.value.currentQuestion!!
      val pick = if (idx < 4) q.correctAnswerIndex else (if (q.correctAnswerIndex == 0) 1 else 0)
      viewModel.selectOption(pick)
      viewModel.submitAnswer()
      viewModel.nextQuestion()
    }

    assertEquals(initialChallenges + 1, viewModel.friendlyChallenges.value.size)
    val sentChallenge = viewModel.friendlyChallenges.value.first()
    assertEquals(80, sentChallenge.challengerScore)
    assertEquals(friend.id, sentChallenge.challengeeId)
  }

  @Test
  fun testScratchCardsAskDifferentQuestionsEveryReshuffleWithoutRepeats() {
    val totalPoolSize = repository.questions.value.size
    val initialHand = viewModel.scratchCards.value
    assertEquals(4, initialHand.size)
    assertEquals(4, initialHand.map { it.question.id }.toSet().size)

    val seenAcrossDeals = mutableSetOf<String>()
    initialHand.forEach { card ->
      seenAcrossDeals.add(card.question.id)
      assertEquals(card.question.category, card.category)
      assertTrue(card.cardName.contains(card.question.category.title))
      assertTrue(card.mysteryTitle.isNotBlank())
    }

    // Deal through remaining unseen batches (totalPoolSize / 4 - 1 times)
    val completeBatchesBeforeWrap = (totalPoolSize / 4) - 1
    repeat(completeBatchesBeforeWrap) {
      viewModel.resetAllScratchCards()
      val hand = viewModel.scratchCards.value
      assertEquals(4, hand.size)
      assertEquals(4, hand.map { it.question.id }.toSet().size)
      hand.forEach { card ->
        assertFalse(
          "Question ${card.question.id} should not repeat before pool cycles",
          seenAcrossDeals.contains(card.question.id)
        )
        seenAcrossDeals.add(card.question.id)
        assertEquals(card.question.category, card.category)
      }
    }

    assertEquals(
      "All pool questions should have been dealt before repeating",
      completeBatchesBeforeWrap * 4 + 4,
      seenAcrossDeals.size
    )

    // Next deal wraps cleanly without crashing and deals 4 distinct valid cards
    viewModel.resetAllScratchCards()
    val wrappedHand = viewModel.scratchCards.value
    assertEquals(4, wrappedHand.size)
    assertEquals(4, wrappedHand.map { it.question.id }.toSet().size)
  }

  @Test
  fun testDoubleXpRepurchaseGuardAndAiChatTabSelection() {
    repository.addGems(500, "Test Grant")
    val balanceAfterFirst = repository.userProfile.value.gems - 150
    assertTrue("First Double XP purchase succeeds", viewModel.buyWithGems("item_double_xp"))
    assertTrue(viewModel.userProfile.value.hasDoubleXp)
    assertEquals(balanceAfterFirst, viewModel.userProfile.value.gems)

    assertFalse("Second Double XP purchase must be rejected", viewModel.buyWithGems("item_double_xp"))
    assertEquals("Gems must remain unchanged on duplicate purchase", balanceAfterFirst, viewModel.userProfile.value.gems)

    viewModel.selectTab(AppTab.AI_CHAT)
    assertEquals(AppTab.AI_CHAT, viewModel.currentTab.value)
  }

  @Test
  fun testDateTimeFormatterAndGreetingTimeWindows() {
    val ist = java.util.TimeZone.getTimeZone("Asia/Kolkata")
    val cal = java.util.Calendar.getInstance(ist).apply {
      set(2026, java.util.Calendar.NOVEMBER, 16, 9, 15, 0)
      set(java.util.Calendar.MILLISECOND, 0)
    }
    val morningMs = cal.timeInMillis
    val morningGreeting = AttorneyWishes.getGreetingForNow("Adv. Shailja", morningMs, ist, is24Hour = false)
    assertTrue(morningGreeting.greetingTitle.startsWith("Good Morning"))
    assertTrue(morningGreeting.dayWish.contains("Monday"))
    assertTrue(morningGreeting.formattedDateTime.contains("Nov 16, 2026"))
    assertTrue(morningGreeting.formattedDateTime.contains("9:15 AM"))

    val formatted24h = com.example.data.local.AppDateTimeFormatter.formatLiveDateTime(
      epochMs = morningMs + 12 * 3_600_000L, // 21:15
      is24Hour = true,
      timeZone = ist,
      locale = java.util.Locale.US
    )
    assertTrue(formatted24h.contains("21:15"))

    val eveningGreeting = AttorneyWishes.getGreetingForNow("Adv. Shailja", morningMs + 10 * 3_600_000L, ist)
    assertTrue(eveningGreeting.greetingTitle.startsWith("Good Evening"))

    val beforeMidnightDay = com.example.data.local.AppDateTimeFormatter.currentEpochDay(
      nowMs = cal.apply { set(java.util.Calendar.HOUR_OF_DAY, 23); set(java.util.Calendar.MINUTE, 59) }.timeInMillis,
      timeZone = ist
    )
    val afterMidnightDay = com.example.data.local.AppDateTimeFormatter.currentEpochDay(
      nowMs = cal.timeInMillis + 120_000L,
      timeZone = ist
    )
    assertEquals(beforeMidnightDay + 1L, afterMidnightDay)
  }

  @Test
  fun testCourtroomGameEngineLoopScoringHintsAndRewards() {
    val scenarios = com.example.ui.game.CourtroomScenarioBank.allScenarios.take(3)
    val engine = com.example.ui.game.CourtroomGameEngine(scenarios)
    val difficulty = com.example.ui.game.CourtroomDifficulty.JUNIOR_COUNSEL

    var state = engine.startNewGame(difficulty = difficulty, highScore = 0, soundMuted = false)
    assertEquals(com.example.ui.game.CourtroomPhase.PLAYING, state.phase)
    assertEquals(3, state.deck.size)

    // Frame-delta tick clamps huge frame hitches to <= 0.05s
    val beforeTick = state.timeRemainingSec
    state = engine.tick(state, 5.0f)
    assertEquals(beforeTick - 0.05f, state.timeRemainingSec, 0.001f)

    // Reveal Tier 1 hint and submit correct ruling on Docket 1
    state = engine.revealNextHint(state)
    assertEquals(1, state.hintTierUnlocked)
    val expected1 = state.currentScenario!!.expectedRuling
    state = engine.submitRuling(state, expected1)
    assertTrue(state.lastVerdict?.isSustained == true)
    assertEquals(1, state.streak)
    assertEquals(1, state.roundsCleared)
    assertTrue(state.score > 0)

    state = engine.advanceAfterVerdict(state)
    assertEquals(1, state.currentRoundIndex)
    assertEquals(0, state.hintTierUnlocked)

    // Wrong ruling reduces judicial patience & resets streak
    val wrong2 = com.example.ui.game.ObjectionRuling.entries.first {
      it != state.currentScenario!!.expectedRuling
    }
    val initialPatience = state.patienceRemaining
    state = engine.submitRuling(state, wrong2)
    assertFalse(state.lastVerdict!!.isSustained)
    assertEquals(initialPatience - 1, state.patienceRemaining)
    assertEquals(0, state.streak)

    // Advance & finish final docket to reach VICTORY
    state = engine.advanceAfterVerdict(state)
    state = engine.submitRuling(state, state.currentScenario!!.expectedRuling)
    state = engine.advanceAfterVerdict(state)
    assertEquals(com.example.ui.game.CourtroomPhase.VICTORY, state.phase)
    assertTrue(state.xpEarned > 0)
    assertTrue(state.gemsEarned > 0)

    // Verify reward sync on LegalViewModel
    val xpBefore = viewModel.userProfile.value.totalPoints
    val gemsBefore = viewModel.userProfile.value.gems
    viewModel.awardCourtroomArcadeReward(
      xpEarned = state.xpEarned,
      gemsEarned = state.gemsEarned,
      finalScore = state.score,
      roundsCleared = state.roundsCleared
    )
    assertEquals(xpBefore + state.xpEarned, viewModel.userProfile.value.totalPoints)
    assertEquals(gemsBefore + state.gemsEarned, viewModel.userProfile.value.gems)
    assertEquals(state.score, viewModel.courtroomHighScore.value)
  }

  @Test
  fun testGroundedUrlsAndAudioGuardStates() {
    assertTrue(
      com.example.data.local.UrlSecurityValidator.isValidHttpsUrl(
        "https://vertexaisearch.cloud.google.com/grounding-api-redirect/abc123"
      )
    )
    assertFalse(
      com.example.data.local.UrlSecurityValidator.isValidHttpsUrl("http://insecure.example.com")
    )
    assertFalse(
      com.example.data.local.UrlSecurityValidator.isValidHttpsUrl("javascript:alert(1)")
    )

    val aiVm = com.example.ai.LegalAiChatViewModel()
    assertFalse(aiVm.useGoogleSearch.value)
    aiVm.setGoogleSearchEnabled(true)
    assertTrue(aiVm.useGoogleSearch.value)

    aiVm.transcribeRecordedAudio(ByteArray(0))
    assertTrue(aiVm.transcriptionState.value is com.example.ai.AudioTranscriptionState.Error)
  }

  @Test
  fun testMsAttorneyCompanionStatePromptsAndValidation() {
    val aiVm = com.example.ai.LegalAiChatViewModel()

    // Opening greeting & exact 5 suggested prompts
    assertTrue(com.example.ai.LegalAiChatViewModel.OPENING_GREETING.contains("Hello, Counselor!"))
    assertTrue(com.example.ai.LegalAiChatViewModel.OPENING_GREETING.contains("I'm Ms. Attorney, your legal game companion."))
    assertTrue(com.example.ai.LegalAiChatViewModel.OPENING_GREETING.contains("Shall we begin?"))
    assertEquals(
      listOf(
        "How do I play?",
        "Explain a legal term.",
        "Give me a legal challenge.",
        "Give me a hint.",
        "Tell me an interesting legal fact."
      ),
      com.example.ai.LegalAiChatViewModel.SUGGESTED_PROMPTS
    )

    // Empty-message validation sets error state and does not append blank message
    aiVm.sendMessage("   ")
    assertTrue(aiVm.uiState.value is com.example.ai.AiChatUiState.Error)
    assertTrue(aiVm.messages.value.isEmpty())
    aiVm.dismissError()
    assertTrue(aiVm.uiState.value is com.example.ai.AiChatUiState.Idle)

    // Read-only player progress context updates cleanly without mutating LegalViewModel
    val xpBefore = viewModel.userProfile.value.totalPoints
    val playerCtx = com.example.ai.PlayerCompanionContext(
      playerName = "Adv. Shailja",
      league = "Gold Bench",
      totalXp = 450,
      streakDays = 5,
      hearts = 4,
      gems = 80,
      unmasteredMistakes = 2,
      courtroomHighScore = 1200,
      activeCategoryTitle = "Constitutional Law"
    )
    aiVm.updatePlayerContext(playerCtx)
    assertEquals(playerCtx, aiVm.playerContext.value)
    assertEquals(xpBefore, viewModel.userProfile.value.totalPoints)

    // Clear conversation resets session state cleanly
    aiVm.clearConversation()
    assertTrue(aiVm.messages.value.isEmpty())
    assertTrue(aiVm.uiState.value is com.example.ai.AiChatUiState.Idle)
    assertEquals("Ms. Attorney", com.example.ui.viewmodel.AppTab.AI_CHAT.title)
  }

  @Test
  fun testQuizToAiChatBackNavigationAndChallengeOptionParsing() {
    viewModel.startQuizForCategory(LegalCategory.CONSTITUTION)
    assertEquals(AppTab.LEARN, viewModel.currentTab.value)

    viewModel.selectTab(AppTab.AI_CHAT)
    assertEquals(AppTab.AI_CHAT, viewModel.currentTab.value)

    assertTrue(viewModel.navigateBack())
    assertEquals(AppTab.LEARN, viewModel.currentTab.value)

    assertTrue(viewModel.navigateBack())
    assertEquals(AppTab.HOME, viewModel.currentTab.value)
    assertFalse(viewModel.navigateBack())

    val challengeText = """
      Quick Constitutional Challenge (India):
      Which Article guarantees protection against self-incrimination?
      A) Article 19(1)(a)
      B) Article 20(3)
      C) Article 21A
      D) Article 22(1)
    """.trimIndent()
    val parsed = com.example.ai.LegalAiChatViewModel.parseChallengeChoices(challengeText)
    assertEquals(4, parsed.size)
    assertEquals("B", parsed[1].letter)
    assertEquals("Article 20(3)", parsed[1].text)

    val revealText = """
      Correct Answer: B
      A) Freedom of Speech
      B) Protection against self-incrimination
    """.trimIndent()
    assertTrue(com.example.ai.LegalAiChatViewModel.parseChallengeChoices(revealText).isEmpty())
  }

  @Test
  fun testFeatureFlagsAreAllDisabledForSimplifiedExperience() {
    assertFalse(FeatureFlags.enableFriends)
    assertFalse(FeatureFlags.enableSocialHub)
    assertFalse(FeatureFlags.enableLeaderboard)
    assertFalse(FeatureFlags.enableScratchCards)
    assertFalse(FeatureFlags.enableGemShop)
    assertFalse(FeatureFlags.enableStreakFreeze)
    assertFalse(FeatureFlags.enableDoubleXp)
    assertFalse(FeatureFlags.enableNotifications)
    assertFalse(FeatureFlags.enableWellnessHabits)
    assertFalse(FeatureFlags.enableGemLedger)
    assertFalse(FeatureFlags.enableHeartsLimit)
    assertFalse(FeatureFlags.enableGamesHub)
    assertFalse(FeatureFlags.enableAiTopBarButton)
    assertFalse(FeatureFlags.isAdsEnabled)
  }

  @Test
  fun testStartTodayFiveMinuteDrillPopulatesFiveQuestionsAndNavigatesToQuiz() {
    viewModel.startTodayFiveMinuteDrill()
    val quiz = viewModel.quizState.value
    assertEquals(AppTab.LEARN, viewModel.currentTab.value)
    assertEquals("5-Minute Daily Drill", quiz.activeCategoryTitle)
    assertEquals(5, quiz.questions.size)
    assertEquals(5, quiz.questions.map { it.id }.toSet().size)
    assertFalse(quiz.isQuizCompleted)
  }

  @Test
  fun testNextQuestionDoubleTapGuardAwardsCompletionBonusOnce() {
    val q = repository.getQuestionsByCategory(LegalCategory.CONSTITUTION).first()
    val wrongIdx = if (q.correctAnswerIndex == 0) 1 else 0
    repository.submitAnswer(q, wrongIdx, isRetryFromMistakes = false)
    val mistake = repository.mistakes.value.first { it.question.id == q.id }

    viewModel.retryMistakeQuestion(mistake)
    viewModel.selectOption(q.correctAnswerIndex)
    viewModel.submitAnswer()

    val xpBeforeComplete = viewModel.userProfile.value.totalPoints
    viewModel.nextQuestion()
    val xpAfterFirstNext = viewModel.userProfile.value.totalPoints
    viewModel.nextQuestion() // Duplicate tap should be ignored
    val xpAfterSecondNext = viewModel.userProfile.value.totalPoints

    assertTrue(viewModel.quizState.value.isQuizCompleted)
    assertEquals(xpBeforeComplete + 20, xpAfterFirstNext)
    assertEquals(xpAfterFirstNext, xpAfterSecondNext)
  }

  @Test
  fun testHabitToggleDailyXpCapPreventsFarmingSameDay() {
    val habitId = repository.habits.value.first().id
    val dayMs = 1_700_000_000_000L
    val xpBefore = repository.userProfile.value.totalPoints

    repository.toggleHabit(habitId, nowMs = dayMs) // complete -> +10 XP
    assertEquals(xpBefore + 10, repository.userProfile.value.totalPoints)

    repository.toggleHabit(habitId, nowMs = dayMs + 1_000L) // uncheck
    repository.toggleHabit(habitId, nowMs = dayMs + 2_000L) // re-check same day -> no extra XP
    assertEquals(xpBefore + 10, repository.userProfile.value.totalPoints)
  }

  @Test
  fun testCourtroomGameEngineAccuracyPercentIncludesCurrentVerdict() {
    val scenarios = com.example.ui.game.CourtroomScenarioBank.allScenarios.take(2)
    val engine = com.example.ui.game.CourtroomGameEngine(scenarios)
    var state = engine.startNewGame(
      difficulty = com.example.ui.game.CourtroomDifficulty.JUNIOR_COUNSEL,
      highScore = 0,
      soundMuted = false
    )

    state = engine.submitRuling(state, state.currentScenario!!.expectedRuling)
    assertEquals(100, state.accuracyPercent)

    state = engine.advanceAfterVerdict(state)
    val wrong = com.example.ui.game.ObjectionRuling.entries.first {
      it != state.currentScenario!!.expectedRuling
    }
    state = engine.submitRuling(state, wrong)
    assertEquals(50, state.accuracyPercent)
  }

  @Test
  fun testOnboardingSampleDrillQuestionsPrioritizeChosenFocus() {
    val contractsDrill = com.example.auth.OnboardingPreferences.buildSampleDrillQuestions(
      allQuestions = LegalDataSeed.questions,
      focus = com.example.auth.OnboardingFocus.CONTRACTS,
      count = 3
    )
    assertEquals(3, contractsDrill.size)
    assertEquals(3, contractsDrill.map { it.id }.toSet().size)
    assertEquals(LegalCategory.CONTRACT_LAW, contractsDrill.first().category)

    val criminalDrill = com.example.auth.OnboardingPreferences.buildSampleDrillQuestions(
      allQuestions = LegalDataSeed.questions,
      focus = com.example.auth.OnboardingFocus.CRIMINAL,
      count = 3
    )
    assertEquals(3, criminalDrill.size)
    assertEquals(LegalCategory.CRIMINAL_LAW, criminalDrill.first().category)

    val litigationDrill = com.example.auth.OnboardingPreferences.buildSampleDrillQuestions(
      allQuestions = LegalDataSeed.questions,
      focus = com.example.auth.OnboardingFocus.LITIGATION,
      count = 3
    )
    assertEquals(3, litigationDrill.size)
    assertEquals(LegalCategory.CIVIL_LAW, litigationDrill.first().category)
  }

  @Test
  fun testMergeWithRemoteAccountPreservesHigherStatsBetweenGuestAndCloud() {
    repository.setGuestIdentity()
    assertTrue(repository.userProfile.value.isGuest)

    repository.addPoints(40)
    repository.recordSessionCompleted(100)
    repository.updateProfile("Guest Advocate", "Bar Council & High Court Litigation", "", markAsRegistered = false)
    assertTrue("Guest profile update preserves isGuest flag", repository.userProfile.value.isGuest)

    // Case 1: Remote is empty/new (0 XP) -> guest XP and stats are preserved
    repository.mergeWithRemoteAccount(
      com.example.data.remote.RemoteUserAccount(
        userId = "uid_google_1",
        displayName = "Adv. Meera",
        email = "meera@law.in",
        goal = "General Legal Literacy & Advocacy",
        totalPoints = 0,
        streakDays = 0,
        highestScore = 0,
        gamesPlayedCount = 0
      )
    )
    assertEquals(40, repository.userProfile.value.totalPoints)
    assertEquals(100, repository.highestScorePercent.value)
    assertEquals(1, repository.gamesPlayedCount.value)
    assertEquals("Bar Council & High Court Litigation", repository.userProfile.value.goal)
    assertFalse(repository.userProfile.value.isGuest)

    // Case 2: Remote has higher cloud stats -> upgrades to higher remote values
    repository.mergeWithRemoteAccount(
      com.example.data.remote.RemoteUserAccount(
        userId = "uid_google_1",
        displayName = "Adv. Meera",
        email = "meera@law.in",
        totalPoints = 250,
        level = 2,
        streakDays = 7,
        highestScore = 100,
        gamesPlayedCount = 12
      )
    )
    assertEquals(250, repository.userProfile.value.totalPoints)
    assertEquals(7, repository.userProfile.value.streakDays)
    assertEquals(12, repository.gamesPlayedCount.value)
  }

  @Test
  fun testGuestViewModelPrioritizesChosenFocusInDailyDrill() {
    val guestVm = LegalViewModel(
      firestoreSyncRepository = null,
      currentUserId = com.example.auth.OnboardingPreferences.GUEST_OWNER_UID,
      initialDisplayName = "Guest Advocate"
    )
    assertTrue(guestVm.isGuestSession)

    guestVm.socialRepository.updateGamerIdentity(
      gamerTag = "@guest_advocate",
      bio = "Junior advocate focusing on Criminal",
      interests = listOf("Criminal Law")
    )
    guestVm.startTodayFiveMinuteDrill()

    val quiz = guestVm.quizState.value
    assertEquals(5, quiz.questions.size)
    assertEquals(LegalCategory.CRIMINAL_LAW, quiz.questions.first().category)
  }

  @Test
  fun testSpotTheRiskSeedContainsTenValidContractDrills() {
    val drills = com.example.data.datasource.SpotTheRiskSeed.contractDrills
    assertEquals(10, drills.size)
    assertEquals(10, drills.map { it.id }.toSet().size)

    drills.forEach { drill ->
      assertEquals(LegalCategory.CONTRACT_LAW, drill.topic)
      assertTrue(drill.scenario.isNotBlank())
      assertTrue(drill.clauseSegments.size >= 3)
      assertTrue(drill.riskySegmentIndex in drill.clauseSegments.indices)
      assertEquals(3, drill.rewriteOptions.size)
      assertTrue(drill.saferRewriteIndex in drill.rewriteOptions.indices)
      assertEquals(2, drill.explanation.lines().size)
      assertTrue(drill.explanation.lines().all { it.isNotBlank() })
    }
  }

  @Test
  fun testSpotTheRiskSessionRunsFiveDrillsUpdatesXpAndCompletes() {
    val xpBefore = viewModel.userProfile.value.totalPoints
    viewModel.startSpotTheRiskSession()

    val startState = viewModel.spotTheRiskState.value
    assertEquals(AppTab.SPOT_THE_RISK, viewModel.currentTab.value)
    assertEquals(5, startState.drills.size)
    assertFalse(startState.isCompleted)

    // Drill 1: tap wrong segment first -> nudge, cannot submit yet
    val firstDrill = startState.currentDrill!!
    val wrongSegment = (firstDrill.riskySegmentIndex + 1) % firstDrill.clauseSegments.size
    viewModel.tapRiskyClauseSegment(wrongSegment)
    assertFalse(viewModel.spotTheRiskState.value.hasSpottedRisk)
    assertFalse(viewModel.spotTheRiskState.value.spottedOnFirstTry)

    // Spot the risky part -> pick safer rewrite -> submit (+10 XP)
    viewModel.tapRiskyClauseSegment(firstDrill.riskySegmentIndex)
    assertTrue(viewModel.spotTheRiskState.value.hasSpottedRisk)
    viewModel.selectSpotTheRiskRewrite(firstDrill.saferRewriteIndex)
    viewModel.submitSpotTheRiskRewrite()
    assertTrue(viewModel.spotTheRiskState.value.isRewriteSubmitted)
    assertTrue(viewModel.spotTheRiskState.value.isRewriteCorrect)
    assertEquals(10, viewModel.spotTheRiskState.value.sessionXpEarned)
    viewModel.nextSpotTheRiskDrill()

    // Drills 2..5: spot on first try (+5 XP) + safer rewrite (+10 XP) = 15 XP each
    repeat(4) {
      val drill = viewModel.spotTheRiskState.value.currentDrill!!
      viewModel.tapRiskyClauseSegment(drill.riskySegmentIndex)
      viewModel.selectSpotTheRiskRewrite(drill.saferRewriteIndex)
      viewModel.submitSpotTheRiskRewrite()
      viewModel.nextSpotTheRiskDrill()
    }

    val endState = viewModel.spotTheRiskState.value
    assertTrue(endState.isCompleted)
    assertEquals(4, endState.firstTrySpottedCount)
    assertEquals(5, endState.correctRewritesCount)
    // 10 (drill 1) + 4*15 (drills 2..5) + 15 (completion bonus) = 85 session XP
    assertEquals(85, endState.sessionXpEarned)
    // Total XP also includes +15 XP First Verdict achievement unlocked on first correct drill
    assertEquals(xpBefore + 85 + 15, viewModel.userProfile.value.totalPoints)
  }

  @Test
  fun testDarkAndLightThemeTokensMatchPaletteSpecAndPassWcagContrast() {
    val dark = com.example.ui.theme.DarkMsAttorneyColors
    val light = com.example.ui.theme.LightMsAttorneyColors

    // Exact dark mode surfaces & borders requested
    assertEquals(0xFF0A1B33.toInt(), dark.background.toArgbCompat())
    assertEquals(0xFF0A1B33.toInt(), dark.backgroundGradientTop.toArgbCompat())
    assertEquals(0xFF0F2A4F.toInt(), dark.backgroundGradientBottom.toArgbCompat())
    assertEquals(0xFF16335C.toInt(), dark.surface.toArgbCompat())
    assertEquals(0xFF16335C.toInt(), dark.heroCardSurface.toArgbCompat())
    assertEquals(0xFF1F4478.toInt(), dark.surfaceRaised.toArgbCompat())
    assertEquals(0xFF2B4A78.toInt(), dark.borderSubtle.toArgbCompat())
    assertEquals(0xFFFAF6EC.toInt(), dark.textPrimary.toArgbCompat())
    assertEquals(0xFF0B1F3A.toInt(), light.textPrimary.toArgbCompat())

    // Exact topic accent colors (Dark & Light)
    assertEquals(0xFF3FD0BD.toInt(), dark.topicAccent(LegalCategory.CONTRACT_LAW).toArgbCompat())
    assertEquals(0xFFF7A546.toInt(), dark.topicAccent(LegalCategory.CONSTITUTION).toArgbCompat())
    assertEquals(0xFFF47FA8.toInt(), dark.topicAccent(LegalCategory.CRIMINAL_LAW).toArgbCompat())
    assertEquals(0xFFB39DFA.toInt(), dark.topicAccent(LegalCategory.CIVIL_LAW).toArgbCompat())
    assertEquals(0xFF63B8F7.toInt(), dark.topicAccent(LegalCategory.CYBER_LAW).toArgbCompat())
    assertEquals(0xFFD6B25E.toInt(), dark.topicAccent(LegalCategory.LEGAL_RESEARCH).toArgbCompat())

    assertEquals(0xFF0F766E.toInt(), light.topicAccent(LegalCategory.CONTRACT_LAW).toArgbCompat())
    assertEquals(0xFFB45309.toInt(), light.topicAccent(LegalCategory.CONSTITUTION).toArgbCompat())
    assertEquals(0xFFBE185D.toInt(), light.topicAccent(LegalCategory.CRIMINAL_LAW).toArgbCompat())
    assertEquals(0xFF6D28D9.toInt(), light.topicAccent(LegalCategory.CIVIL_LAW).toArgbCompat())
    assertEquals(0xFF0369A1.toInt(), light.topicAccent(LegalCategory.CYBER_LAW).toArgbCompat())
    assertEquals(0xFF735612.toInt(), light.topicAccent(LegalCategory.LEGAL_RESEARCH).toArgbCompat())

    // Verify >= 4.5:1 contrast across all theme text/surface, button, and topic pairs
    listOf(dark, light).forEach { colors ->
      val bgSurfaces = listOf(colors.background, colors.backgroundGradientTop, colors.backgroundGradientBottom, colors.surface, colors.surfaceRaised, colors.heroCardSurface)
      // Main body text on primary/card/raised surfaces
      assertTrue(wcagContrast(colors.textPrimary, colors.background) >= 4.5)
      assertTrue(wcagContrast(colors.textPrimary, colors.surface) >= 4.5)
      assertTrue(wcagContrast(colors.textPrimary, colors.surfaceRaised) >= 4.5)
      assertTrue(wcagContrast(colors.textSecondary, colors.background) >= 4.5)
      assertTrue(wcagContrast(colors.textSecondary, colors.surface) >= 4.5)
      assertTrue(wcagContrast(colors.textSecondary, colors.surfaceRaised) >= 4.5)
      assertTrue(wcagContrast(com.example.ui.theme.WarmIvory, colors.heroCardSurface) >= 4.5)
      assertTrue(wcagContrast(com.example.ui.theme.WarmIvoryMuted, colors.heroCardSurface) >= 4.5)
      assertTrue(wcagContrast(com.example.ui.theme.GoldOnDark, colors.heroCardSurface) >= 4.5)

      // Buttons & accents
      assertTrue(wcagContrast(colors.onPrimary, colors.primary) >= 4.5)
      assertTrue(wcagContrast(colors.onAccent, colors.accentGold) >= 4.5)
      assertTrue(wcagContrast(colors.onGoldContainer, colors.goldContainer) >= 4.5)
      assertTrue(wcagContrast(colors.onInfoContainer, colors.infoContainer) >= 4.5)
      assertTrue(wcagContrast(colors.infoAccent, colors.surface) >= 4.5)
      assertTrue(wcagContrast(colors.infoAccent, colors.surfaceRaised) >= 4.5)

      // Semantic answer feedback
      assertTrue(wcagContrast(colors.onSuccess, colors.success) >= 4.5)
      assertTrue(wcagContrast(colors.onSuccessContainer, colors.successContainer) >= 4.5)
      assertTrue(wcagContrast(colors.onError, colors.error) >= 4.5)
      assertTrue(wcagContrast(colors.onErrorContainer, colors.errorContainer) >= 4.5)
      assertTrue(wcagContrast(colors.onWarning, colors.warning) >= 4.5)
      assertTrue(wcagContrast(colors.onWarningContainer, colors.warningContainer) >= 4.5)

      // Streak chip
      assertTrue(wcagContrast(colors.streakChipFg, colors.streakChipBg) >= 4.5)

      // Disabled button contrast
      assertTrue(wcagContrast(colors.disabledContent, colors.disabledContainer) >= 4.5)

      // Nav bar
      assertTrue(wcagContrast(colors.onNavSelected, colors.navContainer) >= 4.5)
      assertTrue(wcagContrast(colors.onNavUnselected, colors.navContainer) >= 4.5)

      // All 9 LegalCategory topic accents and containers
      LegalCategory.entries.forEach { category ->
        val accent = colors.topicAccent(category)
        val onAccent = colors.onTopicAccent(category)
        val container = colors.topicContainer(category)
        val onContainer = colors.onTopicContainer(category)
        assertTrue(
          "Contrast failed for onTopicAccent on $category (dark=${colors.isDark}): ${wcagContrast(onAccent, accent)}",
          wcagContrast(onAccent, accent) >= 4.5
        )
        assertTrue(
          "Contrast failed for onTopicContainer on $category (dark=${colors.isDark}): ${wcagContrast(onContainer, container)}",
          wcagContrast(onContainer, container) >= 4.5
        )
        assertTrue(
          "Contrast failed for topicAccent on ${colors.background} ($category, dark=${colors.isDark})",
          wcagContrast(accent, bgSurfaces.first()) >= 4.5
        )
      }
    }
  }

  @Test
  fun testThemePreferencesResolveDarkThemeModes() {
    assertFalse(com.example.ui.theme.ThemePreferences.resolveDarkTheme(com.example.ui.theme.AppThemeMode.LIGHT, true))
    assertFalse(com.example.ui.theme.ThemePreferences.resolveDarkTheme(com.example.ui.theme.AppThemeMode.LIGHT, false))
    assertTrue(com.example.ui.theme.ThemePreferences.resolveDarkTheme(com.example.ui.theme.AppThemeMode.DARK, false))
    assertTrue(com.example.ui.theme.ThemePreferences.resolveDarkTheme(com.example.ui.theme.AppThemeMode.DARK, true))
    assertTrue(com.example.ui.theme.ThemePreferences.resolveDarkTheme(com.example.ui.theme.AppThemeMode.SYSTEM, true))
    assertFalse(com.example.ui.theme.ThemePreferences.resolveDarkTheme(com.example.ui.theme.AppThemeMode.SYSTEM, false))
  }

  private fun androidx.compose.ui.graphics.Color.toArgbCompat(): Int {
    val a = (alpha * 255f + 0.5f).toInt().coerceIn(0, 255)
    val r = (red * 255f + 0.5f).toInt().coerceIn(0, 255)
    val g = (green * 255f + 0.5f).toInt().coerceIn(0, 255)
    val b = (blue * 255f + 0.5f).toInt().coerceIn(0, 255)
    return (a shl 24) or (r shl 16) or (g shl 8) or b
  }

  private fun relativeLuminance(c: androidx.compose.ui.graphics.Color): Double {
    fun linearize(channel: Float): Double {
      val v = channel.toDouble()
      return if (v <= 0.03928) v / 12.92 else Math.pow((v + 0.055) / 1.055, 2.4)
    }
    return 0.2126 * linearize(c.red) + 0.7152 * linearize(c.green) + 0.0722 * linearize(c.blue)
  }

  private fun wcagContrast(fg: androidx.compose.ui.graphics.Color, bg: androidx.compose.ui.graphics.Color): Double {
    val l1 = relativeLuminance(fg)
    val l2 = relativeLuminance(bg)
    val bright = maxOf(l1, l2)
    val dark = minOf(l1, l2)
    return (bright + 0.05) / (dark + 0.05)
  }
}
