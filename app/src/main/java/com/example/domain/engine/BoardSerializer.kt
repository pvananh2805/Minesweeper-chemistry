package com.example.domain.engine

import com.example.domain.model.ActiveChemistryChallenge
import com.example.domain.model.CellState
import com.example.domain.model.ChallengePhase
import com.example.domain.model.DifficultyPreset
import com.example.domain.model.GameConfig
import com.example.domain.model.GameMode
import com.example.domain.model.GameState
import com.example.domain.model.GameStatus

/**
 * Pure-Kotlin lossless serializer for saving and restoring Minesweeper games including
 * GameMode, Time Attack countdown, Daily Challenge date key, score, streak, pending Chemistry
 * challenge state, predicted cell numbers, and used question history.
 */
object BoardSerializer {

  private const val VERSION_V1 = "MS1"
  private const val VERSION_V2 = "MS2"
  private const val VERSION_V3 = "MS3"
  private const val VERSION_V4 = "MS4"

  fun serialize(state: GameState): String {
    val pendingToken =
      state.pendingChallenge?.let { ch ->
        listOf(
            ch.row,
            ch.col,
            ch.questionNumber,
            ch.questionId,
            ch.phase.name,
            ch.selectedOption ?: "",
            when (ch.isAnswerCorrect) {
              true -> "1"
              false -> "0"
              null -> ""
            },
            if (ch.answerRecorded) "1" else "0",
            ch.targetNumber,
          )
          .joinToString(",")
      } ?: ""

    return listOf(
        VERSION_V4,
        state.config.preset.name,
        state.width.toString(),
        state.height.toString(),
        state.mineCount.toString(),
        state.status.name,
        state.elapsedSeconds.toString(),
        if (state.firstClickDone) "1" else "0",
        state.undoUsedCount.toString(),
        state.questionsAnsweredCount.toString(),
        state.lastQuestionId ?: "",
        state.usedQuestionIds.joinToString(","),
        pendingToken,
        encodeCellsV3(state.cells),
        state.gameMode.name,
        state.timeLimitSeconds.toString(),
        state.remainingTimeSeconds.toString(),
        state.score.toString(),
        state.questionsCorrectCount.toString(),
        state.chemStreak.toString(),
        state.dailyDateKey,
      )
      .joinToString(separator = "|")
  }

  fun deserialize(raw: String): GameState? {
    return runCatching {
        val parts = raw.split("|")
        when {
          parts.size == 10 && parts[0] == VERSION_V1 -> deserializeV1(parts)
          parts.size == 14 && parts[0] == VERSION_V2 -> deserializeV2OrV3(parts, isV3 = false)
          parts.size == 14 && parts[0] == VERSION_V3 -> deserializeV2OrV3(parts, isV3 = true)
          parts.size == 21 && parts[0] == VERSION_V4 -> deserializeV4(parts)
          else -> null
        }
      }
      .getOrNull()
  }

  private fun deserializeV1(parts: List<String>): GameState? {
    val preset =
      DifficultyPreset.entries.firstOrNull { it.name == parts[1] } ?: DifficultyPreset.CUSTOM
    val width = parts[2].toInt()
    val height = parts[3].toInt()
    val mineCount = parts[4].toInt()
    val status = GameStatus.entries.firstOrNull { it.name == parts[5] } ?: GameStatus.PAUSED
    val elapsedSeconds = parts[6].toInt()
    val firstClickDone = parts[7] == "1"
    val undoUsedCount = parts[8].toInt()
    val config = GameConfig(preset = preset, width = width, height = height, mineCount = mineCount).validated()
    val cells = decodeCellsV1(parts[9], config.width, config.height)
    if (cells.size != config.totalCells) return null
    return GameState(
      config = config,
      cells = cells,
      status = status,
      elapsedSeconds = elapsedSeconds,
      firstClickDone = firstClickDone,
      undoUsedCount = undoUsedCount,
    )
  }

  private fun deserializeV2OrV3(parts: List<String>, isV3: Boolean): GameState? {
    val preset =
      DifficultyPreset.entries.firstOrNull { it.name == parts[1] } ?: DifficultyPreset.CUSTOM
    val width = parts[2].toInt()
    val height = parts[3].toInt()
    val mineCount = parts[4].toInt()
    val status = GameStatus.entries.firstOrNull { it.name == parts[5] } ?: GameStatus.PAUSED
    val elapsedSeconds = parts[6].toInt()
    val firstClickDone = parts[7] == "1"
    val undoUsedCount = parts[8].toInt()
    val questionsAnsweredCount = parts[9].toInt()
    val lastQuestionId = parts[10].ifEmpty { null }
    val usedQuestionIds =
      if (parts[11].isEmpty()) emptySet() else parts[11].split(",").filter { it.isNotEmpty() }.toSet()

    val pendingChallenge = parsePendingChallenge(parts[12])
    val config =
      GameConfig(preset = preset, width = width, height = height, mineCount = mineCount).validated()
    val cells =
      if (isV3) decodeCellsV3(parts[13], config.width, config.height)
      else decodeCellsV2(parts[13], config.width, config.height)
    if (cells.size != config.totalCells) return null

    return GameState(
      config = config,
      cells = cells,
      status = status,
      elapsedSeconds = elapsedSeconds,
      firstClickDone = firstClickDone,
      undoSnapshot = null,
      undoUsedCount = undoUsedCount,
      pendingChallenge = pendingChallenge,
      usedQuestionIds = usedQuestionIds,
      lastQuestionId = lastQuestionId,
      questionsAnsweredCount = questionsAnsweredCount,
    )
  }

