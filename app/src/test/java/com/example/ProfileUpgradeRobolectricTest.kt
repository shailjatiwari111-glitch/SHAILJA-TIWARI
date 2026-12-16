package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.RectF
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyChild
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.auth.OnboardingPreferences
import com.example.auth.OnboardingRole
import com.example.data.datasource.LocalStorageManager
import com.example.data.local.AvatarCropSpec
import com.example.data.local.AvatarImageProcessor
import com.example.data.model.GamerPrivacySettings
import com.example.data.model.PathTrack
import com.example.data.repository.LegalRepository
import com.example.data.repository.SocialRepository
import com.example.ui.components.AvatarCropDialog
import com.example.ui.components.AvatarPhotoActionSheet
import com.example.ui.components.TrustAndComplianceDialog
import com.example.ui.components.UserAvatar
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.GamerProfileScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.LegalViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProfileUpgradeRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `avatar image processor handles EXIF rotation crop size limit unique names and path safety`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val filesDir = File(context.cacheDir, "avatar_proc_test_${System.nanoTime()}").apply { mkdirs() }

    val rectBitmap = Bitmap.createBitmap(240, 120, Bitmap.Config.ARGB_8888).apply {
      eraseColor(Color.rgb(20, 45, 90))
    }
    val rotated = AvatarImageProcessor.applyExifOrientation(rectBitmap, ExifInterface.ORIENTATION_ROTATE_90)
    assertEquals(120, rotated.width)
    assertEquals(240, rotated.height)

    val downsampled = AvatarImageProcessor.scaleDownToMaxDimension(
      Bitmap.createBitmap(2000, 1000, Bitmap.Config.ARGB_8888),
      maxDimension = AvatarImageProcessor.MAX_SOURCE_DIMENSION
    )
    assertEquals(1280, downsampled.width)
    assertEquals(640, downsampled.height)

    // Downsampling power-of-2 helper and unreadable missing URI failure handling
    assertEquals(4, AvatarImageProcessor.computeInSampleSize(4000, 3000, 1280))
    val missingUri = Uri.fromFile(File(filesDir, "missing_photo.jpg"))
    assertTrue(AvatarImageProcessor.loadDownsampledSource(context, missingUri).isFailure)

    // Crop and save first avatar
    val firstSave = AvatarImageProcessor.cropAndSaveAvatar(
      filesDir = filesDir,
      ownerUid = "user_alpha",
      source = rotated,
      crop = AvatarCropSpec(scale = 1.5f, rotationDegrees = 90),
      nowMs = 1_000L
    )
    assertTrue(firstSave.isSuccess)
    val firstFile = firstSave.getOrThrow()
    assertTrue(firstFile.isFile)
    assertTrue(firstFile.length() <= AvatarImageProcessor.MAX_AVATAR_BYTES)
    assertTrue(AvatarImageProcessor.isValidStoredAvatarPath(filesDir, firstFile.absolutePath))

    val decodedFirst = android.graphics.BitmapFactory.decodeFile(firstFile.absolutePath)
    assertEquals(AvatarImageProcessor.OUTPUT_AVATAR_SIZE, decodedFirst.width)
    assertEquals(AvatarImageProcessor.OUTPUT_AVATAR_SIZE, decodedFirst.height)

    // Save source & second avatar -> old avatar_1000.jpg must be cleaned up, avatar_src.jpg preserved
    val sourceResult = AvatarImageProcessor.saveNormalizedSource(filesDir, "user_alpha", rotated)
    assertTrue(sourceResult.isSuccess)
    val secondSave = AvatarImageProcessor.cropAndSaveAvatar(
      filesDir = filesDir,
      ownerUid = "user_alpha",
      source = rotated,
      crop = AvatarCropSpec(),
      nowMs = 2_000L
    )
    assertTrue(secondSave.isSuccess)
    val secondFile = secondSave.getOrThrow()
    assertFalse("Old avatar file must be deleted on commit", firstFile.exists())
    assertTrue("New avatar file must have a unique path", secondFile.isFile)
    assertTrue("Source file should be retained for Adjust photo", sourceResult.getOrThrow().isFile)

    // Reject content://, https://, and path traversal
    assertFalse(AvatarImageProcessor.isValidStoredAvatarPath(filesDir, "content://media/picker/1"))
    assertFalse(AvatarImageProcessor.isValidStoredAvatarPath(filesDir, "https://example.com/a.jpg"))
    val escapedFile = File(filesDir, "outside.jpg").apply {
      FileOutputStream(this).use { it.write(byteArrayOf(1, 2, 3)) }
    }
    assertFalse(AvatarImageProcessor.isValidStoredAvatarPath(filesDir, escapedFile.absolutePath))

    filesDir.deleteRecursively()
  }

  @Test
  fun `edit profile screen validates name enforces 5 topic cap hides social fields and prompts discard`() {
    val repo = LegalRepository().apply { setGuestIdentity() }
    var savedDisplayName: String? = null
    var savedGoal: String? = null
    var savedTopics: List<String> = emptyList()
    var backClicks = 0

    composeTestRule.setContent {
      MyApplicationTheme {
        EditProfileScreen(
          userProfile = repo.userProfile.value,
          ownerUid = "guest_local",
          currentBio = "Curious citizen",
          currentTopics = listOf("Everyday Rights"),
          currentGamerTag = "@guest_adv",
          selectedRole = OnboardingRole.OTHER,
          isGuestSession = true,
          lastSyncedEpochMs = null,
          onBack = { backClicks++ },
          onSaveProfile = { name, _, goal, topics, _, _, _ ->
            savedDisplayName = name
            savedGoal = goal
            savedTopics = topics
          }
        )
      }
    }

    composeTestRule.waitForIdle()
    // Initial clean state: Save disabled, no gamer tag field, local photo privacy text, guest status visible
    composeTestRule.onNodeWithTag("edit_profile_save_button").assertIsNotEnabled()
    composeTestRule.onNodeWithTag("edit_profile_gamertag_input").assertDoesNotExist()
    composeTestRule.onNodeWithText("Your photo stays on this device. It is never uploaded.")
      .performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Guest: saved on this device only")
      .performScrollTo().assertIsDisplayed()

    // Short display name -> inline error & Save disabled
    composeTestRule.onNodeWithTag("edit_profile_name_input").performScrollTo().performTextClearance()
    composeTestRule.onNodeWithTag("edit_profile_name_input").performTextInput("A")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Display name must be at least 2 characters.").assertIsDisplayed()
    composeTestRule.onNodeWithTag("edit_profile_save_button").assertIsNotEnabled()

    // Pressing back while dirty opens Discard changes? dialog
    composeTestRule.onNodeWithTag("edit_profile_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Discard changes?").assertIsDisplayed()
    composeTestRule.onNodeWithTag("discard_changes_keep_button").performClick()
    assertEquals(0, backClicks)

    // Fix name, pick everyday goal, select 5 topics -> Save enabled and saves
    composeTestRule.onNodeWithTag("edit_profile_name_input").performScrollTo().performTextClearance()
    composeTestRule.onNodeWithTag("edit_profile_name_input").performTextInput("Meera Nair")
    composeTestRule.onNodeWithTag("goal_option_1").performScrollTo().performClick()
    // 1 already selected ("Everyday Rights" idx 0), select 1..4 to reach 5, then tap 5 to see limit banner
    composeTestRule.onNodeWithTag("topic_chip_1").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("topic_chip_2").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("topic_chip_3").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("topic_chip_4").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("topic_chip_5").performScrollTo().performClick()
    composeTestRule.onNodeWithText("You can pick up to 5 topics.").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("edit_profile_save_button").assertIsEnabled().performClick()
    assertEquals("Meera Nair", savedDisplayName)
    assertEquals("Understand my everyday rights", savedGoal)
    assertEquals(5, savedTopics.size)
  }

  @Test
  fun `me screen shows LevelCurve max rank and Learning mode live updates Chambers visibility`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    OnboardingPreferences.resetAll(context)
    LocalStorageManager(context).clearAllData()
    OnboardingPreferences.setSelectedRole(context, OnboardingRole.OTHER)

    val repo = LegalRepository().apply {
      addPoints(1000) // Max level 6
    }
    val socialRepo = SocialRepository()
    val vm = LegalViewModel(repo, socialRepo)
    vm.refreshRoleGating(context)
    assertFalse(vm.canSeeChambers.value)
    assertEquals(PathTrack.KNOW_YOUR_LAW, vm.selectedTrack.value)

    composeTestRule.setContent {
      val profile by vm.userProfile.collectAsState()
      val role by vm.selectedRole.collectAsState()
      val showChambers by vm.showProfessionalChambers.collectAsState()
      MyApplicationTheme {
        GamerProfileScreen(
          userProfile = profile,
          gamerTag = "@adv",
          bio = "Learning constitutional rights",
          interests = listOf("Everyday Rights"),
          achievements = vm.achievements.value,
          connectedAccounts = emptyList(),
          privacySettings = vm.privacySettings.value,
          onOpenEditProfile = {},
          onOpenSocialConnect = {},
          onOpenNotifications = {},
          onOpenTrustCompliance = {},
          onShareAchievement = { _, _, _, _ -> },
          onUpdateVisibility = {},
          onToggleOnline = {},
          onToggleAllowChallenges = {},
          selectedRole = role,
          onSelectRole = { newRole -> vm.setSelectedRole(context, newRole) },
          showChambersTrack = showChambers,
          onToggleShowChambersTrack = { enabled -> vm.setShowProfessionalChambers(enabled) }
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNode(
      hasTestTag("me_learner_type_chip") and hasAnyChild(hasText("Everyday learner"))
    ).assertIsDisplayed()
    composeTestRule.onNodeWithText("Max rank reached").performScrollTo().assertIsDisplayed()

    // Switch live to Law student -> auto-enables Chambers & switches track immediately
    composeTestRule.onNodeWithTag("learning_mode_law_student").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.canSeeChambers.value)
    assertEquals(OnboardingRole.LAW_STUDENT, vm.selectedRole.value)
    assertEquals(PathTrack.CHAMBERS, vm.selectedTrack.value)
    assertTrue(vm.showProfessionalChambers.value)

    // Switch back to Everyday learner -> manual toggle starts false, so Chambers hides again
    composeTestRule.onNodeWithTag("learning_mode_everyday").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertFalse(vm.canSeeChambers.value)
    assertEquals(OnboardingRole.OTHER, vm.selectedRole.value)
    assertEquals(PathTrack.KNOW_YOUR_LAW, vm.selectedTrack.value)

    // Turn on manual toggle in Everyday mode -> preserved across Law student -> Everyday round-trip
    composeTestRule.onNodeWithTag("toggle_chambers_track").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.canSeeChambers.value)
    composeTestRule.onNodeWithTag("learning_mode_law_student").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.canSeeChambers.value)
    composeTestRule.onNodeWithTag("learning_mode_everyday").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue("Manual Everyday toggle must remain enabled", vm.canSeeChambers.value)
  }

  @Test
  fun `UserAvatar falls back cleanly on missing file`() {
    composeTestRule.setContent {
      MyApplicationTheme {
        UserAvatar(
          displayName = "Adv. Shailja",
          avatarUri = "/nonexistent/path/avatar_missing.jpg",
          avatarEmoji = "⚖️"
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithContentDescription("Profile photo of Adv. Shailja").assertIsDisplayed()
    composeTestRule.onNodeWithText("⚖️").assertIsDisplayed()
  }

  @Test
  fun `TrustAndComplianceDialog discloses local-only photo privacy policy`() {
    composeTestRule.setContent {
      MyApplicationTheme {
        TrustAndComplianceDialog(
          isVisible = true,
          onDismiss = {},
          onResetAndDeleteData = {},
          onExportDataJson = {},
          userDisplayName = "Adv. Shailja"
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText(
      "Your photo stays on this device. It is never uploaded.",
      substring = true
    )
      .performScrollTo()
      .assertIsDisplayed()
  }

  @Test
  fun `buildCropMatrix normalizes identically between stage preview and 512 save across aspect ratios and EXIF rotations`() {
    val landscape = Bitmap.createBitmap(400, 300, Bitmap.Config.ARGB_8888)
    val exifRotatedPortrait = AvatarImageProcessor.applyExifOrientation(
      landscape,
      ExifInterface.ORIENTATION_ROTATE_90
    )
    assertEquals(300, exifRotatedPortrait.width)
    assertEquals(400, exifRotatedPortrait.height)

    val dimensions = listOf(
      4000 to 3000,
      3000 to 4000,
      1000 to 1000,
      exifRotatedPortrait.width * 10 to exifRotatedPortrait.height * 10
    )
    val stageSizes = listOf(720, 935, 1080)
    val specs = listOf(
      AvatarCropSpec(scale = 1f, offsetXFraction = 0f, offsetYFraction = 0f),
      AvatarCropSpec(scale = 1.75f, offsetXFraction = -0.25f, offsetYFraction = 0.18f),
      AvatarCropSpec(scale = 3.2f, offsetXFraction = 0.6f, offsetYFraction = -0.45f),
      AvatarCropSpec(scale = 5f, offsetXFraction = 2.5f, offsetYFraction = -2.5f)
    )

    for ((rw, rh) in dimensions) {
      val srcRect = RectF(0f, 0f, rw.toFloat(), rh.toFloat())
      for (stageSize in stageSizes) {
        for (spec in specs) {
          val previewMatrix = AvatarImageProcessor.buildCropMatrix(rw, rh, stageSize, spec)
          val saveMatrix = AvatarImageProcessor.buildCropMatrix(
            rw,
            rh,
            AvatarImageProcessor.OUTPUT_AVATAR_SIZE,
            spec
          )
          val previewMapped = RectF(srcRect).also { previewMatrix.mapRect(it) }
          val saveMapped = RectF(srcRect).also { saveMatrix.mapRect(it) }

          val previewDiv = stageSize.toFloat()
          val saveDiv = AvatarImageProcessor.OUTPUT_AVATAR_SIZE.toFloat()

          assertEquals(saveMapped.left / saveDiv, previewMapped.left / previewDiv, 0.001f)
          assertEquals(saveMapped.top / saveDiv, previewMapped.top / previewDiv, 0.001f)
          assertEquals(saveMapped.right / saveDiv, previewMapped.right / previewDiv, 0.001f)
          assertEquals(saveMapped.bottom / saveDiv, previewMapped.bottom / previewDiv, 0.001f)
        }
      }
    }
  }

  @Test
  fun `cropAndSaveAvatarFromSource saves under 150KB cleans old avatar and keeps avatar_src`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val filesDir = File(context.cacheDir, "avatar_src_flow_test_${System.nanoTime()}").apply { mkdirs() }
    val ownerUid = "user_src_flow"

    val source = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888).apply {
      eraseColor(Color.rgb(34, 88, 140))
    }
    val savedSrc = AvatarImageProcessor.saveNormalizedSource(filesDir, ownerUid, source).getOrThrow()
    assertTrue(savedSrc.isFile)
    assertEquals(AvatarImageProcessor.SOURCE_FILENAME, savedSrc.name)

    val firstCrop = AvatarImageProcessor.cropAndSaveAvatarFromSource(
      filesDir = filesDir,
      ownerUid = ownerUid,
      crop = AvatarCropSpec(scale = 1.4f, offsetXFraction = 0.1f, offsetYFraction = 0f),
      nowMs = 10_000L
    ).getOrThrow()
    assertTrue(firstCrop.isFile)
    assertTrue(firstCrop.length() < AvatarImageProcessor.MAX_AVATAR_BYTES)
    val firstDecoded = android.graphics.BitmapFactory.decodeFile(firstCrop.absolutePath)
    assertEquals(512, firstDecoded.width)
    assertEquals(512, firstDecoded.height)

    val secondCrop = AvatarImageProcessor.cropAndSaveAvatarFromSource(
      filesDir = filesDir,
      ownerUid = ownerUid,
      crop = AvatarCropSpec(scale = 2.0f, rotationDegrees = 90),
      nowMs = 20_000L
    ).getOrThrow()
    assertFalse("Previous avatar file should be deleted", firstCrop.exists())
    assertTrue("New cropped avatar file should exist", secondCrop.isFile)
    assertTrue("avatar_src.jpg must remain on disk", savedSrc.isFile)

    filesDir.deleteRecursively()
  }

  @Test
  fun `AvatarPhotoActionSheet keeps Adjust photo visible disabled when no source exists and launches gallery before dismiss`() {
    val callOrder = mutableListOf<String>()
    composeTestRule.setContent {
      MyApplicationTheme {
        AvatarPhotoActionSheet(
          visible = true,
          hasEditablePhoto = false,
          hasCurrentPhoto = false,
          onDismiss = { callOrder += "dismiss" },
          onChooseFromGallery = { callOrder += "choose" },
          onAdjustPhoto = {},
          onRemovePhoto = {},
          onUseEmojiAvatar = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("photo_action_adjust_photo").assertIsDisplayed().assertIsNotEnabled()
    composeTestRule.onNodeWithText("Choose a gallery photo first").assertIsDisplayed()
    composeTestRule.onNodeWithTag("photo_action_choose_gallery").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertEquals(listOf("choose", "dismiss"), callOrder)
  }

  @Test
  fun `AvatarCropDialog reloads disk source via ownerUid and calls onMissingSource if absent`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val ownerUid = "crop_dialog_missing_test_${System.nanoTime()}"
    AvatarImageProcessor.deleteOwnerAvatars(context.filesDir, ownerUid)
    var missingTriggered = 0

    composeTestRule.setContent {
      MyApplicationTheme {
        AvatarCropDialog(
          ownerUid = ownerUid,
          onMissingSource = { missingTriggered++ },
          onDismiss = {},
          onSaveCrop = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.waitUntil(timeoutMillis = 3_000L) { missingTriggered == 1 }
    assertEquals(1, missingTriggered)
  }

  @Test
  fun `GamerProfileScreen surfaces visible error snackbar when updateAvatarUri returns false`() {
    val repo = LegalRepository()
    composeTestRule.setContent {
      MyApplicationTheme {
        GamerProfileScreen(
          userProfile = repo.userProfile.value,
          gamerTag = "@adv",
          bio = "Learning constitutional law",
          interests = listOf("Everyday Rights"),
          achievements = repo.achievements.value,
          connectedAccounts = emptyList(),
          privacySettings = GamerPrivacySettings(),
          onOpenEditProfile = {},
          onOpenSocialConnect = {},
          onOpenNotifications = {},
          onOpenTrustCompliance = {},
          onShareAchievement = { _, _, _, _ -> },
          onUpdateVisibility = {},
          onToggleOnline = {},
          onToggleAllowChallenges = {},
          onUpdateAvatarUri = { false }
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("avatar_photo_picker_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("photo_action_use_emoji").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Could not update profile photo.").assertIsDisplayed()
  }

  @Test
  fun `LegalViewModel updateAvatarUri rejects invalid or content paths and accepts valid stored paths`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = LegalViewModel(LegalRepository(), SocialRepository())
    vm.initDatabase(context)

    val outsideFile = File(context.filesDir, "outside_avatar_${System.nanoTime()}.jpg").apply {
      FileOutputStream(this).use { it.write(byteArrayOf(1, 2, 3)) }
    }
    try {
      assertFalse(vm.updateAvatarUri("content://media/picker/123"))
      assertFalse(vm.updateAvatarUri(outsideFile.absolutePath))
      assertFalse(vm.updateAvatarUri("${context.filesDir.absolutePath}/avatars/../secret.jpg"))

      val src = Bitmap.createBitmap(300, 200, Bitmap.Config.ARGB_8888)
      val validAvatar = AvatarImageProcessor.cropAndSaveAvatar(
        filesDir = context.filesDir,
        ownerUid = vm.currentUserId,
        source = src,
        crop = AvatarCropSpec(),
        nowMs = System.currentTimeMillis()
      ).getOrThrow()

      assertTrue(vm.updateAvatarUri(validAvatar.absolutePath))
      assertEquals(validAvatar.absolutePath, vm.userProfile.value.avatarUri)
      assertTrue(vm.updateAvatarUri(""))
      assertEquals("", vm.userProfile.value.avatarUri)
    } finally {
      outsideFile.delete()
      AvatarImageProcessor.deleteOwnerAvatars(context.filesDir, vm.currentUserId)
    }
  }
}
