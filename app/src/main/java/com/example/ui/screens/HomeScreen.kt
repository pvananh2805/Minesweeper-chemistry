package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.prefs.UserSettings
import com.example.data.repository.SavedGamePreview
import com.example.data.repository.StatisticsSummary
import com.example.domain.model.ChemistryGradeScope
import com.example.ui.components.formatTimer
import com.example.ui.components.rememberInteractionSource
import com.example.ui.components.rememberPressScaleModifier
import com.example.ui.theme.LocalMinesweeperPalette
import com.example.ui.theme.MonoFontFamily

@Composable
fun HomeScreen(
  settings: UserSettings,
  statistics: StatisticsSummary,
  savedGamePreview: SavedGamePreview?,
  todayDateKey: String = "",
  onPlayClick: () -> Unit,
  onTimeAttackClick: () -> Unit = {},
  onChemistryChallengeClick: () -> Unit = {},
  onDailyChallengeClick: () -> Unit = {},
  onPracticeClick: () -> Unit = {},
  onContinueClick: () -> Unit,
  onSelectDifficultyClick: () -> Unit,
  onSelectQuestionDifficultyClick: () -> Unit = {},
  onStatisticsClick: () -> Unit,
  onGlossaryClick: () -> Unit = {},
  onSettingsClick: () -> Unit,
  onMinesweeperGuideClick: () -> Unit = {},
  onHowToPlayClick: () -> Unit,
) {
  val palette = LocalMinesweeperPalette.current
  val currentConfig = settings.currentGameConfig()
  val bgColor = MaterialTheme.colorScheme.background
  val accentColor = palette.accentCyan
  val dailyCompleted = todayDateKey.isNotEmpty() && todayDateKey in statistics.completedDailyDates
  val shortGradeLabel =
    when (settings.chemistryGradeScope) {
      ChemistryGradeScope.ALL_THCS_THPT -> "Lớp 8–12"
      ChemistryGradeScope.THCS -> "THCS 8–9"
      ChemistryGradeScope.THPT -> "THPT 10–12"
      else -> settings.chemistryGradeScope.displayName
    }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = bgColor,
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .drawBehind {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(accentColor.copy(alpha = 0.11f), Color.Transparent),
                  center = Offset(size.width * 0.5f, size.height * 0.12f),
                  radius = size.width * 0.68f,
                )
            )
          }
          .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 580.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Top Utility Bar
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(50),
            modifier = Modifier.border(1.dp, palette.subtleBorder, RoundedCornerShape(50)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = palette.accentCyan,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = "100% LOCAL • ${settings.elementTheme.symbol}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            IconButton(
              onClick = onMinesweeperGuideClick,
              modifier = Modifier.size(48.dp).testTag("home_book_guide_button"),
            ) {
              Icon(
                painter = painterResource(id = R.drawable.ic_book_circle),
                contentDescription = "Hướng dẫn cách chơi Dò mìn",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            IconButton(
              onClick = onHowToPlayClick,
              modifier = Modifier.size(48.dp).testTag("home_how_to_play_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                contentDescription = stringResource(R.string.how_to_play),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Compact, Crisp Brand Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Box(
            modifier =
              Modifier.size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.5.dp, palette.accentCyan.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_minesweeper_logo),
              contentDescription = stringResource(R.string.cd_minesweeper_logo),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = stringResource(R.string.app_name).uppercase(),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
            Text(
              text = "Dò mìn Hóa học • Lớp 8–12",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Clean Live Stats Strip
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, palette.subtleBorder, RoundedCornerShape(16.dp)),
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(16.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            HomeStatCell(
              label = "Số ván",
              value = statistics.totalGames.toString(),
            )
            Box(
              modifier = Modifier.size(width = 1.dp, height = 24.dp).background(palette.subtleBorder)
            )
            HomeStatCell(
              label = "Tỷ lệ thắng",
              value = "${statistics.winRatePercent}%",
              valueColor = palette.accentCyan,
            )
            Box(
              modifier = Modifier.size(width = 1.dp, height = 24.dp).background(palette.subtleBorder)
            )
            HomeStatCell(
              label = "Điểm cao",
              value = statistics.highScore.toString(),
              valueColor = palette.victoryColor,
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Continue Saved Match Card
        if (savedGamePreview != null) {
          val continueInteraction = rememberInteractionSource()
          Card(
            onClick = onContinueClick,
            interactionSource = continueInteraction,
            modifier =
              Modifier.fillMaxWidth()
                .then(rememberPressScaleModifier(continueInteraction))
                .testTag("home_continue_button"),
            shape = RoundedCornerShape(16.dp),
            colors =
              CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
              ),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
              ) {
                Box(
                  modifier =
                    Modifier.size(38.dp)
                      .clip(CircleShape)
                      .background(palette.accentCyan.copy(alpha = 0.2f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Restore,
                    contentDescription = null,
                    tint = palette.accentCyan,
                  )
                }
                Column {
                  Text(
                    text = "${stringResource(R.string.continue_game)} (${savedGamePreview.gameMode.displayName})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text =
                      "${savedGamePreview.difficultyName} • ${formatTimer(savedGamePreview.elapsedSeconds)} • ${savedGamePreview.remainingMines} mìn",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = palette.accentCyan,
              )
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
        }

        // Primary Hero Play Button
        val playInteraction = rememberInteractionSource()
        Button(
          onClick = onPlayClick,
          interactionSource = playInteraction,
          modifier =
            Modifier.fillMaxWidth()
              .height(62.dp)
              .then(rememberPressScaleModifier(playInteraction))
              .testTag("home_play_button"),
          shape = RoundedCornerShape(18.dp),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(26.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Classic Chemistry",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.weight(1f))
          Surface(
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
            shape = RoundedCornerShape(10.dp),
          ) {
            Text(
              text = "${currentConfig.title} ${currentConfig.width}×${currentConfig.height}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Two Big Horizontal Red Difficulty Buttons (same scale as main button, placed horizontally above other modes)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          RedDifficultyButton(
            title = "Difficulty Map",
            subtitle = "${currentConfig.title} (${currentConfig.width}×${currentConfig.height})",
            icon = Icons.Rounded.GridView,
            onClick = onSelectDifficultyClick,
            testTag = "home_difficulty_button",
            modifier = Modifier.weight(1f),
          )
          RedDifficultyButton(
            title = "Difficulty Question",
            subtitle = "${settings.chemistryDifficulty.displayName} • $shortGradeLabel",
            icon = Icons.Rounded.Science,
            onClick = onSelectQuestionDifficultyClick,
            testTag = "home_question_difficulty_button",
            modifier = Modifier.weight(1f),
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Other Modes Section Header
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Các chế độ khác",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = "4 chế độ",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Clean 2x2 Game Modes Grid (subtle card borders so screen stays calm and easy to read)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          GameModeCard(
            title = "Time Attack",
            subtitle = "Đua giờ (+5s/câu)",
            icon = Icons.Rounded.Timer,
            accent = palette.warningColor,
            onClick = onTimeAttackClick,
            testTag = "home_mode_time_attack",
            modifier = Modifier.weight(1f),
          )
          GameModeCard(
            title = "Chem Challenge",
            subtitle = "Chuỗi tăng dần",
            icon = Icons.Rounded.Bolt,
            accent = palette.flagColor,
            onClick = onChemistryChallengeClick,
            testTag = "home_mode_chem_challenge",
            modifier = Modifier.weight(1f),
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          GameModeCard(
            title = "Daily Challenge",
            subtitle = if (dailyCompleted) "Hôm nay: Đã xong ✓" else "Bảng & đề hôm nay",
            icon = if (dailyCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.CalendarToday,
            accent = if (dailyCompleted) palette.victoryColor else palette.accentCyan,
            onClick = onDailyChallengeClick,
            testTag = "home_mode_daily",
            modifier = Modifier.weight(1f),
          )
          GameModeCard(
            title = "Luyện tập",
            subtitle = "Không mìn • Tự chọn",
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            accent = palette.victoryColor,
            onClick = onPracticeClick,
            testTag = "home_mode_practice",
            modifier = Modifier.weight(1f),
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bottom Navigation Row: Statistics + Glossary + Settings
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val statsInteraction = rememberInteractionSource()
          OutlinedButton(
            onClick = onStatisticsClick,
            interactionSource = statsInteraction,
            modifier =
              Modifier.weight(1f)
                .height(50.dp)
                .then(rememberPressScaleModifier(statsInteraction))
                .testTag("home_statistics_button"),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            border = BorderStroke(1.dp, palette.subtleBorder),
          ) {
            Icon(
              imageVector = Icons.Rounded.BarChart,
              contentDescription = null,
              tint = palette.accentCyan,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.statistics),
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          val glossaryInteraction = rememberInteractionSource()
          OutlinedButton(
            onClick = onGlossaryClick,
            interactionSource = glossaryInteraction,
            modifier =
              Modifier.weight(1f)
                .height(50.dp)
                .then(rememberPressScaleModifier(glossaryInteraction))
                .testTag("home_glossary_button"),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            border = BorderStroke(1.dp, palette.subtleBorder),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoStories,
              contentDescription = null,
              tint = palette.victoryColor,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Từ điển",
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          val settingsInteraction = rememberInteractionSource()
          OutlinedButton(
            onClick = onSettingsClick,
            interactionSource = settingsInteraction,
            modifier =
              Modifier.weight(1f)
                .height(50.dp)
                .then(rememberPressScaleModifier(settingsInteraction))
                .testTag("home_settings_button"),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            border = BorderStroke(1.dp, palette.subtleBorder),
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_settings),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.settings),
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun RedDifficultyButton(
  title: String,
  subtitle: String,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val interaction = rememberInteractionSource()
  Button(
    onClick = onClick,
    interactionSource = interaction,
    modifier =
      modifier
        .height(72.dp)
        .then(rememberPressScaleModifier(interaction))
        .testTag(testTag),
    shape = RoundedCornerShape(18.dp),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
      ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(4.dp),
      horizontalAlignment = Alignment.Start,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = title,
          fontSize = 13.5.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun GameModeCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val palette = LocalMinesweeperPalette.current
  val interaction = rememberInteractionSource()
  Surface(
    onClick = onClick,
    interactionSource = interaction,
    modifier =
      modifier
        .height(76.dp)
        .then(rememberPressScaleModifier(interaction))
        .border(1.dp, palette.subtleBorder, RoundedCornerShape(16.dp))
        .testTag(testTag),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        color = accent.copy(alpha = 0.16f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.size(36.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun HomeStatCell(
  label: String,
  value: String,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      fontFamily = MonoFontFamily,
      fontWeight = FontWeight.Bold,
      style = MaterialTheme.typography.titleLarge,
      color = valueColor,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
