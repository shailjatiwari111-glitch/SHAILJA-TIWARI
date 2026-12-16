package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.data.local.AvatarCropSpec
import com.example.data.local.AvatarImageProcessor
import com.example.ui.theme.AppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File

const val AVATAR_PROCESSING_TIMEOUT_MS = 20_000L
const val AVATAR_TIMEOUT_ERROR_MESSAGE = "Could not process that photo. Try another one."

enum class AvatarPickerStrategy {
  SYSTEM_PHOTO_PICKER,
  LEGACY_GET_CONTENT
}

fun resolveAvatarPickerStrategy(isPhotoPickerAvailable: Boolean): AvatarPickerStrategy {
  return if (isPhotoPickerAvailable) {
    AvatarPickerStrategy.SYSTEM_PHOTO_PICKER
  } else {
    AvatarPickerStrategy.LEGACY_GET_CONTENT
  }
}

@Stable
class AvatarPhotoFlowState internal constructor(
  private val isProcessingProvider: () -> Boolean,
  private val showActionSheetProvider: () -> Boolean,
  private val showCropProvider: () -> Boolean,
  private val hasEditablePhotoProvider: () -> Boolean,
  private val hasCurrentPhotoProvider: () -> Boolean,
  private val onOpenSheetAction: () -> Unit,
  private val onDismissSheetAction: () -> Unit,
  private val onChooseFromGalleryAction: () -> Unit,
  private val onAdjustPhotoAction: () -> Unit,
  private val onRemovePhotoAction: () -> Unit,
  private val onUseEmojiAvatarAction: () -> Unit,
  private val onDismissCropAction: () -> Unit,
  private val onMissingSourceAction: () -> Unit,
  private val onSaveCropAction: (AvatarCropSpec) -> Unit
) {
  val isProcessingPhoto: Boolean get() = isProcessingProvider()
  val showActionSheet: Boolean get() = showActionSheetProvider()
  val showCrop: Boolean get() = showCropProvider()
  val hasEditablePhoto: Boolean get() = hasEditablePhotoProvider()
  val hasCurrentPhoto: Boolean get() = hasCurrentPhotoProvider()

  fun openSheet() = onOpenSheetAction()
  fun dismissSheet() = onDismissSheetAction()
  fun chooseFromGallery() = onChooseFromGalleryAction()
  fun adjustPhoto() = onAdjustPhotoAction()
  fun removePhoto() = onRemovePhotoAction()
  fun useEmojiAvatar() = onUseEmojiAvatarAction()
  fun dismissCrop() = onDismissCropAction()
  fun handleMissingSource() = onMissingSourceAction()
  fun saveCrop(spec: AvatarCropSpec) = onSaveCropAction(spec)
}

