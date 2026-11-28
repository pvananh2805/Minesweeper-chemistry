package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.prefs.UserSettings
import com.example.ui.theme.ElementTheme
import com.example.ui.theme.LocalMinesweeperPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ThemeMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  settings: UserSettings,
  onBackClick: () -> Unit,
  onThemeChange: (ThemeMode) -> Unit,
  onElementThemeChange: (ElementTheme) -> Unit = {},
  onSoundToggle: (Boolean) -> Unit,
  onVibrationToggle: (Boolean) -> Unit,
  onDefaultFlagModeToggle: (Boolean) -> Unit,
  onLeftHandedToggle: (Boolean) -> Unit,
  onHowToPlayClick: () -> Unit,
) {
  val palette = LocalMinesweeperPalette.current

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = stringResource(R.string.settings),
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(48.dp).testTag("settings_back_button"),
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
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Chemical Element Theme Selector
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
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = palette.accentCyan,
              )
              Text(text = "Theme Nguyên tố Hóa học", style = MaterialTheme.typography.titleMedium)
            }
            Text(
              text = "${settings.elementTheme.displayName} — ${settings.elementTheme.description}",
              style = MaterialTheme.typography.bodySmall,
              color = palette.accentCyan,
            )
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              ElementTheme.entries.forEach { element ->
                val elColor = element.accentColor(palette.isDark)
                FilterChip(
                  selected = settings.elementTheme == element,
                  onClick = { onElementThemeChange(element) },
                  modifier = Modifier.height(46.dp).testTag("settings_element_${element.name}"),
                  leadingIcon = {
                    Box(
                      modifier =
                        Modifier.size(22.dp)
                          .clip(CircleShape)
                          .background(elColor.copy(alpha = 0.22f)),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = element.symbol,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall,
                        color = elColor,
                      )
                    }
                  },
                  label = { Text(text = element.displayName) },
                )
              }
            }
          }
        }

        // Appearance Section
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
            Text(text = "Chế độ sáng / tối", style = MaterialTheme.typography.titleMedium)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ThemeChip(
                label = "Tối",
                icon = Icons.Rounded.DarkMode,
                selected = settings.themeMode == ThemeMode.DARK,
                onClick = { onThemeChange(ThemeMode.DARK) },
                modifier = Modifier.weight(1f).testTag("settings_theme_dark"),
              )
              ThemeChip(
                label = "Sáng",
                icon = Icons.Rounded.LightMode,
                selected = settings.themeMode == ThemeMode.LIGHT,
                onClick = { onThemeChange(ThemeMode.LIGHT) },
                modifier = Modifier.weight(1f).testTag("settings_theme_light"),
              )
              ThemeChip(
                label = "Hệ thống",
                icon = Icons.Rounded.BrightnessAuto,
                selected = settings.themeMode == ThemeMode.SYSTEM,
                onClick = { onThemeChange(ThemeMode.SYSTEM) },
                modifier = Modifier.weight(1f).testTag("settings_theme_system"),
              )
            }
          }
        }

        // Feedback Section
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp)),
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
        ) {
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            SettingSwitchRow(
              icon = Icons.Rounded.VolumeUp,
              title = "Âm thanh Hóa học điện tử",
              subtitle = "Hiệu ứng tổng hợp điện tử khi mở ô, giải mã & đặt cờ",
              checked = settings.soundEnabled,
              onCheckedChange = onSoundToggle,
              testTag = "settings_sound_switch",
            )
            SettingSwitchRow(
              icon = Icons.Rounded.Vibration,
              title = "Rung phản hồi",
              subtitle = "Rung nhẹ khi giải đúng, sai hoặc chạm mìn",
              checked = settings.vibrationEnabled,
              onCheckedChange = onVibrationToggle,
              testTag = "settings_vibration_switch",
            )
          }
        }

        // Controls & Accessibility Section
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp)),
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
        ) {
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            SettingSwitchRow(
              icon = Icons.Rounded.Flag,
              title = "Mặc định Chế độ Cắm cờ",
              subtitle = "Chạm để cắm cờ trước; nhấn giữ để mở hoặc giải mã",
              checked = settings.defaultFlagMode,
              onCheckedChange = onDefaultFlagModeToggle,
              testTag = "settings_flag_mode_switch",
            )
            SettingSwitchRow(
              icon = Icons.Rounded.AccessibilityNew,
              title = "Bố cục Thuận tay trái",
              subtitle = "Đặt nút chuyển chế độ Cờ sang bên trái màn hình",
              checked = settings.leftHandedMode,
              onCheckedChange = onLeftHandedToggle,
              testTag = "settings_left_handed_switch",
            )
          }
        }

        // Guide Card
        Surface(
          onClick = onHowToPlayClick,
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp))
              .testTag("settings_how_to_play_button"),
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
              contentDescription = null,
              tint = palette.accentCyan,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.how_to_play),
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = "Xem luật giải mã 1–8, Time Attack, Daily và Luyện tập",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun ThemeChip(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    modifier = modifier.height(48.dp),
    leadingIcon = {
      Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
      )
    },
    label = { Text(text = label, maxLines = 1) },
  )
}

@Composable
private fun SettingSwitchRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, style = MaterialTheme.typography.titleMedium)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}
