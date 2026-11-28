package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    GameHistoryEntity::class,
    SavedGameEntity::class,
    ChemistryAttemptEntity::class,
    FavoriteQuestionEntity::class,
    AchievementEntity::class,
  ],
  version = 3,
  exportSchema = false,
)
abstract class MinesweeperDatabase : RoomDatabase() {
  abstract fun gameHistoryDao(): GameHistoryDao

  abstract fun savedGameDao(): SavedGameDao

  abstract fun chemistryAttemptDao(): ChemistryAttemptDao

  abstract fun favoriteQuestionDao(): FavoriteQuestionDao

  abstract fun achievementDao(): AchievementDao

  companion object {
    @Volatile private var INSTANCE: MinesweeperDatabase? = null

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS chemistry_attempts (
              id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              questionId TEXT NOT NULL,
              grade INTEGER NOT NULL,
              topic TEXT NOT NULL,
              difficulty TEXT NOT NULL,
              isCorrect INTEGER NOT NULL,
              answerTimeMs INTEGER NOT NULL,
              timestamp INTEGER NOT NULL
            )
            """
              .trimIndent()
          )
        }
      }

    val MIGRATION_2_3 =
      object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE game_history ADD COLUMN gameMode TEXT NOT NULL DEFAULT 'CLASSIC_CHEMISTRY'"
          )
          db.execSQL("ALTER TABLE game_history ADD COLUMN score INTEGER NOT NULL DEFAULT 0")
          db.execSQL(
            "ALTER TABLE game_history ADD COLUMN questionsAnswered INTEGER NOT NULL DEFAULT 0"
          )
          db.execSQL(
            "ALTER TABLE game_history ADD COLUMN questionsCorrect INTEGER NOT NULL DEFAULT 0"
          )
          db.execSQL("ALTER TABLE game_history ADD COLUMN dailyDateKey TEXT NOT NULL DEFAULT ''")

          db.execSQL(
            "ALTER TABLE saved_game ADD COLUMN gameMode TEXT NOT NULL DEFAULT 'CLASSIC_CHEMISTRY'"
          )

          db.execSQL("ALTER TABLE chemistry_attempts ADD COLUMN questionType TEXT NOT NULL DEFAULT ''")
          db.execSQL("ALTER TABLE chemistry_attempts ADD COLUMN points INTEGER NOT NULL DEFAULT 0")

          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS favorite_questions (
              questionId TEXT PRIMARY KEY NOT NULL,
              savedAt INTEGER NOT NULL
            )
            """
              .trimIndent()
          )

          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS achievements (
              id TEXT PRIMARY KEY NOT NULL,
              unlockedAt INTEGER NOT NULL
            )
            """
              .trimIndent()
          )
        }
      }

    fun getInstance(context: Context): MinesweeperDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                MinesweeperDatabase::class.java,
                "minesweeper.db",
              )
              .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
