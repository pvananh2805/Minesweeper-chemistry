package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.db.MinesweeperDatabase
import com.example.data.repository.MinesweeperRepository
import com.example.domain.engine.MinesweeperEngine
import com.example.domain.model.ChemistryQuestion
import com.example.domain.model.DifficultyPreset
import com.example.domain.model.GameConfig
import com.example.domain.model.GameMode
import com.example.domain.model.GameStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MinesweeperRepositoryTest {

  private lateinit var db: MinesweeperDatabase
  private lateinit var repository: MinesweeperRepository
  private val engine = MinesweeperEngine()

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db =
      Room.inMemoryDatabaseBuilder(context, MinesweeperDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    repository =
      MinesweeperRepository(
        historyDao = db.gameHistoryDao(),
        savedGameDao = db.savedGameDao(),
        chemistryAttemptDao = db.chemistryAttemptDao(),
        favoriteQuestionDao = db.favoriteQuestionDao(),
        achievementDao = db.achievementDao(),
      )
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `save and restore active game works across repository`() = runBlocking {
    val mines = setOf(0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4, 0 to 5, 0 to 6, 7 to 7, 7 to 8, 8 to 7)
    val board =
      engine.createBoardWithMines(
        config = GameConfig(DifficultyPreset.BEGINNER, 9, 9, 10),
        minePositions = mines,
      )
    val inProgress = engine.revealCell(board, 8, 8).copy(elapsedSeconds = 42)
    assertEquals(GameStatus.PLAYING, inProgress.status)
    repository.saveActiveGame(inProgress)

    val preview = repository.savedGamePreviewFlow.first()
    assertNotNull(preview)
    assertEquals(42, preview?.elapsedSeconds)

    val restored = repository.loadSavedGame()
    assertNotNull(restored)
    assertEquals(inProgress.cells.map { it.copy(revealDelayOrder = 0) }, restored?.cells)
    assertEquals(42, restored?.elapsedSeconds)
  }

  @Test
  fun `save and restore preserves pending cell and chemistry challenge state`() = runBlocking {
    val mines = setOf(0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4, 0 to 5, 0 to 6, 7 to 7, 7 to 8, 8 to 7)
    val board =
      engine.createBoardWithMines(
        config = GameConfig(DifficultyPreset.BEGINNER, 9, 9, 10),
        minePositions = mines,
      )

    val pending =
      engine
        .beginCellChallenge(board, 8, 8, questionId = "CHEM_10_N3_01")
        .let { engine.submitChallengeAnswer(it, "B", "B") }
        .copy(elapsedSeconds = 31)

    repository.saveActiveGame(pending)
    val restored = repository.loadSavedGame()

    assertNotNull(restored)
    requireNotNull(restored)
    assertTrue(restored.cellAt(8, 8).isPending)
    assertTrue(restored.cellAt(8, 8).isChemistryLocked)
    assertNotNull(restored.pendingChallenge)
    assertEquals("CHEM_10_N3_01", restored.pendingChallenge?.questionId)
    assertEquals(3, restored.pendingChallenge?.targetNumber)
    assertEquals("B", restored.pendingChallenge?.selectedOption)
    assertEquals(true, restored.pendingChallenge?.isAnswerCorrect)
    assertTrue("CHEM_10_N3_01" in restored.usedQuestionIds)
  }

  @Test
  fun `recording won match updates statistics summary leaderboard and achievements`() = runBlocking {
    val wonBoard =
      engine
        .createBoardWithMines(
          config = GameConfig(DifficultyPreset.BEGINNER, 9, 9, 1),
          minePositions = setOf(0 to 0),
          gameMode = GameMode.DAILY_CHALLENGE,
        )
        .let { engine.revealCell(it, 8, 8) }
        .copy(elapsedSeconds = 19, status = GameStatus.WON, score = 540, dailyDateKey = "2026-11-28")

    repository.recordFinishedMatch(wonBoard)
    val unlocked = repository.evaluateAndUnlockAchievements()

    val stats = repository.statisticsFlow.first()
    assertEquals(1, stats.totalGames)
    assertEquals(1, stats.wins)
    assertEquals(0, stats.losses)
    assertEquals(100, stats.winRatePercent)
    assertEquals(19, stats.bestBeginnerSeconds)
    assertEquals(540, stats.highScore)
    assertTrue("2026-11-28" in stats.completedDailyDates)
    assertEquals(1, stats.leaderboardByMode[GameMode.DAILY_CHALLENGE]?.size)
    assertNotNull(unlocked)
    assertNull(repository.loadSavedGame())
  }

  @Test
  fun `recording chemistry attempts computes grade 8-12 average score frequent wrong topics and types`() =
    runBlocking {
      val q1 =
        ChemistryQuestion(
          id = "CHEM_08_001",
          grade = 8,
          topic = "Dung dịch - Nồng độ",
          difficulty = "Easy",
          question = "Q1",
          options = mapOf("A" to "1", "B" to "2", "C" to "3", "D" to "4"),
          correctAnswer = "C",
          explanation = "Exp",
          questionType = "Tính toán số mol, nồng độ",
        )
      val q2 =
        ChemistryQuestion(
          id = "CHEM_12_016",
          grade = 12,
          topic = "Ester - Chất béo",
          difficulty = "Hard",
          question = "Q2",
          options = mapOf("A" to "1", "B" to "2", "C" to "3", "D" to "4"),
          correctAnswer = "B",
          explanation = "Exp",
          questionType = "Chuỗi phản ứng",
        )

      repository.recordChemistryAttempt(q1, isCorrect = true, answerTimeMs = 4000L, points = 15)
      repository.recordChemistryAttempt(q2, isCorrect = false, answerTimeMs = 8000L, points = 0)

      val chemStats = repository.chemistryStatisticsFlow.first()
      assertEquals(2, chemStats.totalAnswered)
      assertEquals(1, chemStats.correctCount)
      assertEquals(1, chemStats.wrongCount)
      assertEquals(50, chemStats.accuracyPercent)
      assertEquals(5.0, chemStats.averageScoreOutOf10, 0.01)
      assertEquals(6.0, chemStats.averageAnswerTimeSeconds, 0.01)
      assertEquals("Dung dịch - Nồng độ", chemStats.bestTopic?.label)
      assertEquals("Ester - Chất béo", chemStats.weakestTopic?.label)
      assertEquals(1, chemStats.frequentWrongTopics.size)
      assertEquals("Ester - Chất béo", chemStats.frequentWrongTopics.first().label)
      assertEquals(100, chemStats.byGrade.first { it.label == "Lớp 8" }.accuracyPercent)
      assertEquals(0, chemStats.byGrade.first { it.label == "Lớp 12" }.accuracyPercent)
      assertEquals(
        100,
        chemStats.byQuestionType.first { it.label == "Tính toán số mol, nồng độ" }.accuracyPercent,
      )
    }

  @Test
  fun `favorite question toggle persists and removes cleanly`() = runBlocking {
    assertTrue(repository.toggleFavorite("CHEM_08_N1_01"))
    assertTrue("CHEM_08_N1_01" in repository.favoriteIdsFlow.first())

    assertFalse(repository.toggleFavorite("CHEM_08_N1_01"))
    assertFalse("CHEM_08_N1_01" in repository.favoriteIdsFlow.first())
  }
}
