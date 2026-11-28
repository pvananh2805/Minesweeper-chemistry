package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

fun formatTimer(seconds: Int): String {
  val clamped = seconds.coerceAtLeast(0)
  val mins = clamped / 60
  val secs = clamped % 60
  return "%02d:%02d".format(mins, secs)
}

fun formatTotalDuration(totalSeconds: Long): String {
  if (totalSeconds < 60L) return "${totalSeconds}s"
  val hours = totalSeconds / 3600L
  val mins = (totalSeconds % 3600L) / 60L
  val secs = totalSeconds % 60L
  return if (hours > 0L) {
    "${hours}h ${mins}m"
  } else {
    "${mins}m ${secs}s"
  }
}

@Composable
fun rememberPressScaleModifier(interactionSource: MutableInteractionSource): Modifier {
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.96f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "button_press_scale",
    )
  return Modifier.graphicsLayer {
    scaleX = scale
    scaleY = scale
  }
}

@Composable
fun rememberInteractionSource(): MutableInteractionSource = remember { MutableInteractionSource() }
