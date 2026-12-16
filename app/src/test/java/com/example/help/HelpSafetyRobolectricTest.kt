package com.example.help

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.R
import com.example.data.datasource.KnowYourLawSeed
import com.example.data.datasource.LessonBriefsSeed
import com.example.data.model.PathTrack
import com.example.data.repository.LegalRepository
import com.example.data.repository.SocialRepository
import com.example.ui.components.AppBottomBar
import com.example.ui.components.AppTopBar
import com.example.ui.components.LessonBriefContent
import com.example.ui.components.help.DialHelper
import com.example.ui.screens.GamerProfileScreen
import com.example.ui.screens.HelpSafetyScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.LanguagePreferences
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ProvideAppLanguage
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.LegalViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HelpSafetyRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `dial helper builds ACTION_DIAL intent only and copies fallback without telephony`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val intent = DialHelper.buildDialIntent("1930")
    assertNotNull(intent)
    assertEquals(Intent.ACTION_DIAL, intent!!.action)
    assertEquals("tel:1930", intent.data.toString())

    assertNull(DialHelper.buildDialIntent("javascript:alert(1)"))
    assertNull(DialHelper.buildDialIntent("tel:112;123"))

    var copiedNumber: String? = null
    var fallbackMessage: String? = null
    val launched = DialHelper.openDialerOrCopy(
      context = context,
      rawNumber = "1930",
      clipboardCopy = { copiedNumber = it },
      onFallbackMessage = { fallbackMessage = it },
      hasTelephonyOverride = false
    )
    assertFalse(launched)
    assertEquals("1930", copiedNumber)
    assertEquals(DialHelper.DIAL_FALLBACK_MESSAGE, fallbackMessage)
  }

  @Test
  fun `merged manifest permissions exclude CALL_PHONE and keep minimal permission set`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val packageInfo = context.packageManager.getPackageInfo(
      context.packageName,
      PackageManager.GET_PERMISSIONS
    )
    val requested = packageInfo.requestedPermissions?.toSet().orEmpty()
    val forbiddenPrefixesOrExact = listOf(
      "android.permission.CALL_PHONE",
      "android.permission.ANSWER_PHONE_CALLS",
      "android.permission.READ_PHONE_STATE",
      "android.permission.READ_PHONE_NUMBERS",
      "android.permission.READ_CALL_LOG",
      "android.permission.WRITE_CALL_LOG",
      "android.permission.PROCESS_OUTGOING_CALLS",
      "android.permission.SEND_SMS",
      "android.permission.RECEIVE_SMS",
      "android.permission.READ_CONTACTS"
    )
    forbiddenPrefixesOrExact.forEach { forbidden ->
      assertFalse("$forbidden must never be requested", requested.contains(forbidden))
    }
    assertTrue(requested.contains("android.permission.INTERNET"))
  }

  @Test
  fun `help safety screen renders pinned 112 banner, search filtering, situation guide, and dark mode`() {
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = true) {
        val selectedSituation = androidx.compose.runtime.remember {
          androidx.compose.runtime.mutableStateOf<String?>(null)
        }
        HelpSafetyScreen(
          selectedSituationId = selectedSituation.value,
          onSelectSituation = { selectedSituation.value = it },
          onNavigateBack = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("help_emergency_banner").assertIsDisplayed()
    composeTestRule.onNodeWithTag("help_banner_dial_112").assertIsDisplayed()

    composeTestRule.onNodeWithTag("help_search_input").performTextInput("1930")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("help_helplines_list")
      .performScrollToNode(hasTestTag("helpline_card_h_1930"))
    composeTestRule.onNodeWithTag("helpline_card_h_1930").assertIsDisplayed()

    composeTestRule.onNodeWithTag("help_search_clear").performClick()
    composeTestRule.onNodeWithTag("help_search_input").performTextInput("nomatchxyz")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("help_helplines_list")
      .performScrollToNode(hasTestTag("help_empty_state"))
    composeTestRule.onNodeWithText("No helpline matches your search. Call 112 for any immediate emergency.")
      .assertIsDisplayed()

    composeTestRule.onNodeWithTag("help_search_clear").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("help_helplines_list")
      .performScrollToNode(hasTestTag("help_situation_sit_police_arrest"))
    composeTestRule.onNodeWithTag("help_situation_sit_police_arrest")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("help_helplines_list")
      .performScrollToNode(hasTestTag("help_situation_guide_card"))
    composeTestRule.onNodeWithTag("help_situation_guide_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("help_helplines_list")
      .performScrollToNode(hasTestTag("helpline_card_h_15100"))
    composeTestRule.onNodeWithTag("helpline_card_h_15100").assertIsDisplayed()
  }

  @Test
  fun `home, profile, and lesson brief entry points wire to Help & Safety and ViewModel navigates cleanly`() {
    val vm = LegalViewModel()
    vm.selectTab(AppTab.PROFILE)
    vm.openHelp("sit_cyber_fraud")
    assertEquals(AppTab.HELP, vm.currentTab.value)
    assertEquals("sit_cyber_fraud", vm.helpSituationId.value)
    vm.navigateBack()
    assertEquals(AppTab.PROFILE, vm.currentTab.value)
    assertNull(vm.helpSituationId.value)

    val repo = LegalRepository()
    val socialRepo = SocialRepository()
    var homeClicks = 0
    var profileClicks = 0
    var briefSituation: String? = null
    val policeNode = KnowYourLawSeed.units.flatMap { it.lessons }.first { it.id == "kyl_u3_l2" }
    val policeBrief = LessonBriefsSeed.getBrief(policeNode.id)!!

    val stage = androidx.compose.runtime.mutableIntStateOf(0)
    composeTestRule.setContent {
      MyApplicationTheme {
        when (stage.intValue) {
          0 -> HomeScreen(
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
            onOpenHelpSafety = { homeClicks++ }
          )
          1 -> GamerProfileScreen(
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
            onOpenHelpSafety = { profileClicks++ }
          )
          else -> LessonBriefContent(
            node = policeNode,
            brief = policeBrief,
            track = PathTrack.KNOW_YOUR_LAW,
            onDismiss = {},
            onStartQuiz = {},
            onOpenHelpSafety = { briefSituation = it }
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_help_safety_row").assertIsDisplayed().performClick()
    assertEquals(1, homeClicks)

    stage.intValue = 1
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_help_safety_card").performScrollTo().assertIsDisplayed().performClick()
    assertEquals(1, profileClicks)

    stage.intValue = 2
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("brief_need_help_button").performScrollTo().assertIsDisplayed().performClick()
    assertEquals("sit_police_arrest", briefSituation)
  }

  @Test
  fun `top bar language toggle switches UI between English and Hindi and persists choice`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    LanguagePreferences.reset(context)
    val repo = LegalRepository()

    val hindiCtx = LanguagePreferences.localizedContext(context, AppLanguage.HINDI)

    composeTestRule.setContent {
      val lang = LanguagePreferences.languageFlow(context).collectAsState().value
      ProvideAppLanguage(lang) {
        MyApplicationTheme {
          androidx.compose.foundation.layout.Column {
            AppTopBar(
              userProfile = repo.userProfile.value,
              onProfileClick = {},
              onToggleLanguageClick = { LanguagePreferences.toggleLanguage(context) }
            )
            AppBottomBar(
              currentTab = AppTab.HOME,
              onTabSelected = {}
            )
          }
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("top_bar_language_toggle_button").assertIsDisplayed()
    composeTestRule.onNodeWithContentDescription("Switch language to Hindi").assertIsDisplayed()
    composeTestRule.onNodeWithText("Ms. Attorney").assertIsDisplayed()
    composeTestRule.onNodeWithText("Play").assertIsDisplayed()

    composeTestRule.onNodeWithTag("top_bar_language_toggle_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithContentDescription(hindiCtx.getString(R.string.top_bar_switch_to_english)).assertIsDisplayed()
    composeTestRule.onNodeWithText("Ms. Attorney").assertIsDisplayed()
    composeTestRule.onNodeWithText("खेलें").assertIsDisplayed()
    assertEquals(AppLanguage.HINDI, LanguagePreferences.readLanguage(context))

    composeTestRule.onNodeWithTag("top_bar_language_toggle_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(AppLanguage.ENGLISH, LanguagePreferences.readLanguage(context))
    composeTestRule.onNodeWithText("Play").assertIsDisplayed()
    composeTestRule.onNodeWithText("Ms. Attorney").assertIsDisplayed()
  }
}
