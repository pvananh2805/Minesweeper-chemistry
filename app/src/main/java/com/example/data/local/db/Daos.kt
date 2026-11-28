package com.example.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameHistoryDao {
  @Query("SELECT * FROM game_history ORDER BY timestamp DESC")
  fun observeAllHistory(): Flow<List<GameHistoryEntity>>

  @Query("SELECT * FROM game_history ORDER BY timestamp DESC")
  suspend fun getAllHistoryOnce(): List<GameHistoryEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMatch(entity: GameHistoryEntity)

  @Query("DELETE FROM game_history")
  suspend fun clearAll()
}

@Dao
interface SavedGameDao {
  @Query("SELECT * FROM saved_game WHERE id = 1 LIMIT 1")
  fun observeSavedGame(): Flow<SavedGameEntity?>

  @Query("SELECT * FROM saved_game WHERE id = 1 LIMIT 1")
  suspend fun getSavedGameOnce(): SavedGameEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSavedGame(entity: SavedGameEntity)

  @Query("DELETE FROM saved_game")
  suspend fun clearSavedGame()
}

@Dao
interface ChemistryAttemptDao {
  @Query("SELECT * FROM chemistry_attempts ORDER BY timestamp DESC")
  fun observeAllAttempts(): Flow<List<ChemistryAttemptEntity>>

  @Query("SELECT * FROM chemistry_attempts ORDER BY timestamp DESC")
  suspend fun getAllAttemptsOnce(): List<ChemistryAttemptEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAttempt(entity: ChemistryAttemptEntity)

  @Query("DELETE FROM chemistry_attempts")
  suspend fun clearAll()
}

@Dao
interface FavoriteQuestionDao {
  @Query("SELECT questionId FROM favorite_questions ORDER BY savedAt DESC")
  fun observeFavoriteIds(): Flow<List<String>>

  @Query("SELECT EXISTS(SELECT 1 FROM favorite_questions WHERE questionId = :questionId)")
  suspend fun isFavorite(questionId: String): Boolean

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFavorite(entity: FavoriteQuestionEntity)

  @Query("DELETE FROM favorite_questions WHERE questionId = :questionId")
  suspend fun deleteFavorite(questionId: String)

  @Query("DELETE FROM favorite_questions")
  suspend fun clearAll()
}

@Dao
interface AchievementDao {
  @Query("SELECT * FROM achievements ORDER BY unlockedAt DESC")
  fun observeAchievements(): Flow<List<AchievementEntity>>

  @Query("SELECT id FROM achievements")
  suspend fun getUnlockedIdsOnce(): List<String>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAchievement(entity: AchievementEntity)

  @Query("DELETE FROM achievements")
  suspend fun clearAll()
}
