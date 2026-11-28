package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.CellState
import com.example.domain.model.GameState
import com.example.domain.model.GameStatus
import com.example.domain.model.MoveOutcome
import com.example.ui.theme.LocalMinesweeperPalette
import com.example.ui.theme.MonoFontFamily
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MinesweeperBoard(
  gameState: GameState,
  resetZoomTrigger: Int,
  onCellTap: (Int, Int) -> Unit,
  onCellLongPress: (Int, Int) -> Unit,
  onZoomChanged: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalMinesweeperPalette.current
  val shakeOffset = remember { Animatable(0f) }

  LaunchedEffect(gameState.lastActionId) {
    if (gameState.lastOutcome == MoveOutcome.EXPLODED) {
      val sequence = listOf(-14f, 14f, -10f, 10f, -6f, 6f, -2f, 0f)
      for (x in sequence) {
        shakeOffset.animateTo(x, tween(durationMillis = 36))
      }
    }
  }

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .graphicsLayer { translationX = shakeOffset.value }
        .clip(RoundedCornerShape(18.dp))
        .background(palette.boardBackground)
        .border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp)),
    contentAlignment = Alignment.Center,
  ) {
    val density = LocalDensity.current
    val horizontalPadDp = 12.dp
    val verticalPadDp = 12.dp
    val spacingDp = if (gameState.width > 18) 2.5.dp else 3.5.dp

    val availWidthPx = with(density) { (maxWidth - horizontalPadDp * 2).toPx().coerceAtLeast(120f) }
    val availHeightPx = with(density) { (maxHeight - verticalPadDp * 2).toPx().coerceAtLeast(120f) }
    val spacingPx = with(density) { spacingDp.toPx() }

    val fitCellPx =
      minOf(
        (availWidthPx - spacingPx * (gameState.width - 1)) / gameState.width,
        (availHeightPx - spacingPx * (gameState.height - 1)) / gameState.height,
      )

    val minTouchCellPx = with(density) { 29.dp.toPx() }
    val maxCellPx = with(density) { 46.dp.toPx() }
    val baseCellPx = fitCellPx.coerceIn(minTouchCellPx, maxCellPx)
    val baseCellDp = with(density) { baseCellPx.toDp() }

    val boardWidthPx = baseCellPx * gameState.width + spacingPx * (gameState.width - 1)
    val boardHeightPx = baseCellPx * gameState.height + spacingPx * (gameState.height - 1)

    val fitScale =
      minOf(availWidthPx / boardWidthPx, availHeightPx / boardHeightPx).coerceIn(0.45f, 1f)
    val needsPanInitially = boardWidthPx > availWidthPx + 4f || boardHeightPx > availHeightPx + 4f

    var scale by remember(gameState.width, gameState.height) { mutableFloatStateOf(1f) }
    var offsetX by remember(gameState.width, gameState.height) { mutableFloatStateOf(0f) }
    var offsetY by remember(gameState.width, gameState.height) { mutableFloatStateOf(0f) }
    var fitModeActive by remember(gameState.width, gameState.height) { mutableStateOf(false) }

    LaunchedEffect(resetZoomTrigger) {
      if (resetZoomTrigger > 0) {
        if (needsPanInitially && !fitModeActive) {
          scale = fitScale
          offsetX = 0f
          offsetY = 0f
          fitModeActive = true
        } else {
          scale = 1f
          offsetX = 0f
          offsetY = 0f
          fitModeActive = false
        }
      }
    }

    LaunchedEffect(scale, needsPanInitially) {
      onZoomChanged(needsPanInitially || kotlin.math.abs(scale - 1f) > 0.05f)
    }

    fun clampOffsets(rawX: Float, rawY: Float, currentScale: Float): Pair<Float, Float> {
      val scaledW = boardWidthPx * currentScale
      val scaledH = boardHeightPx * currentScale
      val maxPanX = ((scaledW - availWidthPx) / 2f).coerceAtLeast(0f)
      val maxPanY = ((scaledH - availHeightPx) / 2f).coerceAtLeast(0f)
      return rawX.coerceIn(-maxPanX, maxPanX) to rawY.coerceIn(-maxPanY, maxPanY)
    }

    val gestureModifier =
      Modifier.pointerInput(gameState.width, gameState.height, fitScale) {
        detectTransformGestures { _, pan, zoom, _ ->
          val minScale = minOf(fitScale, 1f)
          val newScale = (scale * zoom).coerceIn(minScale, 2.4f)
          val (cx, cy) = clampOffsets(offsetX + pan.x, offsetY + pan.y, newScale)
          scale = newScale
          offsetX = cx
          offsetY = cy
          fitModeActive = kotlin.math.abs(newScale - fitScale) < 0.05f && fitScale < 0.98f
        }
      }

    Box(
      modifier = Modifier.fillMaxSize().then(gestureModifier),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier =
          Modifier.graphicsLayer {
              scaleX = scale
              scaleY = scale
              translationX = offsetX
              translationY = offsetY
            }
            .padding(horizontal = horizontalPadDp, vertical = verticalPadDp),
        verticalArrangement = Arrangement.spacedBy(spacingDp),
      ) {
        for (row in 0 until gameState.height) {
          Row(horizontalArrangement = Arrangement.spacedBy(spacingDp)) {
            for (col in 0 until gameState.width) {
              val index = row * gameState.width + col
              val cell = gameState.cells[index]
              key(index) {
                MineCellView(
                  cell = cell,
                  cellSize = baseCellDp,
                  gameStatus = gameState.status,
                  onTap = { onCellTap(row, col) },
                  onLongPress = { onCellLongPress(row, col) },
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MineCellView(
  cell: CellState,
  cellSize: Dp,
  gameStatus: GameStatus,
  onTap: () -> Unit,
  onLongPress: () -> Unit,
) {
  val palette = LocalMinesweeperPalette.current
  val cornerRadius = (cellSize * 0.22f).coerceIn(4.dp, 9.dp)
  val isCheckerAlt = (cell.row + cell.col) % 2 == 1

  val revealProgress by
    animateFloatAsState(
      targetValue = if (cell.isRevealed) 1f else 0f,
      animationSpec =
        tween(
          durationMillis = if (cell.isRevealed) 200 else 100,
          delayMillis = if (cell.isRevealed) cell.revealDelayOrder * 22 else 0,
          easing = FastOutSlowInEasing,
        ),
      label = "cell_reveal",
    )

  val flagScale by
    animateFloatAsState(
      targetValue = if (cell.isFlagged) 1f else 0f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
      label = "flag_scale",
    )

  val isChemLocked = cell.isRevealed && !cell.isMine && cell.adjacentMines > 0 && cell.isChemistryLocked

  val cellDesc =
    when {
      cell.isExploded -> "Exploded mine at row ${cell.row + 1} column ${cell.col + 1}"
      cell.isWrongFlag -> "Wrong flag at row ${cell.row + 1} column ${cell.col + 1}"
      cell.isFlagged -> "Flagged cell at row ${cell.row + 1} column ${cell.col + 1}"
      cell.isPending -> "Active chemistry challenge at row ${cell.row + 1} column ${cell.col + 1}"
      isChemLocked -> "Chemistry sealed numbered cell at row ${cell.row + 1} column ${cell.col + 1}"
      !cell.isRevealed -> "Hidden cell at row ${cell.row + 1} column ${cell.col + 1}"
      cell.isMine -> "Mine at row ${cell.row + 1} column ${cell.col + 1}"
      cell.adjacentMines == 0 -> "Empty open cell at row ${cell.row + 1} column ${cell.col + 1}"
      else -> "${cell.displayNumber} adjacent mines at row ${cell.row + 1} column ${cell.col + 1}"
    }

  val isInteractive =
    (gameStatus == GameStatus.READY || gameStatus == GameStatus.PLAYING) && !cell.isPending

  val backgroundColor =
    when {
      cell.isExploded -> palette.mineExplodedBg
      cell.isWrongFlag -> palette.wrongFlagBg
      cell.isPending -> palette.accentCyan.copy(alpha = 0.28f)
      isChemLocked -> palette.accentCyan.copy(alpha = 0.14f)
      cell.isRevealed -> if (isCheckerAlt) palette.openCellAlt else palette.openCell
      else -> palette.hiddenCell
    }

  Box(
    modifier =
      Modifier.size(cellSize)
        .testTag("cell_${cell.row}_${cell.col}")
        .semantics { contentDescription = cellDesc }
        .clip(RoundedCornerShape(cornerRadius))
        .background(backgroundColor)
        .drawBehind {
          val radiusPx = cornerRadius.toPx()
          if (cell.isPending) {
            drawRoundRect(
              color = palette.accentCyan,
              cornerRadius = CornerRadius(radiusPx, radiusPx),
              style = Stroke(width = 3.4f),
            )
          } else if (isChemLocked) {
            // Distinct dashed/double-accent border + corner indicator so Chemistry-numbered cells stand out clearly
            drawRoundRect(
              color = palette.accentCyan.copy(alpha = 0.78f),
              cornerRadius = CornerRadius(radiusPx, radiusPx),
              style = Stroke(width = 2.4f),
            )
            drawRoundRect(
              color = palette.warningColor.copy(alpha = 0.28f),
              topLeft = Offset(3f, 3f),
              size = Size(size.width - 6f, size.height - 6f),
              cornerRadius = CornerRadius((radiusPx - 2f).coerceAtLeast(2f), (radiusPx - 2f).coerceAtLeast(2f)),
              style = Stroke(width = 1.2f),
            )
            drawCircle(
              color = palette.warningColor,
              radius = (size.minDimension * 0.085f).coerceAtLeast(2.2f),
              center = Offset(size.width * 0.80f, size.height * 0.20f),
            )
          } else if (!cell.isRevealed && !cell.isWrongFlag) {
            // Subtle top highlight & bottom bevel for tactile keycap feel
            drawLine(
              color = palette.hiddenCellHighlight,
              start = Offset(radiusPx * 0.5f, 1.5f),
              end = Offset(size.width - radiusPx * 0.5f, 1.5f),
              strokeWidth = 2.2f,
            )
            drawRoundRect(
              color = palette.hiddenCellPressed,
              cornerRadius = CornerRadius(radiusPx, radiusPx),
              style = Stroke(width = 1.4f),
            )
          } else {
            drawRoundRect(
              color = palette.openCellBorder.copy(alpha = 0.55f),
              cornerRadius = CornerRadius(radiusPx, radiusPx),
              style = Stroke(width = 1f),
            )
          }
        }
        .combinedClickable(
          enabled = isInteractive,
          onClick = onTap,
          onLongClick = onLongPress,
        ),
    contentAlignment = Alignment.Center,
  ) {
    when {
      cell.isPending -> {
        val numberSp = (cellSize.value * 0.50f).coerceIn(11f, 20f).sp
        Text(
          text = "?",
          color = palette.accentCyan,
          fontFamily = MonoFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = numberSp,
          textAlign = TextAlign.Center,
        )
      }
      isChemLocked -> {
        Icon(
          imageVector = Icons.Rounded.Science,
          contentDescription = null,
          tint = palette.accentCyan,
          modifier =
            Modifier.size(cellSize * 0.56f).graphicsLayer {
              val s = 0.78f + 0.22f * revealProgress
              scaleX = s
              scaleY = s
              alpha = revealProgress
            },
        )
      }
      cell.isRevealed && cell.isMine -> {
        MineSymbol(
          mineColor = if (cell.isExploded) Color(0xFF991B1B) else palette.mineColor,
          coreColor = if (cell.isExploded) Color(0xFFFEF2F2) else palette.accentCyan,
          modifier = Modifier.size(cellSize * 0.62f),
        )
      }
      cell.isWrongFlag -> {
        WrongFlagSymbol(
          flagColor = palette.flagColor,
          crossColor = palette.mineColor,
          modifier = Modifier.size(cellSize * 0.62f),
        )
      }
      cell.isRevealed && cell.displayNumber > 0 -> {
        val displayed = cell.displayNumber
        val numberSp = (cellSize.value * 0.52f).coerceIn(12f, 22f).sp
        Text(
          text = displayed.toString(),
          color = palette.numberColor(displayed),
          fontFamily = MonoFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = numberSp,
          textAlign = TextAlign.Center,
          modifier =
            Modifier.graphicsLayer {
              val s = 0.72f + 0.28f * revealProgress
              scaleX = s
              scaleY = s
              alpha = revealProgress
            },
        )
      }
      cell.isFlagged || flagScale > 0.02f -> {
        FlagSymbol(
          flagColor = palette.flagColor,
          poleColor = MaterialTheme.colorScheme.onSurface,
          modifier =
            Modifier.size(cellSize * 0.58f).graphicsLayer {
              scaleX = flagScale
              scaleY = flagScale
              alpha = flagScale.coerceIn(0f, 1f)
            },
        )
      }
    }
  }
}

@Composable
fun FlagSymbol(
  flagColor: Color,
  poleColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    // Pole
    drawLine(
      color = poleColor,
      start = Offset(w * 0.28f, h * 0.14f),
      end = Offset(w * 0.28f, h * 0.86f),
      strokeWidth = (w * 0.11f).coerceAtLeast(2f),
      cap = StrokeCap.Round,
    )
    // Base
    drawLine(
      color = poleColor,
      start = Offset(w * 0.16f, h * 0.86f),
      end = Offset(w * 0.44f, h * 0.86f),
      strokeWidth = (w * 0.11f).coerceAtLeast(2f),
      cap = StrokeCap.Round,
    )
    // Pennant
    val path =
      Path().apply {
        moveTo(w * 0.30f, h * 0.16f)
        lineTo(w * 0.86f, h * 0.34f)
        lineTo(w * 0.30f, h * 0.54f)
        close()
      }
    drawPath(path = path, color = flagColor)
  }
}

@Composable
fun MineSymbol(
  mineColor: Color,
  coreColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension * 0.27f
    val spikeOuter = size.minDimension * 0.46f

    // 8 spikes
    for (i in 0 until 8) {
      val angle = i * (Math.PI / 4.0)
      val x1 = cx + (cos(angle) * r * 0.7f).toFloat()
      val y1 = cy + (sin(angle) * r * 0.7f).toFloat()
      val x2 = cx + (cos(angle) * spikeOuter).toFloat()
      val y2 = cy + (sin(angle) * spikeOuter).toFloat()
      drawLine(
        color = mineColor,
        start = Offset(x1, y1),
        end = Offset(x2, y2),
        strokeWidth = (size.minDimension * 0.10f).coerceAtLeast(2f),
        cap = StrokeCap.Round,
      )
    }

    drawCircle(color = mineColor, radius = r, center = Offset(cx, cy))
    drawCircle(
      color = coreColor,
      radius = r * 0.36f,
      center = Offset(cx - r * 0.18f, cy - r * 0.18f),
    )
  }
}

@Composable
private fun WrongFlagSymbol(
  flagColor: Color,
  crossColor: Color,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    FlagSymbol(
      flagColor = flagColor.copy(alpha = 0.55f),
      poleColor = Color(0xFF334155),
      modifier = Modifier.fillMaxSize(),
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
      val pad = size.minDimension * 0.14f
      val stroke = (size.minDimension * 0.13f).coerceAtLeast(2.5f)
      drawLine(
        color = crossColor,
        start = Offset(pad, pad),
        end = Offset(size.width - pad, size.height - pad),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = crossColor,
        start = Offset(size.width - pad, pad),
        end = Offset(pad, size.height - pad),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
      )
    }
  }
}
