package com.example.feedback

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.domain.model.MoveOutcome

class HapticManager(context: Context) {
  private val vibrator: Vibrator? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
      manager?.defaultVibrator
    } else {
      @Suppress("DEPRECATION")
      context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

  fun vibrateForOutcome(outcome: MoveOutcome, enabled: Boolean) {
    if (!enabled) return
    val vib = vibrator ?: return
    if (!vib.hasVibrator()) return

    when (outcome) {
      MoveOutcome.REVEAL_NUMBER -> pulse(durationMs = 12L, amplitude = 70)
      MoveOutcome.FLOOD_FILL, MoveOutcome.CHORD_SUCCESS -> pulse(durationMs = 20L, amplitude = 110)
      MoveOutcome.FLAG_PLACED -> pulse(durationMs = 26L, amplitude = 150)
      MoveOutcome.FLAG_REMOVED -> pulse(durationMs = 15L, amplitude = 90)
      MoveOutcome.BLOCKED_BY_FLAG -> pulse(durationMs = 18L, amplitude = 60)
      MoveOutcome.EXPLODED, MoveOutcome.TIME_UP -> pulsePattern(longArrayOf(0L, 65L, 40L, 120L))
      MoveOutcome.VICTORY -> pulsePattern(longArrayOf(0L, 35L, 45L, 45L, 45L, 80L))
      MoveOutcome.CHALLENGE_STARTED -> pulse(durationMs = 12L, amplitude = 80)
      MoveOutcome.ANSWER_CORRECT -> pulsePattern(longArrayOf(0L, 22L, 35L, 30L))
      MoveOutcome.ANSWER_WRONG -> pulse(durationMs = 45L, amplitude = 130)
      MoveOutcome.NONE, MoveOutcome.NO_OP -> Unit
    }
  }

  private fun pulse(durationMs: Long, amplitude: Int) {
    val vib = vibrator ?: return
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
      } else {
        @Suppress("DEPRECATION")
        vib.vibrate(durationMs)
      }
    }
  }

  private fun pulsePattern(timings: LongArray) {
    val vib = vibrator ?: return
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vib.vibrate(VibrationEffect.createWaveform(timings, -1))
      } else {
        @Suppress("DEPRECATION")
        vib.vibrate(timings, -1)
      }
    }
  }
}
