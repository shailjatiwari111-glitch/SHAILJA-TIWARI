package com.example.ui.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight procedural PCM sound synthesizer for courtroom gavel, objection chime, and buzzer SFX.
 * Runs off-main-thread and degrades safely if the device/test environment lacks an audio mixer.
 */
class CourtroomSoundEffects(
  private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) {
  @Volatile
  var isMuted: Boolean = false

  fun playSustainedChime() {
    if (isMuted) return
    playToneSequence(listOf(587.33 to 85, 880.0 to 130), amplitude = 0.25f)
  }

  fun playOverruledBuzz() {
    if (isMuted) return
    playToneSequence(listOf(210.0 to 110, 165.0 to 170), amplitude = 0.28f)
  }

  fun playGavelStrike() {
    if (isMuted) return
    playToneSequence(listOf(140.0 to 70), amplitude = 0.35f, percussiveDecay = true)
  }

  fun playVictoryFanfare() {
    if (isMuted) return
    playToneSequence(
      listOf(523.25 to 90, 659.25 to 90, 783.99 to 110, 1046.5 to 190),
      amplitude = 0.28f
    )
  }

  private fun playToneSequence(
    notes: List<Pair<Double, Int>>,
    amplitude: Float,
    percussiveDecay: Boolean = false
  ) {
    scope.launch {
      try {
        val sampleRate = 22050
        val totalSamples = notes.sumOf { (_, ms) -> (sampleRate * ms) / 1000 }
        if (totalSamples <= 0) return@launch
        val buffer = ShortArray(totalSamples)
        var cursor = 0
        for ((freqHz, durationMs) in notes) {
          val noteSamples = (sampleRate * durationMs) / 1000
          for (i in 0 until noteSamples) {
            val t = i.toDouble() / sampleRate
            val env = if (percussiveDecay) {
              exp(-i.toDouble() / (noteSamples * 0.28))
            } else {
              val fadeIn = (i / 180.0).coerceAtMost(1.0)
              val fadeOut = ((noteSamples - i) / 240.0).coerceIn(0.0, 1.0)
              fadeIn * fadeOut
            }
            val wave = sin(2.0 * PI * freqHz * t)
            buffer[cursor++] = (wave * env * amplitude * Short.MAX_VALUE).toInt()
              .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
              .toShort()
          }
        }

        val minBuf = AudioTrack.getMinBufferSize(
          sampleRate,
          AudioFormat.CHANNEL_OUT_MONO,
          AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferBytes = maxOf(minBuf, buffer.size * 2)
        val track = AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_GAME)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setSampleRate(sampleRate)
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setTransferMode(AudioTrack.MODE_STATIC)
          .setBufferSizeInBytes(bufferBytes)
          .build()

        track.write(buffer, 0, buffer.size)
        track.play()
        val sleepMs = notes.sumOf { it.second.toLong() } + 80L
        kotlinx.coroutines.delay(sleepMs)
        track.stop()
        track.release()
      } catch (_: Throwable) {
        // Ignore in headless/Robolectric or muted hardware environments
      }
    }
  }
}
