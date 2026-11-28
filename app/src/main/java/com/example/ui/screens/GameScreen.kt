package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.prefs.UserSettings
import com.example.domain.model.AchievementDefinition
import com.example.domain.model.ChemistryQuestion
import com.example.domain.model.GameMode
import com.example.domain.model.GameState
import com.example.domain.model.GameStatus
import com.example.ui.components.ChemistryChallengeOverlay
import com.example.ui.components.MinesweeperBoard
import com.example.ui.components.VictoryParticlesOverlay
import com.example.ui.components.formatTimer
import com.example.ui.theme.LocalMinesweeperPalette
import com.example.ui.theme.MonoFontFamily

@Composable
fun GameScreen(
  gameState: GameState,
  activeQuestion: ChemistryQuestion?,
  flagMode: Boolean,
  settings: UserSettings,
  isNewBestTime: Boolean,
  isFavoriteQuestion: Boolean = false,
  newlyUnlockedAchievement: AchievementDefinition? = null,
  onToggleFavoriteQuestion: () -> Unit = {},
  onDismissAchievement: () -> Unit = {},
  onCellTap: (Int, Int) -> Unit,
  onCellLongPress: (Int, Int) -> Unit,
  onSelectChemistryOption: (String) -> Unit,
  onCompleteSolvedChallenge: () -> Unit,
  onRetryChallenge: () -> Unit,
  onCancelChallenge: () -> Unit,
  onToggleFlagMode: () -> Unit,
  onUndoClick: () -> Unit,
  onPauseClick: () -> Unit,
  onResumeClick: () -> Unit,
  onRestartClick: () -> Unit,
  onHowToPlayClick: () -> Unit,
  onStatisticsClick: () -> Unit,
  onSaveAndExitClick: () -> Unit,
) {
  val palette = LocalMinesweeperPalette.current
  var showExitDialog by remember { mutableStateOf(false) }
  var inspectBoardAfterEnd by remember { mutableStateOf(false) }
  var resetZoomTrigger by remember { mutableIntStateOf(0) }
  var showFitButton by remember { mutableStateOf(false) }

  val needsExitConfirmation =
    gameState.status == GameStatus.PLAYING ||
      gameState.status == GameStatus.PAUSED ||
      gameState.pendingChallenge != null ||
      (gameState.status == GameStatus.READY && gameState.flaggedCount > 0)

  fun handleBackRequest() {
    if (needsExitConfirmation) {
      if (gameState.status == GameStatus.PLAYING) onPauseClick()
      showExitDialog = true
    } else {
      onSaveAndExitClick()
    }
  }

  BackHandler {
    if (gameState.pendingChallenge != null && gameState.status == GameStatus.PLAYING) {
      onCancelChallenge()
    } else {
      handleBackRequest()
    }
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 680.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // 1. HEADER
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          IconButton(
            onClick = ::handleBackRequest,
            modifier = Modifier.size(48.dp).testTag("game_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.back),
            )
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(50),
              modifier = Modifier.border(1.dp, palette.subtleBorder, RoundedCornerShape(50)),
            ) {
              val modePrefix =
                when (gameState.gameMode) {
                  GameMode.TIME_ATTACK -> "Time Attack • "
                  GameMode.DAILY_CHALLENGE -> "Daily • "
                  else -> ""
                }
              Text(
                text = "$modePrefix${gameState.config.title} • ${gameState.width}×${gameState.height}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
              )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Science,
                contentDescription = null,
                tint = palette.accentCyan,
                modifier = Modifier.size(13.dp),
              )
              Text(
                text = "Hóa ${settings.chemistryDifficulty.displayName} • ${gameState.score} đ",
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentCyan,
              )
              if (gameState.chemStreak >= 2) {
                Surface(
                  color = palette.warningColor.copy(alpha = 0.18f),
                  shape = RoundedCornerShape(6.dp),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Bolt,
                      contentDescription = null,
                      tint = palette.warningColor,
                      modifier = Modifier.size(11.dp),
                    )
                    Text(
                      text = "${gameState.chemStreak}",
                      style = MaterialTheme.typography.labelSmall,
                      color = palette.warningColor,
                    )
                  }
                }
              }
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onHowToPlayClick,
              modifier = Modifier.size(48.dp).testTag("game_help_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                contentDescription = stringResource(R.string.how_to_play),
              )
            }
            IconButton(
              onClick = {
                if (gameState.status == GameStatus.PAUSED) onResumeClick() else onPauseClick()
              },
              enabled = gameState.status == GameStatus.PLAYING || gameState.status == GameStatus.PAUSED,
              modifier = Modifier.size(48.dp).testTag("game_pause_button"),
            ) {
              Icon(
                imageVector =
                  if (gameState.status == GameStatus.PAUSED) Icons.Rounded.PlayArrow
                  else Icons.Rounded.Pause,
                contentDescription = stringResource(R.string.pause),
              )
            }
          }
        }

        // Achievement Unlock Banner
        androidx.compose.animation.AnimatedVisibility(visible = newlyUnlockedAchievement != null) {
          newlyUnlockedAchievement?.let { ach ->
            Surface(
              color = palette.victoryColor.copy(alpha = 0.16f),
              shape = RoundedCornerShape(14.dp),
              modifier =
                Modifier.fillMaxWidth()
                  .border(1.dp, palette.victoryColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = palette.warningColor,
                  )
                  Column {
                    Text(
                      text = "Mở khóa thành tựu: ${ach.title}",
                      style = MaterialTheme.typography.labelLarge,
                      color = palette.victoryColor,
                    )
                    Text(
                      text = ach.description,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                IconButton(onClick = onDismissAchievement, modifier = Modifier.size(36.dp)) {
                  Icon(imageVector = Icons.Rounded.Close, contentDescription = "Đóng")
                }
              }
            }
          }
        }

        // 2. GAME INFORMATION HUD
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp)),
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            val mineCounter = @Composable {
              HudMetricChip(
                icon = Icons.Rounded.Flag,
                iconTint = palette.flagColor,
                valueText = formatMineCount(gameState.remainingMines),
                contentDesc = stringResource(R.string.cd_mine_counter),
                testTag = "game_mine_counter",
              )
            }

            val timerChip = @Composable {
              val isCountdown = gameState.isTimeAttack
              val displaySec =
                if (isCountdown) gameState.remainingTimeSeconds else gameState.elapsedSeconds
              val timerColor =
                when {
                  isCountdown && gameState.remainingTimeSeconds <= 15 -> palette.mineColor
                  isCountdown && gameState.remainingTimeSeconds <= 45 -> palette.warningColor
                  else -> palette.accentCyan
                }
              HudMetricChip(
                icon = Icons.Rounded.Timer,
                iconTint = timerColor,
                valueText = formatTimer(displaySec),
                valueColor = timerColor,
                contentDesc = stringResource(R.string.cd_timer),
                testTag = "game_timer",
              )
            }

            if (settings.leftHandedMode) timerChip() else mineCounter()

            val statusIcon =
              when (gameState.status) {
                GameStatus.WON -> Icons.Rounded.SentimentVerySatisfied
                GameStatus.LOST -> Icons.Rounded.SentimentDissatisfied
                else -> Icons.Rounded.SentimentSatisfiedAlt
              }
            val statusTint =
              when (gameState.status) {
                GameStatus.WON -> palette.victoryColor
                GameStatus.LOST -> palette.mineColor
                else -> palette.accentCyan
              }

            Surface(
              onClick = {
                inspectBoardAfterEnd = false
                onRestartClick()
              },
              shape = CircleShape,
              color = statusTint.copy(alpha = 0.14f),
              modifier =
                Modifier.size(48.dp)
                  .border(1.dp, statusTint.copy(alpha = 0.45f), CircleShape)
                  .testTag("game_restart_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = statusIcon,
                  contentDescription = stringResource(R.string.restart),
                  tint = statusTint,
                  modifier = Modifier.size(28.dp),
                )
              }
            }

            if (settings.leftHandedMode) mineCounter() else timerChip()
          }
        }

        // 3. GAME BOARD
        Box(
          modifier = Modifier.fillMaxWidth().weight(1f),
          contentAlignment = Alignment.Center,
        ) {
          MinesweeperBoard(
            gameState = gameState,
            resetZoomTrigger = resetZoomTrigger,
            onCellTap = onCellTap,
            onCellLongPress = onCellLongPress,
            onZoomChanged = { showFitButton = it },
          )

          // Pause Overlay
          androidx.compose.animation.AnimatedVisibility(
            visible = gameState.status == GameStatus.PAUSED,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
          ) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .clip(RoundedCornerShape(18.dp))
                  .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f)),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(24.dp).widthIn(max = 280.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Pause,
                  contentDescription = null,
                  tint = palette.accentCyan,
                  modifier = Modifier.size(44.dp),
                )
                Text(
                  text = "Game Paused",
                  style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                  text = "Timer is stopped. Ready to continue?",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                  onClick = onResumeClick,
                  modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pause_resume_button"),
                  shape = RoundedCornerShape(14.dp),
                ) {
                  Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(text = stringResource(R.string.resume))
                }
                FilledTonalButton(
                  onClick = {
                    inspectBoardAfterEnd = false
                    onRestartClick()
                  },
                  modifier = Modifier.fillMaxWidth().height(48.dp),
                  shape = RoundedCornerShape(14.dp),
                ) {
                  Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(text = stringResource(R.string.restart))
                }
                TextButton(onClick = { showExitDialog = true }) {
                  Text(text = "Quit to Home")
                }
              }
            }
          }

          // Game Over Overlay
          androidx.compose.animation.AnimatedVisibility(
            visible = gameState.status == GameStatus.LOST && !inspectBoardAfterEnd,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f),
          ) {
            EndMatchCard(
              title = if (gameState.timedOut) "Hết giờ!" else stringResource(R.string.game_over),
              subtitle =
                if (gameState.timedOut) "Bạn đã hết thời gian giới hạn của Time Attack."
                else "You triggered a hidden mine.",
              accent = palette.mineColor,
              icon = Icons.Rounded.SentimentDissatisfied,
              elapsedSeconds = gameState.elapsedSeconds,
              score = gameState.score,
              minesFound = gameState.correctlyFlaggedMinesCount,
              totalMines = gameState.mineCount,
              canUndo = gameState.canUndo,
              isNewBest = false,
              onUndo = onUndoClick,
              onPlayAgain = {
                inspectBoardAfterEnd = false
                onRestartClick()
              },
              onInspectBoard = { inspectBoardAfterEnd = true },
              onSecondaryAction = onSaveAndExitClick,
              secondaryLabel = "Home",
              secondaryIcon = Icons.Rounded.Home,
            )
          }

          // Victory Overlay + Particle Confetti
          androidx.compose.animation.AnimatedVisibility(
            visible = gameState.status == GameStatus.WON && !inspectBoardAfterEnd,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f),
          ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              VictoryParticlesOverlay()
              EndMatchCard(
                title = stringResource(R.string.victory),
                subtitle =
                  if (gameState.gameMode == GameMode.DAILY_CHALLENGE) "Đã hoàn thành Daily Challenge!"
                  else "Sector cleared cleanly!",
                accent = palette.victoryColor,
                icon = Icons.Rounded.EmojiEvents,
                elapsedSeconds = gameState.elapsedSeconds,
                score = gameState.score,
                minesFound = gameState.mineCount,
                totalMines = gameState.mineCount,
                canUndo = false,
                isNewBest = isNewBestTime,
                onUndo = {},
                onPlayAgain = {
                  inspectBoardAfterEnd = false
                  onRestartClick()
                },
                onInspectBoard = { inspectBoardAfterEnd = true },
                onSecondaryAction = onStatisticsClick,
                secondaryLabel = stringResource(R.string.statistics),
                secondaryIcon = Icons.Rounded.BarChart,
              )
            }
          }
        }

        // 4. FOOTER CONTROLS & GESTURE HINTS
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(6.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          val hintText =
            if (inspectBoardAfterEnd && (gameState.status == GameStatus.WON || gameState.status == GameStatus.LOST)) {
              "Inspecting board — tap Restart or face icon to play again"
            } else if (flagMode) {
              "Flag Mode ON • Tap: Flag • Tap ⚗: Chemistry Challenge"
            } else {
              "Tap: Open / Solve ⚗ Cell • Hold: Flag"
            }

          Text(
            text = hintText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )

          val flagBg by
            animateColorAsState(
              targetValue =
                if (flagMode) palette.flagColor else MaterialTheme.colorScheme.surface,
              label = "flag_mode_bg",
            )
          val flagContent by
            animateColorAsState(
              targetValue =
                if (flagMode) Color.White else MaterialTheme.colorScheme.onSurface,
              label = "flag_mode_fg",
            )

          val flagModeButton = @Composable { modifier: Modifier ->
            Button(
              onClick = onToggleFlagMode,
              enabled = gameState.pendingChallenge == null,
              modifier = modifier.height(50.dp).testTag("game_flag_mode_button"),
              shape = RoundedCornerShape(15.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = flagBg,
                  contentColor = flagContent,
                ),
            ) {
              Icon(
                imageVector = if (flagMode) Icons.Rounded.Flag else Icons.Rounded.TouchApp,
                contentDescription = null,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text =
                  if (flagMode) stringResource(R.string.flag_mode)
                  else stringResource(R.string.dig_mode),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }

          val utilityControls = @Composable {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              if (showFitButton) {
                OutlinedButton(
                  onClick = { resetZoomTrigger++ },
                  modifier = Modifier.height(50.dp).testTag("game_fit_button"),
                  shape = RoundedCornerShape(15.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.FitScreen,
                    contentDescription = stringResource(R.string.fit_board),
                  )
                }
              }

              OutlinedButton(
                onClick = {
                  inspectBoardAfterEnd = false
                  onUndoClick()
                },
                enabled = gameState.canUndo,
                modifier = Modifier.height(50.dp).testTag("game_undo_button"),
                shape = RoundedCornerShape(15.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Undo,
                  contentDescription = stringResource(R.string.undo),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = stringResource(R.string.undo))
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (settings.leftHandedMode) {
              flagModeButton(Modifier.weight(1f))
              utilityControls()
            } else {
              utilityControls()
              flagModeButton(Modifier.weight(1f))
            }
          }
        }
      }

      // CHEMISTRY CHALLENGE OVERLAY
      val challenge = gameState.pendingChallenge
      AnimatedVisibility(
        visible =
          challenge != null &&
            gameState.status == GameStatus.PLAYING &&
            activeQuestion != null,
        enter = fadeIn() + scaleIn(initialScale = 0.94f),
        exit = fadeOut() + scaleOut(targetScale = 0.94f),
      ) {
        if (challenge != null && activeQuestion != null) {
          ChemistryChallengeOverlay(
            challenge = challenge,
            question = activeQuestion,
            isFavorite = isFavoriteQuestion,
            onToggleFavorite = onToggleFavoriteQuestion,
            onSelectOption = onSelectChemistryOption,
            onCompleteSolved = onCompleteSolvedChallenge,
            onRetryQuestion = onRetryChallenge,
            onDismiss = onCancelChallenge,
          )
        }
      }
    }
  }

  if (showExitDialog) {
    AlertDialog(
      onDismissRequest = { showExitDialog = false },
      title = { Text(text = stringResource(R.string.quit_game_title)) },
      text = { Text(text = stringResource(R.string.quit_game_message)) },
      confirmButton = {
        Button(
          onClick = {
            showExitDialog = false
            onSaveAndExitClick()
          },
          modifier = Modifier.testTag("exit_confirm_button"),
        ) {
          Text(text = stringResource(R.string.save_and_exit))
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            showExitDialog = false
            onResumeClick()
          },
          modifier = Modifier.testTag("exit_cancel_button"),
        ) {
          Text(text = stringResource(R.string.keep_playing))
        }
      },
    )
  }
}

