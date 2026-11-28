package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ChemistryChallengeSession
import com.example.ui.components.formatTimer
import com.example.ui.components.rememberInteractionSource
import com.example.ui.components.rememberPressScaleModifier
import com.example.ui.theme.LocalMinesweeperPalette
import com.example.ui.theme.MonoFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChemistryChallengeScreen(
  session: ChemistryChallengeSession,
  favoriteIds: Set<String>,
  onSelectOption: (String) -> Unit,
  onNextQuestion: () -> Unit,
  onToggleFavorite: (String) -> Unit,
  onRestart: () -> Unit,
  onExit: () -> Unit,
) {
  val palette = LocalMinesweeperPalette.current
  val shakeOffset = remember(session.questionIndex) { Animatable(0f) }

  LaunchedEffect(session.questionIndex, session.isAnswerCorrect) {
    if (session.isAnswerCorrect == false) {
      val deltas = listOf(-16f, 16f, -10f, 10f, 0f)
      for (d in deltas) {
        shakeOffset.animateTo(d, animationSpec = tween(42))
      }
    }
  }

  BackHandler { onExit() }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(text = "Chemistry Challenge", style = MaterialTheme.typography.titleLarge)
            Text(
              text = "Độ khó: ${session.currentTier.displayName} • ${formatTimer(session.elapsedSeconds)}",
              style = MaterialTheme.typography.labelSmall,
              color = palette.accentCyan,
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onExit,
            modifier = Modifier.size(48.dp).testTag("chem_challenge_back_button"),
          ) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Thoát")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 580.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // HUD Bar: Lives, Streak, Score
        Surface(
          modifier =
            Modifier.fillMaxWidth().border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp)),
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              repeat(session.maxLives) { idx ->
                Icon(
                  imageVector =
                    if (idx < session.livesRemaining) Icons.Rounded.Favorite
                    else Icons.Rounded.FavoriteBorder,
                  contentDescription = null,
                  tint =
                    if (idx < session.livesRemaining) palette.mineColor
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = palette.warningColor,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Combo ${session.streak}",
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.titleSmall,
                color = palette.warningColor,
              )
            }
            Text(
              text = "${session.score} đ",
              fontFamily = MonoFontFamily,
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.titleMedium,
              color = palette.accentCyan,
            )
          }
        }

        if (session.isFinished && session.selectedOption == null || (session.isFinished && session.livesRemaining <= 0)) {
          // Summary card when lives == 0 (or after final answer viewed)
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .border(1.5.dp, palette.accentCyan.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                .testTag("chem_challenge_summary"),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
          ) {
            Column(
              modifier = Modifier.padding(22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = palette.warningColor,
                modifier = Modifier.size(48.dp),
              )
              Text(
                text = "Hoàn thành thử thách!",
                style = MaterialTheme.typography.headlineSmall,
              )
              Text(
                text =
                  "Điểm: ${session.score} • Đúng ${session.correctCount}/${session.answeredCount} • Best Combo: ${session.bestStreak}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              session.currentQuestion?.let { lastQ ->
                if (session.selectedOption != null) {
                  Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text(
                      text = "Giải thích câu cuối: ${lastQ.explanation}",
                      style = MaterialTheme.typography.bodySmall,
                      modifier = Modifier.padding(12.dp),
                    )
                  }
                }
              }
              Button(
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("chem_challenge_restart_button"),
                shape = RoundedCornerShape(14.dp),
              ) {
                Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Thử thách lại")
              }
              OutlinedButton(
                onClick = onExit,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
              ) {
                Icon(imageVector = Icons.Rounded.Home, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Về trang chủ")
              }
            }
          }
        } else {
          val question = session.currentQuestion
          if (question != null) {
            val isFavorite = question.id in favoriteIds
            val isAnswered = session.selectedOption != null
            val isCorrect = session.isAnswerCorrect == true

            Surface(
              modifier =
                Modifier.fillMaxWidth()
                  .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                  .border(
                    width = 1.5.dp,
                    color =
                      when (session.isAnswerCorrect) {
                        true -> palette.victoryColor
                        false -> palette.mineColor
                        null -> palette.subtleBorder
                      },
                    shape = RoundedCornerShape(22.dp),
                  ),
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(22.dp),
            ) {
              Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Câu #${session.questionIndex} • Lớp ${question.grade}",
                      style = MaterialTheme.typography.labelLarge,
                      color = palette.accentCyan,
                    )
                    Text(
                      text = "${question.topic} • ${question.questionType}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  IconButton(
                    onClick = { onToggleFavorite(question.id) },
                    modifier = Modifier.size(48.dp),
                  ) {
                    Icon(
                      imageVector =
                        if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                      contentDescription = "Yêu thích",
                      tint =
                        if (isFavorite) palette.mineColor
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }

                Surface(
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = question.question,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(14.dp),
                  )
                }

                val optionKeys = listOf("A", "B", "C", "D")
                for (rowKeys in optionKeys.chunked(2)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    for (key in rowKeys) {
                      val optionText = question.options[key] ?: continue
                      val optNum = optionText.toIntOrNull()
                      val isSelected = session.selectedOption == key
                      val isTrueAnswer = question.correctAnswer == key
                      val containerColor =
                        animateColorAsState(
                          targetValue =
                            when {
                              isAnswered && isTrueAnswer -> palette.victoryColor.copy(alpha = 0.24f)
                              isAnswered && isSelected && !isTrueAnswer ->
                                palette.mineColor.copy(alpha = 0.24f)
                              else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                            },
                          label = "cc_bg_$key",
                        )
                      val borderColor =
                        animateColorAsState(
                          targetValue =
                            when {
                              isAnswered && isTrueAnswer -> palette.victoryColor
                              isAnswered && isSelected && !isTrueAnswer -> palette.mineColor
                              else -> palette.subtleBorder
                            },
                          label = "cc_border_$key",
                        )
                      val interaction = rememberInteractionSource()
                      Surface(
                        onClick = { onSelectOption(key) },
                        enabled = !isAnswered,
                        interactionSource = interaction,
                        modifier =
                          Modifier.weight(1f)
                            .heightIn(min = 60.dp)
                            .then(rememberPressScaleModifier(interaction))
                            .border(1.4.dp, borderColor.value, RoundedCornerShape(16.dp))
                            .testTag("cc_option_$key"),
                        color = containerColor.value,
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
                                .background(palette.accentCyan.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                          ) {
                            Text(
                              text = key,
                              fontFamily = MonoFontFamily,
                              fontWeight = FontWeight.Bold,
                              color = palette.accentCyan,
                            )
                          }
                          Text(
                            text = optionText,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color =
                              if (optNum != null) palette.numberColor(optNum)
                              else MaterialTheme.colorScheme.onSurface,
                          )
                          Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                            if (isAnswered && isTrueAnswer) {
                              Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = palette.victoryColor,
                                modifier = Modifier.size(18.dp),
                              )
                            } else if (isAnswered && isSelected) {
                              Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = palette.mineColor,
                                modifier = Modifier.size(18.dp),
                              )
                            }
                          }
                        }
                      }
                    }
                  }
                }

                if (isAnswered) {
                  Surface(
                    color =
                      (if (isCorrect) palette.victoryColor else palette.mineColor).copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(
                      modifier = Modifier.padding(12.dp),
                      verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Text(
                        text =
                          if (isCorrect) "Chính xác! +${session.lastPointsEarned} điểm"
                          else "Chưa đúng! Đáp án là ${question.correctAnswer} (${question.options[question.correctAnswer]})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isCorrect) palette.victoryColor else palette.mineColor,
                      )
                      Text(
                        text = question.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                      )
                    }
                  }

                  Button(
                    onClick = onNextQuestion,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("cc_next_button"),
                    shape = RoundedCornerShape(14.dp),
                  ) {
                    Text(text = "Câu tiếp theo")
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
