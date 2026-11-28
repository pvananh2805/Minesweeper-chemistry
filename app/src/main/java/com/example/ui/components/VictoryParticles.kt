package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.FlagOrangeRed
import com.example.ui.theme.VictoryEmerald
import com.example.ui.theme.WarningAmber
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
  val startXFraction: Float,
  val startYFraction: Float,
  val vx: Float,
  val vy: Float,
  val size: Float,
  val color: Color,
  val rotationSpeed: Float,
  val initialRotation: Float,
)

@Composable
fun VictoryParticlesOverlay(
  modifier: Modifier = Modifier,
) {
  val colors = remember {
    listOf(AccentCyan, VictoryEmerald, FlagOrangeRed, WarningAmber, Color(0xFFA855F7), Color.White)
  }

  val particles = remember {
    val rng = Random(42)
    List(55) { i ->
      val angle = rng.nextDouble(-Math.PI * 0.92, -Math.PI * 0.08)
      val speed = rng.nextFloat() * 520f + 260f
      ConfettiParticle(
        startXFraction = 0.5f + (rng.nextFloat() - 0.5f) * 0.25f,
        startYFraction = 0.42f,
        vx = (cos(angle) * speed).toFloat(),
        vy = (sin(angle) * speed).toFloat(),
        size = rng.nextFloat() * 10f + 7f,
        color = colors[i % colors.size],
        rotationSpeed = (rng.nextFloat() - 0.5f) * 320f,
        initialRotation = rng.nextFloat() * 360f,
      )
    }
  }

  var elapsedSec by remember { mutableFloatStateOf(0f) }

  LaunchedEffect(Unit) {
    val startNanos = withFrameNanos { it }
    while (elapsedSec < 3.6f) {
      withFrameNanos { frameNanos ->
        elapsedSec = (frameNanos - startNanos) / 1_000_000_000f
      }
    }
  }

  if (elapsedSec < 3.5f) {
    Canvas(modifier = modifier.fillMaxSize()) {
      val gravity = 620f
      val alpha = (1f - (elapsedSec / 3.5f).coerceIn(0f, 1f)).coerceIn(0f, 1f)
      for (p in particles) {
        val x = size.width * p.startXFraction + p.vx * elapsedSec
        val y = size.height * p.startYFraction + p.vy * elapsedSec + 0.5f * gravity * elapsedSec * elapsedSec
        if (y <= size.height + 40f) {
          val rot = p.initialRotation + p.rotationSpeed * elapsedSec
          rotate(degrees = rot, pivot = Offset(x, y)) {
            drawRect(
              color = p.color.copy(alpha = alpha * 0.92f),
              topLeft = Offset(x - p.size / 2f, y - p.size * 0.3f),
              size = Size(p.size, p.size * 0.6f),
            )
          }
        }
      }
    }
  }
}
