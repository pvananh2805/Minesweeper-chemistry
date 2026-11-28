package com.example.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.ChemistryDifficulty
import com.example.domain.model.ChemistryGradeScope
import com.example.domain.model.DifficultyPreset
import com.example.domain.model.GameConfig
import com.example.ui.theme.ElementTheme
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "minesweeper_settings")

data class UserSettings(
  val soundEnabled: Boolean = true,
  val vibrationEnabled: Boolean = true,
  val themeMode: ThemeMode = ThemeMode.DARK,
  val elementTheme: ElementTheme = ElementTheme.HELIUM,
  val defaultFlagMode: Boolean = false,
  val leftHandedMode: Boolean = false,
  val selectedPreset: DifficultyPreset = DifficultyPreset.BEGINNER,
  val customWidth: Int = 12,
  val customHeight: Int = 12,
  val customMines: Int = 22,
  val chemistryDifficulty: ChemistryDifficulty = ChemistryDifficulty.NORMAL,
  val chemistryGradeScope: ChemistryGradeScope = ChemistryGradeScope.ALL_THCS_THPT,
) {
  fun currentGameConfig(): GameConfig =
    when (selectedPreset) {
      DifficultyPreset.CUSTOM ->
        GameConfig(
            preset = DifficultyPreset.CUSTOM,
            width = customWidth,
            height = customHeight,
            mineCount = customMines,
          )
          .validated()
      else -> selectedPreset.toConfig()
    }
}

class SettingsRepository(private val context: Context) {

  private object Keys {
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val ELEMENT_THEME = stringPreferencesKey("element_theme")
    val DEFAULT_FLAG_MODE = booleanPreferencesKey("default_flag_mode")
    val LEFT_HANDED_MODE = booleanPreferencesKey("left_handed_mode")
    val SELECTED_PRESET = stringPreferencesKey("selected_preset")
    val CUSTOM_WIDTH = intPreferencesKey("custom_width")
    val CUSTOM_HEIGHT = intPreferencesKey("custom_height")
    val CUSTOM_MINES = intPreferencesKey("custom_mines")
    val CHEMISTRY_DIFFICULTY = stringPreferencesKey("chemistry_difficulty")
    val CHEMISTRY_GRADE_SCOPE = stringPreferencesKey("chemistry_grade_scope")
  }

  val settingsFlow: Flow<UserSettings> =
    context.settingsDataStore.data.map { prefs ->
      val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
      val elementName = prefs[Keys.ELEMENT_THEME] ?: ElementTheme.HELIUM.name
      val presetName = prefs[Keys.SELECTED_PRESET] ?: DifficultyPreset.BEGINNER.name
      val chemDiffName = prefs[Keys.CHEMISTRY_DIFFICULTY] ?: ChemistryDifficulty.NORMAL.name
      val chemGradeName = prefs[Keys.CHEMISTRY_GRADE_SCOPE]
      UserSettings(
        soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
        vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
        themeMode = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.DARK,
        elementTheme = ElementTheme.entries.firstOrNull { it.name == elementName } ?: ElementTheme.HELIUM,
        defaultFlagMode = prefs[Keys.DEFAULT_FLAG_MODE] ?: false,
        leftHandedMode = prefs[Keys.LEFT_HANDED_MODE] ?: false,
        selectedPreset =
          DifficultyPreset.entries.firstOrNull { it.name == presetName }
            ?: DifficultyPreset.BEGINNER,
        customWidth = prefs[Keys.CUSTOM_WIDTH] ?: 12,
        customHeight = prefs[Keys.CUSTOM_HEIGHT] ?: 12,
        customMines = prefs[Keys.CUSTOM_MINES] ?: 22,
        chemistryDifficulty =
          ChemistryDifficulty.entries.firstOrNull { it.name == chemDiffName }
            ?: ChemistryDifficulty.NORMAL,
        chemistryGradeScope = ChemistryGradeScope.fromStorage(chemGradeName),
      )
    }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
  }

  suspend fun setVibrationEnabled(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setElementTheme(elementTheme: ElementTheme) {
    context.settingsDataStore.edit { it[Keys.ELEMENT_THEME] = elementTheme.name }
  }

  suspend fun setDefaultFlagMode(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.DEFAULT_FLAG_MODE] = enabled }
  }

  suspend fun setLeftHandedMode(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.LEFT_HANDED_MODE] = enabled }
  }

  suspend fun setSelectedPreset(preset: DifficultyPreset) {
    context.settingsDataStore.edit { it[Keys.SELECTED_PRESET] = preset.name }
  }

  suspend fun setCustomConfig(width: Int, height: Int, mines: Int) {
    val validated =
      GameConfig(DifficultyPreset.CUSTOM, width, height, mines).validated()
    context.settingsDataStore.edit {
      it[Keys.SELECTED_PRESET] = DifficultyPreset.CUSTOM.name
      it[Keys.CUSTOM_WIDTH] = validated.width
      it[Keys.CUSTOM_HEIGHT] = validated.height
      it[Keys.CUSTOM_MINES] = validated.mineCount
    }
  }

  suspend fun setChemistryDifficulty(difficulty: ChemistryDifficulty) {
    context.settingsDataStore.edit { it[Keys.CHEMISTRY_DIFFICULTY] = difficulty.name }
  }

  suspend fun setChemistryGradeScope(scope: ChemistryGradeScope) {
    context.settingsDataStore.edit { it[Keys.CHEMISTRY_GRADE_SCOPE] = scope.name }
  }
}
