package com.example.domain.engine

import com.example.domain.model.ActiveChemistryChallenge
import com.example.domain.model.CellState
import com.example.domain.model.ChallengePhase
import com.example.domain.model.ChemistryDifficulty
import com.example.domain.model.DifficultyPreset
import com.example.domain.model.GameConfig
import com.example.domain.model.GameMode
import com.example.domain.model.GameState
import com.example.domain.model.GameStatus
import com.example.domain.model.MoveOutcome
import com.example.domain.model.UndoSnapshot
import kotlin.random.Random

class MinesweeperEngine(private val random: Random = Random.Default) {

  fun createNewGame(
    config: GameConfig,
    gameMode: GameMode = GameMode.CLASSIC_CHEMISTRY,
    dailyDateKey: String = "",
  ): GameState {
    val validConfig = config.validated()
    val timeLimit = if (gameMode == GameMode.TIME_ATTACK) timeLimitForConfig(validConfig) else 0
    val cells =
      List(validConfig.totalCells) { index ->
        val row = index / validConfig.width
        val col = index % validConfig.width
        CellState(row = row, col = col)
      }
    return GameState(
      config = validConfig,
      cells = cells,
      gameMode = gameMode,
      status = GameStatus.READY,
      elapsedSeconds = 0,
      timeLimitSeconds = timeLimit,
      remainingTimeSeconds = timeLimit,
      score = 0,
      firstClickDone = false,
      undoSnapshot = null,
      undoUsedCount = 0,
      lastOutcome = MoveOutcome.NONE,
      lastActionId = 0L,
      pendingChallenge = null,
      usedQuestionIds = emptySet(),
      lastQuestionId = null,
      questionsAnsweredCount = 0,
      questionsCorrectCount = 0,
      chemStreak = 0,
      dailyDateKey = dailyDateKey,
    )
  }

  /**
   * Builds a pre-populated board with fixed mine positions (useful for deterministic testing).
   */
  fun createBoardWithMines(
    config: GameConfig,
    minePositions: Set<Pair<Int, Int>>,
    firstClickDone: Boolean = true,
    gameMode: GameMode = GameMode.CLASSIC_CHEMISTRY,
    timeLimitSeconds: Int = 0,
  ): GameState {
    val validConfig = config.copy(mineCount = minePositions.size).validated()
    val rawCells =
      MutableList(validConfig.totalCells) { index ->
        val row = index / validConfig.width
        val col = index % validConfig.width
        CellState(row = row, col = col, isMine = (row to col) in minePositions)
      }
    val counted = recalculateAdjacency(rawCells, validConfig.width, validConfig.height)
    return GameState(
      config = validConfig,
      cells = counted,
      gameMode = gameMode,
      status = if (firstClickDone) GameStatus.PLAYING else GameStatus.READY,
      timeLimitSeconds = timeLimitSeconds,
      remainingTimeSeconds = timeLimitSeconds,
      firstClickDone = firstClickDone,
    )
  }

