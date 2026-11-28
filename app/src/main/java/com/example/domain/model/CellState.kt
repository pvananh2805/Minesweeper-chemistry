package com.example.domain.model

data class CellState(
  val row: Int,
  val col: Int,
  val isMine: Boolean = false,
  val isRevealed: Boolean = false,
  val isFlagged: Boolean = false,
  val adjacentMines: Int = 0,
  val isExploded: Boolean = false,
  val isWrongFlag: Boolean = false,
  val revealDelayOrder: Int = 0,
  val isPending: Boolean = false,
  val predictedNumber: Int? = null,
  val isChemistryLocked: Boolean = false,
) {
  val displayNumber: Int
    get() = predictedNumber ?: adjacentMines
}
