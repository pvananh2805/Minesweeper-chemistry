package com.example

import com.example.domain.engine.BoardSerializer
import com.example.domain.engine.MinesweeperEngine
import com.example.domain.model.DifficultyPreset
import com.example.domain.model.GameConfig
import com.example.domain.model.GameStatus
import com.example.domain.model.MoveOutcome
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MinesweeperEngineTest {

  private fun engine(seed: Int = 12345) = MinesweeperEngine(Random(seed))

  @Test
  fun `createNewGame initializes correct dimensions and mine count`() {
    val eng = engine()
    val beginner = eng.createNewGame(DifficultyPreset.BEGINNER.toConfig())
    assertEquals(9, beginner.width)
    assertEquals(9, beginner.height)
    assertEquals(81, beginner.cells.size)
    assertEquals(10, beginner.mineCount)
    assertEquals(GameStatus.READY, beginner.status)
    assertFalse(beginner.firstClickDone)

    val expert = eng.createNewGame(DifficultyPreset.EXPERT.toConfig())
    assertEquals(30, expert.width)
    assertEquals(16, expert.height)
    assertEquals(480, expert.cells.size)
    assertEquals(99, expert.mineCount)
  }

  @Test
  fun `first click is always safe and generates exact mine count`() {
    for (seed in 1..25) {
      val eng = engine(seed)
      val initial = eng.createNewGame(DifficultyPreset.INTERMEDIATE.toConfig())
      val afterFirst = eng.revealCell(initial, row = 8, col = 8)

      assertTrue(afterFirst.firstClickDone)
      assertEquals(GameStatus.PLAYING, afterFirst.status)
      assertFalse(afterFirst.cellAt(8, 8).isMine)
      assertTrue(afterFirst.cellAt(8, 8).isRevealed)
      assertEquals(40, afterFirst.cells.count { it.isMine })
    }
  }

  @Test
  fun `adjacent mine counts are calculated accurately`() {
    val eng = engine()
    // 4x4 board with mines at (0,0), (0,2), (2,1)
    val mines = setOf(0 to 0, 0 to 2, 2 to 1)
    val state =
      eng.createBoardWithMines(
        config = GameConfig(DifficultyPreset.CUSTOM, width = 4, height = 4, mineCount = 3),
        minePositions = mines,
      )

    // (1,1) touches all 3 mines
    assertEquals(3, state.cellAt(1, 1).adjacentMines)
    // (0,1) touches (0,0) and (0,2) -> 2
    assertEquals(2, state.cellAt(0, 1).adjacentMines)
    // (3,3) touches 0 mines
    assertEquals(0, state.cellAt(3, 3).adjacentMines)
  }

  @Test
  fun `flood fill opens contiguous zero region and numbered boundary`() {
    val eng = engine()
    // 5x5 board with a single mine in top-left corner (0,0)
    val state =
      eng.createBoardWithMines(
        config = GameConfig(DifficultyPreset.CUSTOM, width = 5, height = 5, mineCount = 1),
        minePositions = setOf(0 to 0),
      )

    val revealed = eng.revealCell(state, row = 4, col = 4)
    assertEquals(GameStatus.WON, revealed.status)
    assertEquals(24, revealed.revealedSafeCellsCount)
    assertFalse(revealed.cellAt(0, 0).isRevealed)
    assertTrue(revealed.cellAt(0, 0).isFlagged) // Auto-flagged on victory
  }

  @Test
  fun `flagging toggles flag and prevents revealing flagged cell`() {
    val eng = engine()
    val state =
      eng.createBoardWithMines(
        config = GameConfig(DifficultyPreset.CUSTOM, width = 5, height = 5, mineCount = 2),
        minePositions = setOf(0 to 0, 4 to 4),
      )

    val flagged = eng.toggleFlag(state, row = 0, col = 0)
    assertTrue(flagged.cellAt(0, 0).isFlagged)
    assertEquals(1, flagged.remainingMines)
    assertEquals(MoveOutcome.FLAG_PLACED, flagged.lastOutcome)

    val blocked = eng.revealCell(flagged, row = 0, col = 0)
    assertFalse(blocked.cellAt(0, 0).isRevealed)
    assertEquals(MoveOutcome.BLOCKED_BY_FLAG, blocked.lastOutcome)

    val unflagged = eng.toggleFlag(blocked, row = 0, col = 0)
    assertFalse(unflagged.cellAt(0, 0).isFlagged)
    assertEquals(2, unflagged.remainingMines)
    assertEquals(MoveOutcome.FLAG_REMOVED, unflagged.lastOutcome)
  }

  @Test
  fun `hitting a mine triggers loss and reveals all mines and wrong flags`() {
    val eng = engine()
    val state =
      eng.createBoardWithMines(
        config = GameConfig(DifficultyPreset.CUSTOM, width = 4, height = 4, mineCount = 2),
        minePositions = setOf(0 to 0, 3 to 3),
      )

    val withWrongFlag = eng.toggleFlag(state, row = 1, col = 1)
    val lost = eng.revealCell(withWrongFlag, row = 0, col = 0)

    assertEquals(GameStatus.LOST, lost.status)
    assertEquals(MoveOutcome.EXPLODED, lost.lastOutcome)
    assertTrue(lost.cellAt(0, 0).isExploded)
    assertTrue(lost.cellAt(0, 0).isRevealed)
    assertTrue(lost.cellAt(3, 3).isRevealed)
    assertTrue(lost.cellAt(1, 1).isWrongFlag)
    assertTrue(lost.canUndo)
  }

  @Test
  fun `chording opens neighbors when matching flags placed`() {
    val eng = engine()
    val state =
      eng.createBoardWithMines(
        config = GameConfig(DifficultyPreset.CUSTOM, width = 5, height = 5, mineCount = 1),
        minePositions = setOf(0 to 0),
      )

    val openCenter = eng.revealCell(state, row = 1, col = 1)
    assertEquals(1, openCenter.cellAt(1, 1).adjacentMines)

    val flaggedMine = eng.toggleFlag(openCenter, row = 0, col = 0)
    val chorded = eng.chordCell(flaggedMine, row = 1, col = 1)

    assertEquals(GameStatus.WON, chorded.status)
    assertEquals(24, chorded.revealedSafeCellsCount)
  }

  @Test
  fun `undo restores board state before mine explosion`() {
    val eng = engine()
    val state =
      eng.createBoardWithMines(
        config = GameConfig(DifficultyPreset.CUSTOM, width = 4, height = 4, mineCount = 1),
        minePositions = setOf(0 to 0),
      )

    val lost = eng.revealCell(state, row = 0, col = 0)
    assertEquals(GameStatus.LOST, lost.status)

    val undone = eng.undoLastMove(lost)
    assertEquals(GameStatus.PLAYING, undone.status)
    assertFalse(undone.cellAt(0, 0).isRevealed)
    assertFalse(undone.cellAt(0, 0).isExploded)
    assertEquals(1, undone.undoUsedCount)
  }

  @Test
  fun `timer only increments while playing and after first click`() {
    val eng = engine()
    val ready = eng.createNewGame(DifficultyPreset.BEGINNER.toConfig())
    assertEquals(0, eng.tickTimer(ready).elapsedSeconds)

    val playing = eng.revealCell(ready, 4, 4)
    val ticked = eng.tickTimer(playing)
    assertEquals(1, ticked.elapsedSeconds)

    val paused = eng.pauseGame(ticked)
    assertEquals(GameStatus.PAUSED, paused.status)
    assertEquals(1, eng.tickTimer(paused).elapsedSeconds)
  }

  @Test
  fun `BoardSerializer preserves full board state losslessly`() {
    val eng = engine()
    val initial =
      eng.createBoardWithMines(
        config = GameConfig(DifficultyPreset.INTERMEDIATE, width = 16, height = 16, mineCount = 40),
        minePositions = (0 until 40).map { (it / 16) to (it % 16) }.toSet(),
      )
    val modified =
      eng.toggleFlag(initial, 0, 0)
        .let { eng.revealCell(it, 10, 10) }
        .copy(elapsedSeconds = 87)

    val encoded = BoardSerializer.serialize(modified)
    val restored = BoardSerializer.deserialize(encoded)

    assertNotNull(restored)
    requireNotNull(restored)
    assertEquals(modified.width, restored.width)
    assertEquals(modified.height, restored.height)
    assertEquals(modified.mineCount, restored.mineCount)
    assertEquals(modified.elapsedSeconds, restored.elapsedSeconds)
    assertEquals(modified.status, restored.status)
    assertEquals(
      modified.cells.map { it.copy(revealDelayOrder = 0) },
      restored.cells,
    )
  }
}
