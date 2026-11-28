package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.prefs.UserSettings
import com.example.data.repository.StatisticsSummary
import com.example.domain.model.DifficultyPreset
import com.example.domain.model.GameConfig
import com.example.ui.components.formatTimer
import com.example.ui.theme.LocalMinesweeperPalette
import com.example.ui.theme.MonoFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DifficultyScreen(
  settings: UserSettings,
  statistics: StatisticsSummary,
  onBackClick: () -> Unit,
  onStartDifficulty: (GameConfig) -> Unit,
) {
  val palette = LocalMinesweeperPalette.current
  var selectedPreset by remember(settings.selectedPreset) { mutableStateOf(settings.selectedPreset) }
  var customWidth by remember(settings.customWidth) { mutableIntStateOf(settings.customWidth) }
  var customHeight by remember(settings.customHeight) { mutableIntStateOf(settings.customHeight) }
  var customMines by remember(settings.customMines) { mutableIntStateOf(settings.customMines) }

  val maxCustomMines = ((customWidth * customHeight) - 1).coerceAtLeast(1)
  val safeCustomMines = customMines.coerceIn(1, maxCustomMines)

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Select Difficulty Map",
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(48.dp).testTag("difficulty_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.back),
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
          ),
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
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        DifficultyCard(
          preset = DifficultyPreset.BEGINNER,
          subtitle = "9 × 9 Grid • 10 Mines",
          badge = "Relaxed",
          bestTimeSeconds = statistics.bestBeginnerSeconds,
          accent = palette.victoryColor,
          icon = Icons.Rounded.GridOn,
          selected = selectedPreset == DifficultyPreset.BEGINNER,
          onClick = {
            selectedPreset = DifficultyPreset.BEGINNER
            onStartDifficulty(DifficultyPreset.BEGINNER.toConfig())
          },
          testTag = "difficulty_beginner_card",
        )

        DifficultyCard(
          preset = DifficultyPreset.INTERMEDIATE,
          subtitle = "16 × 16 Grid • 40 Mines",
          badge = "Tactical",
          bestTimeSeconds = statistics.bestIntermediateSeconds,
          accent = palette.accentCyan,
          icon = Icons.Rounded.Speed,
          selected = selectedPreset == DifficultyPreset.INTERMEDIATE,
          onClick = {
            selectedPreset = DifficultyPreset.INTERMEDIATE
            onStartDifficulty(DifficultyPreset.INTERMEDIATE.toConfig())
          },
          testTag = "difficulty_intermediate_card",
        )

        DifficultyCard(
          preset = DifficultyPreset.EXPERT,
          subtitle = "30 × 16 Grid • 99 Mines",
          badge = "Master",
          bestTimeSeconds = statistics.bestExpertSeconds,
          accent = palette.flagColor,
          icon = Icons.Rounded.WarningAmber,
          selected = selectedPreset == DifficultyPreset.EXPERT,
          onClick = {
            selectedPreset = DifficultyPreset.EXPERT
            onStartDifficulty(DifficultyPreset.EXPERT.toConfig())
          },
          testTag = "difficulty_expert_card",
        )

        DifficultyCard(
          preset = DifficultyPreset.CUSTOM,
          subtitle = "$customWidth × $customHeight Grid • $safeCustomMines Mines",
          badge = "Sandbox",
          bestTimeSeconds = statistics.bestCustomSeconds,
          accent = palette.warningColor,
          icon = Icons.Rounded.Tune,
          selected = selectedPreset == DifficultyPreset.CUSTOM,
          onClick = { selectedPreset = DifficultyPreset.CUSTOM },
          testTag = "difficulty_custom_card",
        )

        AnimatedVisibility(visible = selectedPreset == DifficultyPreset.CUSTOM) {
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp)),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              val densityPct =
                ((safeCustomMines.toFloat() / (customWidth * customHeight).toFloat()) * 100f)
                  .roundToInt()

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Custom Board Parameters",
                  style = MaterialTheme.typography.titleMedium,
                )
                Surface(
                  color = palette.accentCyan.copy(alpha = 0.14f),
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Text(
                    text = "$densityPct% density",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentCyan,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              }

              CustomSliderRow(
                label = "Width",
                value = customWidth,
                range = GameConfig.MIN_SIZE..GameConfig.MAX_SIZE,
                onValueChange = { newW ->
                  customWidth = newW
                  val newMax = ((newW * customHeight) - 1).coerceAtLeast(1)
                  if (customMines > newMax) customMines = newMax
                },
                testTag = "custom_width_slider",
              )

              CustomSliderRow(
                label = "Height",
                value = customHeight,
                range = GameConfig.MIN_SIZE..GameConfig.MAX_SIZE,
                onValueChange = { newH ->
                  customHeight = newH
                  val newMax = ((customWidth * newH) - 1).coerceAtLeast(1)
                  if (customMines > newMax) customMines = newMax
                },
                testTag = "custom_height_slider",
              )

              CustomSliderRow(
                label = "Mines",
                value = safeCustomMines,
                range = 1..maxCustomMines.coerceAtLeast(2),
                onValueChange = { customMines = it.coerceIn(1, maxCustomMines) },
                testTag = "custom_mines_slider",
              )

              Button(
                onClick = {
                  onStartDifficulty(
                    GameConfig(
                        preset = DifficultyPreset.CUSTOM,
                        width = customWidth,
                        height = customHeight,
                        mineCount = safeCustomMines,
                      )
                      .validated()
                  )
                },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("custom_start_button"),
                shape = RoundedCornerShape(14.dp),
              ) {
                Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Start Custom Match", style = MaterialTheme.typography.titleMedium)
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun DifficultyCard(
  preset: DifficultyPreset,
  subtitle: String,
  badge: String,
  bestTimeSeconds: Int?,
  accent: Color,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val palette = LocalMinesweeperPalette.current
  val borderColor = if (selected) accent else palette.subtleBorder

  Card(
    onClick = onClick,
    modifier =
      Modifier.fillMaxWidth()
        .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
        .testTag(testTag),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        color = accent.copy(alpha = 0.16f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(imageVector = icon, contentDescription = null, tint = accent)
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(text = preset.displayName, style = MaterialTheme.typography.titleLarge)
          Surface(color = accent.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
            Text(
              text = badge,
              style = MaterialTheme.typography.labelSmall,
              color = accent,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (bestTimeSeconds != null) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Timer,
              contentDescription = null,
              tint = palette.accentCyan,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = "Best: ${formatTimer(bestTimeSeconds)}",
              fontFamily = MonoFontFamily,
              style = MaterialTheme.typography.labelSmall,
              color = palette.accentCyan,
            )
          }
        }
      }

      if (selected) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = "Selected",
          tint = accent,
        )
      }
    }
  }
}

@Composable
private fun CustomSliderRow(
  label: String,
  value: Int,
  range: IntRange,
  onValueChange: (Int) -> Unit,
  testTag: String,
) {
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(text = label, style = MaterialTheme.typography.bodyMedium)
      Text(
        text = value.toString(),
        fontFamily = MonoFontFamily,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
    }
    Slider(
      value = value.toFloat(),
      onValueChange = { onValueChange(it.roundToInt()) },
      valueRange = range.first.toFloat()..range.last.toFloat(),
      modifier = Modifier.testTag(testTag),
    )
  }
}
