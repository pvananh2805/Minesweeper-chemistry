package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.db.GameHistoryEntity
import com.example.data.repository.AccuracyBreakdown
import com.example.data.repository.ChemistryStatisticsSummary
import com.example.data.repository.StatisticsSummary
import com.example.domain.model.AchievementStatus
import com.example.domain.model.GameMode
import com.example.ui.components.formatTimer
import com.example.ui.components.formatTotalDuration
import com.example.ui.theme.LocalMinesweeperPalette
import com.example.ui.theme.MonoFontFamily

@Composable
internal fun ChemistryStatsTab(chemistryStatistics: ChemistryStatisticsSummary) {
  val palette = LocalMinesweeperPalette.current

  if (chemistryStatistics.totalAnswered == 0) {
    EmptyStatsView(
      icon = Icons.Rounded.Science,
      title = "Chưa có dữ liệu Hóa học",
      subtitle = "Giải mã các ô số hoặc Luyện tập để xem điểm trung bình, thành tích theo lớp (8–12) và chuyên đề.",
    )
    return
  }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .widthIn(max = 580.dp)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Accuracy Donut + Summary Card (Total solved, accuracy, avg score /10, avg time)
    Surface(
      modifier =
        Modifier.fillMaxWidth().border(1.dp, palette.subtleBorder, RoundedCornerShape(20.dp)),
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(20.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        Box(modifier = Modifier.size(110.dp), contentAlignment = Alignment.Center) {
          AccuracyDonutChart(
            positive = chemistryStatistics.correctCount,
            negative = chemistryStatistics.wrongCount,
            positiveColor = palette.accentCyan,
            negativeColor = palette.mineColor,
            trackColor = palette.subtleBorder,
            modifier = Modifier.fillMaxSize(),
          )
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "${chemistryStatistics.accuracyPercent}%",
              fontFamily = MonoFontFamily,
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = "ĐÚNG",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          OverviewRow(label = "Tổng câu đã giải", value = chemistryStatistics.totalAnswered.toString())
          OverviewRow(
            label = "Điểm trung bình",
            value = "%.1f / 10".format(chemistryStatistics.averageScoreOutOf10),
            valueColor = palette.victoryColor,
          )
          OverviewRow(
            label = "Thời gian TB/câu",
            value = "%.1fs".format(chemistryStatistics.averageAnswerTimeSeconds),
            valueColor = palette.accentCyan,
          )
          OverviewRow(
            label = "Đúng / Sai",
            value = "${chemistryStatistics.correctCount}Đ • ${chemistryStatistics.wrongCount}S",
          )
        }
      }
    }

    // Best & Weakest Topic
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      chemistryStatistics.bestTopic?.let { best ->
        KpiStatCard(
          title = "Chuyên đề mạnh nhất",
          value = "${best.accuracyPercent}%",
          subtitle = "${best.label} (${best.correct}/${best.total})",
          icon = Icons.Rounded.TrendingUp,
          accent = palette.victoryColor,
          modifier = Modifier.weight(1f),
        )
      }
      chemistryStatistics.weakestTopic?.let { weak ->
        KpiStatCard(
          title = "Cần ôn tập thêm",
          value = "${weak.accuracyPercent}%",
          subtitle = "${weak.label} (${weak.correct}/${weak.total})",
          icon = Icons.Rounded.TrendingDown,
          accent = palette.warningColor,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Frequently Wrong Topics
    if (chemistryStatistics.frequentWrongTopics.isNotEmpty()) {
      Surface(
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, palette.mineColor.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(imageVector = Icons.Rounded.WarningAmber, contentDescription = null, tint = palette.mineColor)
            Text(text = "Chủ đề thường trả lời sai", style = MaterialTheme.typography.titleMedium)
          }
          for (topic in chemistryStatistics.frequentWrongTopics) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = topic.label,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "Sai ${topic.wrong}/${topic.total} (${100 - topic.accuracyPercent}%)",
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = palette.mineColor,
              )
            }
          }
        }
      }
    }

    // Performance by Grade (8-12)
    BreakdownCard(
      title = "Thành tích theo từng lớp (8–12)",
      icon = Icons.Rounded.Science,
      accent = palette.accentCyan,
      items = chemistryStatistics.byGrade,
    )

    // Performance by 7 Question Types
    BreakdownCard(
      title = "Thành tích theo 7 dạng câu hỏi",
      icon = Icons.Rounded.CheckCircle,
      accent = palette.flagColor,
      items = chemistryStatistics.byQuestionType,
    )

    // Performance by Topic (Chuyên đề)
    if (chemistryStatistics.byTopic.isNotEmpty()) {
      BreakdownCard(
        title = "Thành tích theo chuyên đề",
        icon = Icons.Rounded.BarChart,
        accent = palette.victoryColor,
        items = chemistryStatistics.byTopic.take(10),
      )
    }

    // By Difficulty
    BreakdownCard(
      title = "Thành tích theo độ khó Hóa học",
      icon = Icons.Rounded.TrendingUp,
      accent = palette.warningColor,
      items = chemistryStatistics.byDifficulty,
    )

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
internal fun MinesweeperStatsTab(statistics: StatisticsSummary) {
  val palette = LocalMinesweeperPalette.current

  if (statistics.totalGames == 0) {
    EmptyStatsView(
      icon = Icons.Rounded.BarChart,
      title = "Chưa có ván Dò mìn nào",
      subtitle = "Hoàn thành ván đầu tiên để xem biểu đồ tỷ lệ thắng, kỷ lục thời gian và số mìn.",
    )
    return
  }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .widthIn(max = 580.dp)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Surface(
      modifier =
        Modifier.fillMaxWidth().border(1.dp, palette.subtleBorder, RoundedCornerShape(20.dp)),
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(20.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        Box(modifier = Modifier.size(110.dp), contentAlignment = Alignment.Center) {
          AccuracyDonutChart(
            positive = statistics.wins,
            negative = statistics.losses,
            positiveColor = palette.victoryColor,
            negativeColor = palette.mineColor,
            trackColor = palette.subtleBorder,
            modifier = Modifier.fillMaxSize(),
          )
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "${statistics.winRatePercent}%",
              fontFamily = MonoFontFamily,
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = "THẮNG",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OverviewRow(label = "Tổng số ván", value = statistics.totalGames.toString())
          OverviewRow(label = "Thắng / Thua", value = "${statistics.wins}T • ${statistics.losses}B")
          OverviewRow(
            label = "Chuỗi thắng tốt nhất",
            value = "${statistics.bestWinStreak} ván",
            valueColor = palette.victoryColor,
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      KpiStatCard(
        title = "Tổng thời gian",
        value = formatTotalDuration(statistics.totalPlaySeconds),
        icon = Icons.Rounded.Timer,
        accent = palette.accentCyan,
        modifier = Modifier.weight(1f),
      )
      KpiStatCard(
        title = "Số mìn đã tìm",
        value = statistics.totalMinesFound.toString(),
        icon = Icons.Rounded.Flag,
        accent = palette.flagColor,
        modifier = Modifier.weight(1f),
      )
    }

    Surface(
      modifier =
        Modifier.fillMaxWidth().border(1.dp, palette.subtleBorder, RoundedCornerShape(20.dp)),
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(20.dp),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(imageVector = Icons.Rounded.EmojiEvents, contentDescription = null, tint = palette.warningColor)
          Text(text = "Kỷ lục thời gian", style = MaterialTheme.typography.titleMedium)
        }
        BestTimeRow("Beginner (9×9)", statistics.bestBeginnerSeconds, palette.victoryColor)
        BestTimeRow("Intermediate (16×16)", statistics.bestIntermediateSeconds, palette.accentCyan)
        BestTimeRow("Expert (30×16)", statistics.bestExpertSeconds, palette.flagColor)
        BestTimeRow("Custom", statistics.bestCustomSeconds, palette.warningColor)
      }
    }

    if (statistics.recentMatches.isNotEmpty()) {
      Surface(
        modifier =
          Modifier.fillMaxWidth().border(1.dp, palette.subtleBorder, RoundedCornerShape(20.dp)),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "Các ván gần đây (${statistics.recentMatches.size})",
            style = MaterialTheme.typography.titleMedium,
          )
          RecentMatchesBarChart(
            matches = statistics.recentMatches,
            winColor = palette.victoryColor,
            lossColor = palette.mineColor,
            baselineColor = palette.subtleBorder,
            modifier = Modifier.fillMaxWidth().height(120.dp),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
internal fun LeaderboardAndHistoryTab(statistics: StatisticsSummary) {
  val palette = LocalMinesweeperPalette.current

  if (statistics.allMatches.isEmpty()) {
    EmptyStatsView(
      icon = Icons.Rounded.Leaderboard,
      title = "Chưa có bảng xếp hạng",
      subtitle = "Chơi các chế độ Classic, Time Attack, Chemistry Challenge hoặc Daily để ghi nhận điểm số cá nhân.",
    )
    return
  }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .widthIn(max = 580.dp)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Personal Leaderboard per Mode
    Surface(
      modifier =
        Modifier.fillMaxWidth().border(1.dp, palette.subtleBorder, RoundedCornerShape(20.dp)),
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(20.dp),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(imageVector = Icons.Rounded.Leaderboard, contentDescription = null, tint = palette.warningColor)
          Text(text = "Bảng xếp hạng điểm cá nhân", style = MaterialTheme.typography.titleMedium)
        }

        statistics.leaderboardByMode.forEach { (mode, entries) ->
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = mode.displayName,
              style = MaterialTheme.typography.labelLarge,
              color = palette.accentCyan,
            )
            if (entries.isEmpty()) {
              Text(
                text = "Chưa có kỷ lục",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            } else {
              entries.forEachIndexed { idx, row ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "#${idx + 1} • ${row.difficultyName} (${formatTimer(row.durationSeconds)})",
                    style = MaterialTheme.typography.bodySmall,
                  )
                  Text(
                    text = "${row.score} đ",
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.victoryColor,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Match History List
    Surface(
      modifier =
        Modifier.fillMaxWidth().border(1.dp, palette.subtleBorder, RoundedCornerShape(20.dp)),
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(20.dp),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(imageVector = Icons.Rounded.History, contentDescription = null, tint = palette.accentCyan)
          Text(text = "Lịch sử ván chơi (${statistics.allMatches.size})", style = MaterialTheme.typography.titleMedium)
        }

        statistics.allMatches.forEach { match ->
          val modeLabel =
            GameMode.entries.firstOrNull { it.name == match.gameMode }?.displayName
              ?: GameMode.CLASSIC_CHEMISTRY.displayName
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "$modeLabel • ${match.difficultyName}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text =
                  "${formatTimer(match.durationSeconds)} • Hóa: ${match.questionsCorrect}/${match.questionsAnswered}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = if (match.won) "THẮNG" else "THUA",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (match.won) palette.victoryColor else palette.mineColor,
              )
              Text(
                text = "${match.score} đ",
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentCyan,
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
internal fun AchievementsTab(achievements: List<AchievementStatus>) {
  val palette = LocalMinesweeperPalette.current
  val unlockedCount = achievements.count { it.unlocked }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .widthIn(max = 580.dp)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(
      modifier =
        Modifier.fillMaxWidth().border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp)),
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(imageVector = Icons.Rounded.EmojiEvents, contentDescription = null, tint = palette.warningColor)
          Text(text = "Thành tựu Hóa học & Dò mìn", style = MaterialTheme.typography.titleMedium)
        }
        Text(
          text = "$unlockedCount/${achievements.size}",
          fontFamily = MonoFontFamily,
          fontWeight = FontWeight.Bold,
          color = palette.victoryColor,
        )
      }
    }

    achievements.forEach { item ->
      val accent = if (item.unlocked) palette.victoryColor else palette.accentCyan
      Surface(
        modifier =
          Modifier.fillMaxWidth()
            .border(
              1.dp,
              if (item.unlocked) palette.victoryColor.copy(alpha = 0.55f) else palette.subtleBorder,
              RoundedCornerShape(16.dp),
            ),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            color = accent.copy(alpha = if (item.unlocked) 0.22f else 0.1f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(44.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = item.definition.badgeSymbol,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium,
                color = if (item.unlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = item.definition.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (item.unlocked) palette.victoryColor else MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${item.currentProgress}/${item.definition.targetCount}",
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
              )
            }
            Text(
              text = item.definition.description,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LinearProgressIndicator(
              progress = {
                (item.currentProgress.toFloat() / item.definition.targetCount.coerceAtLeast(1).toFloat())
                  .coerceIn(0f, 1f)
              },
              modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
              color = accent,
              trackColor = palette.subtleBorder,
            )
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun BreakdownCard(
  title: String,
  icon: ImageVector,
  accent: Color,
  items: List<AccuracyBreakdown>,
) {
  val palette = LocalMinesweeperPalette.current
  Surface(
    modifier =
      Modifier.fillMaxWidth().border(1.dp, palette.subtleBorder, RoundedCornerShape(20.dp)),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(20.dp),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent)
        Text(text = title, style = MaterialTheme.typography.titleMedium)
      }

      for (item in items) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = item.label,
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.weight(1f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text =
                if (item.total == 0) "0 câu"
                else "${item.correct}/${item.total} (${item.accuracyPercent}%)",
              fontFamily = MonoFontFamily,
              style = MaterialTheme.typography.labelSmall,
              color = if (item.total > 0) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          LinearProgressIndicator(
            progress = { if (item.total == 0) 0f else item.accuracyPercent / 100f },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
            color = accent,
            trackColor = palette.subtleBorder,
          )
        }
      }
    }
  }
}

@Composable
private fun EmptyStatsView(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  val palette = LocalMinesweeperPalette.current
  Column(
    modifier = Modifier.fillMaxSize().padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = palette.accentCyan,
      modifier = Modifier.size(64.dp),
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(text = title, style = MaterialTheme.typography.titleLarge)
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun AccuracyDonutChart(
  positive: Int,
  negative: Int,
  positiveColor: Color,
  negativeColor: Color,
  trackColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val strokeWidth = 14.dp.toPx()
    val total = (positive + negative).coerceAtLeast(1)
    val winSweep = (positive.toFloat() / total.toFloat()) * 360f
    val lossSweep = 360f - winSweep
    val pad = strokeWidth / 2f
    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)

    drawArc(
      color = trackColor,
      startAngle = 0f,
      sweepAngle = 360f,
      useCenter = false,
      topLeft = Offset(pad, pad),
      size = arcSize,
      style = Stroke(width = strokeWidth),
    )

    if (lossSweep > 0f) {
      drawArc(
        color = negativeColor.copy(alpha = 0.78f),
        startAngle = -90f + winSweep,
        sweepAngle = lossSweep,
        useCenter = false,
        topLeft = Offset(pad, pad),
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
      )
    }

    if (winSweep > 0f) {
      drawArc(
        color = positiveColor,
        startAngle = -90f,
        sweepAngle = winSweep,
        useCenter = false,
        topLeft = Offset(pad, pad),
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )
    }
  }
}

@Composable
private fun RecentMatchesBarChart(
  matches: List<GameHistoryEntity>,
  winColor: Color,
  lossColor: Color,
  baselineColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val maxSec = (matches.maxOfOrNull { it.durationSeconds } ?: 1).coerceAtLeast(10)
    val count = matches.size.coerceAtLeast(1)
    val slotWidth = size.width / count
    val barWidth = (slotWidth * 0.56f).coerceIn(8f, 28f)
    val chartHeight = size.height - 10f

    drawLine(
      color = baselineColor,
      start = Offset(0f, chartHeight),
      end = Offset(size.width, chartHeight),
      strokeWidth = 2f,
    )

    matches.forEachIndexed { index, match ->
      val ratio = (match.durationSeconds.toFloat() / maxSec.toFloat()).coerceIn(0.12f, 1f)
      val barHeight = chartHeight * ratio
      val left = index * slotWidth + (slotWidth - barWidth) / 2f
      val top = chartHeight - barHeight
      drawRoundRect(
        color = if (match.won) winColor else lossColor.copy(alpha = 0.8f),
        topLeft = Offset(left, top),
        size = Size(barWidth, barHeight),
        cornerRadius = CornerRadius(6f, 6f),
      )
    }
  }
}

@Composable
private fun OverviewRow(
  label: String,
  value: String,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      fontFamily = MonoFontFamily,
      style = MaterialTheme.typography.titleMedium,
      color = valueColor,
    )
  }
}

@Composable
private fun KpiStatCard(
  title: String,
  value: String,
  icon: ImageVector,
  accent: Color,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
) {
  val palette = LocalMinesweeperPalette.current
  Surface(
    modifier = modifier.border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp)),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = accent)
      Text(
        text = value,
        fontFamily = MonoFontFamily,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.headlineMedium,
      )
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (subtitle != null) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = accent,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun BestTimeRow(
  label: String,
  seconds: Int?,
  accent: Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(text = label, style = MaterialTheme.typography.bodyLarge)
    Text(
      text = seconds?.let { formatTimer(it) } ?: "--:--",
      fontFamily = MonoFontFamily,
      fontWeight = FontWeight.Bold,
      style = MaterialTheme.typography.titleMedium,
      color = if (seconds != null) accent else MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
