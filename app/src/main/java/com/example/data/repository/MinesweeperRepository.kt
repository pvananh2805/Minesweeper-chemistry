package com.example.data.repository

import com.example.data.local.db.AchievementDao
import com.example.data.local.db.AchievementEntity
import com.example.data.local.db.ChemistryAttemptDao
import com.example.data.local.db.ChemistryAttemptEntity
import com.example.data.local.db.FavoriteQuestionDao
import com.example.data.local.db.FavoriteQuestionEntity
import com.example.data.local.db.GameHistoryDao
import com.example.data.local.db.GameHistoryEntity
import com.example.data.local.db.SavedGameDao
import com.example.data.local.db.SavedGameEntity
import com.example.domain.engine.BoardSerializer
import com.example.domain.model.AchievementDefinition
import com.example.domain.model.AchievementStatus
import com.example.domain.model.ChemistryQuestion
import com.example.domain.model.ChemistryQuestionType
import com.example.domain.model.DifficultyPreset
import com.example.domain.model.GameMode
import com.example.domain.model.GameState
import com.example.domain.model.GameStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

data class StatisticsSummary(
  val totalGames: Int = 0,
  val wins: Int = 0,
  val losses: Int = 0,
  val winRatePercent: Int = 0,
  val totalPlaySeconds: Long = 0L,
  val totalMinesFound: Int = 0,
  val bestBeginnerSeconds: Int? = null,
  val bestIntermediateSeconds: Int? = null,
  val bestExpertSeconds: Int? = null,
  val bestCustomSeconds: Int? = null,
  val currentWinStreak: Int = 0,
  val bestWinStreak: Int = 0,
  val highScore: Int = 0,
  val recentMatches: List<GameHistoryEntity> = emptyList(),
  val allMatches: List<GameHistoryEntity> = emptyList(),
  val leaderboardByMode: Map<GameMode, List<GameHistoryEntity>> = emptyMap(),
  val completedDailyDates: Set<String> = emptySet(),
  val bestDailyScoreByDate: Map<String, Int> = emptyMap(),
)

data class SavedGamePreview(
  val difficultyName: String,
  val elapsedSeconds: Int,
  val remainingMines: Int,
  val gameMode: GameMode = GameMode.CLASSIC_CHEMISTRY,
)

data class AccuracyBreakdown(
  val label: String,
  val total: Int,
  val correct: Int,
) {
  val wrong: Int
    get() = (total - correct).coerceAtLeast(0)

  val accuracyPercent: Int
    get() = if (total == 0) 0 else ((correct.toFloat() / total.toFloat()) * 100f).toInt()
}

data class ChemistryStatisticsSummary(
  val totalAnswered: Int = 0,
  val correctCount: Int = 0,
  val wrongCount: Int = 0,
  val accuracyPercent: Int = 0,
  val averageScoreOutOf10: Double = 0.0,
  val averageAnswerTimeSeconds: Double = 0.0,
  val totalPoints: Int = 0,
  val bestTopic: AccuracyBreakdown? = null,
  val weakestTopic: AccuracyBreakdown? = null,
  val byGrade: List<AccuracyBreakdown> = emptyList(),
  val byDifficulty: List<AccuracyBreakdown> = emptyList(),
  val byQuestionType: List<AccuracyBreakdown> = emptyList(),
  val byTopic: List<AccuracyBreakdown> = emptyList(),
  val frequentWrongTopics: List<AccuracyBreakdown> = emptyList(),
)

