package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.chemistry.ChemistryQuestionBank
import com.example.data.local.prefs.SettingsRepository
import com.example.data.local.prefs.UserSettings
import com.example.data.repository.ChemistryStatisticsSummary
import com.example.data.repository.MinesweeperRepository
import com.example.data.repository.SavedGamePreview
import com.example.data.repository.StatisticsSummary
import com.example.domain.engine.MinesweeperEngine
import com.example.domain.model.AchievementDefinition
import com.example.domain.model.AchievementStatus
import com.example.domain.model.ChallengePhase
import com.example.domain.model.ChemistryChallengeSession
import com.example.domain.model.ChemistryDifficulty
import com.example.domain.model.ChemistryGradeScope
import com.example.domain.model.ChemistryQuestion
import com.example.domain.model.ChemistryQuestionType
import com.example.domain.model.DifficultyPreset
import com.example.domain.model.GameConfig
import com.example.domain.model.GameMode
import com.example.domain.model.GameState
import com.example.domain.model.GameStatus
import com.example.domain.model.MoveOutcome
import com.example.domain.model.PracticeSessionState
import com.example.feedback.HapticManager
import com.example.feedback.SoundManager
import com.example.ui.theme.ElementTheme
import com.example.ui.theme.ThemeMode
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MinesweeperViewModel(
  private val engine: MinesweeperEngine,
  private val questionBank: ChemistryQuestionBank,
  private val repository: MinesweeperRepository,
  private val settingsRepository: SettingsRepository,
  private val soundManager: SoundManager,
  private val hapticManager: HapticManager,
) : ViewModel() {

  val settings: StateFlow<UserSettings> =
    settingsRepository.settingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = UserSettings(),
    )

  val statistics: StateFlow<StatisticsSummary> =
    repository.statisticsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = StatisticsSummary(),
    )

  val chemistryStatistics: StateFlow<ChemistryStatisticsSummary> =
    repository.chemistryStatisticsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ChemistryStatisticsSummary(),
    )

  val savedGamePreview: StateFlow<SavedGamePreview?> =
    repository.savedGamePreviewFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = null,
    )

  val favoriteIds: StateFlow<Set<String>> =
    repository.favoriteIdsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = emptySet(),
    )

  val achievements: StateFlow<List<AchievementStatus>> =
    repository.achievementsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val _newlyUnlockedAchievement = MutableStateFlow<AchievementDefinition?>(null)
  val newlyUnlockedAchievement: StateFlow<AchievementDefinition?> =
    _newlyUnlockedAchievement.asStateFlow()

  private val _gameState = MutableStateFlow(engine.createNewGame(DifficultyPreset.BEGINNER.toConfig()))
  val gameState: StateFlow<GameState> = _gameState.asStateFlow()

  val activeQuestion: StateFlow<ChemistryQuestion?> =
    _gameState
      .map { state -> state.pendingChallenge?.let { questionBank.getById(it.questionId) } }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null,
      )

  private val _flagMode = MutableStateFlow(false)
  val flagMode: StateFlow<Boolean> = _flagMode.asStateFlow()

  private val _isNewBestTime = MutableStateFlow(false)
  val isNewBestTime: StateFlow<Boolean> = _isNewBestTime.asStateFlow()

  private val _challengeSession = MutableStateFlow(ChemistryChallengeSession())
  val challengeSession: StateFlow<ChemistryChallengeSession> = _challengeSession.asStateFlow()

  private val _practiceSession = MutableStateFlow(PracticeSessionState())
  val practiceSession: StateFlow<PracticeSessionState> = _practiceSession.asStateFlow()

  private var timerJob: Job? = null
  private var challengeTimerJob: Job? = null
  private var currentMatchRecorded = false
  private var questionPresentedAtMs: Long = 0L
  private var quizPresentedAtMs: Long = 0L

  val todayDateKey: String
    get() {
      val cal = Calendar.getInstance()
      return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

  init {
    viewModelScope.launch {
      val initialSettings = settingsRepository.settingsFlow.first()
      _flagMode.value = initialSettings.defaultFlagMode
    }
  }

  fun startNewGame(
    config: GameConfig = settings.value.currentGameConfig(),
    gameMode: GameMode = GameMode.CLASSIC_CHEMISTRY,
    dailyKey: String = "",
  ) {
    finalizePendingLossIfNeeded()
    val validConfig = config.validated()
    _gameState.value = engine.createNewGame(validConfig, gameMode = gameMode, dailyDateKey = dailyKey)
    _flagMode.value = settings.value.defaultFlagMode
    _isNewBestTime.value = false
    currentMatchRecorded = false
    questionPresentedAtMs = 0L
    stopTimer()
    viewModelScope.launch { repository.clearSavedGame() }
  }

  fun startTimeAttackGame(config: GameConfig = settings.value.currentGameConfig()) {
    startNewGame(config = config, gameMode = GameMode.TIME_ATTACK)
  }

  fun startDailyChallenge() {
    val key = todayDateKey
    val dayOfMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
    val dailyConfig =
      when (dayOfMonth % 3) {
        0 -> GameConfig(DifficultyPreset.CUSTOM, width = 10, height = 10, mineCount = 15)
        1 -> GameConfig(DifficultyPreset.BEGINNER, width = 9, height = 9, mineCount = 10)
        else -> GameConfig(DifficultyPreset.CUSTOM, width = 11, height = 11, mineCount = 18)
      }
    startNewGame(config = dailyConfig, gameMode = GameMode.DAILY_CHALLENGE, dailyKey = key)
  }

  fun resumeSavedGame(onLoaded: () -> Unit) {
    viewModelScope.launch {
      val restored = repository.loadSavedGame()
      if (restored != null) {
        val activeState =
          if (restored.status == GameStatus.PAUSED) {
            restored.copy(status = GameStatus.PLAYING)
          } else {
            restored
          }
        _gameState.value = activeState
        _flagMode.value = settings.value.defaultFlagMode
        _isNewBestTime.value = false
        currentMatchRecorded = false
        if (activeState.pendingChallenge != null) {
          questionPresentedAtMs = System.currentTimeMillis()
        }
        if (activeState.status == GameStatus.PLAYING && activeState.firstClickDone) {
          startTimer()
        } else {
          stopTimer()
        }
        onLoaded()
      } else {
        startNewGame()
        onLoaded()
      }
    }
  }

  fun onCellTap(row: Int, col: Int) {
    val current = _gameState.value
    if (current.status != GameStatus.READY && current.status != GameStatus.PLAYING) return
    if (current.pendingChallenge != null) return

    val cell = current.cellAt(row, col)
    if (cell.isPending) return

    if (_flagMode.value) {
      if (!cell.isRevealed) {
        applyStateTransition(engine.toggleFlag(current, row, col))
      } else if (!cell.isMine && cell.isChemistryLocked && cell.adjacentMines > 0) {
        startChemistryChallengeForCell(current, row, col, cell.adjacentMines)
      }
      return
    }

    if (!cell.isRevealed) {
      if (cell.isFlagged) {
        applyStateTransition(engine.beginCellChallenge(current, row, col, questionId = ""))
        return
      }

      if (!current.firstClickDone || cell.isMine || cell.adjacentMines == 0) {
        applyStateTransition(engine.revealCell(current, row, col, lockNumberedCells = true))
        return
      }

      startChemistryChallengeForCell(current, row, col, cell.adjacentMines)
      return
    }

    if (!cell.isMine && cell.adjacentMines > 0) {
      if (cell.isChemistryLocked) {
        startChemistryChallengeForCell(current, row, col, cell.adjacentMines)
      } else {
        applyStateTransition(engine.chordCell(current, row, col, lockNumberedCells = true))
      }
    }
  }

  fun onCellLongPress(row: Int, col: Int) {
    val current = _gameState.value
    if (current.status != GameStatus.READY && current.status != GameStatus.PLAYING) return
    if (current.pendingChallenge != null) return

    val cell = current.cellAt(row, col)
    if (cell.isPending) return

    if (!cell.isRevealed) {
      if (_flagMode.value) {
        if (!current.firstClickDone || cell.isMine || cell.adjacentMines == 0) {
          applyStateTransition(engine.revealCell(current, row, col, lockNumberedCells = true))
        } else {
          startChemistryChallengeForCell(current, row, col, cell.adjacentMines)
        }
      } else {
        applyStateTransition(engine.toggleFlag(current, row, col))
      }
    } else if (!cell.isMine && cell.isChemistryLocked && cell.adjacentMines > 0) {
      startChemistryChallengeForCell(current, row, col, cell.adjacentMines)
    }
  }

  private fun startChemistryChallengeForCell(
    current: GameState,
    row: Int,
    col: Int,
    targetNumber: Int,
  ) {
    val currentSettings = settings.value
    val nextQuestion =
      if (current.gameMode == GameMode.DAILY_CHALLENGE && current.dailyDateKey.isNotEmpty()) {
        questionBank.selectDailyQuestionForNumber(
          targetNumber = targetNumber,
          dateKey = current.dailyDateKey,
          gradeScope = currentSettings.chemistryGradeScope,
          usedIds = current.usedQuestionIds,
          lastQuestionId = current.lastQuestionId,
        )
      } else {
        questionBank.selectNextQuestionForNumber(
          targetNumber = targetNumber,
          difficulty = currentSettings.chemistryDifficulty,
          gradeScope = currentSettings.chemistryGradeScope,
          usedIds = current.usedQuestionIds,
          lastQuestionId = current.lastQuestionId,
        )
      } ?: return

    questionPresentedAtMs = System.currentTimeMillis()
    val next = engine.beginCellChallenge(current, row, col, nextQuestion.id)
    applyStateTransition(next)
  }

  fun submitChemistryAnswer(optionKey: String) {
    val current = _gameState.value
    val challenge = current.pendingChallenge ?: return
    if (challenge.phase != ChallengePhase.QUESTION || challenge.selectedOption != null) return

    val question = questionBank.getById(challenge.questionId) ?: return
    val next = engine.submitChallengeAnswer(current, optionKey, question.correctAnswer)
    if (next === current) return

    val elapsedMs =
      if (questionPresentedAtMs > 0L) {
        (System.currentTimeMillis() - questionPresentedAtMs).coerceAtLeast(300L)
      } else {
        3000L
      }

    if (!challenge.answerRecorded) {
      val isCorrect = optionKey == question.correctAnswer
      val points = if (isCorrect) settings.value.chemistryDifficulty.basePoints else 0
      viewModelScope.launch {
        repository.recordChemistryAttempt(
          question = question,
          isCorrect = isCorrect,
          answerTimeMs = elapsedMs,
          points = points,
        )
        checkAchievements(maxStreakOverride = next.chemStreak)
      }
    }

    applyStateTransition(next)
  }

  fun completeSolvedChallenge() {
    val current = _gameState.value
    val next = engine.completeSolvedChallenge(current, settings.value.chemistryDifficulty)
    if (next !== current) {
      applyStateTransition(next)
    }
  }

  fun retryChemistryChallenge() {
    val current = _gameState.value
    val challenge = current.pendingChallenge ?: return
    val currentSettings = settings.value
    val nextQuestion =
      questionBank.selectNextQuestionForNumber(
        targetNumber = challenge.targetNumber,
        difficulty = currentSettings.chemistryDifficulty,
        gradeScope = currentSettings.chemistryGradeScope,
        usedIds = current.usedQuestionIds,
        lastQuestionId = current.lastQuestionId,
      ) ?: return

    questionPresentedAtMs = System.currentTimeMillis()
    val next = engine.retryChallengeWithQuestion(current, nextQuestion.id)
    applyStateTransition(next)
  }

  fun proceedToNumberSelection() {
    val current = _gameState.value
    val next = engine.proceedToNumberSelection(current)
    if (next !== current) {
      _gameState.value = next
      viewModelScope.launch { repository.saveActiveGame(next) }
    }
  }

  fun selectPredictedNumber(number: Int) {
    val current = _gameState.value
    val challenge = current.pendingChallenge ?: return
    if (challenge.phase != ChallengePhase.NUMBER_SELECT) return

    val next = engine.commitPredictedNumber(current, number)
    applyStateTransition(next)
  }

  fun cancelActiveChallenge() {
    val current = _gameState.value
    if (current.pendingChallenge == null) return
    val next = engine.cancelCellChallenge(current)
    _gameState.value = next
    viewModelScope.launch { repository.saveActiveGame(next) }
  }

  // ---- CHEMISTRY CHALLENGE MODE (Continuous Escalating Streak) ----

  fun startChemistryChallenge() {
    challengeTimerJob?.cancel()
    val scope = settings.value.chemistryGradeScope
    val firstQuestion =
      questionBank.selectNextQuestion(
        difficulty = ChemistryDifficulty.EASY,
        gradeScope = scope,
        usedIds = emptySet(),
        lastQuestionId = null,
      )
    quizPresentedAtMs = System.currentTimeMillis()
    _challengeSession.value =
      ChemistryChallengeSession(
        isActive = true,
        currentQuestion = firstQuestion,
        questionIndex = 1,
        streak = 0,
        bestStreak = 0,
        score = 0,
        livesRemaining = 3,
        maxLives = 3,
        correctCount = 0,
        answeredCount = 0,
        elapsedSeconds = 0,
        currentTier = ChemistryDifficulty.EASY,
        selectedOption = null,
        isAnswerCorrect = null,
        lastPointsEarned = 0,
        isFinished = firstQuestion == null,
        usedQuestionIds = firstQuestion?.let { setOf(it.id) } ?: emptySet(),
      )
    soundManager.playForOutcome(MoveOutcome.CHALLENGE_STARTED, settings.value.soundEnabled)
    startChallengeTimer()
  }

  fun submitChemistryChallengeOption(optionKey: String) {
    val session = _challengeSession.value
    val q = session.currentQuestion ?: return
    if (session.selectedOption != null || session.isFinished) return

    val isCorrect = optionKey == q.correctAnswer
    val newStreak = if (isCorrect) session.streak + 1 else 0
    val newBestStreak = maxOf(session.bestStreak, newStreak)
    val pointsEarned =
      if (isCorrect) session.currentTier.basePoints + (newStreak.coerceAtMost(8) - 1) * 5 else 0
    val newLives = if (isCorrect) session.livesRemaining else (session.livesRemaining - 1).coerceAtLeast(0)
    val finished = newLives <= 0

    val updated =
      session.copy(
        selectedOption = optionKey,
        isAnswerCorrect = isCorrect,
        streak = newStreak,
        bestStreak = newBestStreak,
        score = session.score + pointsEarned,
        livesRemaining = newLives,
        correctCount = session.correctCount + if (isCorrect) 1 else 0,
        answeredCount = session.answeredCount + 1,
        lastPointsEarned = pointsEarned,
        isFinished = finished,
      )
    _challengeSession.value = updated

    val outcome =
      when {
        finished -> MoveOutcome.EXPLODED
        isCorrect -> MoveOutcome.ANSWER_CORRECT
        else -> MoveOutcome.ANSWER_WRONG
      }
    soundManager.playForOutcome(outcome, settings.value.soundEnabled)
    hapticManager.vibrateForOutcome(outcome, settings.value.vibrationEnabled)

    val elapsedMs =
      if (quizPresentedAtMs > 0L) (System.currentTimeMillis() - quizPresentedAtMs).coerceAtLeast(300L)
      else 3000L

    viewModelScope.launch {
      repository.recordChemistryAttempt(
        question = q,
        isCorrect = isCorrect,
        answerTimeMs = elapsedMs,
        points = pointsEarned,
      )
      if (finished) {
        challengeTimerJob?.cancel()
        repository.recordChallengeMatch(
          won = updated.correctCount >= 5,
          durationSeconds = updated.elapsedSeconds,
          score = updated.score,
          questionsAnswered = updated.answeredCount,
          questionsCorrect = updated.correctCount,
        )
      }
      checkAchievements(maxStreakOverride = newBestStreak)
    }
  }

  fun nextChemistryChallengeQuestion() {
    val session = _challengeSession.value
    if (session.isFinished) return
    val nextTier =
      when {
        session.streak >= 10 -> ChemistryDifficulty.EXPERT
        session.streak >= 6 -> ChemistryDifficulty.HARD
        session.streak >= 3 -> ChemistryDifficulty.NORMAL
        else -> ChemistryDifficulty.EASY
      }
    val nextQ =
      questionBank.selectNextQuestion(
        difficulty = nextTier,
        gradeScope = settings.value.chemistryGradeScope,
        usedIds = session.usedQuestionIds,
        lastQuestionId = session.currentQuestion?.id,
      )
    if (nextQ == null) {
      finishChemistryChallenge()
      return
    }
    quizPresentedAtMs = System.currentTimeMillis()
    _challengeSession.value =
      session.copy(
        currentQuestion = nextQ,
        questionIndex = session.questionIndex + 1,
        currentTier = nextTier,
        selectedOption = null,
        isAnswerCorrect = null,
        lastPointsEarned = 0,
        usedQuestionIds = session.usedQuestionIds + nextQ.id,
      )
  }

  fun finishChemistryChallenge() {
    challengeTimerJob?.cancel()
    val session = _challengeSession.value
    if (!session.isFinished && session.answeredCount > 0) {
      viewModelScope.launch {
        repository.recordChallengeMatch(
          won = session.correctCount >= 5,
          durationSeconds = session.elapsedSeconds,
          score = session.score,
          questionsAnswered = session.answeredCount,
          questionsCorrect = session.correctCount,
        )
        checkAchievements(maxStreakOverride = session.bestStreak)
      }
    }
    _challengeSession.value = session.copy(isFinished = true, isActive = false)
  }

  private fun startChallengeTimer() {
    challengeTimerJob?.cancel()
    challengeTimerJob =
      viewModelScope.launch {
        while (isActive) {
          delay(1000L)
          val curr = _challengeSession.value
          if (curr.isActive && !curr.isFinished) {
            _challengeSession.value = curr.copy(elapsedSeconds = curr.elapsedSeconds + 1)
          } else {
            break
          }
        }
      }
  }

  // ---- PRACTICE MODE (No Mines) ----

  fun startPracticeSession(
    gradeScope: ChemistryGradeScope = settings.value.chemistryGradeScope,
    difficulty: ChemistryDifficulty = settings.value.chemistryDifficulty,
    questionType: ChemistryQuestionType = ChemistryQuestionType.ALL,
    favoritesOnly: Boolean = false,
  ) {
    loadPracticeQuestion(
      PracticeSessionState(
        selectedGradeScope = gradeScope,
        selectedDifficulty = difficulty,
        selectedType = questionType,
        favoritesOnly = favoritesOnly,
      )
    )
  }

  fun updatePracticeFilters(
    gradeScope: ChemistryGradeScope = _practiceSession.value.selectedGradeScope,
    difficulty: ChemistryDifficulty = _practiceSession.value.selectedDifficulty,
    questionType: ChemistryQuestionType = _practiceSession.value.selectedType,
    favoritesOnly: Boolean = _practiceSession.value.favoritesOnly,
  ) {
    val curr = _practiceSession.value
    loadPracticeQuestion(
      curr.copy(
        selectedGradeScope = gradeScope,
        selectedDifficulty = difficulty,
        selectedType = questionType,
        favoritesOnly = favoritesOnly,
        selectedOption = null,
        isAnswerCorrect = null,
      )
    )
  }

  private fun loadPracticeQuestion(base: PracticeSessionState) {
    val favSet = if (base.favoritesOnly) favoriteIds.value else null
    val q =
      questionBank.selectNextQuestion(
        difficulty = base.selectedDifficulty,
        gradeScope = base.selectedGradeScope,
        usedIds = base.usedQuestionIds,
        lastQuestionId = base.currentQuestion?.id,
        questionType = base.selectedType,
        favoriteIds = favSet,
      )
    quizPresentedAtMs = System.currentTimeMillis()
    _practiceSession.value =
      base.copy(
        currentQuestion = q,
        selectedOption = null,
        isAnswerCorrect = null,
        noMatchingQuestions = q == null,
        usedQuestionIds = if (q != null) base.usedQuestionIds + q.id else base.usedQuestionIds,
      )
  }

  fun submitPracticeOption(optionKey: String) {
    val session = _practiceSession.value
    val q = session.currentQuestion ?: return
    if (session.selectedOption != null) return

    val isCorrect = optionKey == q.correctAnswer
    val newStreak = if (isCorrect) session.streak + 1 else 0
    _practiceSession.value =
      session.copy(
        selectedOption = optionKey,
        isAnswerCorrect = isCorrect,
        answeredCount = session.answeredCount + 1,
        correctCount = session.correctCount + if (isCorrect) 1 else 0,
        streak = newStreak,
      )

    val outcome = if (isCorrect) MoveOutcome.ANSWER_CORRECT else MoveOutcome.ANSWER_WRONG
    soundManager.playForOutcome(outcome, settings.value.soundEnabled)
    hapticManager.vibrateForOutcome(outcome, settings.value.vibrationEnabled)

    val elapsedMs =
      if (quizPresentedAtMs > 0L) (System.currentTimeMillis() - quizPresentedAtMs).coerceAtLeast(300L)
      else 3000L

    viewModelScope.launch {
      repository.recordChemistryAttempt(
        question = q,
        isCorrect = isCorrect,
        answerTimeMs = elapsedMs,
        points = if (isCorrect) 10 else 0,
      )
      checkAchievements(maxStreakOverride = newStreak)
    }
  }

  fun nextPracticeQuestion() {
    loadPracticeQuestion(_practiceSession.value)
  }

  // ---- FAVORITES & ACHIEVEMENTS ----

  fun toggleFavoriteQuestion(questionId: String) {
    viewModelScope.launch {
      repository.toggleFavorite(questionId)
    }
  }

  fun dismissAchievementBanner() {
    _newlyUnlockedAchievement.value = null
  }

  private suspend fun checkAchievements(maxStreakOverride: Int = 0) {
    val unlocked = repository.evaluateAndUnlockAchievements(maxStreakOverride)
    if (unlocked != null) {
      _newlyUnlockedAchievement.value = unlocked
    }
  }

  // ---- GAME CONTROLS & SETTINGS ----

  fun toggleFlagMode() {
    _flagMode.value = !_flagMode.value
  }

  fun undoLastMove() {
    val current = _gameState.value
    if (!current.canUndo) return
    val restored = engine.undoLastMove(current)
    _gameState.value = restored
    if (restored.status == GameStatus.PLAYING && restored.firstClickDone) {
      startTimer()
    }
    viewModelScope.launch { repository.saveActiveGame(restored) }
  }

  fun pauseGame() {
    val current = _gameState.value
    if (current.status == GameStatus.PLAYING) {
      val paused = engine.pauseGame(current)
      _gameState.value = paused
      stopTimer()
      viewModelScope.launch { repository.saveActiveGame(paused) }
    }
  }

  fun resumeGame() {
    val current = _gameState.value
    if (current.status == GameStatus.PAUSED) {
      val resumed = engine.resumeGame(current)
      _gameState.value = resumed
      if (resumed.pendingChallenge != null) {
        questionPresentedAtMs = System.currentTimeMillis()
      }
      if (resumed.firstClickDone) {
        startTimer()
      }
    }
  }

  fun saveAndExitCurrentGame() {
    finalizePendingLossIfNeeded()
    val current = _gameState.value
    stopTimer()
    if (
      current.status == GameStatus.PLAYING ||
        current.status == GameStatus.PAUSED ||
        current.pendingChallenge != null ||
        (current.status == GameStatus.READY && current.flaggedCount > 0)
    ) {
      val toSave =
        if (current.status == GameStatus.PLAYING) engine.pauseGame(current) else current
      _gameState.value = toSave
      viewModelScope.launch { repository.saveActiveGame(toSave) }
    }
  }

  fun onAppBackgrounded() {
    val current = _gameState.value
    if (current.status == GameStatus.PLAYING) {
      pauseGame()
    }
  }

  fun selectPreset(preset: DifficultyPreset) {
    viewModelScope.launch { settingsRepository.setSelectedPreset(preset) }
  }

  fun saveCustomConfig(width: Int, height: Int, mines: Int) {
    viewModelScope.launch { settingsRepository.setCustomConfig(width, height, mines) }
  }

  fun setSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepository.setSoundEnabled(enabled) }
  }

  fun setVibrationEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepository.setVibrationEnabled(enabled) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { settingsRepository.setThemeMode(mode) }
  }

  fun setElementTheme(elementTheme: ElementTheme) {
    viewModelScope.launch { settingsRepository.setElementTheme(elementTheme) }
  }

  fun setDefaultFlagMode(enabled: Boolean) {
    viewModelScope.launch { settingsRepository.setDefaultFlagMode(enabled) }
  }

  fun setLeftHandedMode(enabled: Boolean) {
    viewModelScope.launch { settingsRepository.setLeftHandedMode(enabled) }
  }

  fun setChemistryDifficulty(difficulty: ChemistryDifficulty) {
    viewModelScope.launch { settingsRepository.setChemistryDifficulty(difficulty) }
  }

  fun setChemistryGradeScope(scope: ChemistryGradeScope) {
    viewModelScope.launch { settingsRepository.setChemistryGradeScope(scope) }
  }

  fun clearStatistics() {
    viewModelScope.launch { repository.clearStatistics() }
  }

  private fun applyStateTransition(next: GameState) {
    if (next == _gameState.value && next.lastOutcome == MoveOutcome.NO_OP) return
    _gameState.value = next

    val currentSettings = settings.value
    soundManager.playForOutcome(next.lastOutcome, currentSettings.soundEnabled)
    hapticManager.vibrateForOutcome(next.lastOutcome, currentSettings.vibrationEnabled)

    when (next.status) {
      GameStatus.PLAYING -> {
        if (next.firstClickDone && timerJob == null) {
          startTimer()
        }
        viewModelScope.launch { repository.saveActiveGame(next) }
      }
      GameStatus.READY -> {
        viewModelScope.launch { repository.saveActiveGame(next) }
      }
      GameStatus.WON -> {
        stopTimer()
        checkNewBestTime(next)
        if (!currentMatchRecorded) {
          currentMatchRecorded = true
          viewModelScope.launch {
            repository.recordFinishedMatch(next)
            checkAchievements(maxStreakOverride = next.chemStreak)
          }
        }
      }
      GameStatus.LOST -> {
        stopTimer()
        viewModelScope.launch {
          repository.clearSavedGame()
          if (next.timedOut && !currentMatchRecorded) {
            currentMatchRecorded = true
            repository.recordFinishedMatch(next)
          }
        }
      }
      GameStatus.PAUSED -> stopTimer()
    }
  }

  private fun checkNewBestTime(wonState: GameState) {
    val currentStats = statistics.value
    val prevBest =
      when (wonState.config.preset) {
        DifficultyPreset.BEGINNER -> currentStats.bestBeginnerSeconds
        DifficultyPreset.INTERMEDIATE -> currentStats.bestIntermediateSeconds
        DifficultyPreset.EXPERT -> currentStats.bestExpertSeconds
        DifficultyPreset.CUSTOM -> currentStats.bestCustomSeconds
      }
    _isNewBestTime.value = prevBest == null || wonState.elapsedSeconds < prevBest
  }

  private fun finalizePendingLossIfNeeded() {
    val current = _gameState.value
    if (current.status == GameStatus.LOST && !currentMatchRecorded) {
      currentMatchRecorded = true
      viewModelScope.launch { repository.recordFinishedMatch(current) }
    }
  }

  private fun startTimer() {
    if (timerJob?.isActive == true) return
    timerJob =
      viewModelScope.launch {
        while (isActive) {
          delay(1000L)
          val updated = engine.tickTimer(_gameState.value)
          if (updated !== _gameState.value) {
            if (updated.status == GameStatus.LOST) {
              applyStateTransition(updated)
              break
            } else {
              _gameState.value = updated
              if (updated.elapsedSeconds % 5 == 0) {
                repository.saveActiveGame(updated)
              }
            }
          } else {
            break
          }
        }
      }
  }

  private fun stopTimer() {
    timerJob?.cancel()
    timerJob = null
  }

  override fun onCleared() {
    stopTimer()
    challengeTimerJob?.cancel()
    super.onCleared()
  }

  class Factory(
    private val engine: MinesweeperEngine,
    private val questionBank: ChemistryQuestionBank,
    private val repository: MinesweeperRepository,
    private val settingsRepository: SettingsRepository,
    private val soundManager: SoundManager,
    private val hapticManager: HapticManager,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return MinesweeperViewModel(
        engine = engine,
        questionBank = questionBank,
        repository = repository,
        settingsRepository = settingsRepository,
        soundManager = soundManager,
        hapticManager = hapticManager,
      ) as T
    }
  }
}
