package com.example.feedback

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.domain.model.MoveOutcome
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Lightweight zero-asset synthesized sound engine for crisp Minesweeper & electronic chemistry
 * decoder cues.
 */
class SoundManager {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  fun playForOutcome(outcome: MoveOutcome, enabled: Boolean) {
    if (!enabled) return
    when (outcome) {
      MoveOutcome.REVEAL_NUMBER -> playTone(freqHz = 620.0, durationMs = 45, volume = 0.22)
      MoveOutcome.FLOOD_FILL -> playChord(freqs = listOf(520.0, 660.0, 784.0), stepMs = 35, volume = 0.20)
      MoveOutcome.CHORD_SUCCESS -> playChord(freqs = listOf(587.0, 784.0), stepMs = 35, volume = 0.22)
      MoveOutcome.FLAG_PLACED -> playTone(freqHz = 880.0, durationMs = 55, volume = 0.24)
      MoveOutcome.FLAG_REMOVED -> playTone(freqHz = 440.0, durationMs = 50, volume = 0.20)
      MoveOutcome.BLOCKED_BY_FLAG -> playTone(freqHz = 220.0, durationMs = 60, volume = 0.18)
      MoveOutcome.EXPLODED -> playExplosion()
      MoveOutcome.TIME_UP -> playChemSweep(startFreq = 620.0, endFreq = 260.0, durationMs = 260, volume = 0.26)
      MoveOutcome.VICTORY -> playChord(freqs = listOf(523.25, 659.25, 783.99, 1046.50), stepMs = 75, volume = 0.26)
      MoveOutcome.CHALLENGE_STARTED -> playChemSweep(startFreq = 460.0, endFreq = 740.0, durationMs = 95, volume = 0.18)
      MoveOutcome.ANSWER_CORRECT -> playChemDecodeChime()
      MoveOutcome.ANSWER_WRONG -> playChemSweep(startFreq = 290.0, endFreq = 165.0, durationMs = 150, volume = 0.22)
      MoveOutcome.NONE, MoveOutcome.NO_OP -> Unit
    }
  }

  private fun playChemDecodeChime() {
    scope.launch {
      runCatching {
        val sampleRate = 22050
        val freqs = listOf(523.25, 659.25, 783.99, 1046.50)
        val stepSamples = (sampleRate * 42) / 1000
        val noteLen = (sampleRate * 115) / 1000
        val total = stepSamples * (freqs.size - 1) + noteLen
        val mix = DoubleArray(total)

        freqs.forEachIndexed { idx, freq ->
          val offset = idx * stepSamples
          for (i in 0 until noteLen) {
            val t = i.toDouble() / sampleRate
            val env = exp(-6.0 * i / noteLen)
            val wave = sin(2.0 * PI * freq * t) * 0.72 + sin(2.0 * PI * (freq * 2.0) * t) * 0.28
            mix[offset + i] += wave * env * 0.22
          }
        }

        val samples = ShortArray(total) { i ->
          (mix[i].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        playPcm(samples, sampleRate)
      }
    }
  }

  private fun playChemSweep(startFreq: Double, endFreq: Double, durationMs: Int, volume: Double) {
    scope.launch {
      runCatching {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
          val progress = i.toDouble() / count
          val freq = startFreq + (endFreq - startFreq) * progress
          phase += 2.0 * PI * freq / sampleRate
          val env = exp(-4.5 * progress)
          val harmonic = sin(phase) * 0.75 + sin(phase * 1.5) * 0.25
          val s = harmonic * env * volume
          samples[i] =
            (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE)
              .toInt()
              .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
              .toShort()
        }
        playPcm(samples, sampleRate)
      }
    }
  }

  private fun playTone(freqHz: Double, durationMs: Int, volume: Double) {
    scope.launch {
      runCatching {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        val samples = ShortArray(count)
        for (i in 0 until count) {
          val t = i.toDouble() / sampleRate
          val env = exp(-8.0 * i / count)
          val s = sin(2.0 * PI * freqHz * t) * env * volume
          samples[i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        playPcm(samples, sampleRate)
      }
    }
  }

  private fun playChord(freqs: List<Double>, stepMs: Int, volume: Double) {
    scope.launch {
      runCatching {
        val sampleRate = 22050
        val stepSamples = (sampleRate * stepMs) / 1000
        val noteLen = (sampleRate * (stepMs + 70)) / 1000
        val total = stepSamples * (freqs.size - 1) + noteLen
        val mix = DoubleArray(total)

        freqs.forEachIndexed { idx, freq ->
          val offset = idx * stepSamples
          for (i in 0 until noteLen) {
            val t = i.toDouble() / sampleRate
            val env = exp(-6.5 * i / noteLen)
            mix[offset + i] += sin(2.0 * PI * freq * t) * env * volume
          }
        }

        val samples = ShortArray(total) { i ->
          (mix[i].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        playPcm(samples, sampleRate)
      }
    }
  }

  private fun playExplosion() {
    scope.launch {
      runCatching {
        val sampleRate = 22050
        val durationMs = 240
        val count = (sampleRate * durationMs) / 1000
        val samples = ShortArray(count)
        var seed = 1337
        for (i in 0 until count) {
          seed = (seed * 1103515245 + 12345) and 0x7fffffff
          val noise = (seed.toDouble() / 0x7fffffff) * 2.0 - 1.0
          val t = i.toDouble() / sampleRate
          val lowThud = sin(2.0 * PI * 95.0 * t)
          val env = exp(-5.5 * i / count)
          val mixed = (noise * 0.45 + lowThud * 0.55) * env * 0.42
          samples[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        playPcm(samples, sampleRate)
      }
    }
  }

  private fun playPcm(samples: ShortArray, sampleRate: Int) {
    val byteSize = samples.size * 2
    val track =
      AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        )
        .setAudioFormat(
          AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        )
        .setBufferSizeInBytes(byteSize)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

    track.write(samples, 0, samples.size)
    track.play()
    val durationMs = (samples.size * 1000L) / sampleRate + 60L
    Thread.sleep(durationMs)
    track.stop()
    track.release()
  }
}
