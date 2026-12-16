package com.example

import com.example.auth.OnboardingRole
import com.example.data.model.LevelCurve
import com.example.data.model.ProfileFormValidator
import com.example.data.model.UserProfile
import com.example.data.repository.LegalRepository
import com.example.ui.viewmodel.LegalViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileUpgradeUnitTest {

  @Test
  fun `LevelCurve matches LegalRepository thresholds and reports exact progress across levels`() {
    val checkPoints = listOf(0, 1, 50, 99, 100, 101, 249, 250, 449, 450, 699, 700, 999, 1000, 1500, 5000)

    checkPoints.forEach { xp ->
      val repo = LegalRepository().apply { addPoints(xp) }
      val actualXp = repo.userProfile.value.totalPoints
      assertEquals(
        "Repository userProfile.level must match LevelCurve.levelFor at $actualXp XP (seed $xp)",
        LevelCurve.levelFor(actualXp),
        repo.userProfile.value.level
      )
    }

    assertEquals(1, LevelCurve.levelFor(0))
    assertEquals(1, LevelCurve.levelFor(99))
    assertEquals(2, LevelCurve.levelFor(100))
    assertEquals(2, LevelCurve.levelFor(249))
    assertEquals(3, LevelCurve.levelFor(250))
    assertEquals(4, LevelCurve.levelFor(450))
    assertEquals(5, LevelCurve.levelFor(700))
    assertEquals(6, LevelCurve.levelFor(1000))
    assertEquals(6, LevelCurve.levelFor(5000))

    assertFalse(LevelCurve.isMax(999))
    assertTrue(LevelCurve.isMax(1000))
    assertTrue(LevelCurve.isMax(2500))

    assertEquals(100, LevelCurve.xpToNext(0))
    assertEquals(1, LevelCurve.xpToNext(99))
    assertEquals(150, LevelCurve.xpToNext(100))
    assertEquals(0, LevelCurve.xpToNext(1000))

    assertEquals(0, LevelCurve.xpIntoLevel(100))
    assertEquals(150, LevelCurve.xpForLevel(100))
    assertEquals(0.5f, LevelCurve.progress(50), 0.001f)
    assertEquals(0.5f, LevelCurve.progress(175), 0.001f)
    assertEquals(1f, LevelCurve.progress(1000), 0.001f)

    assertEquals(150, UserProfile(totalPoints = 100).pointsToNextLevel)
    assertEquals(0, UserProfile(totalPoints = 1000).pointsToNextLevel)
  }

  @Test
  fun `ProfileFormValidator validates inputs enforces limits and preserves legacy goals`() {
    assertNotNull(ProfileFormValidator.validateDisplayName(""))
    assertNotNull(ProfileFormValidator.validateDisplayName("A"))
    assertNull(ProfileFormValidator.validateDisplayName("Ad"))
    assertNull(ProfileFormValidator.validateDisplayName("A".repeat(40)))
    assertNotNull(ProfileFormValidator.validateDisplayName("A".repeat(41)))

    assertNull(ProfileFormValidator.validateBio(""))
    assertNull(ProfileFormValidator.validateBio("A".repeat(140)))
    assertNotNull(ProfileFormValidator.validateBio("A".repeat(141)))

    assertNull(ProfileFormValidator.validateTopics(listOf("1", "2", "3", "4", "5")))
    assertNotNull(ProfileFormValidator.validateTopics(listOf("1", "2", "3", "4", "5", "6")))

    // Social disabled ignores gamer tag validation
    assertNull(ProfileFormValidator.validateGamerTag("", isSocialEnabled = false))
    assertNotNull(ProfileFormValidator.validateGamerTag("", isSocialEnabled = true))
    assertNull(ProfileFormValidator.validateGamerTag("@advocate", isSocialEnabled = true))

    val everydayGoals = ProfileFormValidator.goalOptionsForRole(OnboardingRole.OTHER, "Understand my everyday rights")
    assertEquals(ProfileFormValidator.everydayGoals, everydayGoals.map { it.label })
    assertTrue(everydayGoals.none { it.isCurrentLegacy })

    val lawGoals = ProfileFormValidator.goalOptionsForRole(OnboardingRole.LAW_STUDENT, "Judicial Services Exam (PCS-J)")
    assertEquals(ProfileFormValidator.lawRoleGoals, lawGoals.map { it.label })
    assertTrue(lawGoals.none { it.isCurrentLegacy })

    val everydayWithLegacyGoal = ProfileFormValidator.goalOptionsForRole(
      OnboardingRole.OTHER,
      "Judicial Services Exam (PCS-J)"
    )
    assertEquals("Judicial Services Exam (PCS-J)", everydayWithLegacyGoal.first().label)
    assertTrue(everydayWithLegacyGoal.first().isCurrentLegacy)

    assertFalse(
      ProfileFormValidator.hasChanges(
        initialDisplayName = "Adv. Meera",
        initialBio = "Learning law",
        initialGoal = "Understand my everyday rights",
        initialTopics = listOf("Everyday Rights"),
        initialAvatarEmoji = "⚖️",
        initialAvatarUri = "",
        initialGamerTag = "@meera",
        currentDisplayName = " Adv. Meera ",
        currentBio = "Learning law",
        currentGoal = "Understand my everyday rights",
        currentTopics = listOf("Everyday Rights"),
        currentAvatarEmoji = "⚖️",
        currentAvatarUri = "",
        currentGamerTag = "@changed",
        isSocialEnabled = false
      )
    )

    assertTrue(
      ProfileFormValidator.hasChanges(
        initialDisplayName = "Adv. Meera",
        initialBio = "Learning law",
        initialGoal = "Understand my everyday rights",
        initialTopics = listOf("Everyday Rights"),
        initialAvatarEmoji = "⚖️",
        initialAvatarUri = "",
        initialGamerTag = "@meera",
        currentDisplayName = "Adv. Meera",
        currentBio = "Updated bio",
        currentGoal = "Understand my everyday rights",
        currentTopics = listOf("Everyday Rights"),
        currentAvatarEmoji = "⚖️",
        currentAvatarUri = "",
        currentGamerTag = "@meera",
        isSocialEnabled = false
      )
    )
  }

  @Test
  fun `resolveAvatarPickerStrategy picks Photo Picker when available and falls back to GetContent`() {
    assertEquals(
      com.example.ui.components.AvatarPickerStrategy.SYSTEM_PHOTO_PICKER,
      com.example.ui.components.resolveAvatarPickerStrategy(isPhotoPickerAvailable = true)
    )
    assertEquals(
      com.example.ui.components.AvatarPickerStrategy.LEGACY_GET_CONTENT,
      com.example.ui.components.resolveAvatarPickerStrategy(isPhotoPickerAvailable = false)
    )
  }

  @Test
  fun `LegalRepository and LegalViewModel reject content uris return false and update unified profile`() {
    val repo = LegalRepository()
    assertTrue(repo.updateAvatarUri("/data/user/0/com.example/files/avatars/u1/avatar_100.jpg"))
    assertEquals("/data/user/0/com.example/files/avatars/u1/avatar_100.jpg", repo.userProfile.value.avatarUri)

    assertFalse(repo.updateAvatarUri("content://media/picker/12345"))
    assertFalse(repo.updateAvatarUri("https://example.com/avatar.jpg"))
    assertEquals("/data/user/0/com.example/files/avatars/u1/avatar_100.jpg", repo.userProfile.value.avatarUri)

    val vm = LegalViewModel(repo)
    assertFalse(vm.updateAvatarUri("content://media/picker/999"))
    assertEquals("/data/user/0/com.example/files/avatars/u1/avatar_100.jpg", vm.userProfile.value.avatarUri)

    vm.openEditProfile()
    assertTrue(vm.showEditProfileScreen.value)

    val result = vm.saveUnifiedProfile(
      displayName = "Adv. Priya",
      bio = "Criminal procedure & constitutional rights",
      goal = "Understand my everyday rights",
      topics = listOf("Everyday Rights", "Cyber & Digital Safety"),
      avatarEmoji = "📚",
      avatarUri = "content://media/external/images/99"
    )
    assertTrue(result.isSuccess)
    assertFalse(vm.showEditProfileScreen.value)
    assertEquals("Adv. Priya", vm.userProfile.value.displayName)
    assertEquals("📚", vm.userProfile.value.avatarEmoji)
    assertEquals("/data/user/0/com.example/files/avatars/u1/avatar_100.jpg", vm.userProfile.value.avatarUri)
    assertEquals("Criminal procedure & constitutional rights", vm.currentUserBio.value)
    assertEquals(listOf("Everyday Rights", "Cyber & Digital Safety"), vm.currentUserInterests.value)
  }
}
