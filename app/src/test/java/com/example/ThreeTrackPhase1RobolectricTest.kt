package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.datasource.AttorneyWishes
import com.example.data.datasource.LessonBriefsSeed
import com.example.data.model.LegalCategory
import com.example.data.model.LegalLearningUnit
import com.example.data.model.LegalQuestion
import com.example.data.model.LessonNode
import com.example.data.model.PathTrack
import com.example.data.repository.LegalRepository
import com.example.data.repository.SocialRepository
import com.example.ui.components.LegalLearningPath
import com.example.ui.components.LessonBriefContent
import com.example.ui.components.LessonBriefSheet
import com.example.ui.screens.GamerProfileScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ThreeTrackPhase1RobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `home screen hides Chambers tab for non-law users and renders Docket coming soon shell`() {
    val repo = LegalRepository()
    var activeTrack = PathTrack.KNOW_YOUR_LAW
    composeTestRule.setContent {
      MyApplicationTheme {
        HomeScreen(
          userProfile = repo.userProfile.value,
          greeting = AttorneyWishes.getGreetingForNow("Advocate"),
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
          selectedTrack = activeTrack,
          canSeeChambers = false,
          onSelectTrack = { activeTrack = it }
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("track_tab_know_your_law").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("track_tab_docket").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("track_tab_chambers").assertDoesNotExist()
    composeTestRule.onNodeWithText("0 / 14 lessons").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("track_tab_docket").performScrollTo().performClick()
    assertEquals(PathTrack.DOCKET, activeTrack)
  }

  @Test
  fun `home screen shows Docket placeholder card when Docket track is selected`() {
    val repo = LegalRepository()
    composeTestRule.setContent {
      MyApplicationTheme {
        HomeScreen(
          userProfile = repo.userProfile.value,
          greeting = AttorneyWishes.getGreetingForNow("Advocate"),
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
          selectedTrack = PathTrack.DOCKET,
          canSeeChambers = false,
          onSelectTrack = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("docket_coming_soon_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("First edition coming soon").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `home screen shows Chambers tab and editorial banners when canSeeChambers is true`() {
    val repo = LegalRepository()
    composeTestRule.setContent {
      MyApplicationTheme {
        HomeScreen(
          userProfile = repo.userProfile.value,
          greeting = AttorneyWishes.getGreetingForNow("Advocate"),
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
          selectedTrack = PathTrack.CHAMBERS,
          canSeeChambers = true,
          onSelectTrack = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("track_tab_chambers").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("0 / 7 lessons").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("chambers_unit_banner_1").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `lesson brief sheet displays doc peek, verified footer, disclaimer, and triggers quiz`() {
    val repo = LegalRepository()
    val node = repo.learningUnits.value.flatMap { it.lessons }.first { it.id == "kyl_u2_l1" }
    val brief = LessonBriefsSeed.getBrief(node.id)!!
    var dismissed = 0
    var started = 0

    composeTestRule.setContent {
      MyApplicationTheme {
        LessonBriefContent(
          node = node,
          brief = brief,
          track = PathTrack.KNOW_YOUR_LAW,
          onDismiss = { dismissed++ },
          onStartQuiz = { started++ }
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("brief_doc_peek_box").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("brief_verified_footer").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("brief_disclaimer_footer").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("brief_read_later_button").performScrollTo().performClick()
    assertEquals(1, dismissed)

    composeTestRule.onNodeWithTag("brief_start_quiz_button").performScrollTo().performClick()
    assertEquals(1, started)
  }

  @Test
  fun `chambers brief sheet displays editorial verified seal in dark mode`() {
    val repo = LegalRepository()
    val node = repo.learningUnits.value.flatMap { it.lessons }.first { it.id == "u1_l1" }
    val brief = LessonBriefsSeed.getBrief(node.id)!!

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = true) {
        LessonBriefContent(
          node = node,
          brief = brief,
          track = PathTrack.CHAMBERS,
          onDismiss = {},
          onStartQuiz = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("chambers_verified_seal").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("brief_disclaimer_footer").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `modal bottom sheet wrapper attaches lesson brief sheet`() {
    val repo = LegalRepository()
    val node = repo.learningUnits.value.flatMap { it.lessons }.first { it.id == "kyl_u1_l1" }
    val brief = LessonBriefsSeed.getBrief(node.id)!!

    composeTestRule.setContent {
      MyApplicationTheme {
        LessonBriefSheet(
          node = node,
          brief = brief,
          track = PathTrack.KNOW_YOUR_LAW,
          onDismiss = {},
          onStartQuiz = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("lesson_brief_sheet").assertExists()
  }

  @Test
  fun `profile settings exposes Chambers track toggle`() {
    val repo = LegalRepository()
    val socialRepo = SocialRepository()
    var toggleValue = false

    composeTestRule.setContent {
      MyApplicationTheme {
        GamerProfileScreen(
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
          showChambersTrack = false,
          onToggleShowChambersTrack = { toggleValue = it }
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Show professional track (Chambers)").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("toggle_chambers_track").performScrollTo().performClick()
    assertTrue(toggleValue)
  }

  @Test
  fun `units with zero playable lessons are not displayed in Know Your Law or Chambers`() {
    val repo = LegalRepository()
    var selectedTrack = PathTrack.KNOW_YOUR_LAW

    composeTestRule.setContent {
      MyApplicationTheme {
        HomeScreen(
          userProfile = repo.userProfile.value,
          greeting = AttorneyWishes.getGreetingForNow("Advocate"),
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
          selectedTrack = selectedTrack,
          canSeeChambers = true,
          onSelectTrack = { selectedTrack = it }
        )
      }
    }

    composeTestRule.waitForIdle()
    // KYL Units 1-3 exist; empty Units 4-6 must NOT be displayed
    composeTestRule.onNodeWithTag("learning_unit_banner_know_your_law_1").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("learning_unit_banner_know_your_law_4").assertDoesNotExist()
    composeTestRule.onNodeWithTag("learning_unit_banner_know_your_law_5").assertDoesNotExist()
    composeTestRule.onNodeWithTag("learning_unit_banner_know_your_law_6").assertDoesNotExist()
    composeTestRule.onNodeWithText("UNIT 4: CONTRACTS IN DAILY LIFE").assertDoesNotExist()
    composeTestRule.onNodeWithText("UNIT 5: PROPERTY & FAMILY PAPERS").assertDoesNotExist()
    composeTestRule.onNodeWithText("UNIT 6: HOW A CASE MOVES").assertDoesNotExist()
  }

  @Test
  fun `chambers hides empty Unit 4 and opens Coming soon sheet for zero-question lessons`() {
    val repo = LegalRepository()
    var quizStartedForEmpty = false

    composeTestRule.setContent {
      MyApplicationTheme {
        HomeScreen(
          userProfile = repo.userProfile.value,
          greeting = AttorneyWishes.getGreetingForNow("Advocate"),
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
          onStartLessonNode = { quizStartedForEmpty = true },
          onClaimQuest = {},
          onToggleHabit = {},
          onScratchCardClick = {},
          onResetScratchCards = {},
          selectedTrack = PathTrack.CHAMBERS,
          canSeeChambers = true,
          onSelectTrack = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("chambers_unit_banner_1").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("chambers_unit_banner_4").assertDoesNotExist()
    composeTestRule.onNodeWithText("Unit 4: Reading the Law").assertDoesNotExist()

    // Empty lesson inside visible Unit 1 shows gold "Coming soon" badge and opens sheet
    composeTestRule.onNodeWithTag("coming_soon_badge_u1_l4").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("lesson_node_u1_l4").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertEquals("Empty lesson must never start a quiz", false, quizStartedForEmpty)
    composeTestRule.onNodeWithTag("coming_soon_sheet").assertExists()
    composeTestRule.onNodeWithText("This lesson is being verified and will arrive in an update").assertIsDisplayed()
  }

  @Test
  fun `docket shell supports 5 stories per edition and collapses archive after 3 editions`() {
    val docketUnits = (1..4).map { edition ->
      LegalLearningUnit(
        unitNumber = edition,
        title = "Edition $edition",
        description = "5 stories",
        bannerEmoji = "📰",
        themeColor = 0xFF0B1F3A,
        track = PathTrack.DOCKET,
        lessons = (1..5).map { story ->
          LessonNode(
            id = "d_${edition}_s_${story}",
            title = "Story ${edition}.${story}",
            subtitle = "Brief",
            iconEmoji = "📰",
            category = LegalCategory.DEVELOPMENTS,
            topicTag = "d_${edition}_s_${story}"
          )
        }
      )
    }
    val allDocketIds = docketUnits.flatMap { it.lessons }.map { it.id }.toSet()

    composeTestRule.setContent {
      MyApplicationTheme {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          LegalLearningPath(
            units = docketUnits,
            onStartLesson = {},
            playableLessonIds = allDocketIds
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    // First 3 editions visible, 5 stories in Edition 1 supported, 4th collapsed under Archive toggle
    composeTestRule.onNodeWithText("Story 1.5").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("learning_unit_banner_docket_4").assertDoesNotExist()
    composeTestRule.onNodeWithTag("docket_archive_toggle").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Archive (1 older edition)").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("docket_archive_toggle").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("learning_unit_banner_docket_4").performScrollTo().assertIsDisplayed()
  }
}
