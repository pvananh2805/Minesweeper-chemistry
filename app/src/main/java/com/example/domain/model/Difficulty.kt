package com.example.domain.model

enum class DifficultyPreset(
  val displayName: String,
  val width: Int,
  val height: Int,
  val mineCount: Int,
) {
  BEGINNER("Beginner", 9, 9, 10),
  INTERMEDIATE("Intermediate", 16, 16, 40),
  EXPERT("Expert", 30, 16, 99),
  CUSTOM("Custom", 12, 12, 22);

  fun toConfig(): GameConfig = GameConfig(preset = this, width = width, height = height, mineCount = mineCount)
}

data class GameConfig(
  val preset: DifficultyPreset,
  val width: Int,
  val height: Int,
  val mineCount: Int,
) {
  val totalCells: Int
    get() = width * height

  val title: String
    get() = preset.displayName

  fun validated(): GameConfig {
    val safeW = width.coerceIn(MIN_SIZE, MAX_SIZE)
    val safeH = height.coerceIn(MIN_SIZE, MAX_SIZE)
    val maxMines = (safeW * safeH) - 1
    val safeMines = mineCount.coerceIn(1, maxMines.coerceAtLeast(1))
    return copy(width = safeW, height = safeH, mineCount = safeMines)
  }

  companion object {
    const val MIN_SIZE = 5
    const val MAX_SIZE = 30
  }
}
