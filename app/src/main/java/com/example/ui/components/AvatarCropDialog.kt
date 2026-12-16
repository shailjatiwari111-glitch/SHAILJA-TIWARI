package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Paint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.AvatarCropSpec
import com.example.data.local.AvatarImageProcessor
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.accessibleFocusRing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Rotation- and process-death-safe crop dialog that reloads `avatar_src.jpg`
 * directly from disk on Dispatchers.IO instead of retaining a Bitmap across configuration changes.
 */
@Composable
fun AvatarCropDialog(
  ownerUid: String,
  onMissingSource: () -> Unit,
  onDismiss: () -> Unit,
  onSaveCrop: (AvatarCropSpec) -> Unit
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  var loadedBitmap by remember(ownerUid) { mutableStateOf<Bitmap?>(null) }
  var loadCompleted by remember(ownerUid) { mutableStateOf(false) }

  LaunchedEffect(ownerUid) {
    loadCompleted = false
    val bmp = withContext(Dispatchers.IO) {
      AvatarImageProcessor.loadSourceBitmap(context.filesDir, ownerUid)
    }
    loadedBitmap = bmp
    loadCompleted = true
    if (bmp == null) {
      onMissingSource()
    }
  }

  DisposableEffect(ownerUid, loadedBitmap) {
    val bmpToRecycle = loadedBitmap
    onDispose {
      bmpToRecycle?.recycle()
    }
  }

  val bmp = loadedBitmap
  if (bmp != null) {
    AvatarCropDialogContent(
      sourceBitmap = bmp,
      onDismiss = onDismiss,
      onSaveCrop = onSaveCrop
    )
  } else if (!loadCompleted) {
    LocalizedDialog(
      onDismissRequest = onDismiss,
      properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
      BackHandler { onDismiss() }
      Surface(
        modifier = Modifier
          .fillMaxSize()
          .testTag("avatar_crop_dialog"),
        color = colors.background
      ) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center
        ) {
          CircularProgressIndicator(color = colors.accentGold)
        }
      }
    }
  }
}

