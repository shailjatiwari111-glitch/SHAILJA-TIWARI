package com.example.ai

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

/**
 * Captures microphone voice memos in AAC/MP4 format for Gemini audio transcription.
 * Enforces temporary file cleanup and size bounds well under the 20 MB inline limit.
 */
class VoiceAudioRecorder(private val context: Context) {

  private var recorder: MediaRecorder? = null
  private var outputFile: File? = null

  companion object {
    const val MAX_AUDIO_BYTES: Long = 15L * 1024L * 1024L
    const val MIME_TYPE: String = "audio/mp4"
  }

  @Throws(Exception::class)
  fun startRecording() {
    stopAndCleanupFile()
    val tempFile = File(context.cacheDir, "ms_attorney_voice_${System.currentTimeMillis()}.m4a")
    outputFile = tempFile

    val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      MediaRecorder(context)
    } else {
      @Suppress("DEPRECATION")
      MediaRecorder()
    }

    try {
      mediaRecorder.apply {
        setAudioSource(MediaRecorder.AudioSource.MIC)
        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        setAudioEncodingBitRate(64_000)
        setAudioSamplingRate(16_000)
        setOutputFile(tempFile.absolutePath)
        prepare()
        start()
      }
      recorder = mediaRecorder
    } catch (e: Exception) {
      try {
        mediaRecorder.release()
      } catch (_: Exception) {
      }
      tempFile.delete()
      outputFile = null
      recorder = null
      throw e
    }
  }

  fun stopAndReadBytes(): Result<ByteArray> {
    val activeRecorder = recorder
    val targetFile = outputFile
    recorder = null
    outputFile = null

    return try {
      activeRecorder?.apply {
        stop()
        release()
      }
      if (targetFile == null || !targetFile.exists()) {
        Result.failure(IllegalStateException("No audio recording found."))
      } else if (targetFile.length() == 0L) {
        Result.failure(IllegalStateException("Recorded audio clip was empty. Please speak clearly and try again."))
      } else if (targetFile.length() > MAX_AUDIO_BYTES) {
        Result.failure(IllegalStateException("Voice recording exceeded the 15 MB limit. Please record a shorter clip."))
      } else {
        Result.success(targetFile.readBytes())
      }
    } catch (e: Exception) {
      Result.failure(e)
    } finally {
      try {
        targetFile?.delete()
      } catch (_: Exception) {
      }
    }
  }

  fun cancelAndCleanup() {
    val activeRecorder = recorder
    val targetFile = outputFile
    recorder = null
    outputFile = null
    try {
      activeRecorder?.apply {
        try {
          stop()
        } catch (_: Exception) {
        }
        release()
      }
    } catch (_: Exception) {
    }
    try {
      targetFile?.delete()
    } catch (_: Exception) {
    }
  }

  private fun stopAndCleanupFile() {
    cancelAndCleanup()
  }
}
