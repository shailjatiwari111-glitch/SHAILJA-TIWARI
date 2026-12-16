package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import com.example.BuildConfig
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class AvatarCropSpec(
  val scale: Float = 1f,
  val offsetXFraction: Float = 0f,
  val offsetYFraction: Float = 0f,
  val rotationDegrees: Int = 0
) {
  fun normalizedRotation(): Int = ((rotationDegrees % 360) + 360) % 360
}

object AvatarImageProcessor {

  const val MAX_SOURCE_DIMENSION = 1280
  const val OUTPUT_AVATAR_SIZE = 512
  const val MAX_AVATAR_BYTES = 150 * 1024
  const val MAX_ZOOM_SCALE = 5f
  const val SOURCE_FILENAME = "avatar_src.jpg"
  private const val AVATARS_ROOT_DIR = "avatars"
  private const val LOG_TAG = "AvatarFlow"
  private val ALLOWED_DIAGNOSTIC_STEPS = setOf(
    "picked",
    "decoded",
    "source saved",
    "crop saved",
    "profile updated"
  )

  fun logStep(step: String) {
    if (BuildConfig.DEBUG && step in ALLOWED_DIAGNOSTIC_STEPS) {
      try {
        Log.d(LOG_TAG, step)
      } catch (_: Throwable) {
        // Safe no-op in pure JVM unit tests without android.util.Log stubbing
      }
    }
  }

  fun resolveAvatarsRootDir(filesDir: File): File {
    return File(filesDir, AVATARS_ROOT_DIR).apply { mkdirs() }
  }

  fun sanitizeOwnerId(ownerUid: String): String {
    val sanitized = ownerUid.trim()
      .replace(Regex("[^A-Za-z0-9_-]"), "_")
      .take(64)
    return sanitized.ifBlank { "guest_local" }
  }

  fun resolveOwnerDir(filesDir: File, ownerUid: String): File {
    val root = resolveAvatarsRootDir(filesDir)
    val safeOwner = sanitizeOwnerId(ownerUid)
    val dir = File(root, safeOwner)
    val rootCanonical = root.canonicalPath
    val dirCanonical = dir.canonicalPath
    if (dirCanonical != rootCanonical && !dirCanonical.startsWith(rootCanonical + File.separator)) {
      throw SecurityException("Invalid avatar directory path")
    }
    if (!dir.exists()) {
      dir.mkdirs()
    }
    return dir
  }

  fun isValidStoredAvatarPath(filesDir: File, path: String): Boolean {
    if (path.isBlank()) return false
    if (path.startsWith("content://", ignoreCase = true) ||
      path.startsWith("http://", ignoreCase = true) ||
      path.startsWith("https://", ignoreCase = true)
    ) {
      return false
    }
    return runCatching {
      val rootCanonical = resolveAvatarsRootDir(filesDir).canonicalPath
      val candidate = File(path)
      val candidateCanonical = candidate.canonicalPath
      candidate.isFile && candidateCanonical.startsWith(rootCanonical + File.separator)
    }.getOrDefault(false)
  }

  fun computeInSampleSize(
    rawWidth: Int,
    rawHeight: Int,
    maxDimension: Int = MAX_SOURCE_DIMENSION
  ): Int {
    if (rawWidth <= 0 || rawHeight <= 0) return 1
    var inSampleSize = 1
    while (max(rawWidth / inSampleSize, rawHeight / inSampleSize) > maxDimension) {
      inSampleSize *= 2
    }
    return inSampleSize.coerceAtLeast(1)
  }

  fun scaleDownToMaxDimension(
    bitmap: Bitmap,
    maxDimension: Int = MAX_SOURCE_DIMENSION
  ): Bitmap {
    val longest = max(bitmap.width, bitmap.height)
    if (longest <= maxDimension || bitmap.width <= 0 || bitmap.height <= 0) {
      return bitmap
    }
    val ratio = maxDimension.toFloat() / longest.toFloat()
    val targetW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
    val targetH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
  }

  fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
    val matrix = Matrix()
    when (orientation) {
      ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
      ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
      ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
        matrix.setRotate(180f)
        matrix.postScale(-1f, 1f)
      }
      ExifInterface.ORIENTATION_TRANSPOSE -> {
        matrix.setRotate(90f)
        matrix.postScale(-1f, 1f)
      }
      ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
      ExifInterface.ORIENTATION_TRANSVERSE -> {
        matrix.setRotate(270f)
        matrix.postScale(-1f, 1f)
      }
      ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
      else -> return bitmap
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
  }

  fun rotateBitmap(bitmap: Bitmap, degrees: Int): Bitmap {
    val normalized = ((degrees % 360) + 360) % 360
    if (normalized == 0) return bitmap
    val matrix = Matrix().apply { postRotate(normalized.toFloat()) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
  }

  fun computePanBoundsFraction(
    rotatedWidth: Int,
    rotatedHeight: Int,
    zoomScale: Float
  ): Pair<Float, Float> {
    if (rotatedWidth <= 0 || rotatedHeight <= 0) return 0f to 0f
    val clampedScale = zoomScale.coerceIn(1f, MAX_ZOOM_SCALE)
    val minSide = min(rotatedWidth, rotatedHeight).toFloat()
    val displayedWFraction = (rotatedWidth.toFloat() / minSide) * clampedScale
    val displayedHFraction = (rotatedHeight.toFloat() / minSide) * clampedScale
    val maxPanX = ((displayedWFraction - 1f) / 2f).coerceAtLeast(0f)
    val maxPanY = ((displayedHFraction - 1f) / 2f).coerceAtLeast(0f)
    return maxPanX to maxPanY
  }

  fun buildCropMatrix(
    rotatedWidth: Int,
    rotatedHeight: Int,
    outputSize: Int,
    spec: AvatarCropSpec
  ): Matrix {
    val rw = rotatedWidth.coerceAtLeast(1)
    val rh = rotatedHeight.coerceAtLeast(1)
    val targetSize = outputSize.coerceAtLeast(1)
    val clampedScale = spec.scale.coerceIn(1f, MAX_ZOOM_SCALE)
    val (maxPanX, maxPanY) = computePanBoundsFraction(rw, rh, clampedScale)
    val clampedOffsetX = spec.offsetXFraction.coerceIn(-maxPanX, maxPanX)
    val clampedOffsetY = spec.offsetYFraction.coerceIn(-maxPanY, maxPanY)

    val coverScale = targetSize.toFloat() / min(rw, rh).toFloat()
    val totalScale = coverScale * clampedScale
    val drawW = rw * totalScale
    val drawH = rh * totalScale
    val left = (targetSize - drawW) / 2f + clampedOffsetX * targetSize
    val top = (targetSize - drawH) / 2f + clampedOffsetY * targetSize

    return Matrix().apply {
      postScale(totalScale, totalScale)
      postTranslate(left, top)
    }
  }

  fun cropBitmap(
    source: Bitmap,
    crop: AvatarCropSpec,
    outputSize: Int = OUTPUT_AVATAR_SIZE
  ): Bitmap {
    val rotated = rotateBitmap(source, crop.normalizedRotation())
    val rw = rotated.width.coerceAtLeast(1)
    val rh = rotated.height.coerceAtLeast(1)
    val targetSize = outputSize.coerceAtLeast(1)

    val out = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val matrix = buildCropMatrix(
      rotatedWidth = rw,
      rotatedHeight = rh,
      outputSize = targetSize,
      spec = crop
    )
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
    canvas.drawBitmap(rotated, matrix, paint)
    if (rotated !== source) {
      rotated.recycle()
    }
    return out
  }

  fun compressJpegUnderLimit(
    bitmap: Bitmap,
    maxBytes: Int = MAX_AVATAR_BYTES
  ): ByteArray {
    val qualities = intArrayOf(92, 85, 78, 70, 62, 54, 46, 38)
    var best = ByteArray(0)
    for (q in qualities) {
      val baos = ByteArrayOutputStream()
      bitmap.compress(Bitmap.CompressFormat.JPEG, q, baos)
      val candidate = baos.toByteArray()
      best = candidate
      if (candidate.size <= maxBytes) {
        return candidate
      }
    }
    return best
  }

  fun loadDownsampledSource(context: Context, uri: Uri): Result<Bitmap> {
    val resolver = context.contentResolver
    val mimeType = runCatching { resolver.getType(uri) }.getOrNull()?.lowercase().orEmpty()
    if (mimeType == "image/gif") {
      return Result.failure(
        IllegalArgumentException("Animated GIFs are not supported. Please pick a JPEG or PNG photo.")
      )
    }

    return try {
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
      } ?: return Result.failure(
        IllegalArgumentException("Could not open the selected image. Please try another photo.")
      )

      if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        return Result.failure(
          IllegalArgumentException("That image format isn't readable on this device. Please try a JPEG or PNG photo.")
        )
      }
      if (bounds.outMimeType?.lowercase() == "image/gif") {
        return Result.failure(
          IllegalArgumentException("Animated GIFs are not supported. Please pick a JPEG or PNG photo.")
        )
      }

      val exifOrientation = runCatching {
        resolver.openInputStream(uri)?.use { exifStream ->
          ExifInterface(exifStream).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
          )
        } ?: ExifInterface.ORIENTATION_NORMAL
      }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

      val sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, MAX_SOURCE_DIMENSION)
      val decodeOpts = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inPreferredConfig = Bitmap.Config.ARGB_8888
      }
      val decoded = resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOpts)
      } ?: return Result.failure(
        IllegalArgumentException("Could not decode that photo. Please try a JPEG or PNG image.")
      )

      val oriented = applyExifOrientation(decoded, exifOrientation)
      if (oriented !== decoded) {
        decoded.recycle()
      }
      val bounded = scaleDownToMaxDimension(oriented, MAX_SOURCE_DIMENSION)
      if (bounded !== oriented) {
        oriented.recycle()
      }
      Result.success(bounded)
    } catch (_: OutOfMemoryError) {
      Result.failure(
        IllegalArgumentException("That photo is too large to process. Please choose a smaller photo.")
      )
    } catch (_: Throwable) {
      Result.failure(
        IllegalArgumentException("Could not load that photo. Please try a standard JPEG or PNG image.")
      )
    }
  }

  fun saveNormalizedSource(
    filesDir: File,
    ownerUid: String,
    source: Bitmap
  ): Result<File> {
    return try {
      val ownerDir = resolveOwnerDir(filesDir, ownerUid)
      val bounded = scaleDownToMaxDimension(source, MAX_SOURCE_DIMENSION)
      val tempFile = File(ownerDir, "$SOURCE_FILENAME.tmp")
      val targetFile = File(ownerDir, SOURCE_FILENAME)
      FileOutputStream(tempFile).use { out ->
        bounded.compress(Bitmap.CompressFormat.JPEG, 90, out)
      }
      if (bounded !== source) {
        bounded.recycle()
      }
      if (targetFile.exists()) {
        targetFile.delete()
      }
      if (!tempFile.renameTo(targetFile)) {
        tempFile.delete()
        return Result.failure(IllegalStateException("Could not store photo on device."))
      }
      Result.success(targetFile)
    } catch (_: Throwable) {
      Result.failure(IllegalStateException("Could not save photo on device."))
    }
  }

  fun cropAndSaveAvatar(
    filesDir: File,
    ownerUid: String,
    source: Bitmap,
    crop: AvatarCropSpec,
    nowMs: Long = System.currentTimeMillis()
  ): Result<File> {
    var cropped: Bitmap? = null
    return try {
      val ownerDir = resolveOwnerDir(filesDir, ownerUid)
      cropped = cropBitmap(source, crop, OUTPUT_AVATAR_SIZE)
      val bytes = compressJpegUnderLimit(cropped, MAX_AVATAR_BYTES)

      var candidateName = "avatar_${nowMs}.jpg"
      var targetFile = File(ownerDir, candidateName)
      var suffix = 1
      while (targetFile.exists()) {
        candidateName = "avatar_${nowMs}_${suffix++}.jpg"
        targetFile = File(ownerDir, candidateName)
      }

      val tempFile = File(ownerDir, "$candidateName.tmp")
      FileOutputStream(tempFile).use { out ->
        out.write(bytes)
        out.fd.sync()
      }
      if (!tempFile.renameTo(targetFile)) {
        tempFile.delete()
        return Result.failure(IllegalStateException("Could not save cropped profile photo."))
      }
      if (!isValidStoredAvatarPath(filesDir, targetFile.absolutePath)) {
        targetFile.delete()
        return Result.failure(SecurityException("Avatar file escaped allowed storage directory."))
      }

      // Delete old rendered avatar_*.jpg files only after the new file is safely committed
      ownerDir.listFiles { file ->
        file.isFile &&
          file.name.startsWith("avatar_") &&
          file.name.endsWith(".jpg") &&
          file.name != SOURCE_FILENAME &&
          file.name != targetFile.name
      }?.forEach { it.delete() }

      logStep("crop saved")
      Result.success(targetFile)
    } catch (_: Throwable) {
      Result.failure(IllegalStateException("Could not save profile photo. Your previous photo was kept."))
    } finally {
      cropped?.recycle()
    }
  }

  fun cropAndSaveAvatarFromSource(
    filesDir: File,
    ownerUid: String,
    crop: AvatarCropSpec,
    nowMs: Long = System.currentTimeMillis()
  ): Result<File> {
    val srcBitmap = loadSourceBitmap(filesDir, ownerUid)
      ?: return Result.failure(IllegalStateException("Original photo is unavailable. Please choose one from gallery."))
    return try {
      cropAndSaveAvatar(
        filesDir = filesDir,
        ownerUid = ownerUid,
        source = srcBitmap,
        crop = crop,
        nowMs = nowMs
      )
    } finally {
      srcBitmap.recycle()
    }
  }

  fun resolveSourceFile(filesDir: File, ownerUid: String): File? {
    val ownerDir = runCatching { resolveOwnerDir(filesDir, ownerUid) }.getOrNull() ?: return null
    val srcFile = File(ownerDir, SOURCE_FILENAME)
    return srcFile.takeIf { it.isFile }
  }

  fun hasEditableSource(filesDir: File, ownerUid: String, currentAvatarPath: String): Boolean {
    if (resolveSourceFile(filesDir, ownerUid) != null) return true
    return isValidStoredAvatarPath(filesDir, currentAvatarPath)
  }

  fun ensureSourceFileForEdit(
    filesDir: File,
    ownerUid: String,
    currentAvatarPath: String
  ): File? {
    resolveSourceFile(filesDir, ownerUid)?.let { return it }
    if (!isValidStoredAvatarPath(filesDir, currentAvatarPath)) return null
    val bmp = runCatching { BitmapFactory.decodeFile(currentAvatarPath) }.getOrNull() ?: return null
    return try {
      saveNormalizedSource(filesDir, ownerUid, bmp).getOrNull()
    } finally {
      bmp.recycle()
    }
  }

  fun loadSourceBitmap(filesDir: File, ownerUid: String): Bitmap? {
    val srcFile = resolveSourceFile(filesDir, ownerUid) ?: return null
    return runCatching { BitmapFactory.decodeFile(srcFile.absolutePath) }.getOrNull()
  }

  fun findEditableSourceBitmap(
    filesDir: File,
    ownerUid: String,
    currentAvatarPath: String
  ): Bitmap? {
    val ownerDir = runCatching { resolveOwnerDir(filesDir, ownerUid) }.getOrNull() ?: return null
    val srcFile = File(ownerDir, SOURCE_FILENAME)
    val preferredFile = when {
      srcFile.isFile -> srcFile
      isValidStoredAvatarPath(filesDir, currentAvatarPath) -> File(currentAvatarPath)
      else -> null
    } ?: return null

    return runCatching {
      BitmapFactory.decodeFile(preferredFile.absolutePath)
    }.getOrNull()
  }

  fun removeCurrentAvatar(filesDir: File, ownerUid: String) {
    runCatching {
      val ownerDir = resolveOwnerDir(filesDir, ownerUid)
      ownerDir.listFiles { file ->
        file.isFile && (file.name == SOURCE_FILENAME || (file.name.startsWith("avatar_") && file.name.endsWith(".jpg")))
      }?.forEach { it.delete() }
    }
  }

  fun deleteOwnerAvatars(filesDir: File, ownerUid: String) {
    runCatching {
      val ownerDir = resolveOwnerDir(filesDir, ownerUid)
      ownerDir.deleteRecursively()
    }
  }

  fun deleteLegacyRootAvatars(filesDir: File) {
    runCatching {
      filesDir.listFiles { file ->
        file.isFile && file.name.startsWith("avatar_") && file.name.endsWith(".jpg")
      }?.forEach { it.delete() }
    }
  }
}
