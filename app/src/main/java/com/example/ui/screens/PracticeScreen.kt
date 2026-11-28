package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ChemistryDifficulty
import com.example.domain.model.ChemistryGradeScope
import com.example.domain.model.ChemistryQuestionType
import com.example.domain.model.PracticeSessionState
import com.example.ui.components.GlossaryBottomSheet
import com.example.ui.components.rememberInteractionSource
import com.example.ui.components.rememberPressScaleModifier
import com.example.ui.theme.LocalMinesweeperPalette
import com.example.ui.theme.MonoFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
  session: PracticeSessionState,
  favoriteIds: Set<String>,
  onUpdateGradeScope: (ChemistryGradeScope) -> Unit,
  onUpdateDifficulty: (ChemistryDifficulty) -> Unit,
  onUpdateType: (ChemistryQuestionType) -> Unit,
  onToggleFavoritesOnly: (Boolean) -> Unit,
  onSelectOption: (String) -> Unit,
  onNextQuestion: () -> Unit,
  onToggleFavorite: (String) -> Unit,
  onBackClick: () -> Unit,
) {
  val palette = LocalMinesweeperPalette.current
  val shakeOffset = remember(session.currentQuestion?.id) { Animatable(0f) }
  var showGlossary by remember { mutableStateOf(false) }

  LaunchedEffect(session.currentQuestion?.id, session.isAnswerCorrect) {
    if (session.isAnswerCorrect == false) {
      val deltas = listOf(-16f, 16f, -10f, 10f, 0f)
      for (d in deltas) {
        shakeOffset.animateTo(d, animationSpec = tween(42))
      }
    }
  }

  BackHandler { onBackClick() }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(text = "Luyện tập Hóa học", style = MaterialTheme.typography.titleLarge)
            Text(
              text = "Không có mìn • Đúng ${session.correctCount}/${session.answeredCount} • Chuỗi ${session.streak}",
              style = MaterialTheme.typography.labelSmall,
              color = palette.victoryColor,
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(48.dp).testTag("practice_back_button"),
          ) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại")
          }
        },
        actions = {
          IconButton(
            onClick = { showGlossary = true },
            modifier = Modifier.size(48.dp).testTag("practice_glossary_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoStories,
              contentDescription = "Tra cứu từ điển Hóa học",
              tint = palette.accentCyan,
            )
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
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Filter Chips: Favorites + Grade Scope
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = session.favoritesOnly,
            onClick = { onToggleFavoritesOnly(!session.favoritesOnly) },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = if (session.favoritesOnly) palette.mineColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
              )
            },
            label = { Text("Yêu thích (${favoriteIds.size})") },
            modifier = Modifier.testTag("practice_filter_favorites"),
          )
          ChemistryGradeScope.entries.forEach { scope ->
            FilterChip(
              selected = session.selectedGradeScope == scope,
              onClick = { onUpdateGradeScope(scope) },
              label = { Text(scope.displayName) },
            )
          }
        }

        // Filter Chips: Question Types (all 7 types)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ChemistryQuestionType.entries.forEach { type ->
            FilterChip(
              selected = session.selectedType == type,
              onClick = { onUpdateType(type) },
              label = { Text(type.displayName) },
              modifier = Modifier.testTag("practice_type_${type.name}"),
            )
          }
        }

        // Filter Chips: Difficulty
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ChemistryDifficulty.entries.forEach { diff ->
            FilterChip(
              selected = session.selectedDifficulty == diff,
              onClick = { onUpdateDifficulty(diff) },
              label = { Text(diff.displayName) },
            )
          }
        }

        val question = session.currentQuestion
        if (session.noMatchingQuestions || question == null) {
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .border(1.dp, palette.subtleBorder, RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.MenuBook,
                contentDescription = null,
                tint = palette.accentCyan,
                modifier = Modifier.size(44.dp),
              )
              Text(
                text = "Chưa có câu hỏi phù hợp bộ lọc",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text =
                  if (session.favoritesOnly) "Hãy nhấn biểu tượng trái tim ❤️ trong khi chơi để lưu câu hỏi yêu thích!"
                  else "Thử mở rộng phạm vi lớp hoặc chọn 'Tất cả dạng bài'.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        } else {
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
                    text = "Lớp ${question.grade} • ${question.difficulty}",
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
                  modifier = Modifier.size(48.dp).testTag("practice_favorite_button"),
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
                    val bg =
                      animateColorAsState(
                        targetValue =
                          when {
                            isAnswered && isTrueAnswer -> palette.victoryColor.copy(alpha = 0.24f)
                            isAnswered && isSelected && !isTrueAnswer ->
                              palette.mineColor.copy(alpha = 0.24f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                          },
                        label = "pr_bg_$key",
                      )
                    val border =
                      animateColorAsState(
                        targetValue =
                          when {
                            isAnswered && isTrueAnswer -> palette.victoryColor
                            isAnswered && isSelected && !isTrueAnswer -> palette.mineColor
                            else -> palette.subtleBorder
                          },
                        label = "pr_border_$key",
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
                          .border(1.4.dp, border.value, RoundedCornerShape(16.dp))
                          .testTag("practice_option_$key"),
                      color = bg.value,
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
                        if (isCorrect) "Chính xác!"
                        else "Chưa đúng! Đáp án đúng là ${question.correctAnswer} (${question.options[question.correctAnswer]})",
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
                  modifier = Modifier.fillMaxWidth().height(50.dp).testTag("practice_next_button"),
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
        Spacer(modifier = Modifier.height(14.dp))
      }
    }
  }

  if (showGlossary) {
    GlossaryBottomSheet(
      initialQuery = session.currentQuestion?.topic.orEmpty(),
      onDismiss = { showGlossary = false },
    )
  }
}
