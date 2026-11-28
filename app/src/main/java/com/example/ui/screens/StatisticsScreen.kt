package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.ChemistryStatisticsSummary
import com.example.data.repository.StatisticsSummary
import com.example.domain.model.AchievementStatus
import com.example.ui.theme.LocalMinesweeperPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
  statistics: StatisticsSummary,
  chemistryStatistics: ChemistryStatisticsSummary,
  achievements: List<AchievementStatus> = emptyList(),
  onBackClick: () -> Unit,
  onClearStatsClick: () -> Unit,
) {
  val palette = LocalMinesweeperPalette.current
  var showClearDialog by remember { mutableStateOf(false) }
  var selectedTab by remember { mutableIntStateOf(0) }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = stringResource(R.string.statistics),
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(48.dp).testTag("stats_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.back),
            )
          }
        },
        actions = {
          if (statistics.totalGames > 0 || chemistryStatistics.totalAnswered > 0) {
            IconButton(
              onClick = { showClearDialog = true },
              modifier = Modifier.size(48.dp).testTag("stats_clear_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Reset Statistics",
                tint = palette.mineColor,
              )
            }
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
          ),
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      ScrollableTabRow(
        selectedTabIndex = selectedTab,
        modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.background,
        edgePadding = 12.dp,
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text(text = "Hóa học (${chemistryStatistics.totalAnswered})") },
          modifier = Modifier.testTag("stats_tab_chemistry"),
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text(text = "Dò mìn (${statistics.totalGames})") },
          modifier = Modifier.testTag("stats_tab_minesweeper"),
        )
        Tab(
          selected = selectedTab == 2,
          onClick = { selectedTab = 2 },
          text = { Text(text = "BXH & Lịch sử") },
          modifier = Modifier.testTag("stats_tab_leaderboard"),
        )
        Tab(
          selected = selectedTab == 3,
          onClick = { selectedTab = 3 },
          text = { Text(text = "Thành tựu (${achievements.count { it.unlocked }})") },
          modifier = Modifier.testTag("stats_tab_achievements"),
        )
      }

      when (selectedTab) {
        0 -> ChemistryStatsTab(chemistryStatistics = chemistryStatistics)
        1 -> MinesweeperStatsTab(statistics = statistics)
        2 -> LeaderboardAndHistoryTab(statistics = statistics)
        else -> AchievementsTab(achievements = achievements)
      }
    }
  }

  if (showClearDialog) {
    AlertDialog(
      onDismissRequest = { showClearDialog = false },
      title = { Text(text = "Xóa toàn bộ thống kê?") },
      text = {
        Text(
          text =
            "Thao tác này sẽ xóa lịch sử các ván chơi, bảng xếp hạng cá nhân và thống kê Hóa học."
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showClearDialog = false
            onClearStatsClick()
          },
          colors = ButtonDefaults.buttonColors(containerColor = palette.mineColor),
        ) {
          Text(text = "Xóa")
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearDialog = false }) { Text(text = "Hủy") }
      },
    )
  }
}