@Composable
fun AvatarCropDialog(
  sourceBitmap: Bitmap,
  onDismiss: () -> Unit,
  onSaveCrop: (AvatarCropSpec) -> Unit
) {
  AvatarCropDialogContent(
    sourceBitmap = sourceBitmap,
    onDismiss = onDismiss,
    onSaveCrop = onSaveCrop
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AvatarCropDialogContent(
  sourceBitmap: Bitmap,
  onDismiss: () -> Unit,
  onSaveCrop: (AvatarCropSpec) -> Unit
) {
  val colors = MsAttorneyTheme.colors

  var scale by rememberSaveable { mutableFloatStateOf(1f) }
  var offsetXFraction by rememberSaveable { mutableFloatStateOf(0f) }
  var offsetYFraction by rememberSaveable { mutableFloatStateOf(0f) }
  var rotationDegrees by rememberSaveable { mutableIntStateOf(0) }

  val rotatedBitmap = remember(sourceBitmap, rotationDegrees) {
    AvatarImageProcessor.rotateBitmap(sourceBitmap, rotationDegrees)
  }

  fun updateTransform(newScale: Float, newOffsetX: Float, newOffsetY: Float) {
    val clampedScale = newScale.coerceIn(1f, AvatarImageProcessor.MAX_ZOOM_SCALE)
    val (maxPanX, maxPanY) = AvatarImageProcessor.computePanBoundsFraction(
      rotatedWidth = rotatedBitmap.width,
      rotatedHeight = rotatedBitmap.height,
      zoomScale = clampedScale
    )
    scale = clampedScale
    offsetXFraction = newOffsetX.coerceIn(-maxPanX, maxPanX)
    offsetYFraction = newOffsetY.coerceIn(-maxPanY, maxPanY)
  }

  LocalizedDialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    BackHandler { onDismiss() }

    Surface(
      modifier = Modifier
        .fillMaxSize()
        .testTag("avatar_crop_dialog"),
      color = colors.background
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 16.dp, vertical = 12.dp)
          .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.crop_title),
              fontSize = 20.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = stringResource(R.string.crop_subtitle),
              fontSize = 14.sp,
              color = colors.textSecondary
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(CircleShape)
              .testTag("crop_close_button")
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = stringResource(R.string.crop_close_cd),
              tint = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Square crop viewport with WYSIWYG Canvas using AvatarImageProcessor.buildCropMatrix
        BoxWithConstraints(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clipToBounds()
            .background(Color.Black.copy(alpha = 0.85f))
            .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
            .testTag("avatar_crop_stage"),
          contentAlignment = Alignment.Center
        ) {
          val density = LocalDensity.current
          val stageSizePx = with(density) { min(maxWidth.toPx(), maxHeight.toPx()) }
            .roundToInt()
            .coerceAtLeast(1)
          val stageSizeFloat = stageSizePx.toFloat()
          val rw = rotatedBitmap.width.coerceAtLeast(1)
          val rh = rotatedBitmap.height.coerceAtLeast(1)
          val previewPaint = remember {
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
          }

          val previewDesc = stringResource(R.string.crop_preview_cd)
          Canvas(
            modifier = Modifier
              .fillMaxSize()
              .pointerInput(rw, rh, stageSizePx) {
                detectTransformGestures { _, pan, zoom, _ ->
                  val nextScale = (scale * zoom).coerceIn(1f, AvatarImageProcessor.MAX_ZOOM_SCALE)
                  val nextX = offsetXFraction + (pan.x / stageSizeFloat)
                  val nextY = offsetYFraction + (pan.y / stageSizeFloat)
                  updateTransform(nextScale, nextX, nextY)
                }
              }
              .semantics { contentDescription = previewDesc }
              .testTag("avatar_crop_preview_canvas")
          ) {
            val renderStageSize = min(size.width, size.height).roundToInt().coerceAtLeast(1)
            val matrix = AvatarImageProcessor.buildCropMatrix(
              rotatedWidth = rw,
              rotatedHeight = rh,
              outputSize = renderStageSize,
              spec = AvatarCropSpec(
                scale = scale,
                offsetXFraction = offsetXFraction,
                offsetYFraction = offsetYFraction,
                rotationDegrees = rotationDegrees
              )
            )
            drawIntoCanvas { canvas ->
              canvas.nativeCanvas.drawBitmap(rotatedBitmap, matrix, previewPaint)
            }
          }

          // Circular mask scrim + gold ring
          Canvas(modifier = Modifier.fillMaxSize()) {
            val diameter = min(size.width, size.height)
            val radius = diameter / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val maskPath = Path().apply {
              fillType = PathFillType.EvenOdd
              addRect(Rect(0f, 0f, size.width, size.height))
              addOval(
                Rect(
                  left = center.x - radius,
                  top = center.y - radius,
                  right = center.x + radius,
                  bottom = center.y + radius
                )
              )
            }
            drawPath(path = maskPath, color = Color.Black.copy(alpha = 0.58f))
            drawCircle(
              color = GoldOnDark,
              radius = radius - 1.dp.toPx(),
              center = center,
              style = Stroke(width = 2.dp.toPx())
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Accessible controls: Zoom - / +, Rotate 90 degrees, Reset
        val zoomOutDesc = stringResource(R.string.crop_zoom_out_cd)
        val zoomInDesc = stringResource(R.string.crop_zoom_in_cd)
        val rotateDesc = stringResource(R.string.crop_rotate_cd)
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedButton(
            onClick = { updateTransform(scale - 0.35f, offsetXFraction, offsetYFraction) },
            enabled = scale > 1.01f,
            modifier = Modifier
              .heightIn(min = 48.dp)
              .semantics { contentDescription = zoomOutDesc }
              .testTag("crop_zoom_out_button"),
            colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
            border = MsAttorneyTheme.secondaryOutlinedBorder(),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Default.ZoomOut, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.crop_zoom_out), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
          }

          OutlinedButton(
            onClick = { updateTransform(scale + 0.35f, offsetXFraction, offsetYFraction) },
            enabled = scale < AvatarImageProcessor.MAX_ZOOM_SCALE - 0.01f,
            modifier = Modifier
              .heightIn(min = 48.dp)
              .semantics { contentDescription = zoomInDesc }
              .testTag("crop_zoom_in_button"),
            colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
            border = MsAttorneyTheme.secondaryOutlinedBorder(),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Default.ZoomIn, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.crop_zoom_in), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
          }

          OutlinedButton(
            onClick = {
              rotationDegrees = (rotationDegrees + 90) % 360
              offsetXFraction = 0f
              offsetYFraction = 0f
            },
            modifier = Modifier
              .heightIn(min = 48.dp)
              .semantics { contentDescription = rotateDesc }
              .testTag("crop_rotate_button"),
            colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
            border = MsAttorneyTheme.secondaryOutlinedBorder(),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.RotateRight,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.crop_rotate), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
          }

          OutlinedButton(
            onClick = {
              scale = 1f
              offsetXFraction = 0f
              offsetYFraction = 0f
              rotationDegrees = 0
            },
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("crop_reset_button"),
            colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
            border = MsAttorneyTheme.secondaryOutlinedBorder(),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.crop_reset), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Cancel / Save
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("crop_cancel_button"),
            colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
            border = MsAttorneyTheme.secondaryOutlinedBorder(),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text(stringResource(R.string.common_cancel), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
          }

          Button(
            onClick = {
              onSaveCrop(
                AvatarCropSpec(
                  scale = scale,
                  offsetXFraction = offsetXFraction,
                  offsetYFraction = offsetYFraction,
                  rotationDegrees = rotationDegrees
                )
              )
            },
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("crop_save_button"),
            colors = MsAttorneyTheme.primaryButtonColors(),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text(stringResource(R.string.common_save), fontSize = 14.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
