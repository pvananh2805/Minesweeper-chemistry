package com.example.domain.model

enum class GameStatus {
  READY,
  PLAYING,
  PAUSED,
  WON,
  LOST,
}

enum class MoveOutcome {
  NONE,
  REVEAL_NUMBER,
  FLOOD_FILL,
  FLAG_PLACED,
  FLAG_REMOVED,
  CHORD_SUCCESS,
  EXPLODED,
  TIME_UP,
  VICTORY,
  BLOCKED_BY_FLAG,
  CHALLENGE_STARTED,
  ANSWER_CORRECT,
  ANSWER_WRONG,
  NO_OP,
}

data class GameState(
  val config: GameConfig,
  val cells: List<CellState>,
  val gameMode: GameMode = GameMode.CLASSIC_CHEMISTRY,
  val status: GameStatus = GameStatus.READY,
  val elapsedSeconds: Int = 0,
  val timeLimitSeconds: Int = 0,
  val remainingTimeSeconds: Int = 0,
  val score: Int = 0,
  val firstClickDone: Boolean = false,
  val undoSnapshot: UndoSnapshot? = null,
  val undoUsedCount: Int = 0,
  val lastOutcome: MoveOutcome = MoveOutcome.NONE,
  val lastActionId: Long = 0L,
  val pendingChallenge: ActiveChemistryChallenge? = null,
  val usedQuestionIds: Set<String> = emptySet(),
  val lastQuestionId: String? = null,
  val questionsAnsweredCount: Int = 0,
  val questionsCorrectCount: Int = 0,
  val chemStreak: Int = 0,
  val dailyDateKey: String = "",
) {
  val width: Int
    get() = config.width

  val height: Int
    get() = config.height

  val mineCount: Int
    get() = config.mineCount

  val flaggedCount: Int
    get() = cells.count { it.isFlagged }

  val remainingMines: Int
    get() = mineCount - flaggedCount

  val revealedSafeCellsCount: Int
    get() = cells.count { it.isRevealed && !it.isMine }

  val totalSafeCellsCount: Int
    get() = config.totalCells - mineCount

  val correctlyFlaggedMinesCount: Int
    get() =
      if (status == GameStatus.WON) {
        mineCount
      } else {
        cells.count { it.isMine && it.isFlagged }
      }

  val isTimeAttack: Boolean
    get() = gameMode == GameMode.TIME_ATTACK && timeLimitSeconds > 0

  val timedOut: Boolean
    get() = isTimeAttack && status == GameStatus.LOST && remainingTimeSeconds <= 0

  val canUndo: Boolean
    get() =
      undoSnapshot != null &&
        pendingChallenge == null &&
        gameMode != GameMode.TIME_ATTACK &&
        gameMode != GameMode.DAILY_CHALLENGE &&
        (status == GameStatus.PLAYING || status == GameStatus.LOST)

  fun cellAt(row: Int, col: Int): CellState = cells[row * width + col]
}

data class UndoSnapshot(
  val cells: List<CellState>,
  val status: GameStatus,
  val firstClickDone: Boolean,
)