  /**
   * Starts a reverse-lookup Chemistry challenge for a numbered cell (1..8):
   * works both on an already-opened Chemistry-locked boundary cell (`isRevealed && isChemistryLocked`)
   * and on an untouched safe numbered cell (`!isRevealed && adjacentMines > 0`).
   */
  fun beginCellChallenge(
    state: GameState,
    row: Int,
    col: Int,
    questionId: String,
  ): GameState {
    if (!isInBounds(state.width, state.height, row, col)) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }
    if (state.status != GameStatus.READY && state.status != GameStatus.PLAYING) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }
    if (state.pendingChallenge != null) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }

    val idx = indexOf(state.width, row, col)
    val target = state.cells[idx]
    if (target.isFlagged) {
      return state.copy(
        lastOutcome = MoveOutcome.BLOCKED_BY_FLAG,
        lastActionId = state.lastActionId + 1,
      )
    }
    if (target.isPending) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }
    if (target.isRevealed && (!target.isChemistryLocked || target.adjacentMines == 0 || target.isMine)) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }

    val preparedState =
      if (!state.firstClickDone) {
        placeMinesSafely(state, safeRow = row, safeCol = col)
      } else {
        state
      }

    val updatedCell = preparedState.cells[idx]
    if (updatedCell.isMine) {
      val snapshot =
        if (state.firstClickDone) {
          UndoSnapshot(
            cells = preparedState.cells,
            status = preparedState.status,
            firstClickDone = preparedState.firstClickDone,
          )
        } else {
          null
        }
      return triggerLoss(
        state = preparedState,
        explodedIndices = setOf(idx),
        undoSnapshot = snapshot,
      )
    }

    if (updatedCell.adjacentMines <= 0) {
      return revealCell(preparedState, row, col, lockNumberedCells = true)
    }

    val mutableCells = preparedState.cells.toMutableList()
    mutableCells[idx] =
      updatedCell.copy(
        isRevealed = true,
        isChemistryLocked = true,
        isPending = true,
      )

    val challenge =
      ActiveChemistryChallenge(
        row = row,
        col = col,
        questionNumber = preparedState.questionsAnsweredCount + 1,
        questionId = questionId,
        targetNumber = updatedCell.adjacentMines,
        phase = ChallengePhase.QUESTION,
      )

    return preparedState.copy(
      cells = mutableCells,
      status = GameStatus.PLAYING,
      pendingChallenge = challenge,
      usedQuestionIds = preparedState.usedQuestionIds + questionId,
      lastQuestionId = questionId,
      lastOutcome = MoveOutcome.CHALLENGE_STARTED,
      lastActionId = preparedState.lastActionId + 1,
    )
  }

  /**
   * Records the player's answer to the current Chemistry question.
   * Answering right or wrong does NOT alter mine locations.
   */
  fun submitChallengeAnswer(
    state: GameState,
    selectedOption: String,
    correctAnswer: String,
  ): GameState {
    val ch = state.pendingChallenge ?: return state.copy(lastOutcome = MoveOutcome.NO_OP)
    if (ch.phase != ChallengePhase.QUESTION || ch.selectedOption != null) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }

    val isCorrect = selectedOption == correctAnswer
    val updatedChallenge =
      ch.copy(
        selectedOption = selectedOption,
        isAnswerCorrect = isCorrect,
        answerRecorded = true,
      )

    return state.copy(
      pendingChallenge = updatedChallenge,
      chemStreak = if (isCorrect) state.chemStreak else 0,
      lastOutcome = if (isCorrect) MoveOutcome.ANSWER_CORRECT else MoveOutcome.ANSWER_WRONG,
      lastActionId = state.lastActionId + 1,
    )
  }

  /**
   * Unlocks the numbered cell after the player answered the reverse-lookup Chemistry question correctly,
   * awarding points + Time Attack bonus seconds and checking for victory.
   */
  fun completeSolvedChallenge(
    state: GameState,
    difficulty: ChemistryDifficulty = ChemistryDifficulty.NORMAL,
  ): GameState {
    val ch = state.pendingChallenge ?: return state.copy(lastOutcome = MoveOutcome.NO_OP)
    if (ch.isAnswerCorrect != true) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }

    val idx = indexOf(state.width, ch.row, ch.col)
    val cell = state.cells[idx]
    val mutableCells = state.cells.toMutableList()
    mutableCells[idx] =
      cell.copy(
        isPending = false,
        isRevealed = true,
        isChemistryLocked = false,
        predictedNumber = null,
        revealDelayOrder = 0,
      )

    val newStreak = state.chemStreak + 1
    val earnedPoints = difficulty.basePoints + (newStreak.coerceAtMost(6) - 1) * 5
    val bonusTime = if (state.isTimeAttack) 5 else 0
    val nextRemainingTime =
      if (state.isTimeAttack) {
        (state.remainingTimeSeconds + bonusTime).coerceAtMost(state.timeLimitSeconds + 180)
      } else {
        state.remainingTimeSeconds
      }

    return finalizeReveal(
      state =
        state.copy(
          pendingChallenge = null,
          questionsAnsweredCount = state.questionsAnsweredCount + 1,
          questionsCorrectCount = state.questionsCorrectCount + 1,
          chemStreak = newStreak,
          score = state.score + earnedPoints,
          remainingTimeSeconds = nextRemainingTime,
        ),
      updatedCells = mutableCells,
      undoSnapshot = state.undoSnapshot,
      defaultOutcome = MoveOutcome.REVEAL_NUMBER,
    )
  }

  /**
   * Replaces the failed question on the currently pending cell with a fresh question for the same
   * target number so the player can try again immediately.
   */
  fun retryChallengeWithQuestion(state: GameState, newQuestionId: String): GameState {
    val ch = state.pendingChallenge ?: return state.copy(lastOutcome = MoveOutcome.NO_OP)
    val updatedChallenge =
      ch.copy(
        questionNumber = ch.questionNumber + 1,
        questionId = newQuestionId,
        phase = ChallengePhase.QUESTION,
        selectedOption = null,
        isAnswerCorrect = null,
        answerRecorded = false,
      )
    return state.copy(
      pendingChallenge = updatedChallenge,
      usedQuestionIds = state.usedQuestionIds + newQuestionId,
      lastQuestionId = newQuestionId,
      questionsAnsweredCount = state.questionsAnsweredCount + 1,
      lastOutcome = MoveOutcome.CHALLENGE_STARTED,
      lastActionId = state.lastActionId + 1,
    )
  }

  fun proceedToNumberSelection(state: GameState): GameState {
    val ch = state.pendingChallenge ?: return state
    if (ch.phase != ChallengePhase.QUESTION || ch.selectedOption == null) {
      return state
    }
    return state.copy(pendingChallenge = ch.copy(phase = ChallengePhase.NUMBER_SELECT))
  }

  fun commitPredictedNumber(state: GameState, chosenNumber: Int): GameState {
    val ch = state.pendingChallenge ?: return state.copy(lastOutcome = MoveOutcome.NO_OP)
    if (ch.phase != ChallengePhase.NUMBER_SELECT) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }

    val idx = indexOf(state.width, ch.row, ch.col)
    val cell = state.cells[idx]
    val mutableCells = state.cells.toMutableList()
    mutableCells[idx] =
      cell.copy(
        isPending = false,
        isRevealed = true,
        isChemistryLocked = false,
        predictedNumber = chosenNumber.coerceIn(1, 8),
        revealDelayOrder = 0,
      )

    return finalizeReveal(
      state =
        state.copy(
          pendingChallenge = null,
          questionsAnsweredCount = state.questionsAnsweredCount + 1,
        ),
      updatedCells = mutableCells,
      undoSnapshot = state.undoSnapshot,
      defaultOutcome = MoveOutcome.REVEAL_NUMBER,
    )
  }

  /**
   * Closes the active challenge popup and clears the Pending highlight while leaving
   * the cell's Chemistry-locked state intact so it can be tapped again later.
   */
  fun cancelCellChallenge(state: GameState): GameState {
    val ch = state.pendingChallenge ?: return state
    val idx = indexOf(state.width, ch.row, ch.col)
    val mutableCells = state.cells.toMutableList()
    if (idx in mutableCells.indices) {
      mutableCells[idx] = mutableCells[idx].copy(isPending = false)
    }
    return state.copy(
      cells = mutableCells,
      pendingChallenge = null,
      lastOutcome = MoveOutcome.NONE,
      lastActionId = state.lastActionId + 1,
    )
  }

  fun revealCell(
    state: GameState,
    row: Int,
    col: Int,
    lockNumberedCells: Boolean = false,
  ): GameState {
    if (!isInBounds(state.width, state.height, row, col)) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }
    if (state.status != GameStatus.READY && state.status != GameStatus.PLAYING) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }
    if (state.pendingChallenge != null) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }

    val idx = indexOf(state.width, row, col)
    val target = state.cells[idx]

    if (target.isFlagged) {
      return state.copy(
        lastOutcome = MoveOutcome.BLOCKED_BY_FLAG,
        lastActionId = state.lastActionId + 1,
      )
    }
    if (target.isRevealed) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }

    val preparedState =
      if (!state.firstClickDone) {
        placeMinesSafely(state, safeRow = row, safeCol = col)
      } else {
        state
      }

    val snapshot =
      if (state.firstClickDone) {
        UndoSnapshot(
          cells = preparedState.cells,
          status = preparedState.status,
          firstClickDone = preparedState.firstClickDone,
        )
      } else {
        null
      }

    val updatedCell = preparedState.cells[idx]
    if (updatedCell.isMine) {
      return triggerLoss(
        state = preparedState,
        explodedIndices = setOf(idx),
        undoSnapshot = snapshot,
      )
    }

    val mutableCells = preparedState.cells.toMutableList()
    val openedCount =
      if (updatedCell.adjacentMines == 0) {
        floodFill(
          cells = mutableCells,
          width = preparedState.width,
          height = preparedState.height,
          seeds = listOf(row to col),
          lockNumberedCells = lockNumberedCells,
        )
      } else {
        mutableCells[idx] =
          updatedCell.copy(
            isRevealed = true,
            isChemistryLocked = lockNumberedCells,
            revealDelayOrder = 0,
          )
        1
      }

    val baseOutcome =
      if (openedCount > 1 || updatedCell.adjacentMines == 0) {
        MoveOutcome.FLOOD_FILL
      } else {
        MoveOutcome.REVEAL_NUMBER
      }

    return finalizeReveal(
      state = preparedState.copy(score = preparedState.score + openedCount * 2),
      updatedCells = mutableCells,
      undoSnapshot = snapshot,
      defaultOutcome = baseOutcome,
    )
  }

  fun toggleFlag(state: GameState, row: Int, col: Int): GameState {
    if (!isInBounds(state.width, state.height, row, col)) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }
    if (state.status != GameStatus.READY && state.status != GameStatus.PLAYING) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }
    if (state.pendingChallenge != null) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }

    val idx = indexOf(state.width, row, col)
    val cell = state.cells[idx]
    if (cell.isRevealed || cell.isPending) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }

    val newFlagged = !cell.isFlagged
    val mutableCells = state.cells.toMutableList()
    mutableCells[idx] = cell.copy(isFlagged = newFlagged)

    return state.copy(
      cells = mutableCells,
      lastOutcome = if (newFlagged) MoveOutcome.FLAG_PLACED else MoveOutcome.FLAG_REMOVED,
      lastActionId = state.lastActionId + 1,
    )
  }

  fun chordCell(
    state: GameState,
    row: Int,
    col: Int,
    lockNumberedCells: Boolean = false,
  ): GameState {
    if (!isInBounds(state.width, state.height, row, col)) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }
    if (state.status != GameStatus.PLAYING || state.pendingChallenge != null) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }

    val idx = indexOf(state.width, row, col)
    val center = state.cells[idx]
    if (!center.isRevealed || center.isChemistryLocked || center.displayNumber <= 0) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }

    val neighbors = neighborsOf(state.width, state.height, row, col)
    val flaggedNeighbors = neighbors.count { (r, c) -> state.cells[indexOf(state.width, r, c)].isFlagged }
    if (flaggedNeighbors != center.displayNumber) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }

    val toOpen =
      neighbors.filter { (r, c) ->
        val nCell = state.cells[indexOf(state.width, r, c)]
        !nCell.isRevealed && !nCell.isFlagged
      }

    if (toOpen.isEmpty()) {
      return state.copy(lastOutcome = MoveOutcome.NO_OP)
    }

    val snapshot =
      UndoSnapshot(
        cells = state.cells,
        status = state.status,
        firstClickDone = state.firstClickDone,
      )

    val mineHits =
      toOpen
        .map { (r, c) -> indexOf(state.width, r, c) }
        .filter { state.cells[it].isMine }
        .toSet()

    if (mineHits.isNotEmpty()) {
      return triggerLoss(
        state = state,
        explodedIndices = mineHits,
        undoSnapshot = snapshot,
      )
    }

    val mutableCells = state.cells.toMutableList()
    val zeroSeeds = mutableListOf<Pair<Int, Int>>()
    var opened = 0
    for ((r, c) in toOpen) {
      val nIdx = indexOf(state.width, r, c)
      val nCell = mutableCells[nIdx]
      if (!nCell.isRevealed && !nCell.isFlagged) {
        if (nCell.adjacentMines == 0) {
          zeroSeeds.add(r to c)
        } else {
          mutableCells[nIdx] =
            nCell.copy(
              isRevealed = true,
              isChemistryLocked = lockNumberedCells,
              revealDelayOrder = 0,
            )
          opened++
        }
      }
    }

    if (zeroSeeds.isNotEmpty()) {
      opened +=
        floodFill(
          cells = mutableCells,
          width = state.width,
          height = state.height,
          seeds = zeroSeeds,
          lockNumberedCells = lockNumberedCells,
        )
    }

    return finalizeReveal(
      state = state.copy(score = state.score + opened * 3),
      updatedCells = mutableCells,
      undoSnapshot = snapshot,
      defaultOutcome = MoveOutcome.CHORD_SUCCESS,
    )
  }

  fun undoLastMove(state: GameState): GameState {
    val snapshot = state.undoSnapshot ?: return state
    if (!state.canUndo) return state

    return state.copy(
      cells = snapshot.cells.map { it.copy(isPending = false) },
      status = GameStatus.PLAYING,
      firstClickDone = snapshot.firstClickDone,
      undoSnapshot = null,
      undoUsedCount = state.undoUsedCount + 1,
      pendingChallenge = null,
      lastOutcome = MoveOutcome.NONE,
      lastActionId = state.lastActionId + 1,
    )
  }

  fun pauseGame(state: GameState): GameState {
    if (state.status != GameStatus.PLAYING) return state
    return state.copy(status = GameStatus.PAUSED)
  }

  fun resumeGame(state: GameState): GameState {
    if (state.status != GameStatus.PAUSED) return state
    return state.copy(status = GameStatus.PLAYING)
  }

  fun tickTimer(state: GameState): GameState {
    if (state.status != GameStatus.PLAYING || !state.firstClickDone) return state
    val nextElapsed = (state.elapsedSeconds + 1).coerceAtMost(5999)
    if (state.isTimeAttack) {
      val nextRemaining = (state.remainingTimeSeconds - 1).coerceAtLeast(0)
      if (nextRemaining == 0) {
        return triggerTimeoutLoss(state.copy(elapsedSeconds = nextElapsed, remainingTimeSeconds = 0))
      }
      return state.copy(elapsedSeconds = nextElapsed, remainingTimeSeconds = nextRemaining)
    }
    return state.copy(elapsedSeconds = nextElapsed)
  }

  private fun placeMinesSafely(state: GameState, safeRow: Int, safeCol: Int): GameState {
    val width = state.width
    val height = state.height
    val total = state.config.totalCells
    val mineCount = state.mineCount

    val clickedIdx = indexOf(width, safeRow, safeCol)
    val safeZone = buildSet {
      add(clickedIdx)
      if (total - mineCount >= 9) {
        for ((nr, nc) in neighborsOf(width, height, safeRow, safeCol)) {
          add(indexOf(width, nr, nc))
        }
      }
    }

    val mineRandom =
      if (state.gameMode == GameMode.DAILY_CHALLENGE && state.dailyDateKey.isNotEmpty()) {
        Random("${state.dailyDateKey}_${width}_${height}_${mineCount}_${safeRow}_${safeCol}".hashCode())
      } else {
        random
      }

    val candidateIndices = (0 until total).filter { it !in safeZone }.toMutableList()
    candidateIndices.shuffle(mineRandom)
    val mineIndices = candidateIndices.take(mineCount).toSet()

    val rawCells =
      state.cells.mapIndexed { idx, cell ->
        cell.copy(isMine = idx in mineIndices)
      }
    val countedCells = recalculateAdjacency(rawCells, width, height)

    return state.copy(
      cells = countedCells,
      status = GameStatus.PLAYING,
      firstClickDone = true,
    )
  }

  private fun recalculateAdjacency(
    cells: List<CellState>,
    width: Int,
    height: Int,
  ): List<CellState> {
    return cells.mapIndexed { idx, cell ->
      if (cell.isMine) {
        cell.copy(adjacentMines = 0)
      } else {
        val row = idx / width
        val col = idx % width
        val count =
          neighborsOf(width, height, row, col).count { (nr, nc) ->
            cells[indexOf(width, nr, nc)].isMine
          }
        cell.copy(adjacentMines = count)
      }
    }
  }

  private fun floodFill(
    cells: MutableList<CellState>,
    width: Int,
    height: Int,
    seeds: List<Pair<Int, Int>>,
    lockNumberedCells: Boolean = false,
  ): Int {
    val queue = ArrayDeque<Pair<Int, Int>>()
    val visited = HashSet<Int>()
    var opened = 0

    for ((r, c) in seeds) {
      val idx = indexOf(width, r, c)
      val cell = cells[idx]
      if (!cell.isRevealed && !cell.isFlagged && !cell.isMine && visited.add(idx)) {
        val lock = lockNumberedCells && cell.adjacentMines > 0
        cells[idx] = cell.copy(isRevealed = true, isChemistryLocked = lock, revealDelayOrder = 0)
        opened++
        if (cell.adjacentMines == 0) {
          queue.add(idx to 0)
        }
      }
    }

    while (queue.isNotEmpty()) {
      val (currentIdx, depth) = queue.removeFirst()
      val row = currentIdx / width
      val col = currentIdx % width
      val nextDepth = (depth + 1).coerceAtMost(14)

      for ((nr, nc) in neighborsOf(width, height, row, col)) {
        val nIdx = indexOf(width, nr, nc)
        val nCell = cells[nIdx]
        if (!nCell.isRevealed && !nCell.isFlagged && !nCell.isMine && visited.add(nIdx)) {
          val lock = lockNumberedCells && nCell.adjacentMines > 0
          cells[nIdx] =
            nCell.copy(
              isRevealed = true,
              isChemistryLocked = lock,
              revealDelayOrder = nextDepth,
            )
          opened++
          if (nCell.adjacentMines == 0) {
            queue.add(nIdx to nextDepth)
          }
        }
      }
    }

    return opened
  }

  private fun finalizeReveal(
    state: GameState,
    updatedCells: List<CellState>,
    undoSnapshot: UndoSnapshot?,
    defaultOutcome: MoveOutcome,
  ): GameState {
    val won = updatedCells.all { it.isMine || (it.isRevealed && !it.isChemistryLocked) }

    return if (won) {
      val autoFlagged =
        updatedCells.map { cell ->
          if (cell.isMine && !cell.isFlagged) cell.copy(isFlagged = true) else cell
        }
      val timeBonus = if (state.isTimeAttack) state.remainingTimeSeconds * 2 else 0
      state.copy(
        cells = autoFlagged,
        status = GameStatus.WON,
        score = state.score + 100 + timeBonus,
        undoSnapshot = null,
        pendingChallenge = null,
        lastOutcome = MoveOutcome.VICTORY,
        lastActionId = state.lastActionId + 1,
      )
    } else {
      state.copy(
        cells = updatedCells,
        status = GameStatus.PLAYING,
        undoSnapshot = undoSnapshot,
        lastOutcome = defaultOutcome,
        lastActionId = state.lastActionId + 1,
      )
    }
  }

  private fun triggerLoss(
    state: GameState,
    explodedIndices: Set<Int>,
    undoSnapshot: UndoSnapshot?,
  ): GameState {
    val revealedBoard =
      state.cells.mapIndexed { idx, cell ->
        when {
          idx in explodedIndices -> cell.copy(isRevealed = true, isExploded = true, isPending = false)
          cell.isMine && !cell.isFlagged -> cell.copy(isRevealed = true, isPending = false)
          !cell.isMine && cell.isFlagged -> cell.copy(isWrongFlag = true, isPending = false)
          else -> cell.copy(isPending = false)
        }
      }
    return state.copy(
      cells = revealedBoard,
      status = GameStatus.LOST,
      undoSnapshot = undoSnapshot,
      pendingChallenge = null,
      lastOutcome = MoveOutcome.EXPLODED,
      lastActionId = state.lastActionId + 1,
    )
  }

  private fun triggerTimeoutLoss(state: GameState): GameState {
    val revealedBoard =
      state.cells.map { cell ->
        when {
          cell.isMine && !cell.isFlagged -> cell.copy(isRevealed = true, isPending = false)
          !cell.isMine && cell.isFlagged -> cell.copy(isWrongFlag = true, isPending = false)
          else -> cell.copy(isPending = false)
        }
      }
    return state.copy(
      cells = revealedBoard,
      status = GameStatus.LOST,
      undoSnapshot = null,
      pendingChallenge = null,
      lastOutcome = MoveOutcome.TIME_UP,
      lastActionId = state.lastActionId + 1,
    )
  }

  private fun isInBounds(width: Int, height: Int, row: Int, col: Int): Boolean =
    row in 0 until height && col in 0 until width

  private fun indexOf(width: Int, row: Int, col: Int): Int = row * width + col

  private fun neighborsOf(width: Int, height: Int, row: Int, col: Int): List<Pair<Int, Int>> {
    val result = ArrayList<Pair<Int, Int>>(8)
    for (dr in -1..1) {
      for (dc in -1..1) {
        if (dr == 0 && dc == 0) continue
        val nr = row + dr
        val nc = col + dc
        if (nr in 0 until height && nc in 0 until width) {
          result.add(nr to nc)
        }
      }
    }
    return result
  }

  companion object {
    fun timeLimitForConfig(config: GameConfig): Int =
      when (config.preset) {
        DifficultyPreset.BEGINNER -> 180
        DifficultyPreset.INTERMEDIATE -> 420
        DifficultyPreset.EXPERT -> 720
        DifficultyPreset.CUSTOM ->
          (config.totalCells * 1.4f + config.mineCount * 3f).toInt().coerceIn(90, 900)
      }
  }
}
