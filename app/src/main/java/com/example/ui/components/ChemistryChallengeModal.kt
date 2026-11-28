package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ActiveChemistryChallenge
import com.example.domain.model.ChemistryQuestion
import com.example.ui.theme.LocalMinesweeperPalette
import com.example.ui.theme.MonoFontFamily
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun ChemistryChallengeOverlay(
  challenge: ActiveChemistryChallenge,
  question: ChemistryQuestion,
  isFavorite: Boolean = false,
  onToggleFavorite: () -> Unit = {},
  onSelectOption: (String) -> Unit,
  onCompleteSolved: () -> Unit,
  onRetryQuestion: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalMinesweeperPalette.current
  val shakeOffset = remember(challenge.questionId) { Animatable(0f) }

  val targetScale =
    if (challenge.isAnswerCorrect == true) 1.02f else 1f
  val pulseScale by
    animateFloatAsState(
      targetValue = targetScale,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "correct_pulse_scale",
    )

  LaunchedEffect(challenge.questionId, challenge.isAnswerCorrect) {
    if (challenge.isAnswerCorrect == false) {
      val deltas = listOf(-18f, 18f, -12f, 12f, -6f, 0f)
      for (d in deltas) {
        shakeOffset.animateTo(d, animationSpec = tween(42))
      }
    }
  }

  LaunchedEffect(challenge.questionId, challenge.selectedOption, challenge.isAnswerCorrect) {
    if (challenge.selectedOption != null && challenge.isAnswerCorrect == true) {
      delay(1350L)
      onCompleteSolved()
    }
  }

  val frameBorderColors =
    when (challenge.isAnswerCorrect) {
      true -> listOf(palette.victoryColor, palette.accentCyan)
      false -> listOf(palette.mineColor, palette.warningColor)
      null -> listOf(palette.accentCyan.copy(alpha = 0.78f), palette.warningColor.copy(alpha = 0.45f))
    }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.68f))
        .padding(16.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier =
        Modifier.widthIn(max = 440.dp)
          .fillMaxWidth()
          .scale(pulseScale)
          .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
          .border(
            width = if (challenge.isAnswerCorrect != null) 2.dp else 1.5.dp,
            brush = Brush.linearGradient(colors = frameBorderColors),
            shape = RoundedCornerShape(24.dp),
          )
          .testTag("chemistry_challenge_popup"),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
      shape = RoundedCornerShape(24.dp),
      tonalElevation = 12.dp,
    ) {
      QuestionStepContent(
        challenge = challenge,
        question = question,
        isFavorite = isFavorite,
        onToggleFavorite = onToggleFavorite,
        onSelectOption = onSelectOption,
        onCompleteSolved = onCompleteSolved,
        onRetryQuestion = onRetryQuestion,
        onDismiss = onDismiss,
      )
    }
  }
}

