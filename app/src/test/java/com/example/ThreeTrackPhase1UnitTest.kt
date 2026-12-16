package com.example

import com.example.auth.OnboardingRole
import com.example.data.datasource.KnowYourLawSeed
import com.example.data.datasource.LegalDataSeed
import com.example.data.datasource.LessonBriefsSeed
import com.example.data.datasource.content.chambersReadingLawBriefs
import com.example.data.datasource.content.chambersReadingLawQuestions
import com.example.data.datasource.content.chambersUnit1ExpansionBriefs
import com.example.data.datasource.content.chambersUnit1ExpansionQuestions
import com.example.data.datasource.content.chambersUnit2ExpansionBriefs
import com.example.data.datasource.content.chambersUnit2ExpansionQuestions
import com.example.data.datasource.content.chambersUnit3ExpansionBriefs
import com.example.data.datasource.content.chambersUnit3ExpansionQuestions
import com.example.data.datasource.content.kylContractsBriefs
import com.example.data.datasource.content.kylContractsQuestions
import com.example.data.datasource.content.kylProcedureBriefs
import com.example.data.datasource.content.kylProcedureQuestions
import com.example.data.datasource.content.kylPropertyBriefs
import com.example.data.datasource.content.kylPropertyQuestions
import com.example.data.local.UrlSecurityValidator
import com.example.data.model.Difficulty
import com.example.data.model.LegalCategory
import com.example.data.model.LegalLearningUnit
import com.example.data.model.LegalQuestion
import com.example.data.model.LessonNode
import com.example.data.model.PathTrack
import com.example.data.model.SocialPlatform
import com.example.data.repository.LegalRepository
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.LegalViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreeTrackPhase1UnitTest {

  private val isoDateRegex = Regex("""\d{4}-\d{2}-\d{2}""")

  @Test
  fun `all questions have unique ids, 4 options, valid answer index, source, and verifiedDate`() {
    val questions = LegalDataSeed.questions
    assertTrue("Questions list should include both Chambers and Know Your Law", questions.size >= 115)

    val uniqueIds = questions.map { it.id }.toSet()
    assertEquals("All question IDs must be unique", questions.size, uniqueIds.size)

    questions.forEach { q ->
      assertEquals("Question ${q.id} must have 4 options", 4, q.options.size)
      assertTrue(
        "Question ${q.id} answer index out of bounds",
        q.correctAnswerIndex in q.options.indices
      )
      assertTrue("Question ${q.id} explanation blank", q.explanation.isNotBlank())
      assertTrue("Question ${q.id} legalSource blank", q.legalSource.isNotBlank())
      assertTrue(
        "Question ${q.id} invalid verifiedDate '${q.verifiedDate}'",
        isoDateRegex.matches(q.verifiedDate)
      )
    }
  }

  @Test
  fun `know your law units verify structure and log lessons with fewer than 5 questions`() {
    assertEquals(6, KnowYourLawSeed.units.size)
    val kylLessons = KnowYourLawSeed.units.flatMap { it.lessons }
    assertEquals(25, kylLessons.size)
    assertEquals(kylLessons.size, kylLessons.map { it.id }.toSet().size)

    KnowYourLawSeed.units.forEach { unit ->
      assertFalse("First node of unit ${unit.unitNumber} must start unlocked", unit.lessons.first().isLocked)
    }

    kylLessons.forEach { lesson ->
      val tag = lesson.topicTag
      assertEquals("Lesson ${lesson.id} topicTag must equal its id", lesson.id, tag)
      val matched = LegalDataSeed.questions.filter {
        it.category == lesson.category && it.topicTag == tag
      }
      if (matched.size < 5) {
        println("[Integrity Log] Know Your Law lesson '${lesson.id}' (${lesson.title}) has ${matched.size} (< 5) questions")
      } else {
        val brief = LessonBriefsSeed.getBrief(lesson.id)
        assertNotNull("Missing LessonBrief for ${lesson.id}", brief)
        assertTrue("Brief ${lesson.id} must have >= 1 source", brief!!.sources.isNotEmpty())
        assertTrue(
          "Brief ${lesson.id} invalid verifiedDate '${brief.verifiedDate}'",
          isoDateRegex.matches(brief.verifiedDate)
        )
        brief.sources.forEach { src ->
          assertTrue("Source label blank in ${lesson.id}", src.label.isNotBlank())
          assertTrue("Source reference blank in ${lesson.id}", src.reference.isNotBlank())
          src.url?.let { url ->
            assertNotNull(
              "Source URL '$url' in ${lesson.id} must pass allow-list validation",
              UrlSecurityValidator.validateOfficialSourceUrl(url)
            )
          }
        }
        if (lesson.id.startsWith("kyl_u2_")) {
          assertFalse("Unit 2 lesson ${lesson.id} must have docPeek", brief.docPeek.isNullOrBlank())
        }
      }
    }
  }

  @Test
  fun `chambers units verify structure and log lessons with fewer than 5 questions`() {
    val chambersUnits = LegalDataSeed.defaultLearningUnits.filter { it.track == PathTrack.CHAMBERS }
    assertEquals(4, chambersUnits.size)
    val chambersLessons = chambersUnits.flatMap { it.lessons }
    assertEquals(23, chambersLessons.size)
    assertEquals(chambersLessons.size, chambersLessons.map { it.id }.toSet().size)

    chambersUnits.forEach { unit ->
      assertFalse("First node of Chambers unit ${unit.unitNumber} must start unlocked", unit.lessons.first().isLocked)
    }

    chambersLessons.forEach { lesson ->
      val matched = LegalDataSeed.questions.filter {
        it.category == lesson.category && it.topicTag == lesson.topicTag
      }
      if (matched.size < 5) {
        println("[Integrity Log] Chambers lesson '${lesson.id}' (${lesson.title}) has ${matched.size} (< 5) questions")
      } else {
        val brief = LessonBriefsSeed.getBrief(lesson.id)
        assertNotNull("Missing Chambers LessonBrief for ${lesson.id}", brief)
        assertTrue("Chambers brief ${lesson.id} needs >= 1 source", brief!!.sources.isNotEmpty())
        assertTrue(isoDateRegex.matches(brief.verifiedDate))
        brief.sources.forEach { src ->
          src.url?.let { url ->
            assertNotNull(
              "Chambers URL '$url' must pass allow-list validation",
              UrlSecurityValidator.validateOfficialSourceUrl(url)
            )
          }
        }
      }
    }
  }

  @Test
  fun `completeLessonNode scopes progression strictly within each track and keeps 1st unit node unlocked`() {
    val repo = LegalRepository()
    val initialUnits = repo.learningUnits.value

    val initialKylUnits = initialUnits.filter { it.track == PathTrack.KNOW_YOUR_LAW }
    val initialChambersUnits = initialUnits.filter { it.track == PathTrack.CHAMBERS }

    // First node of every unit in gated tracks starts unlocked
    (initialKylUnits + initialChambersUnits).forEach { unit ->
      assertFalse(
        "First node of ${unit.unitNumber} must start unlocked",
        unit.lessons.first().isLocked
      )
    }
    assertEquals(
      "Exactly 1 active node in KYL",
      1,
      initialKylUnits.flatMap { it.lessons }.count { it.isCurrentActive }
    )
    assertEquals(
      "Exactly 1 active node in Chambers",
      1,
      initialChambersUnits.flatMap { it.lessons }.count { it.isCurrentActive }
    )

    // Complete first KYL node -> unlocks kyl_u1_l2, leaves Chambers unchanged
    val chambersActiveBefore = initialChambersUnits.flatMap { it.lessons }.first { it.isCurrentActive }.id
    repo.completeLessonNode("kyl_u1_l1")

    val afterKylUnits = repo.learningUnits.value.filter { it.track == PathTrack.KNOW_YOUR_LAW }
    val afterChambersUnits = repo.learningUnits.value.filter { it.track == PathTrack.CHAMBERS }

    val kylL1 = afterKylUnits.flatMap { it.lessons }.first { it.id == "kyl_u1_l1" }
    val kylL2 = afterKylUnits.flatMap { it.lessons }.first { it.id == "kyl_u1_l2" }
    assertTrue(kylL1.isCompleted)
    assertFalse(kylL2.isLocked)
    assertTrue(kylL2.isCurrentActive)
    assertEquals(1, afterKylUnits.flatMap { it.lessons }.count { it.isCurrentActive })

    val chambersActiveAfter = afterChambersUnits.flatMap { it.lessons }.first { it.isCurrentActive }.id
    assertEquals("Chambers active node must stay unaffected", chambersActiveBefore, chambersActiveAfter)
    assertFalse(afterChambersUnits.flatMap { it.lessons }.first { it.id == "u1_l1" }.isCompleted)
  }

  @Test
  fun `docket normalization keeps all docket nodes open and never sets active bubble`() {
    val repo = LegalRepository()
    val docketUnit = LegalLearningUnit(
      unitNumber = 99,
      title = "December 2026 Edition",
      description = "Law in the News",
      bannerEmoji = "📰",
      themeColor = 0xFF0B1F3A,
      track = PathTrack.DOCKET,
      lessons = listOf(
        LessonNode(
          id = "docket_item_1",
          title = "Item 1",
          subtitle = "Official briefing",
          iconEmoji = "📰",
          category = LegalCategory.DEVELOPMENTS,
          isLocked = true,
          isCurrentActive = true
        ),
        LessonNode(
          id = "docket_item_2",
          title = "Item 2",
          subtitle = "Official briefing",
          iconEmoji = "⚖️",
          category = LegalCategory.DEVELOPMENTS,
          isLocked = true,
          isCurrentActive = false
        )
      )
    )
    repo.restoreFromDatabase(
      profile = repo.userProfile.value,
      attempted = 0,
      correct = 0,
      completedIds = emptySet(),
      habits = repo.habits.value,
      mistakes = emptyList(),
      activities = repo.dailyActivities.value,
      categoryStats = emptyMap(),
      achievements = repo.achievements.value,
      quests = repo.dailyQuests.value,
      units = repo.learningUnits.value + docketUnit,
      challenges = repo.challenges.value
    )

    val restoredDocket = repo.learningUnits.value.first { it.unitNumber == 99 }
    assertTrue(restoredDocket.lessons.all { !it.isLocked && !it.isCurrentActive })

    repo.completeLessonNode("docket_item_1")
    val afterComplete = repo.learningUnits.value.first { it.unitNumber == 99 }
    assertTrue(afterComplete.lessons.first { it.id == "docket_item_1" }.isCompleted)
    assertTrue(afterComplete.lessons.all { !it.isLocked && !it.isCurrentActive })
  }

  @Test
  fun `role gating hides Chambers for OTHER or null and reveals for law roles or settings toggle`() {
    val vm = LegalViewModel()

    vm.setRoleGatingForTest(role = OnboardingRole.OTHER, showChambers = false)
    assertFalse(vm.canSeeChambers.value)
    assertEquals(PathTrack.KNOW_YOUR_LAW, vm.selectedTrack.value)
    vm.selectTrack(PathTrack.CHAMBERS)
    assertEquals("Clamped to KYL when unauthorized", PathTrack.KNOW_YOUR_LAW, vm.selectedTrack.value)

    vm.setRoleGatingForTest(role = null, showChambers = false)
    assertFalse(vm.canSeeChambers.value)
    assertEquals(PathTrack.KNOW_YOUR_LAW, vm.selectedTrack.value)

    vm.setRoleGatingForTest(role = OnboardingRole.LAW_STUDENT, showChambers = false)
    assertTrue(vm.canSeeChambers.value)
    assertEquals(PathTrack.CHAMBERS, vm.selectedTrack.value)

    vm.setRoleGatingForTest(role = OnboardingRole.JUNIOR_ADVOCATE, showChambers = false)
    assertTrue(vm.canSeeChambers.value)
    assertEquals(PathTrack.CHAMBERS, vm.selectedTrack.value)

    // Toggle override for OTHER user + fallback when turned back off
    vm.setRoleGatingForTest(role = OnboardingRole.OTHER, showChambers = false)
    vm.setShowProfessionalChambers(true)
    assertTrue(vm.canSeeChambers.value)
    vm.selectTrack(PathTrack.CHAMBERS)
    assertEquals(PathTrack.CHAMBERS, vm.selectedTrack.value)
    vm.setShowProfessionalChambers(false)
    assertFalse(vm.canSeeChambers.value)
    assertEquals(PathTrack.KNOW_YOUR_LAW, vm.selectedTrack.value)
  }

  @Test
  fun `url validator accepts official https domains only and keeps social handle rules intact`() {
    assertNotNull(UrlSecurityValidator.validateOfficialSourceUrl("https://www.indiacode.nic.in/"))
    assertNotNull(UrlSecurityValidator.validateOfficialSourceUrl("https://egazette.gov.in/"))
    assertNotNull(UrlSecurityValidator.validateOfficialSourceUrl("https://www.sci.gov.in/"))
    assertNotNull(UrlSecurityValidator.validateOfficialSourceUrl("https://legislative.gov.in/"))
    assertNotNull(UrlSecurityValidator.validateOfficialSourceUrl("https://www.meity.gov.in/"))
    assertNotNull(UrlSecurityValidator.validateOfficialSourceUrl("https://prsindia.org/"))
    assertNotNull(UrlSecurityValidator.validateOfficialSourceUrl("https://indiankanoon.org/"))

    assertNull(UrlSecurityValidator.validateOfficialSourceUrl("http://indiacode.nic.in/"))
    assertNull(UrlSecurityValidator.validateOfficialSourceUrl("https://untrusted.example.com/"))
    assertNull(UrlSecurityValidator.validateOfficialSourceUrl("https://user@sci.gov.in/"))
    assertNull(UrlSecurityValidator.validateOfficialSourceUrl("javascript:alert(1)"))
    assertNull(UrlSecurityValidator.validateOfficialSourceUrl("https://sci.gov.in/ bad"))

    // Social rules remain strict
    assertEquals(
      "https://www.linkedin.com/in/adv_shailja",
      UrlSecurityValidator.resolveSafeSocialProfileUrl(SocialPlatform.LINKEDIN, "@adv_shailja")
    )
    assertNull(
      UrlSecurityValidator.resolveSafeSocialProfileUrl(
        SocialPlatform.LINKEDIN,
        "http://linkedin.com/in/adv"
      )
    )
  }

  @Test
  fun `starting kyl_u2_l3 filters by topicTag and finishing launches Spot the Risk`() {
    val repo = LegalRepository()
    val vm = LegalViewModel(repo)
    val node = repo.learningUnits.value
      .flatMap { it.lessons }
      .first { it.id == "kyl_u2_l3" }

    vm.openLessonNode(node)
    assertNotNull("Brief sheet should open before quiz", vm.activeLessonBrief.value)

    vm.startLessonNode(node)
    assertNull("Brief sheet should dismiss on start", vm.activeLessonBrief.value)
    assertEquals(AppTab.LEARN, vm.currentTab.value)
    assertEquals(5, vm.quizState.value.questions.size)
    assertTrue(vm.quizState.value.questions.all { it.topicTag == "kyl_u2_l3" })

    repeat(5) { idx ->
      vm.selectOption(vm.quizState.value.currentQuestion!!.correctAnswerIndex)
      vm.submitAnswer()
      vm.nextQuestion()
      if (idx < 4) {
        assertEquals(AppTab.LEARN, vm.currentTab.value)
      }
    }

    assertEquals(AppTab.SPOT_THE_RISK, vm.currentTab.value)
    assertEquals(5, vm.spotTheRiskState.value.drills.size)
  }

  @Test
  fun `phase 2 content slots start empty and empty lessons are skipped in unlock chain`() {
    assertTrue(kylContractsQuestions.isEmpty())
    assertTrue(kylContractsBriefs.isEmpty())
    assertTrue(kylPropertyQuestions.isEmpty())
    assertTrue(kylPropertyBriefs.isEmpty())
    assertTrue(kylProcedureQuestions.isEmpty())
    assertTrue(kylProcedureBriefs.isEmpty())
    assertTrue(chambersUnit1ExpansionQuestions.isEmpty())
    assertTrue(chambersUnit1ExpansionBriefs.isEmpty())
    assertTrue(chambersUnit2ExpansionQuestions.isEmpty())
    assertTrue(chambersUnit2ExpansionBriefs.isEmpty())
    assertTrue(chambersUnit3ExpansionQuestions.isEmpty())
    assertTrue(chambersUnit3ExpansionBriefs.isEmpty())
    assertTrue(chambersReadingLawQuestions.isEmpty())
    assertTrue(chambersReadingLawBriefs.isEmpty())

    val l1 = LessonNode(
      id = "t_u1_l1",
      title = "Playable 1",
      subtitle = "Has question",
      iconEmoji = "⚖️",
      category = LegalCategory.CONSTITUTION,
      topicTag = "t_u1_l1",
      isLocked = false
    )
    val l2Empty = LessonNode(
      id = "t_u1_l2",
      title = "Empty 2",
      subtitle = "Coming soon",
      iconEmoji = "📜",
      category = LegalCategory.CONSTITUTION,
      topicTag = "t_u1_l2",
      isLocked = true
    )
    val l3Empty = LessonNode(
      id = "t_u1_l3",
      title = "Empty 3",
      subtitle = "Coming soon",
      iconEmoji = "📖",
      category = LegalCategory.CONSTITUTION,
      topicTag = "t_u1_l3",
      isLocked = true
    )
    val l4Playable = LessonNode(
      id = "t_u1_l4",
      title = "Playable 4",
      subtitle = "After empty lessons",
      iconEmoji = "🏛️",
      category = LegalCategory.CONSTITUTION,
      topicTag = "t_u1_l4",
      isLocked = true
    )
    val u2EmptyOnly = LessonNode(
      id = "t_u2_l1",
      title = "Empty Unit Lesson",
      subtitle = "Hidden unit",
      iconEmoji = "🔒",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "t_u2_l1",
      isLocked = false
    )
    val u3PlayableAfterEmptyUnit = LessonNode(
      id = "t_u3_l1",
      title = "Unit 3 Playable",
      subtitle = "Unlocks across empty gap",
      iconEmoji = "💡",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "t_u3_l1",
      isLocked = true
    )

    val testUnits = listOf(
      LegalLearningUnit(
        unitNumber = 1,
        title = "Unit 1",
        description = "Mixed",
        bannerEmoji = "⚖️",
        themeColor = 0xFF0B1F3A,
        track = PathTrack.CHAMBERS,
        lessons = listOf(l1, l2Empty, l3Empty, l4Playable)
      ),
      LegalLearningUnit(
        unitNumber = 2,
        title = "Unit 2 (Empty)",
        description = "Zero questions",
        bannerEmoji = "📭",
        themeColor = 0xFF1A3A66,
        track = PathTrack.CHAMBERS,
        lessons = listOf(u2EmptyOnly)
      ),
      LegalLearningUnit(
        unitNumber = 3,
        title = "Unit 3",
        description = "Playable",
        bannerEmoji = "📜",
        themeColor = 0xFF735612,
        track = PathTrack.CHAMBERS,
        lessons = listOf(u3PlayableAfterEmptyUnit)
      )
    )
    val testQuestions = listOf(
      LegalQuestion(
        id = "tq_1",
        category = LegalCategory.CONSTITUTION,
        topicTag = "t_u1_l1",
        questionText = "Q1?",
        options = listOf("A", "B", "C", "D"),
        correctAnswerIndex = 0,
        explanation = "Exp",
        legalSource = "Source",
        difficulty = Difficulty.EASY
      ),
      LegalQuestion(
        id = "tq_4",
        category = LegalCategory.CONSTITUTION,
        topicTag = "t_u1_l4",
        questionText = "Q4?",
        options = listOf("A", "B", "C", "D"),
        correctAnswerIndex = 0,
        explanation = "Exp",
        legalSource = "Source",
        difficulty = Difficulty.EASY
      ),
      LegalQuestion(
        id = "tq_u3",
        category = LegalCategory.CONTRACT_LAW,
        topicTag = "t_u3_l1",
        questionText = "Q3?",
        options = listOf("A", "B", "C", "D"),
        correctAnswerIndex = 0,
        explanation = "Exp",
        legalSource = "Source",
        difficulty = Difficulty.EASY
      )
    )

    val repo = LegalRepository(initialQuestions = testQuestions, defaultUnits = testUnits)
    val vm = LegalViewModel(repo)

    assertEquals(setOf("t_u1_l1", "t_u1_l4", "t_u3_l1"), repo.playableLessonIds.value)

    // Initially t_u1_l1 is active; empty nodes are never active
    val initialLessons = repo.learningUnits.value.flatMap { it.lessons }
    assertTrue(initialLessons.first { it.id == "t_u1_l1" }.isCurrentActive)
    assertFalse(initialLessons.first { it.id == "t_u1_l2" }.isCurrentActive)
    assertFalse(initialLessons.first { it.id == "t_u1_l3" }.isCurrentActive)
    assertTrue(initialLessons.first { it.id == "t_u1_l4" }.isLocked)

    // Completing t_u1_l1 skips empty t_u1_l2 and t_u1_l3 and unlocks/activates t_u1_l4
    repo.completeLessonNode("t_u1_l1")
    val afterL1 = repo.learningUnits.value.flatMap { it.lessons }
    assertTrue(afterL1.first { it.id == "t_u1_l1" }.isCompleted)
    assertFalse(afterL1.first { it.id == "t_u1_l2" }.isCurrentActive)
    assertFalse(afterL1.first { it.id == "t_u1_l3" }.isCurrentActive)
    assertFalse(afterL1.first { it.id == "t_u1_l4" }.isLocked)
    assertTrue(afterL1.first { it.id == "t_u1_l4" }.isCurrentActive)

    // Completing t_u1_l4 skips empty Unit 2 (t_u2_l1) and activates Unit 3 (t_u3_l1)
    repo.completeLessonNode("t_u1_l4")
    val afterL4 = repo.learningUnits.value.flatMap { it.lessons }
    assertFalse(afterL4.first { it.id == "t_u2_l1" }.isCurrentActive)
    assertTrue(afterL4.first { it.id == "t_u3_l1" }.isCurrentActive)
    assertFalse(afterL4.first { it.id == "t_u3_l1" }.isLocked)

    // Empty lessons are never startable as an empty quiz and open Coming Soon state instead
    vm.openLessonNode(l2Empty)
    assertEquals(AppTab.HOME, vm.currentTab.value)
    assertNull(vm.activeLessonBrief.value)
    assertEquals(l2Empty.id, vm.comingSoonLesson.value?.id)

    vm.dismissComingSoonLesson()
    vm.startLessonNode(l2Empty)
    assertEquals(AppTab.HOME, vm.currentTab.value)
    assertEquals(l2Empty.id, vm.comingSoonLesson.value?.id)

    // Empty repository edge case never crashes
    val emptyRepo = LegalRepository(initialQuestions = emptyList(), defaultUnits = emptyList())
    assertTrue(emptyRepo.learningUnits.value.isEmpty())
    assertTrue(emptyRepo.playableLessonIds.value.isEmpty())
  }
}
