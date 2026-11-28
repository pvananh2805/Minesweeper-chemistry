package com.example.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.GameMode

@Entity(tableName = "game_history")
data class GameHistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val difficultyName: String,
  val width: Int,
  val height: Int,
  val mineCount: Int,
  val won: Boolean,
  val durationSeconds: Int,
  val minesFound: Int,
  val timestamp: Long = System.currentTimeMillis(),
  val gameMode: String = GameMode.CLASSIC_CHEMISTRY.name,
  val score: Int = 0,
  val questionsAnswered: Int = 0,
  val questionsCorrect: Int = 0,
  val dailyDateKey: String = "",
)

@Entity(tableName = "saved_game")
data class SavedGameEntity(
  @PrimaryKey val id: Int = SINGLETON_ID,
  val serializedState: String,
  val difficultyName: String,
  val elapsedSeconds: Int,
  val remainingMines: Int,
  val updatedAt: Long = System.currentTimeMillis(),
  val gameMode: String = GameMode.CLASSIC_CHEMISTRY.name,
) {
  companion object {
    const val SINGLETON_ID = 1
  }
}

@Entity(tableName = "chemistry_attempts")
data class ChemistryAttemptEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val questionId: String,
  val grade: Int,
  val topic: String,
  val difficulty: String,
  val isCorrect: Boolean,
  val answerTimeMs: Long,
  val timestamp: Long = System.currentTimeMillis(),
  val questionType: String = "",
  val points: Int = 0,
)

@Entity(tableName = "favorite_questions")
data class FavoriteQuestionEntity(
  @PrimaryKey val questionId: String,
  val savedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "achievements")
data class AchievementEntity(
  @PrimaryKey val id: String,
  val unlockedAt: Long = System.currentTimeMillis(),
)
