package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.prefs.UserSettings
import com.example.domain.model.ChemistryDifficulty
import com.example.domain.model.ChemistryGradeScope
import com.example.ui.theme.LocalMinesweeperPalette

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuestionDifficultyScreen(
  settings: UserSettings,
  onBackClick: () -> Unit,
  onSelectDifficulty: (ChemistryDifficulty) -> Unit,
  onSelectGradeScope: (ChemistryGradeScope) -> Unit,
  onConfirmAndPlay: () -> Unit,
) {
  val palette = LocalMinesweeperPalette.current

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Select Difficulty Question",
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(48.dp).testTag("question_difficulty_back_button"),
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
        ChemistryDifficultyCard(
          difficulty = ChemistryDifficulty.EASY,
          badge = "+10 đ/câu",
          accent = palette.victoryColor,
          icon = Icons.Rounded.Spa,
          selected = settings.chemistryDifficulty == ChemistryDifficulty.EASY,
          onClick = { onSelectDifficulty(ChemistryDifficulty.EASY) },
          testTag = "question_diff_EASY",
        )

        ChemistryDifficultyCard(
          difficulty = ChemistryDifficulty.NORMAL,
          badge = "+15 đ/câu",
          accent = palette.accentCyan,
          icon = Icons.Rounded.Speed,
          selected = settings.chemistryDifficulty == ChemistryDifficulty.NORMAL,
          onClick = { onSelectDifficulty(ChemistryDifficulty.NORMAL) },
          testTag = "question_diff_NORMAL",
        )

        ChemistryDifficultyCard(
          difficulty = ChemistryDifficulty.HARD,
          badge = "+20 đ/câu",
          accent = palette.warningColor,
          icon = Icons.Rounded.Bolt,
          selected = settings.chemistryDifficulty == ChemistryDifficulty.HARD,
          onClick = { onSelectDifficulty(ChemistryDifficulty.HARD) },
          testTag = "question_diff_HARD",
        )

        ChemistryDifficultyCard(
          difficulty = ChemistryDifficulty.EXPERT,
          badge = "+25 đ/câu",
          accent = palette.flagColor,
          icon = Icons.Rounded.LocalFireDepartment,
          selected = settings.chemistryDifficulty == ChemistryDifficulty.EXPERT,
          onClick = { onSelectDifficulty(ChemistryDifficulty.EXPERT) },
          testTag = "question_diff_EXPERT",
        )

        ChemistryDifficultyCard(
          difficulty = ChemistryDifficulty.MIXED,
          badge = "Đa dạng",
          accent = palette.accentCyan,
          icon = Icons.Rounded.AutoAwesome,
          selected = settings.chemistryDifficulty == ChemistryDifficulty.MIXED,
          onClick = { onSelectDifficulty(ChemistryDifficulty.MIXED) },
          testTag = "question_diff_MIXED",
        )

        // Grade Scope selector (THCS & THPT)
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp)),
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.School,
                contentDescription = null,
                tint = palette.flagColor,
              )
              Text(
                text = "Phạm vi kiến thức (THCS & THPT)",
                style = MaterialTheme.typography.titleMedium,
              )
            }

            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              ChemistryGradeScope.entries.forEach { scope ->
                FilterChip(
                  selected = settings.chemistryGradeScope == scope,
                  onClick = { onSelectGradeScope(scope) },
                  modifier = Modifier.height(44.dp).testTag("question_scope_${scope.name}"),
                  label = { Text(text = scope.displayName) },
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
          onClick = onConfirmAndPlay,
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("question_diff_play_button"),
          shape = RoundedCornerShape(16.dp),
        ) {
          Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Áp dụng & Chơi ngay",
            style = MaterialTheme.typography.titleMedium,
          )
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun ChemistryDifficultyCard(
  difficulty: ChemistryDifficulty,
  badge: String,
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
          Text(text = difficulty.displayName, style = MaterialTheme.typography.titleLarge)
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
          text = difficulty.description,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
