package com.candysplash.quest.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class CandySoundEffects {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private var musicJob: Job? = null
  private var musicEnabledRequested = false

  @Volatile var isSfxMuted: Boolean = false
  @Volatile var isMusicMuted: Boolean = false

  fun playPop(comboStep: Int = 1) {
    if (isSfxMuted) return
    val scaleFreqs = listOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.50, 1174.66)
    val freq = scaleFreqs[(comboStep - 1).coerceIn(0, scaleFreqs.lastIndex)]
    playChime(listOf(freq to 85, (freq * 1.25) to 110))
  }

  fun playSpecialBlast() {
    if (isSfxMuted) return
    playChime(listOf(587.33 to 70, 783.99 to 70, 987.77 to 80, 1174.66 to 150))
  }

  fun playInvalidMove() {
    if (isSfxMuted) return
    playChime(listOf(280.0 to 80, 220.0 to 110))
  }

  fun playLevelWin() {
    if (isSfxMuted) return
    playChime(
      listOf(
        523.25 to 100,
        659.25 to 100,
        783.99 to 100,
        1046.50 to 240,
      )
    )
  }

  fun playSugarRushTick(step: Int) {
    if (isSfxMuted) return
    val scaleFreqs = listOf(587.33, 659.25, 783.99, 880.0, 1046.50, 1174.66, 1318.51, 1567.98)
    val freq = scaleFreqs[step.coerceIn(0, scaleFreqs.lastIndex)]
    playChime(listOf(freq to 75, (freq * 1.5) to 90), amplitude = 8500.0)
  }

  fun startBackgroundMusic() {
    musicEnabledRequested = true
    if (isMusicMuted) return
    if (musicJob?.isActive == true) return

    musicJob = scope.launch {
      // Gentle cheerful pentatonic marimba melody phrase (~3.2 seconds per loop)
      val phraseNotes = listOf(
        523.25 to 200, 659.25 to 200, 783.99 to 200, 659.25 to 200,
        880.00 to 200, 783.99 to 200, 659.25 to 200, 523.25 to 200,
        587.33 to 200, 783.99 to 200, 880.00 to 200, 1046.50 to 200,
        880.00 to 200, 783.99 to 200, 659.25 to 400,
      )
      val buffer = synthesizeNotes(phraseNotes, amplitude = 2200.0, softHarmonic = 0.15)
      val durationMs = phraseNotes.sumOf { it.second }.toLong()

      while (isActive && !isMusicMuted && musicEnabledRequested) {
        var track: AudioTrack? = null
        try {
          track = buildStaticTrack(buffer)
          track.write(buffer, 0, buffer.size)
          track.play()
          delay(durationMs)
        } catch (_: Throwable) {
          // Stop cleanly on headless / JVM test environments where AudioTrack is unavailable
          break
        } finally {
          try {
            track?.stop()
          } catch (_: Throwable) {
          }
          try {
            track?.release()
          } catch (_: Throwable) {
          }
        }
      }
    }
  }

  fun stopBackgroundMusic() {
    musicEnabledRequested = false
    musicJob?.cancel()
    musicJob = null
  }

  fun updateMusicMute(muted: Boolean) {
    isMusicMuted = muted
    if (muted) {
      musicJob?.cancel()
      musicJob = null
    } else if (musicEnabledRequested) {
      startBackgroundMusic()
    }
  }

  fun release() {
    stopBackgroundMusic()
  }

  private fun playChime(
    notes: List<Pair<Double, Int>>,
    amplitude: Double = 9000.0,
  ) {
    scope.launch {
      var track: AudioTrack? = null
      try {
        val buffer = synthesizeNotes(notes, amplitude = amplitude, softHarmonic = 0.25)
        if (buffer.isEmpty()) return@launch
        val durationMs = notes.sumOf { it.second }.toLong()

        track = buildStaticTrack(buffer)
        track.write(buffer, 0, buffer.size)
        track.play()
        delay(durationMs + 80L)
      } catch (_: Throwable) {
        // Ignore audio errors on headless/preview/unit-test renders
      } finally {
        try {
          track?.stop()
        } catch (_: Throwable) {
        }
        try {
          track?.release()
        } catch (_: Throwable) {
        }
      }
    }
  }

  private fun synthesizeNotes(
    notes: List<Pair<Double, Int>>,
    amplitude: Double,
    softHarmonic: Double,
  ): ShortArray {
    val totalSamples = notes.sumOf { (it.second * SAMPLE_RATE) / 1000 }
    if (totalSamples <= 0) return ShortArray(0)

    val buffer = ShortArray(totalSamples)
    var offset = 0
    for ((freq, durationMs) in notes) {
      val count = (durationMs * SAMPLE_RATE) / 1000
      for (i in 0 until count) {
        val t = i.toDouble() / SAMPLE_RATE
        val envelope = exp(-4.5 * i.toDouble() / count)
        val wave = sin(2.0 * PI * freq * t) + softHarmonic * sin(4.0 * PI * freq * t)
        val sample = (wave * envelope * amplitude)
          .toInt()
          .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
        buffer[offset + i] = sample.toShort()
      }
      offset += count
    }
    return buffer
  }

  private fun buildStaticTrack(buffer: ShortArray): AudioTrack {
    return AudioTrack.Builder()
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_GAME)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build()
      )
      .setAudioFormat(
        AudioFormat.Builder()
          .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
          .setSampleRate(SAMPLE_RATE)
          .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
          .build()
      )
      .setBufferSizeInBytes(buffer.size * 2)
      .setTransferMode(AudioTrack.MODE_STATIC)
      .build()
  }

  companion object {
    private const val SAMPLE_RATE = 22050
  }
}