@Composable
fun rememberAvatarPhotoFlow(
  ownerUid: String,
  onSaved: (String) -> Unit,
  onError: (String) -> Unit,
  currentAvatarPath: String = "",
  onRemovePhoto: () -> Unit = {},
  onUseEmojiAvatar: () -> Unit = {}
): AvatarPhotoFlowState {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  val latestOwnerUid by rememberUpdatedState(ownerUid)
  val latestAvatarPath by rememberUpdatedState(currentAvatarPath)
  val latestOnSaved by rememberUpdatedState(onSaved)
  val latestOnError by rememberUpdatedState(onError)
  val latestOnRemovePhoto by rememberUpdatedState(onRemovePhoto)
  val latestOnUseEmojiAvatar by rememberUpdatedState(onUseEmojiAvatar)

  var isProcessingPhoto by remember { mutableStateOf(false) }
  var showActionSheet by rememberSaveable(ownerUid) { mutableStateOf(false) }
  var showCrop by rememberSaveable(ownerUid) { mutableStateOf(false) }

  fun handlePickedUri(pickedUri: Uri?) {
    if (pickedUri == null) return
    AvatarImageProcessor.logStep("picked")
    scope.launch {
      isProcessingPhoto = true
      try {
        val savedSource = withTimeout(AVATAR_PROCESSING_TIMEOUT_MS) {
          withContext(Dispatchers.IO) {
            val decoded = AvatarImageProcessor.loadDownsampledSource(context, pickedUri).getOrThrow()
            try {
              AvatarImageProcessor.logStep("decoded")
              val srcFile = AvatarImageProcessor.saveNormalizedSource(
                filesDir = context.filesDir,
                ownerUid = latestOwnerUid,
                source = decoded
              ).getOrThrow()
              AvatarImageProcessor.logStep("source saved")
              srcFile
            } finally {
              decoded.recycle()
            }
          }
        }
        if (savedSource.isFile) {
          showCrop = true
        } else {
          latestOnError(AppStrings.get(context, R.string.avatar_store_failed))
        }
      } catch (_: TimeoutCancellationException) {
        latestOnError(AppStrings.get(context, R.string.avatar_timeout_error))
      } catch (t: Throwable) {
        latestOnError(t.message ?: AppStrings.get(context, R.string.avatar_load_failed))
      } finally {
        isProcessingPhoto = false
      }
    }
  }

  val systemPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { pickedUri ->
    handlePickedUri(pickedUri)
  }

  val legacyContentLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { pickedUri ->
    handlePickedUri(pickedUri)
  }

  val hasCurrentPhoto = remember(currentAvatarPath) {
    currentAvatarPath.isNotBlank() && File(currentAvatarPath).isFile
  }
  val hasEditablePhoto = remember(currentAvatarPath, ownerUid, showActionSheet, isProcessingPhoto) {
    AvatarImageProcessor.hasEditableSource(
      filesDir = context.filesDir,
      ownerUid = ownerUid,
      currentAvatarPath = currentAvatarPath
    )
  }

  return remember(ownerUid) {
    AvatarPhotoFlowState(
      isProcessingProvider = { isProcessingPhoto },
      showActionSheetProvider = { showActionSheet },
      showCropProvider = { showCrop },
      hasEditablePhotoProvider = { hasEditablePhoto },
      hasCurrentPhotoProvider = { hasCurrentPhoto },
      onOpenSheetAction = {
        if (!isProcessingPhoto) {
          showActionSheet = true
        }
      },
      onDismissSheetAction = {
        showActionSheet = false
      },
      onChooseFromGalleryAction = {
        val strategy = resolveAvatarPickerStrategy(
          ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(context)
        )
        when (strategy) {
          AvatarPickerStrategy.SYSTEM_PHOTO_PICKER -> {
            systemPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          }
          AvatarPickerStrategy.LEGACY_GET_CONTENT -> {
            legacyContentLauncher.launch("image/*")
          }
        }
      },
      onAdjustPhotoAction = {
        scope.launch {
          isProcessingPhoto = true
          try {
            val readyFile = withTimeout(AVATAR_PROCESSING_TIMEOUT_MS) {
              withContext(Dispatchers.IO) {
                AvatarImageProcessor.ensureSourceFileForEdit(
                  filesDir = context.filesDir,
                  ownerUid = latestOwnerUid,
                  currentAvatarPath = latestAvatarPath
                )
              }
            }
            if (readyFile != null && readyFile.isFile) {
              showCrop = true
            } else {
              latestOnError(AppStrings.get(context, R.string.avatar_source_missing))
            }
          } catch (_: TimeoutCancellationException) {
            latestOnError(AppStrings.get(context, R.string.avatar_timeout_error))
          } catch (t: Throwable) {
            latestOnError(t.message ?: AppStrings.get(context, R.string.avatar_source_missing))
          } finally {
            isProcessingPhoto = false
          }
        }
      },
      onRemovePhotoAction = {
        scope.launch {
          isProcessingPhoto = true
          try {
            withTimeout(AVATAR_PROCESSING_TIMEOUT_MS) {
              withContext(Dispatchers.IO) {
                AvatarImageProcessor.removeCurrentAvatar(context.filesDir, latestOwnerUid)
              }
            }
            latestOnRemovePhoto()
          } catch (_: TimeoutCancellationException) {
            latestOnError(AppStrings.get(context, R.string.avatar_timeout_error))
          } finally {
            isProcessingPhoto = false
          }
        }
      },
      onUseEmojiAvatarAction = {
        latestOnUseEmojiAvatar()
      },
      onDismissCropAction = {
        showCrop = false
      },
      onMissingSourceAction = {
        showCrop = false
        latestOnError(AppStrings.get(context, R.string.avatar_source_missing))
      },
      onSaveCropAction = { cropSpec ->
        showCrop = false
        scope.launch {
          isProcessingPhoto = true
          try {
            val savedFile = withTimeout(AVATAR_PROCESSING_TIMEOUT_MS) {
              withContext(Dispatchers.IO) {
                AvatarImageProcessor.cropAndSaveAvatarFromSource(
                  filesDir = context.filesDir,
                  ownerUid = latestOwnerUid,
                  crop = cropSpec
                ).getOrThrow()
              }
            }
            latestOnSaved(savedFile.absolutePath)
          } catch (_: TimeoutCancellationException) {
            latestOnError(AppStrings.get(context, R.string.avatar_timeout_error))
          } catch (t: Throwable) {
            latestOnError(t.message ?: AppStrings.get(context, R.string.avatar_save_failed))
          } finally {
            isProcessingPhoto = false
          }
        }
      }
    )
  }
}

@Composable
fun AvatarPhotoFlowHost(
  state: AvatarPhotoFlowState,
  ownerUid: String
) {
  AvatarPhotoActionSheet(
    visible = state.showActionSheet,
    hasEditablePhoto = state.hasEditablePhoto,
    hasCurrentPhoto = state.hasCurrentPhoto,
    onDismiss = { state.dismissSheet() },
    onChooseFromGallery = { state.chooseFromGallery() },
    onAdjustPhoto = { state.adjustPhoto() },
    onRemovePhoto = { state.removePhoto() },
    onUseEmojiAvatar = { state.useEmojiAvatar() }
  )

  if (state.showCrop) {
    AvatarCropDialog(
      ownerUid = ownerUid,
      onMissingSource = { state.handleMissingSource() },
      onDismiss = { state.dismissCrop() },
      onSaveCrop = { cropSpec -> state.saveCrop(cropSpec) }
    )
  }
}