@Composable
private fun QuestionStepContent(
  challenge: ActiveChemistryChallenge,
  question: ChemistryQuestion,
  isFavorite: Boolean,
  onToggleFavorite: () -> Unit,
  onSelectOption: (String) -> Unit,
  onCompleteSolved: () -> Unit,
  onRetryQuestion: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalMinesweeperPalette.current
  var showWrongExplanation by remember(challenge.questionId) { mutableStateOf(false) }
  var showGlossarySheet by remember { mutableStateOf(false) }

  val diffColor =
    when (question.difficulty.lowercase()) {
      "easy" -> palette.victoryColor
      "normal" -> palette.accentCyan
      "hard" -> palette.warningColor
      else -> palette.mineColor
    }

  Column(
    modifier = Modifier.fillMaxWidth().padding(18.dp).verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // HEADER
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f),
      ) {
        Surface(
          color = palette.accentCyan.copy(alpha = 0.16f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.size(36.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Science,
              contentDescription = null,
              tint = palette.accentCyan,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Column {
          Text(
            text = "GIẢI MÃ SỐ Ô (1–8)",
            style = MaterialTheme.typography.labelLarge,
            color = palette.accentCyan,
          )
          Text(
            text = "Lớp ${question.grade} • ${question.topic}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
          color = diffColor.copy(alpha = 0.16f),
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = question.difficulty,
            style = MaterialTheme.typography.labelSmall,
            color = diffColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        IconButton(
          onClick = { showGlossarySheet = true },
          modifier = Modifier.size(48.dp).testTag("challenge_glossary_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoStories,
            contentDescription = "Tra cứu từ điển Hóa học",
            tint = palette.accentCyan,
          )
        }
        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier.size(48.dp).testTag("challenge_favorite_button"),
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = if (isFavorite) "Bỏ yêu thích" else "Đánh dấu yêu thích",
            tint = if (isFavorite) palette.mineColor else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.size(48.dp).testTag("challenge_close_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close challenge",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    if (showGlossarySheet) {
      GlossaryBottomSheet(
        initialQuery = question.topic,
        onDismiss = { showGlossarySheet = false },
      )
    }

    // CONTENT: QUESTION
    Surface(
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = question.question,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(14.dp),
      )
    }

    // NUMERIC OPTIONS (1..8) IN 2x2 GRID
    val optionKeys = listOf("A", "B", "C", "D")
    val isAnswered = challenge.selectedOption != null
    val isSolved = challenge.isAnswerCorrect == true

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      for (rowKeys in optionKeys.chunked(2)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          for (key in rowKeys) {
            val optionText = question.options[key] ?: continue
            val optionNumber = optionText.toIntOrNull()
            val isSelected = challenge.selectedOption == key
            val isTrueAnswer = question.correctAnswer == key

            val containerColor by
              animateColorAsState(
                targetValue =
                  when {
                    isSolved && isTrueAnswer -> palette.victoryColor.copy(alpha = 0.24f)
                    isAnswered && isSelected && !isTrueAnswer -> palette.mineColor.copy(alpha = 0.24f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                  },
                label = "opt_bg_$key",
              )

            val borderColor by
              animateColorAsState(
                targetValue =
                  when {
                    isSolved && isTrueAnswer -> palette.victoryColor
                    isAnswered && isSelected && !isTrueAnswer -> palette.mineColor
                    else -> palette.subtleBorder
                  },
                label = "opt_border_$key",
              )

            val interaction = rememberInteractionSource()
            Surface(
              onClick = { onSelectOption(key) },
              enabled = !isAnswered,
              interactionSource = interaction,
              modifier =
                Modifier.weight(1f)
                  .heightIn(min = 62.dp)
                  .then(rememberPressScaleModifier(interaction))
                  .border(1.4.dp, borderColor, RoundedCornerShape(16.dp))
                  .testTag("option_$key"),
              color = containerColor,
              shape = RoundedCornerShape(16.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Box(
                  modifier =
                    Modifier.size(28.dp)
                      .clip(CircleShape)
                      .background(
                        when {
                          isSolved && isTrueAnswer -> palette.victoryColor
                          isAnswered && isSelected -> palette.mineColor
                          else -> palette.accentCyan.copy(alpha = 0.16f)
                        }
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = key,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      if ((isSolved && isTrueAnswer) || (isAnswered && isSelected)) Color.White
                      else palette.accentCyan,
                  )
                }

                Text(
                  text = optionText,
                  fontFamily = MonoFontFamily,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 24.sp,
                  color =
                    if (optionNumber != null) palette.numberColor(optionNumber)
                    else MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.Center,
                )

                Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                  if (isSolved && isTrueAnswer) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = "Correct",
                      tint = palette.victoryColor,
                      modifier = Modifier.size(20.dp),
                    )
                  } else if (isAnswered && isSelected && !isTrueAnswer) {
                    Icon(
                      imageVector = Icons.Rounded.Cancel,
                      contentDescription = "Incorrect",
                      tint = palette.mineColor,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // FEEDBACK & ACTIONS
    if (isAnswered) {
      if (isSolved) {
        Surface(
          color = palette.victoryColor.copy(alpha = 0.14f),
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, palette.victoryColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .testTag("challenge_feedback_banner"),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "Chính xác! Số của ô là ${challenge.targetNumber}",
              style = MaterialTheme.typography.labelLarge,
              color = palette.victoryColor,
            )
            Text(
              text = question.explanation,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Button(
          onClick = onCompleteSolved,
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("challenge_unlock_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = palette.victoryColor),
        ) {
          Icon(imageVector = Icons.Rounded.LockOpen, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Mở ô số ${challenge.targetNumber}",
            style = MaterialTheme.typography.titleMedium,
          )
        }
      } else {
        Surface(
          color = palette.mineColor.copy(alpha = 0.14f),
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, palette.mineColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .testTag("challenge_feedback_banner"),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Chưa chính xác!",
                style = MaterialTheme.typography.labelLarge,
                color = palette.mineColor,
              )
              TextButton(
                onClick = { showWrongExplanation = !showWrongExplanation },
                modifier = Modifier.testTag("challenge_toggle_explanation_button"),
              ) {
                Text(text = if (showWrongExplanation) "Ẩn giải thích" else "Xem giải thích")
              }
            }
            Text(
              text =
                if (showWrongExplanation) {
                  question.explanation
                } else {
                  "Ô vẫn đang khóa. Hãy thử một câu hỏi khác để tìm đúng số (1–8) của ô này!"
                },
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.weight(1f).height(48.dp).testTag("challenge_close_after_wrong_button"),
            shape = RoundedCornerShape(14.dp),
          ) {
            Text(text = "Để sau")
          }
          Button(
            onClick = onRetryQuestion,
            modifier = Modifier.weight(1.4f).height(48.dp).testTag("challenge_retry_button"),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "Thử câu khác")
          }
        }
      }
    } else {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Câu #${challenge.questionNumber} • Ô (${challenge.row + 1}, ${challenge.col + 1})",
          fontFamily = MonoFontFamily,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = question.questionType,
          style = MaterialTheme.typography.labelSmall,
          color = palette.accentCyan,
        )
      }
    }
  }
}