  private fun deserializeV4(parts: List<String>): GameState? {
    val base = deserializeV2OrV3(parts.subList(0, 14), isV3 = true) ?: return null
    val gameMode = GameMode.entries.firstOrNull { it.name == parts[14] } ?: GameMode.CLASSIC_CHEMISTRY
    val timeLimitSeconds = parts[15].toInt()
    val remainingTimeSeconds = parts[16].toInt()
    val score = parts[17].toInt()
    val questionsCorrectCount = parts[18].toInt()
    val chemStreak = parts[19].toInt()
    val dailyDateKey = parts[20]
    return base.copy(
      gameMode = gameMode,
      timeLimitSeconds = timeLimitSeconds,
      remainingTimeSeconds = remainingTimeSeconds,
      score = score,
      questionsCorrectCount = questionsCorrectCount,
      chemStreak = chemStreak,
      dailyDateKey = dailyDateKey,
    )
  }

  private fun parsePendingChallenge(token: String): ActiveChemistryChallenge? {
    if (token.isEmpty()) return null
    val cParts = token.split(",")
    if (cParts.size != 8 && cParts.size != 9) return null
    return ActiveChemistryChallenge(
      row = cParts[0].toInt(),
      col = cParts[1].toInt(),
      questionNumber = cParts[2].toInt(),
      questionId = cParts[3],
      phase = ChallengePhase.entries.firstOrNull { it.name == cParts[4] } ?: ChallengePhase.QUESTION,
      selectedOption = cParts[5].ifEmpty { null },
      isAnswerCorrect =
        when (cParts[6]) {
          "1" -> true
          "0" -> false
          else -> null
        },
      answerRecorded = cParts[7] == "1",
      targetNumber = if (cParts.size == 9) cParts[8].toInt() else 1,
    )
  }

  private fun encodeCellsV3(cells: List<CellState>): String {
    val sb = StringBuilder(cells.size * 4)
    for (cell in cells) {
      var flags = 0
      if (cell.isMine) flags = flags or 1
      if (cell.isRevealed) flags = flags or 2
      if (cell.isFlagged) flags = flags or 4
      if (cell.isExploded) flags = flags or 8
      if (cell.isWrongFlag) flags = flags or 16
      sb.append(flags.toString(32))
      sb.append(cell.adjacentMines.coerceIn(0, 8))
      val pred = (cell.predictedNumber ?: 0).coerceIn(0, 8)
      sb.append(pred.toString(16))
      var chemFlags = 0
      if (cell.isPending) chemFlags = chemFlags or 1
      if (cell.isChemistryLocked) chemFlags = chemFlags or 2
      sb.append(chemFlags.toString(16))
    }
    return sb.toString()
  }

  private fun decodeCellsV1(encoded: String, width: Int, height: Int): List<CellState> {
    val expectedLen = width * height * 2
    if (encoded.length != expectedLen) return emptyList()
    val cells = ArrayList<CellState>(width * height)
    for (index in 0 until width * height) {
      val flags = encoded[index * 2].digitToInt(32)
      val adj = encoded[index * 2 + 1].digitToInt(10)
      cells.add(
        CellState(
          row = index / width,
          col = index % width,
          isMine = (flags and 1) != 0,
          isRevealed = (flags and 2) != 0,
          isFlagged = (flags and 4) != 0,
          isExploded = (flags and 8) != 0,
          isWrongFlag = (flags and 16) != 0,
          adjacentMines = adj,
        )
      )
    }
    return cells
  }

  private fun decodeCellsV2(encoded: String, width: Int, height: Int): List<CellState> {
    val expectedLen = width * height * 3
    if (encoded.length != expectedLen) return emptyList()
    val cells = ArrayList<CellState>(width * height)
    for (index in 0 until width * height) {
      val flags = encoded[index * 3].digitToInt(32)
      val adj = encoded[index * 3 + 1].digitToInt(10)
      val extra = encoded[index * 3 + 2].digitToInt(32)
      val predRaw = extra and 15
      val isPending = (extra and 16) != 0
      cells.add(
        CellState(
          row = index / width,
          col = index % width,
          isMine = (flags and 1) != 0,
          isRevealed = (flags and 2) != 0,
          isFlagged = (flags and 4) != 0,
          isExploded = (flags and 8) != 0,
          isWrongFlag = (flags and 16) != 0,
          adjacentMines = adj,
          isPending = isPending,
          predictedNumber = if (predRaw in 1..8) predRaw else null,
        )
      )
    }
    return cells
  }

  private fun decodeCellsV3(encoded: String, width: Int, height: Int): List<CellState> {
    val expectedLen = width * height * 4
    if (encoded.length != expectedLen) return emptyList()
    val cells = ArrayList<CellState>(width * height)
    for (index in 0 until width * height) {
      val base = index * 4
      val flags = encoded[base].digitToInt(32)
      val adj = encoded[base + 1].digitToInt(10)
      val predRaw = encoded[base + 2].digitToInt(16)
      val chemFlags = encoded[base + 3].digitToInt(16)
      cells.add(
        CellState(
          row = index / width,
          col = index % width,
          isMine = (flags and 1) != 0,
          isRevealed = (flags and 2) != 0,
          isFlagged = (flags and 4) != 0,
          isExploded = (flags and 8) != 0,
          isWrongFlag = (flags and 16) != 0,
          adjacentMines = adj,
          isPending = (chemFlags and 1) != 0,
          isChemistryLocked = (chemFlags and 2) != 0,
          predictedNumber = if (predRaw in 1..8) predRaw else null,
        )
      )
    }
    return cells
  }
}
