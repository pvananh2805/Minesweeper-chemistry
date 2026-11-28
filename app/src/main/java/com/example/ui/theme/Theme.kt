package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode {
  SYSTEM,
  DARK,
  LIGHT,
}

enum class ElementTheme(
  val symbol: String,
  val atomicNumber: Int,
  val displayName: String,
  val description: String,
) {
  HELIUM("He", 2, "Heli (He)", "Quang phổ Neon Cyan"),
  COPPER("Cu", 29, "Đồng (Cu)", "Ngọn lửa Lục Bảo"),
  COBALT("Co", 27, "Coban (Co)", "Lam Thủy Tinh"),
  SODIUM("Na", 11, "Natri (Na)", "Quang phổ Vàng Rực"),
  POTASSIUM("K", 19, "Kali (K)", "Ngọn lửa Tím Violet");

  fun accentColor(isDark: Boolean): Color =
    when (this) {
      HELIUM -> if (isDark) AccentCyan else AccentCyanDark
      COPPER -> if (isDark) CopperDarkAccent else CopperLightAccent
      COBALT -> if (isDark) CobaltDarkAccent else CobaltLightAccent
      SODIUM -> if (isDark) SodiumDarkAccent else SodiumLightAccent
      POTASSIUM -> if (isDark) PotassiumDarkAccent else PotassiumLightAccent
    }
}

@Immutable
data class MinesweeperPalette(
  val isDark: Boolean,
  val boardBackground: Color,
  val hiddenCell: Color,
  val hiddenCellHighlight: Color,
  val hiddenCellPressed: Color,
  val openCell: Color,
  val openCellAlt: Color,
  val openCellBorder: Color,
  val flagColor: Color,
  val mineColor: Color,
  val mineExplodedBg: Color,
  val wrongFlagBg: Color,
  val victoryColor: Color,
  val warningColor: Color,
  val accentCyan: Color,
  val subtleBorder: Color,
  val surfaceElevated: Color,
) {
  fun numberColor(adjacentMines: Int): Color =
    when (adjacentMines) {
      1 -> Number1Blue
      2 -> Number2Green
      3 -> Number3Red
      4 -> Number4DarkBlue
      5 -> Number5DarkRed
      6 -> Number6Cyan
      7 -> Number7Black
      8 -> Number8Gray
      else -> Color.Transparent
    }
}

private fun darkPaletteFor(element: ElementTheme): MinesweeperPalette {
  val accent = element.accentColor(isDark = true)
  val bgTint =
    when (element) {
      ElementTheme.HELIUM -> Color(0xFF131A29)
      ElementTheme.COPPER -> Color(0xFF0E1D1C)
      ElementTheme.COBALT -> Color(0xFF10182E)
      ElementTheme.SODIUM -> Color(0xFF1D1810)
      ElementTheme.POTASSIUM -> Color(0xFF1A1228)
    }
  return MinesweeperPalette(
    isDark = true,
    boardBackground = bgTint,
    hiddenCell = DarkHiddenCell,
    hiddenCellHighlight = DarkHiddenCellHighlight,
    hiddenCellPressed = DarkHiddenCellPressed,
    openCell = DarkOpenCell,
    openCellAlt = DarkOpenCellAlt,
    openCellBorder = Color(0xFFCBD5E1),
    flagColor = FlagOrangeRed,
    mineColor = MineRed,
    mineExplodedBg = Color(0xFFFCA5A5),
    wrongFlagBg = Color(0xFFFED7AA),
    victoryColor = VictoryEmerald,
    warningColor = WarningAmber,
    accentCyan = accent,
    subtleBorder = DarkBorderSubtle,
    surfaceElevated = DarkSurfaceElevated,
  )
}

private fun lightPaletteFor(element: ElementTheme): MinesweeperPalette {
  val accent = element.accentColor(isDark = false)
  val bgTint =
    when (element) {
      ElementTheme.HELIUM -> Color(0xFFE2E8F0)
      ElementTheme.COPPER -> Color(0xFFDDF3EE)
      ElementTheme.COBALT -> Color(0xFFDCE6FA)
      ElementTheme.SODIUM -> Color(0xFFF8EEDB)
      ElementTheme.POTASSIUM -> Color(0xFFECE2FA)
    }
  return MinesweeperPalette(
    isDark = false,
    boardBackground = bgTint,
    hiddenCell = LightHiddenCell,
    hiddenCellHighlight = LightHiddenCellHighlight,
    hiddenCellPressed = LightHiddenCellPressed,
    openCell = LightOpenCell,
    openCellAlt = LightOpenCellAlt,
    openCellBorder = Color(0xFFCBD5E1),
    flagColor = FlagOrangeRed,
    mineColor = Color(0xFFDC2626),
    mineExplodedBg = Color(0xFFFECACA),
    wrongFlagBg = Color(0xFFFED7AA),
    victoryColor = Color(0xFF16A34A),
    warningColor = Color(0xFFD97706),
    accentCyan = accent,
    subtleBorder = LightBorderSubtle,
    surfaceElevated = LightSurfaceElevated,
  )
}

