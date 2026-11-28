package com.example

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.chemistry.ChemistryQuestionBank
import com.example.data.local.prefs.SettingsRepository
import com.example.data.local.prefs.UserSettings
import com.example.domain.engine.BoardSerializer
import com.example.domain.engine.MinesweeperEngine
import com.example.domain.model.ChemistryDifficulty
import com.example.domain.model.ChemistryGradeScope
import com.example.domain.model.ChemistryQuestionType
import com.example.domain.model.DifficultyPreset
import com.example.domain.model.GameConfig
import com.example.domain.model.GameMode
import com.example.domain.model.GameStatus
import com.example.domain.model.MoveOutcome
import com.example.data.repository.StatisticsSummary
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HowToPlayScreen
import com.example.ui.screens.QuestionDifficultyScreen
import com.example.ui.theme.ElementTheme
import com.example.ui.theme.MinesweeperTheme
import kotlin.random.Random
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ChemistryMinesweeperTest {

  @get:Rule val composeTestRule = createComposeRule()

  private val engine = MinesweeperEngine(Random(99))

  @Test
  fun `question bank covers THCS and THPT 7 question types and never displays ascending options`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val bank = ChemistryQuestionBank.fromAssets(context)
    assertTrue(bank.questions.size >= 180)

    // Verify grades 8..12 are all covered
    val grades = bank.questions.map { it.grade }.toSet()
    assertEquals(setOf(8, 9, 10, 11, 12), grades)

    // Verify all 7 requested question types exist in the bank
    val assetTypes = bank.questions.map { it.questionType }.toSet()
    ChemistryQuestionType.entries
      .filter { it != ChemistryQuestionType.ALL }
      .forEach { expectedType ->
        assertTrue("Missing question type ${expectedType.assetValue}", expectedType.assetValue in assetTypes)
      }

    // Verify no question has strictly ascending options A < B < C < D
    for (q in bank.questions) {
      val a = q.options["A"]!!.toInt()
      val b = q.options["B"]!!.toInt()
      val c = q.options["C"]!!.toInt()
      val d = q.options["D"]!!.toInt()
      assertFalse("Question ${q.id} still has ascending options", a < b && b < c && c < d)
      assertEquals(q.targetNumber.toString(), q.options[q.correctAnswer])
    }

    for (num in 1..8) {
      val q =
        bank.selectNextQuestionForNumber(
          targetNumber = num,
          difficulty = ChemistryDifficulty.MIXED,
          gradeScope = ChemistryGradeScope.ALL_THCS_THPT,
          usedIds = emptySet(),
          lastQuestionId = null,
        )
      assertNotNull("Expected question for number $num", q)
      requireNotNull(q)
      assertEquals(num, q.targetNumber)
      assertEquals(num.toString(), q.options[q.correctAnswer])
    }

    // Non-repetition for number 3 across consecutive draws
    val used = mutableSetOf<String>()
    var lastId: String? = null
    repeat(10) {
      val q =
        bank.selectNextQuestionForNumber(
          targetNumber = 3,
          difficulty = ChemistryDifficulty.MIXED,
          gradeScope = ChemistryGradeScope.ALL_THCS_THPT,
          usedIds = used,
          lastQuestionId = lastId,
        )!!
      assertNotEquals("Question repeated consecutively!", lastId, q.id)
      lastId = q.id
      used.add(q.id)
    }
    assertEquals(10, used.size)
  }

  @Test
  fun `time attack counts down adds bonus seconds on solve and ends on timeout`() {
    val mines = setOf(0 to 0, 0 to 1, 0 to 2)
    val initial =
      engine.createBoardWithMines(
        config = GameConfig(DifficultyPreset.CUSTOM, 5, 5, 3),
        minePositions = mines,
        gameMode = GameMode.TIME_ATTACK,
        timeLimitSeconds = 10,
      )
    val opened = engine.revealCell(initial, 4, 4, lockNumberedCells = true)
    val pending = engine.beginCellChallenge(opened, 1, 1, "CHEM_10_N3_01")
    val answered = engine.submitChallengeAnswer(pending, "A", "A")
    val solved = engine.completeSolvedChallenge(answered, ChemistryDifficulty.HARD)

    assertEquals(15, solved.remainingTimeSeconds)
    assertTrue(solved.score > opened.score)

    // Tick down to 0 -> triggers TIME_UP loss
    var ticking = solved
    repeat(15) {
      ticking = engine.tickTimer(ticking)
    }
    assertEquals(GameStatus.LOST, ticking.status)
    assertEquals(MoveOutcome.TIME_UP, ticking.lastOutcome)
    assertTrue(ticking.timedOut)
  }

  @Test
  fun `daily challenge mines and question selection are deterministic per dateKey`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val bank = ChemistryQuestionBank.fromAssets(context)

    val day1a = engine.createNewGame(DifficultyPreset.BEGINNER.toConfig(), GameMode.DAILY_CHALLENGE, "2026-11-28")
    val day1b = engine.createNewGame(DifficultyPreset.BEGINNER.toConfig(), GameMode.DAILY_CHALLENGE, "2026-11-28")

    val revealedA = engine.revealCell(day1a, 4, 4, lockNumberedCells = true)
    val revealedB = engine.revealCell(day1b, 4, 4, lockNumberedCells = true)
    assertEquals(
      revealedA.cells.map { it.isMine },
      revealedB.cells.map { it.isMine },
    )

    val qA =
      bank.selectDailyQuestionForNumber(3, "2026-11-28", ChemistryGradeScope.ALL_THCS_THPT, emptySet(), null)
    val qB =
      bank.selectDailyQuestionForNumber(3, "2026-11-28", ChemistryGradeScope.ALL_THCS_THPT, emptySet(), null)
    assertEquals(qA?.id, qB?.id)
  }

  @Test
  fun `first click opens flood-fill region with blank zeros and chemistry-locked numbered boundary`() {
    val ready = engine.createNewGame(DifficultyPreset.BEGINNER.toConfig())

    val afterFirst = engine.revealCell(ready, 4, 4, lockNumberedCells = true)
    assertTrue(afterFirst.firstClickDone)
    assertEquals(GameStatus.PLAYING, afterFirst.status)

    val revealedZeros = afterFirst.cells.filter { it.isRevealed && it.adjacentMines == 0 }
    val revealedNumbers = afterFirst.cells.filter { it.isRevealed && it.adjacentMines > 0 }

    assertTrue(revealedZeros.isNotEmpty())
    assertTrue(revealedNumbers.isNotEmpty())
    assertTrue(revealedZeros.none { it.isChemistryLocked })
    assertTrue(revealedNumbers.all { it.isChemistryLocked })
  }

  @Test
  fun `wrong answer keeps cell chemistry locked until retried and solved`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val bank = ChemistryQuestionBank.fromAssets(context)

    val mines = setOf(0 to 0, 0 to 1, 0 to 2)
    val initial =
      engine.createBoardWithMines(
        config = GameConfig(DifficultyPreset.CUSTOM, 5, 5, 3),
        minePositions = mines,
      )
    val openedPatch = engine.revealCell(initial, 4, 4, lockNumberedCells = true)
    assertTrue(openedPatch.cellAt(1, 1).isChemistryLocked)

    val q1 =
      bank.selectNextQuestionForNumber(
        targetNumber = 3,
        difficulty = ChemistryDifficulty.MIXED,
        gradeScope = ChemistryGradeScope.ALL_THCS_THPT,
        usedIds = emptySet(),
        lastQuestionId = null,
      )!!

    val pending = engine.beginCellChallenge(openedPatch, 1, 1, q1.id)
    assertTrue(pending.cellAt(1, 1).isPending)
    assertEquals(3, pending.pendingChallenge?.targetNumber)

    val blockedTap = engine.beginCellChallenge(pending, 1, 2, "CHEM_10_N2_01")
    assertEquals(MoveOutcome.NO_OP, blockedTap.lastOutcome)

    val wrongKey = listOf("A", "B", "C", "D").first { it != q1.correctAnswer }
    val wrongAnswered = engine.submitChallengeAnswer(pending, wrongKey, q1.correctAnswer)
    assertEquals(false, wrongAnswered.pendingChallenge?.isAnswerCorrect)
    assertEquals(MoveOutcome.NO_OP, engine.completeSolvedChallenge(wrongAnswered).lastOutcome)

    val q2 =
      bank.selectNextQuestionForNumber(
        targetNumber = 3,
        difficulty = ChemistryDifficulty.MIXED,
        gradeScope = ChemistryGradeScope.ALL_THCS_THPT,
        usedIds = wrongAnswered.usedQuestionIds,
        lastQuestionId = wrongAnswered.lastQuestionId,
      )!!
    assertNotEquals(q1.id, q2.id)

    val retried = engine.retryChallengeWithQuestion(wrongAnswered, q2.id)
    val rightAnswered = engine.submitChallengeAnswer(retried, q2.correctAnswer, q2.correctAnswer)
    val solved = engine.completeSolvedChallenge(rightAnswered)

    assertNull(solved.pendingChallenge)
    assertFalse(solved.cellAt(1, 1).isPending)
    assertFalse(solved.cellAt(1, 1).isChemistryLocked)
    assertTrue(solved.cellAt(1, 1).isRevealed)
    assertEquals(3, solved.cellAt(1, 1).displayNumber)
  }

  @Test
  fun `BoardSerializer MS4 restores gameMode time attack countdown score and daily key`() {
    val mines = setOf(0 to 0, 0 to 1, 0 to 2)
    val board =
      engine.createBoardWithMines(
        config = GameConfig(DifficultyPreset.CUSTOM, 5, 5, 3),
        minePositions = mines,
        gameMode = GameMode.TIME_ATTACK,
        timeLimitSeconds = 180,
      )
    val opened = engine.revealCell(board, 4, 4, lockNumberedCells = true)
    val pending =
      engine
        .beginCellChallenge(opened, 1, 1, "CHEM_10_N3_01")
        .copy(score = 125, chemStreak = 3, remainingTimeSeconds = 142, dailyDateKey = "2026-11-28")

    val serialized = BoardSerializer.serialize(pending)
    val restored = BoardSerializer.deserialize(serialized)

    assertNotNull(restored)
    requireNotNull(restored)
    assertEquals(GameMode.TIME_ATTACK, restored.gameMode)
    assertEquals(180, restored.timeLimitSeconds)
    assertEquals(142, restored.remainingTimeSeconds)
    assertEquals(125, restored.score)
    assertEquals(3, restored.chemStreak)
    assertEquals("2026-11-28", restored.dailyDateKey)
    assertTrue(restored.cellAt(1, 1).isChemistryLocked)
    assertTrue(restored.cellAt(1, 1).isPending)
    assertEquals("CHEM_10_N3_01", restored.pendingChallenge?.questionId)
  }

  @Test
  fun `compose UI flow opens patch taps distinct cell reverse-queries question and unlocks number`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val bank = ChemistryQuestionBank.fromAssets(context)

    val mines = setOf(0 to 0, 0 to 1, 0 to 2)
    val stateHolder =
      mutableStateOf(
        engine.createBoardWithMines(
          config = GameConfig(DifficultyPreset.CUSTOM, 5, 5, 3),
          minePositions = mines,
        )
      )

    composeTestRule.setContent {
      val currentState = stateHolder.value
      MinesweeperTheme {
        GameScreen(
          gameState = currentState,
          activeQuestion = currentState.pendingChallenge?.let { bank.getById(it.questionId) },
          flagMode = false,
          settings = UserSettings(),
          isNewBestTime = false,
          onCellTap = { r, c ->
            val curr = stateHolder.value
            val tapped = curr.cellAt(r, c)
            if (!tapped.isRevealed) {
              stateHolder.value = engine.revealCell(curr, r, c, lockNumberedCells = true)
            } else if (tapped.isChemistryLocked && tapped.adjacentMines > 0) {
              val q =
                bank.selectNextQuestionForNumber(
                  targetNumber = tapped.adjacentMines,
                  difficulty = ChemistryDifficulty.MIXED,
                  gradeScope = ChemistryGradeScope.ALL_THCS_THPT,
                  usedIds = curr.usedQuestionIds,
                  lastQuestionId = curr.lastQuestionId,
                )!!
              stateHolder.value = engine.beginCellChallenge(curr, r, c, q.id)
            }
          },
          onCellLongPress = { _, _ -> },
          onSelectChemistryOption = { opt ->
            val curr = stateHolder.value
            val q = bank.getById(curr.pendingChallenge!!.questionId)!!
            stateHolder.value = engine.submitChallengeAnswer(curr, opt, q.correctAnswer)
          },
          onCompleteSolvedChallenge = {
            stateHolder.value = engine.completeSolvedChallenge(stateHolder.value)
          },
          onRetryChallenge = {
            val curr = stateHolder.value
            val q =
              bank.selectNextQuestionForNumber(
                targetNumber = curr.pendingChallenge!!.targetNumber,
                difficulty = ChemistryDifficulty.MIXED,
                gradeScope = ChemistryGradeScope.ALL_THCS_THPT,
                usedIds = curr.usedQuestionIds,
                lastQuestionId = curr.lastQuestionId,
              )!!
            stateHolder.value = engine.retryChallengeWithQuestion(curr, q.id)
          },
          onCancelChallenge = {
            stateHolder.value = engine.cancelCellChallenge(stateHolder.value)
          },
          onToggleFlagMode = {},
          onUndoClick = {},
          onPauseClick = {},
          onResumeClick = {},
          onRestartClick = {},
          onHowToPlayClick = {},
          onStatisticsClick = {},
          onSaveAndExitClick = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("cell_4_4").performClick()
    composeTestRule.waitForIdle()
    composeTestRule
      .onNodeWithContentDescription("Chemistry sealed numbered cell at row 2 column 2")
      .assertIsDisplayed()

    composeTestRule.onNodeWithTag("cell_1_1").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("chemistry_challenge_popup").assertIsDisplayed()

    val selectedQuestion = bank.getById(stateHolder.value.pendingChallenge!!.questionId)!!
    assertEquals(3, selectedQuestion.targetNumber)
    composeTestRule.onNodeWithText(selectedQuestion.question).assertIsDisplayed()

    composeTestRule.onNodeWithTag("option_${selectedQuestion.correctAnswer}").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("challenge_unlock_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("chemistry_challenge_popup").assertDoesNotExist()
    assertFalse(stateHolder.value.cellAt(1, 1).isChemistryLocked)
    assertEquals(3, stateHolder.value.cellAt(1, 1).displayNumber)
    assertEquals(GameStatus.PLAYING, stateHolder.value.status)
  }

  @Test
  fun `chemistry difficulty grade scope and element theme persist independently`() =
    runBlocking {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val settingsRepo = SettingsRepository(context)

      settingsRepo.setSelectedPreset(DifficultyPreset.EXPERT)
      settingsRepo.setChemistryDifficulty(ChemistryDifficulty.HARD)
      settingsRepo.setChemistryGradeScope(ChemistryGradeScope.GRADE_9)
      settingsRepo.setElementTheme(ElementTheme.COPPER)

      val saved = settingsRepo.settingsFlow.first()
      assertEquals(DifficultyPreset.EXPERT, saved.selectedPreset)
      assertEquals(ChemistryDifficulty.HARD, saved.chemistryDifficulty)
      assertEquals(ChemistryGradeScope.GRADE_9, saved.chemistryGradeScope)
      assertEquals(ElementTheme.COPPER, saved.elementTheme)
      assertEquals(ChemistryGradeScope.THPT, ChemistryGradeScope.fromStorage("ALL_10_12"))
    }

  @Test
  fun `home screen dual difficulty buttons book guide icon and question difficulty screen work`() {
    var mapDiffClicked = false
    var questionDiffClicked = false
    var bookGuideClicked = false
    var howToPlayClicked = false
    var selectedDiff = ChemistryDifficulty.MIXED
    var selectedScope = ChemistryGradeScope.ALL_THCS_THPT
    var confirmPlayClicked = false

    val screenStep = mutableStateOf(0) // 0 = Home, 1 = QuestionDifficulty, 2 = MinesweeperGuide

    composeTestRule.setContent {
      MinesweeperTheme {
        when (screenStep.value) {
          0 ->
            HomeScreen(
              settings = UserSettings(),
              statistics = StatisticsSummary(),
              savedGamePreview = null,
              onPlayClick = {},
              onContinueClick = {},
              onSelectDifficultyClick = { mapDiffClicked = true },
              onSelectQuestionDifficultyClick = {
                questionDiffClicked = true
                screenStep.value = 1
              },
              onStatisticsClick = {},
              onSettingsClick = {},
              onMinesweeperGuideClick = {
                bookGuideClicked = true
                screenStep.value = 2
              },
              onHowToPlayClick = { howToPlayClicked = true },
            )
          1 ->
            QuestionDifficultyScreen(
              settings =
                UserSettings(
                  chemistryDifficulty = selectedDiff,
                  chemistryGradeScope = selectedScope,
                ),
              onBackClick = { screenStep.value = 0 },
              onSelectDifficulty = { selectedDiff = it },
              onSelectGradeScope = { selectedScope = it },
              onConfirmAndPlay = { confirmPlayClicked = true },
            )
          else -> HowToPlayScreen(initialTab = 0, onBackClick = { screenStep.value = 0 })
        }
      }
    }

    composeTestRule.onNodeWithTag("home_how_to_play_button").assertIsDisplayed().performClick()
    assertTrue(howToPlayClicked)

    composeTestRule.onNodeWithTag("home_book_guide_button").assertIsDisplayed().performClick()
    assertTrue(bookGuideClicked)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Hướng dẫn Dò mìn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("howto_back_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule
      .onNodeWithTag("home_difficulty_button")
      .performScrollTo()
      .assertIsDisplayed()
      .performClick()
    assertTrue(mapDiffClicked)

    composeTestRule
      .onNodeWithTag("home_question_difficulty_button")
      .performScrollTo()
      .assertIsDisplayed()
      .performClick()
    assertTrue(questionDiffClicked)

    composeTestRule.waitForIdle()
    composeTestRule
      .onNodeWithTag("question_diff_HARD")
      .performScrollTo()
      .assertIsDisplayed()
      .performClick()
    assertEquals(ChemistryDifficulty.HARD, selectedDiff)

    composeTestRule
      .onNodeWithTag("question_scope_THPT")
      .performScrollTo()
      .assertIsDisplayed()
      .performClick()
    assertEquals(ChemistryGradeScope.THPT, selectedScope)

    composeTestRule
      .onNodeWithTag("question_diff_play_button")
      .performScrollTo()
      .assertIsDisplayed()
      .performClick()
    assertTrue(confirmPlayClicked)
  }
}