@Composable
private fun HudMetricChip(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  iconTint: Color,
  valueText: String,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
  contentDesc: String,
  testTag: String,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.padding(horizontal = 6.dp).testTag(testTag),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDesc,
      tint = iconTint,
      modifier = Modifier.size(20.dp),
    )
    Text(
      text = valueText,
      fontFamily = MonoFontFamily,
      fontWeight = FontWeight.Bold,
      style = MaterialTheme.typography.titleLarge,
      color = valueColor,
    )
  }
}

@Composable
private fun EndMatchCard(
  title: String,
  subtitle: String,
  accent: Color,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  elapsedSeconds: Int,
  score: Int,
  minesFound: Int,
  totalMines: Int,
  canUndo: Boolean,
  isNewBest: Boolean,
  onUndo: () -> Unit,
  onPlayAgain: () -> Unit,
  onInspectBoard: () -> Unit,
  onSecondaryAction: () -> Unit,
  secondaryLabel: String,
  secondaryIcon: androidx.compose.ui.graphics.vector.ImageVector,
) {
  val palette = LocalMinesweeperPalette.current
  Surface(
    modifier =
      Modifier.padding(20.dp)
        .widthIn(max = 330.dp)
        .fillMaxWidth()
        .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(24.dp)),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
    shape = RoundedCornerShape(24.dp),
    tonalElevation = 8.dp,
  ) {
    Column(
      modifier = Modifier.padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        color = accent.copy(alpha = 0.16f),
        shape = CircleShape,
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(32.dp),
          )
        }
      }

      if (isNewBest) {
        Surface(
          color = palette.warningColor.copy(alpha = 0.2f),
          shape = RoundedCornerShape(50),
        ) {
          Text(
            text = "NEW BEST TIME!",
            style = MaterialTheme.typography.labelSmall,
            color = palette.warningColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          )
        }
      }

      Text(text = title, style = MaterialTheme.typography.headlineMedium, color = accent)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = formatTimer(elapsedSeconds),
              fontFamily = MonoFontFamily,
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "Thời gian",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "$score",
              fontFamily = MonoFontFamily,
              style = MaterialTheme.typography.titleMedium,
              color = palette.accentCyan,
            )
            Text(
              text = "Điểm",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "$minesFound/$totalMines",
              fontFamily = MonoFontFamily,
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "Mìn",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (canUndo) {
        FilledTonalButton(
          onClick = onUndo,
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("gameover_undo_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(imageVector = Icons.AutoMirrored.Rounded.Undo, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "Undo Last Move")
        }
      }

      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("end_play_again_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "Play Again")
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onInspectBoard,
          modifier = Modifier.weight(1f).height(46.dp),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text(text = "Board", maxLines = 1)
        }
        OutlinedButton(
          onClick = onSecondaryAction,
          modifier = Modifier.weight(1f).height(46.dp),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = secondaryIcon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = secondaryLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }
    }
  }
}

private fun formatMineCount(count: Int): String =
  if (count < 0) "-%02d".format((-count).coerceAtMost(99))
  else "%03d".format(count.coerceAtMost(999))