val LocalMinesweeperPalette = staticCompositionLocalOf { darkPaletteFor(ElementTheme.HELIUM) }

private fun darkColorSchemeFor(element: ElementTheme): ColorScheme {
  val accent = element.accentColor(isDark = true)
  val container =
    when (element) {
      ElementTheme.HELIUM -> Color(0xFF123B4E)
      ElementTheme.COPPER -> Color(0xFF113F39)
      ElementTheme.COBALT -> Color(0xFF172F5B)
      ElementTheme.SODIUM -> Color(0xFF47330E)
      ElementTheme.POTASSIUM -> Color(0xFF391D59)
    }
  val bg =
    when (element) {
      ElementTheme.HELIUM -> DarkNavyBackground
      ElementTheme.COPPER -> Color(0xFF0C1716)
      ElementTheme.COBALT -> Color(0xFF0D1426)
      ElementTheme.SODIUM -> Color(0xFF16130D)
      ElementTheme.POTASSIUM -> Color(0xFF140F20)
    }
  return darkColorScheme(
    primary = accent,
    onPrimary = Color(0xFF061620),
    primaryContainer = container,
    onPrimaryContainer = accent,
    secondary = FlagOrangeRed,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4A2018),
    onSecondaryContainer = Color(0xFFFFB4A3),
    tertiary = VictoryEmerald,
    onTertiary = Color(0xFF042B14),
    background = bg,
    onBackground = TextLightPrimary,
    surface = DarkSurface,
    onSurface = TextLightPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = TextLightSecondary,
    outline = DarkBorderSubtle,
    error = MineRed,
    onError = Color.White,
  )
}

private fun lightColorSchemeFor(element: ElementTheme): ColorScheme {
  val accent = element.accentColor(isDark = false)
  val container =
    when (element) {
      ElementTheme.HELIUM -> Color(0xFFE0F2FE)
      ElementTheme.COPPER -> Color(0xFFCCFBF1)
      ElementTheme.COBALT -> Color(0xFFDBEAFE)
      ElementTheme.SODIUM -> Color(0xFFFEF3C7)
      ElementTheme.POTASSIUM -> Color(0xFFEDE9FE)
    }
  val onContainer =
    when (element) {
      ElementTheme.HELIUM -> Color(0xFF075985)
      ElementTheme.COPPER -> Color(0xFF115E59)
      ElementTheme.COBALT -> Color(0xFF1E40AF)
      ElementTheme.SODIUM -> Color(0xFF92400E)
      ElementTheme.POTASSIUM -> Color(0xFF5B21B6)
    }
  return lightColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = container,
    onPrimaryContainer = onContainer,
    secondary = FlagOrangeRed,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEDD5),
    onSecondaryContainer = Color(0xFF9A3412),
    tertiary = Color(0xFF16A34A),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = TextDarkPrimary,
    surface = LightSurface,
    onSurface = TextDarkPrimary,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = TextDarkSecondary,
    outline = LightBorderSubtle,
    error = Color(0xFFDC2626),
    onError = Color.White,
  )
}

val MinesweeperShapes =
  Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun MinesweeperTheme(
  themeMode: ThemeMode = ThemeMode.DARK,
  elementTheme: ElementTheme = ElementTheme.HELIUM,
  content: @Composable () -> Unit,
) {
  val useDarkTheme =
    when (themeMode) {
      ThemeMode.DARK -> true
      ThemeMode.LIGHT -> false
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

  val colorScheme =
    if (useDarkTheme) darkColorSchemeFor(elementTheme) else lightColorSchemeFor(elementTheme)
  val palette =
    if (useDarkTheme) darkPaletteFor(elementTheme) else lightPaletteFor(elementTheme)

  CompositionLocalProvider(LocalMinesweeperPalette provides palette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = MinesweeperTypography,
      shapes = MinesweeperShapes,
      content = content,
    )
  }
}