class MinesweeperRepository(
  private val historyDao: GameHistoryDao,
  private val savedGameDao: SavedGameDao,
  private val chemistryAttemptDao: ChemistryAttemptDao,
  private val favoriteQuestionDao: FavoriteQuestionDao,
  private val achievementDao: AchievementDao,
) {
  val statisticsFlow: Flow<StatisticsSummary> =
    historyDao.observeAllHistory().map { matches -> computeSummary(matches) }

  val savedGamePreviewFlow: Flow<SavedGamePreview?> =
    savedGameDao.observeSavedGame().map { entity ->
      entity?.let {
        SavedGamePreview(
          difficultyName = it.difficultyName,
          elapsedSeconds = it.elapsedSeconds,
          remainingMines = it.remainingMines,
          gameMode = GameMode.entries.firstOrNull { m -> m.name == it.gameMode }
            ?: GameMode.CLASSIC_CHEMISTRY,
        )
      }
    }

  val chemistryStatisticsFlow: Flow<ChemistryStatisticsSummary> =
    chemistryAttemptDao.observeAllAttempts().map { attempts -> computeChemistrySummary(attempts) }

  val favoriteIdsFlow: Flow<Set<String>> =
    favoriteQuestionDao.observeFavoriteIds().map { it.toSet() }

  val achievementsFlow: Flow<List<AchievementStatus>> =
    combine(
      historyDao.observeAllHistory(),
      chemistryAttemptDao.observeAllAttempts(),
      favoriteQuestionDao.observeFavoriteIds(),
      achievementDao.observeAchievements(),
    ) { matches, attempts, favorites, unlockedRows ->
      val unlockedMap = unlockedRows.associateBy { it.id }
      computeAchievementStatuses(
        matches = matches,
        attempts = attempts,
        favoriteCount = favorites.size,
        unlockedMap = unlockedMap,
      )
    }

  suspend fun recordFinishedMatch(state: GameState) {
    if (state.status != GameStatus.WON && state.status != GameStatus.LOST) return
    historyDao.insertMatch(
      GameHistoryEntity(
        difficultyName = state.config.preset.displayName,
        width = state.width,
        height = state.height,
        mineCount = state.mineCount,
        won = state.status == GameStatus.WON,
        durationSeconds = state.elapsedSeconds,
        minesFound = state.correctlyFlaggedMinesCount,
        gameMode = state.gameMode.name,
        score = state.score,
        questionsAnswered = state.questionsAnsweredCount,
        questionsCorrect = state.questionsCorrectCount,
        dailyDateKey = state.dailyDateKey,
      )
    )
    savedGameDao.clearSavedGame()
  }

  suspend fun recordChallengeMatch(
    won: Boolean,
    durationSeconds: Int,
    score: Int,
    questionsAnswered: Int,
    questionsCorrect: Int,
  ) {
    historyDao.insertMatch(
      GameHistoryEntity(
        difficultyName = "Challenge",
        width = 0,
        height = 0,
        mineCount = 0,
        won = won,
        durationSeconds = durationSeconds,
        minesFound = questionsCorrect,
        gameMode = GameMode.CHEMISTRY_CHALLENGE.name,
        score = score,
        questionsAnswered = questionsAnswered,
        questionsCorrect = questionsCorrect,
      )
    )
  }

  suspend fun recordChemistryAttempt(
    question: ChemistryQuestion,
    isCorrect: Boolean,
    answerTimeMs: Long,
    points: Int = if (isCorrect) 10 else 0,
  ) {
    chemistryAttemptDao.insertAttempt(
      ChemistryAttemptEntity(
        questionId = question.id,
        grade = question.grade,
        topic = question.topic,
        difficulty = question.difficulty,
        isCorrect = isCorrect,
        answerTimeMs = answerTimeMs.coerceIn(0L, 600_000L),
        questionType = question.questionType,
        points = points,
      )
    )
  }

  suspend fun toggleFavorite(questionId: String): Boolean {
    val exists = favoriteQuestionDao.isFavorite(questionId)
    return if (exists) {
      favoriteQuestionDao.deleteFavorite(questionId)
      false
    } else {
      favoriteQuestionDao.insertFavorite(FavoriteQuestionEntity(questionId = questionId))
      true
    }
  }

  suspend fun evaluateAndUnlockAchievements(maxChemStreak: Int = 0): AchievementDefinition? {
    val matches = historyDao.getAllHistoryOnce()
    val attempts = chemistryAttemptDao.getAllAttemptsOnce()
    val unlockedIds = achievementDao.getUnlockedIdsOnce().toMutableSet()

    val statuses =
      computeAchievementStatuses(
        matches = matches,
        attempts = attempts,
        favoriteCount = 0,
        unlockedMap = unlockedIds.associateWith { AchievementEntity(it) },
        maxChemStreakOverride = maxChemStreak,
      )

    var firstNew: AchievementDefinition? = null
    for (status in statuses) {
      if (status.currentProgress >= status.definition.targetCount && status.definition.id !in unlockedIds) {
        achievementDao.insertAchievement(AchievementEntity(id = status.definition.id))
        unlockedIds.add(status.definition.id)
        if (firstNew == null) {
          firstNew = status.definition
        }
      }
    }
    return firstNew
  }

  suspend fun saveActiveGame(state: GameState) {
    if (state.status == GameStatus.WON || state.status == GameStatus.LOST) {
      savedGameDao.clearSavedGame()
      return
    }
    if (!state.firstClickDone && state.flaggedCount == 0 && state.pendingChallenge == null) {
      return
    }
    val serialized = BoardSerializer.serialize(state)
    savedGameDao.upsertSavedGame(
      SavedGameEntity(
        id = SavedGameEntity.SINGLETON_ID,
        serializedState = serialized,
        difficultyName = state.config.preset.displayName,
        elapsedSeconds = state.elapsedSeconds,
        remainingMines = state.remainingMines,
        gameMode = state.gameMode.name,
      )
    )
  }

  suspend fun loadSavedGame(): GameState? {
    val entity = savedGameDao.getSavedGameOnce() ?: return null
    return BoardSerializer.deserialize(entity.serializedState)
  }

  suspend fun clearSavedGame() {
    savedGameDao.clearSavedGame()
  }

  suspend fun clearStatistics() {
    historyDao.clearAll()
    chemistryAttemptDao.clearAll()
  }

  private fun computeSummary(matches: List<GameHistoryEntity>): StatisticsSummary {
    if (matches.isEmpty()) return StatisticsSummary()
    val boardMatches = matches.filter { it.gameMode != GameMode.CHEMISTRY_CHALLENGE.name }
    val total = boardMatches.size
    val winsList = boardMatches.filter { it.won }
    val wins = winsList.size
    val losses = total - wins
    val winRate = if (total == 0) 0 else ((wins.toFloat() / total.toFloat()) * 100f).toInt()
    val totalTime = matches.sumOf { it.durationSeconds.toLong() }
    val minesFound = boardMatches.sumOf { it.minesFound }

    val bestBeginner =
      winsList
        .filter { it.difficultyName == DifficultyPreset.BEGINNER.displayName }
        .minOfOrNull { it.durationSeconds }
    val bestIntermediate =
      winsList
        .filter { it.difficultyName == DifficultyPreset.INTERMEDIATE.displayName }
        .minOfOrNull { it.durationSeconds }
    val bestExpert =
      winsList
        .filter { it.difficultyName == DifficultyPreset.EXPERT.displayName }
        .minOfOrNull { it.durationSeconds }
    val bestCustom =
      winsList
        .filter { it.difficultyName == DifficultyPreset.CUSTOM.displayName }
        .minOfOrNull { it.durationSeconds }

    var currentStreak = 0
    for (m in boardMatches) {
      if (m.won) currentStreak++ else break
    }
    var bestStreak = 0
    var running = 0
    for (m in boardMatches.asReversed()) {
      if (m.won) {
        running++
        if (running > bestStreak) bestStreak = running
      } else {
        running = 0
      }
    }

    val leaderboard =
      listOf(
          GameMode.CLASSIC_CHEMISTRY,
          GameMode.TIME_ATTACK,
          GameMode.CHEMISTRY_CHALLENGE,
          GameMode.DAILY_CHALLENGE,
        )
        .associateWith { mode ->
          matches
            .filter { it.gameMode == mode.name && (it.score > 0 || it.won) }
            .sortedWith(
              compareByDescending<GameHistoryEntity> { it.score }
                .thenBy { it.durationSeconds }
            )
            .take(5)
        }

    val dailyWins =
      matches.filter { it.gameMode == GameMode.DAILY_CHALLENGE.name && it.won && it.dailyDateKey.isNotEmpty() }
    val completedDaily = dailyWins.map { it.dailyDateKey }.toSet()
    val bestDailyByDate =
      matches
        .filter { it.gameMode == GameMode.DAILY_CHALLENGE.name && it.dailyDateKey.isNotEmpty() }
        .groupBy { it.dailyDateKey }
        .mapValues { (_, list) -> list.maxOfOrNull { it.score } ?: 0 }

    return StatisticsSummary(
      totalGames = total,
      wins = wins,
      losses = losses,
      winRatePercent = winRate,
      totalPlaySeconds = totalTime,
      totalMinesFound = minesFound,
      bestBeginnerSeconds = bestBeginner,
      bestIntermediateSeconds = bestIntermediate,
      bestExpertSeconds = bestExpert,
      bestCustomSeconds = bestCustom,
      currentWinStreak = currentStreak,
      bestWinStreak = bestStreak,
      highScore = matches.maxOfOrNull { it.score } ?: 0,
      recentMatches = boardMatches.take(15).reversed(),
      allMatches = matches.take(50),
      leaderboardByMode = leaderboard,
      completedDailyDates = completedDaily,
      bestDailyScoreByDate = bestDailyByDate,
    )
  }

  private fun computeChemistrySummary(
    attempts: List<ChemistryAttemptEntity>,
  ): ChemistryStatisticsSummary {
    if (attempts.isEmpty()) return ChemistryStatisticsSummary()

    val total = attempts.size
    val correct = attempts.count { it.isCorrect }
    val wrong = total - correct
    val accuracy = ((correct.toFloat() / total.toFloat()) * 100f).toInt()
    val avgScore10 = (correct.toDouble() / total.toDouble()) * 10.0
    val avgTimeSec = (attempts.sumOf { it.answerTimeMs }.toDouble() / total.toDouble()) / 1000.0
    val totalPoints = attempts.sumOf { it.points }

    val topicBreakdowns =
      attempts
        .groupBy { it.topic }
        .map { (topic, list) ->
          AccuracyBreakdown(
            label = topic,
            total = list.size,
            correct = list.count { it.isCorrect },
          )
        }
        .sortedByDescending { it.total }

    val bestTopic =
      topicBreakdowns.maxWithOrNull(compareBy<AccuracyBreakdown> { it.accuracyPercent }.thenBy { it.total })
    val weakestTopic =
      topicBreakdowns.minWithOrNull(compareBy<AccuracyBreakdown> { it.accuracyPercent }.thenByDescending { it.total })

    val frequentWrongTopics =
      topicBreakdowns
        .filter { it.wrong > 0 }
        .sortedWith(
          compareByDescending<AccuracyBreakdown> { it.wrong }
            .thenBy { it.accuracyPercent }
        )
        .take(5)

    val byGrade =
      listOf(8, 9, 10, 11, 12).map { grade ->
        val list = attempts.filter { it.grade == grade }
        AccuracyBreakdown(
          label = "Lớp $grade",
          total = list.size,
          correct = list.count { it.isCorrect },
        )
      }

    val byDifficulty =
      listOf("Easy", "Normal", "Hard", "Expert").map { diff ->
        val list = attempts.filter { it.difficulty.equals(diff, ignoreCase = true) }
        AccuracyBreakdown(
          label = diff,
          total = list.size,
          correct = list.count { it.isCorrect },
        )
      }

    val byQuestionType =
      ChemistryQuestionType.entries
        .filter { it != ChemistryQuestionType.ALL }
        .map { qType ->
          val list = attempts.filter { it.questionType.equals(qType.assetValue, ignoreCase = true) }
          AccuracyBreakdown(
            label = qType.displayName,
            total = list.size,
            correct = list.count { it.isCorrect },
          )
        }

    return ChemistryStatisticsSummary(
      totalAnswered = total,
      correctCount = correct,
      wrongCount = wrong,
      accuracyPercent = accuracy,
      averageScoreOutOf10 = avgScore10,
      averageAnswerTimeSeconds = avgTimeSec,
      totalPoints = totalPoints,
      bestTopic = bestTopic,
      weakestTopic = weakestTopic,
      byGrade = byGrade,
      byDifficulty = byDifficulty,
      byQuestionType = byQuestionType,
      byTopic = topicBreakdowns,
      frequentWrongTopics = frequentWrongTopics,
    )
  }

  private fun computeAchievementStatuses(
    matches: List<GameHistoryEntity>,
    attempts: List<ChemistryAttemptEntity>,
    favoriteCount: Int,
    unlockedMap: Map<String, AchievementEntity>,
    maxChemStreakOverride: Int = 0,
  ): List<AchievementStatus> {
    val wins = matches.count { it.won && it.gameMode != GameMode.CHEMISTRY_CHALLENGE.name }
    val correctChem = attempts.count { it.isCorrect }
    val timeAttackWins = matches.count { it.won && it.gameMode == GameMode.TIME_ATTACK.name }
    val dailyWins = matches.count { it.won && it.gameMode == GameMode.DAILY_CHALLENGE.name }
    val expertBoardWins =
      matches.count { it.won && it.difficultyName == DifficultyPreset.EXPERT.displayName }
    val thcsCorrect = attempts.count { it.isCorrect && it.grade in setOf(8, 9) }
    val thptCorrect = attempts.count { it.isCorrect && it.grade in setOf(10, 11, 12) }
    val fastCorrect = attempts.count { it.isCorrect && it.answerTimeMs <= 5000L }
    val highScore = matches.maxOfOrNull { it.score } ?: 0
    val bestChemStreak = computeMaxCorrectStreak(attempts).coerceAtLeast(maxChemStreakOverride)

    val progressMap =
      mapOf(
        "first_victory" to wins,
        "chem_novice_10" to correctChem,
        "chem_scholar_50" to correctChem,
        "chem_master_150" to correctChem,
        "streak_5" to bestChemStreak,
        "streak_10" to bestChemStreak,
        "time_attack_win" to timeAttackWins,
        "daily_champion" to dailyWins,
        "expert_sweeper" to expertBoardWins,
        "thcs_thpt_bridge" to (if (thcsCorrect >= 3 && thptCorrect >= 3) 6 else (thcsCorrect.coerceAtMost(3) + thptCorrect.coerceAtMost(3))),
        "speed_chemist" to fastCorrect,
        "high_score_500" to highScore,
      )

    return ALL_ACHIEVEMENTS.map { def ->
      val existing = unlockedMap[def.id]
      val progress = (progressMap[def.id] ?: 0).coerceAtMost(def.targetCount)
      val unlocked = existing != null || progress >= def.targetCount
      AchievementStatus(
        definition = def,
        currentProgress = if (unlocked) def.targetCount else progress,
        unlocked = unlocked,
        unlockedAt = existing?.unlockedAt,
      )
    }
  }

  private fun computeMaxCorrectStreak(attempts: List<ChemistryAttemptEntity>): Int {
    var best = 0
    var current = 0
    for (attempt in attempts.asReversed()) {
      if (attempt.isCorrect) {
        current++
        if (current > best) best = current
      } else {
        current = 0
      }
    }
    return best
  }

  companion object {
    val ALL_ACHIEVEMENTS =
      listOf(
        AchievementDefinition(
          id = "first_victory",
          title = "Khởi đầu an toàn",
          description = "Thắng ván Dò mìn Hóa học đầu tiên",
          badgeSymbol = "He",
          targetCount = 1,
        ),
        AchievementDefinition(
          id = "chem_novice_10",
          title = "Tập sự Phòng Lab",
          description = "Trả lời đúng 10 câu hỏi Hóa học",
          badgeSymbol = "Li",
          targetCount = 10,
        ),
        AchievementDefinition(
          id = "chem_scholar_50",
          title = "Nhà Hóa học Trẻ",
          description = "Trả lời đúng 50 câu hỏi Hóa học",
          badgeSymbol = "C",
          targetCount = 50,
        ),
        AchievementDefinition(
          id = "chem_master_150",
          title = "Giáo sư Nguyên tố",
          description = "Trả lời đúng 150 câu hỏi Hóa học",
          badgeSymbol = "Au",
          targetCount = 150,
        ),
        AchievementDefinition(
          id = "streak_5",
          title = "Phản ứng Dây chuyền",
          description = "Đạt chuỗi 5 câu Hóa học đúng liên tiếp",
          badgeSymbol = "Na",
          targetCount = 5,
        ),
        AchievementDefinition(
          id = "streak_10",
          title = "Xúc tác Bất bại",
          description = "Đạt chuỗi 10 câu Hóa học đúng liên tiếp",
          badgeSymbol = "Pt",
          targetCount = 10,
        ),
        AchievementDefinition(
          id = "time_attack_win",
          title = "Phản ứng Tức thời",
          description = "Hoàn thành 1 ván chế độ Time Attack",
          badgeSymbol = "Ne",
          targetCount = 1,
        ),
        AchievementDefinition(
          id = "daily_champion",
          title = "Kỹ sư Hằng ngày",
          description = "Hoàn thành 1 thử thách Daily Challenge",
          badgeSymbol = "Cu",
          targetCount = 1,
        ),
        AchievementDefinition(
          id = "expert_sweeper",
          title = "Chuyên gia Bãi mìn",
          description = "Chiến thắng bàn cờ Expert (30×16)",
          badgeSymbol = "Fe",
          targetCount = 1,
        ),
        AchievementDefinition(
          id = "thcs_thpt_bridge",
          title = "Liên thông THCS–THPT",
          description = "Giải đúng ít nhất 3 câu THCS & 3 câu THPT",
          badgeSymbol = "Si",
          targetCount = 6,
        ),
        AchievementDefinition(
          id = "speed_chemist",
          title = "Tốc độ Ánh sáng",
          description = "Giải đúng 5 câu hỏi dưới 5 giây",
          badgeSymbol = "Ag",
          targetCount = 5,
        ),
        AchievementDefinition(
          id = "high_score_500",
          title = "Đỉnh cao Bảng vàng",
          description = "Đạt ít nhất 500 điểm trong một ván",
          badgeSymbol = "U",
          targetCount = 500,
        ),
      )
  }
}
