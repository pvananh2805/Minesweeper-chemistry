package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalMinesweeperPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowToPlayScreen(
  initialTab: Int = 0,
  onBackClick: () -> Unit,
) {
  val palette = LocalMinesweeperPalette.current
  var selectedTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      Column {
        TopAppBar(
          title = {
            Text(
              text =
                if (selectedTab == 0) "Hướng dẫn Dò mìn" else "Luật Hóa học & Chế độ",
              style = MaterialTheme.typography.titleLarge,
            )
          },
          navigationIcon = {
            IconButton(
              onClick = onBackClick,
              modifier = Modifier.size(48.dp).testTag("howto_back_button"),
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
        PrimaryTabRow(
          selectedTabIndex = selectedTab,
          containerColor = MaterialTheme.colorScheme.background,
        ) {
          Tab(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            modifier = Modifier.testTag("howto_tab_minesweeper"),
            text = { Text("Cách chơi Dò mìn") },
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            modifier = Modifier.testTag("howto_tab_chemistry"),
            text = { Text("Hóa học & Chế độ") },
          )
        }
      }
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
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (selectedTab == 0) {
          GuideCard(
            icon = Icons.Rounded.Shield,
            accent = palette.victoryColor,
            title = "1. Mục tiêu & Lượt mở đầu an toàn",
            body =
              "Mở toàn bộ các ô không chứa mìn để chiến thắng. Lượt chạm đầu tiên luôn an toàn tuyệt đối và tự động mở rộng cả một vùng ô trống xung quanh.",
          )

          GuideCard(
            icon = Icons.Rounded.Numbers,
            accent = palette.accentCyan,
            title = "2. Ý nghĩa các con số (1–8)",
            body =
              "Mỗi con số trên ô cho biết có bao nhiêu quả mìn nằm trong 8 ô lân cận (ngang, dọc, chéo) xung quanh ô đó. Hãy dùng logic suy luận để khoanh vùng mìn chính xác.",
          )

          GuideCard(
            icon = Icons.Rounded.Flag,
            accent = palette.flagColor,
            title = "3. Nhấn giữ để Cắm cờ đánh dấu",
            body =
              "Nhấn giữ vào một ô chưa mở để đặt hoặc gỡ cờ đỏ đánh dấu vị trí nghi ngờ có mìn. Ô đã cắm cờ sẽ được khóa an toàn để tránh chạm nhầm.",
          )

          GuideCard(
            icon = Icons.Rounded.TouchApp,
            accent = palette.warningColor,
            title = "4. Chording (Mở nhanh vùng an toàn)",
            body =
              "Khi một ô số đã mở khóa có số lượng cờ xung quanh đúng bằng giá trị của ô đó, chạm trực tiếp vào ô số để mở nhanh toàn bộ các ô lân cận còn lại.",
          )

          GuideCard(
            icon = Icons.Rounded.GridOn,
            accent = palette.accentCyan,
            title = "5. Chọn bản đồ & Lưu ván chơi",
            body =
              "Chọn Beginner (9×9), Intermediate (16×16), Expert (30×16) hoặc Custom trong mục Difficulty Map. Bạn có thể lưu và tiếp tục ván đang chơi bất cứ lúc nào.",
          )
        } else {
          GuideCard(
            icon = Icons.Rounded.Science,
            accent = palette.accentCyan,
            title = "1. Truy ngược câu hỏi Hóa học (1–8)",
            body =
              "Các ô số quanh vùng mở đầu mang biểu tượng Hóa học. Chạm vào để giải câu hỏi Lớp 8–12 (7 dạng bài). Đáp án đúng của câu hỏi chính là con số thật (1–8) của ô đó!",
          )

          GuideCard(
            icon = Icons.Rounded.MenuBook,
            accent = palette.warningColor,
            title = "2. Giải thích chi tiết & Lưu yêu thích",
            body =
              "Sau khi chọn đáp án bạn sẽ xem được lời giải chi tiết và có thể nhấn trái tim ❤️ để lưu câu hỏi vào danh sách ôn tập riêng.",
          )

          GuideCard(
            icon = Icons.Rounded.Timer,
            accent = palette.flagColor,
            title = "3. Time Attack & Daily Challenge",
            body =
              "Time Attack giới hạn thời gian (+5s mỗi câu trả lời đúng). Daily Challenge mang đến một bàn cờ và bộ đề cố định cho từng ngày.",
          )

          GuideCard(
            icon = Icons.Rounded.Bolt,
            accent = palette.accentCyan,
            title = "4. Chemistry Challenge",
            body =
              "Trả lời chuỗi câu hỏi Hóa học liên tục với 3 mạng và độ khó tăng dần theo combo (Easy → Normal → Hard → Expert).",
          )

          GuideCard(
            icon = Icons.Rounded.MenuBook,
            accent = palette.victoryColor,
            title = "5. Luyện tập, Độ khó câu hỏi & Theme",
            body =
              "Chỉnh độ khó câu hỏi và phạm vi lớp (8–12) ở nút Difficulty Question ngoài màn hình chính. Thử chế độ Luyện tập không mìn và đổi Theme nguyên tố trong Cài đặt!",
          )
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun GuideCard(
  icon: ImageVector,
  accent: Color,
  title: String,
  body: String,
) {
  val palette = LocalMinesweeperPalette.current
  Surface(
    modifier =
      Modifier.fillMaxWidth().border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp)),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Surface(
        color = accent.copy(alpha = 0.16f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(imageVector = icon, contentDescription = null, tint = accent)
        }
      }
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(
          text = body,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
