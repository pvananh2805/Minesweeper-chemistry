package com.example.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.domain.model.DifficultyPreset
import com.example.domain.model.GameStatus
import com.example.ui.MinesweeperViewModel
import com.example.ui.screens.ChemistryChallengeScreen
import com.example.ui.screens.DifficultyScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.GlossaryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HowToPlayScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.QuestionDifficultyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatisticsScreen

object Routes {
  const val HOME = "home"
  const val DIFFICULTY = "difficulty"
  const val QUESTION_DIFFICULTY = "question_difficulty"
  const val GAME = "game"
  const val CHEMISTRY_CHALLENGE = "chemistry_challenge"
  const val PRACTICE = "practice"
  const val GLOSSARY = "glossary"
  const val STATISTICS = "statistics"
  const val SETTINGS = "settings"
  const val HOW_TO_PLAY = "how_to_play"
  const val HOW_TO_PLAY_CHEMISTRY = "how_to_play_chemistry"
}

@Composable
fun MinesweeperNavGraph(
  viewModel: MinesweeperViewModel,
  navController: NavHostController = rememberNavController(),
) {
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val statistics by viewModel.statistics.collectAsStateWithLifecycle()
  val chemistryStatistics by viewModel.chemistryStatistics.collectAsStateWithLifecycle()
  val savedGamePreview by viewModel.savedGamePreview.collectAsStateWithLifecycle()
  val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
  val achievements by viewModel.achievements.collectAsStateWithLifecycle()
  val newlyUnlockedAchievement by viewModel.newlyUnlockedAchievement.collectAsStateWithLifecycle()
  val gameState by viewModel.gameState.collectAsStateWithLifecycle()
  val activeQuestion by viewModel.activeQuestion.collectAsStateWithLifecycle()
  val challengeSession by viewModel.challengeSession.collectAsStateWithLifecycle()
  val practiceSession by viewModel.practiceSession.collectAsStateWithLifecycle()
  val flagMode by viewModel.flagMode.collectAsStateWithLifecycle()
  val isNewBestTime by viewModel.isNewBestTime.collectAsStateWithLifecycle()

  NavHost(
    navController = navController,
    startDestination = Routes.HOME,
    enterTransition = {
      slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = tween(260),
      ) + fadeIn(tween(220))
    },
    exitTransition = {
      slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = tween(260),
      ) + fadeOut(tween(200))
    },
    popEnterTransition = {
      slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.End,
        animationSpec = tween(260),
      ) + fadeIn(tween(220))
    },
    popExitTransition = {
      slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.End,
        animationSpec = tween(260),
      ) + fadeOut(tween(200))
    },
  ) {
    composable(Routes.HOME) {
      HomeScreen(
        settings = settings,
        statistics = statistics,
        savedGamePreview = savedGamePreview,
        todayDateKey = viewModel.todayDateKey,
        onPlayClick = {
          viewModel.startNewGame(settings.currentGameConfig())
          navController.navigate(Routes.GAME)
        },
        onTimeAttackClick = {
          viewModel.startTimeAttackGame(settings.currentGameConfig())
          navController.navigate(Routes.GAME)
        },
        onChemistryChallengeClick = {
          viewModel.startChemistryChallenge()
          navController.navigate(Routes.CHEMISTRY_CHALLENGE)
        },
        onDailyChallengeClick = {
          viewModel.startDailyChallenge()
          navController.navigate(Routes.GAME)
        },
        onPracticeClick = {
          viewModel.startPracticeSession()
          navController.navigate(Routes.PRACTICE)
        },
        onContinueClick = {
          viewModel.resumeSavedGame {
            navController.navigate(Routes.GAME)
          }
        },
        onSelectDifficultyClick = { navController.navigate(Routes.DIFFICULTY) },
        onSelectQuestionDifficultyClick = { navController.navigate(Routes.QUESTION_DIFFICULTY) },
        onStatisticsClick = { navController.navigate(Routes.STATISTICS) },
        onGlossaryClick = { navController.navigate(Routes.GLOSSARY) },
        onSettingsClick = { navController.navigate(Routes.SETTINGS) },
        onMinesweeperGuideClick = { navController.navigate(Routes.HOW_TO_PLAY) },
        onHowToPlayClick = { navController.navigate(Routes.HOW_TO_PLAY_CHEMISTRY) },
      )
    }

    composable(Routes.DIFFICULTY) {
      DifficultyScreen(
        settings = settings,
        statistics = statistics,
        onBackClick = { navController.popBackStack() },
        onStartDifficulty = { config ->
          if (config.preset == DifficultyPreset.CUSTOM) {
            viewModel.saveCustomConfig(config.width, config.height, config.mineCount)
          } else {
            viewModel.selectPreset(config.preset)
          }
          viewModel.startNewGame(config)
          navController.navigate(Routes.GAME) {
            popUpTo(Routes.HOME)
          }
        },
      )
    }

    composable(Routes.QUESTION_DIFFICULTY) {
      QuestionDifficultyScreen(
        settings = settings,
        onBackClick = { navController.popBackStack() },
        onSelectDifficulty = viewModel::setChemistryDifficulty,
        onSelectGradeScope = viewModel::setChemistryGradeScope,
        onConfirmAndPlay = {
          viewModel.startNewGame(settings.currentGameConfig())
          navController.navigate(Routes.GAME) {
            popUpTo(Routes.HOME)
          }
        },
      )
    }

    composable(Routes.GAME) {
      GameScreen(
        gameState = gameState,
        activeQuestion = activeQuestion,
        flagMode = flagMode,
        settings = settings,
        isNewBestTime = isNewBestTime,
        isFavoriteQuestion = activeQuestion?.id in favoriteIds,
        newlyUnlockedAchievement = newlyUnlockedAchievement,
        onToggleFavoriteQuestion = {
          activeQuestion?.id?.let { viewModel.toggleFavoriteQuestion(it) }
        },
        onDismissAchievement = viewModel::dismissAchievementBanner,
        onCellTap = viewModel::onCellTap,
        onCellLongPress = viewModel::onCellLongPress,
        onSelectChemistryOption = viewModel::submitChemistryAnswer,
        onCompleteSolvedChallenge = viewModel::completeSolvedChallenge,
        onRetryChallenge = viewModel::retryChemistryChallenge,
        onCancelChallenge = viewModel::cancelActiveChallenge,
        onToggleFlagMode = viewModel::toggleFlagMode,
        onUndoClick = viewModel::undoLastMove,
        onPauseClick = viewModel::pauseGame,
        onResumeClick = viewModel::resumeGame,
        onRestartClick = {
          viewModel.startNewGame(
            config = gameState.config,
            gameMode = gameState.gameMode,
            dailyKey = gameState.dailyDateKey,
          )
        },
        onHowToPlayClick = {
          if (gameState.status == GameStatus.PLAYING) {
            viewModel.pauseGame()
          }
          navController.navigate(Routes.HOW_TO_PLAY)
        },
        onStatisticsClick = {
          navController.navigate(Routes.STATISTICS) {
            popUpTo(Routes.HOME)
          }
        },
        onSaveAndExitClick = {
          viewModel.saveAndExitCurrentGame()
          navController.popBackStack(Routes.HOME, inclusive = false)
        },
      )
    }

    composable(Routes.CHEMISTRY_CHALLENGE) {
      ChemistryChallengeScreen(
        session = challengeSession,
        favoriteIds = favoriteIds,
        onSelectOption = viewModel::submitChemistryChallengeOption,
        onNextQuestion = viewModel::nextChemistryChallengeQuestion,
        onToggleFavorite = viewModel::toggleFavoriteQuestion,
        onRestart = viewModel::startChemistryChallenge,
        onExit = {
          viewModel.finishChemistryChallenge()
          navController.popBackStack(Routes.HOME, inclusive = false)
        },
      )
    }

    composable(Routes.PRACTICE) {
      PracticeScreen(
        session = practiceSession,
        favoriteIds = favoriteIds,
        onUpdateGradeScope = { viewModel.updatePracticeFilters(gradeScope = it) },
        onUpdateDifficulty = { viewModel.updatePracticeFilters(difficulty = it) },
        onUpdateType = { viewModel.updatePracticeFilters(questionType = it) },
        onToggleFavoritesOnly = { viewModel.updatePracticeFilters(favoritesOnly = it) },
        onSelectOption = viewModel::submitPracticeOption,
        onNextQuestion = viewModel::nextPracticeQuestion,
        onToggleFavorite = viewModel::toggleFavoriteQuestion,
        onBackClick = { navController.popBackStack() },
      )
    }

    composable(Routes.GLOSSARY) {
      GlossaryScreen(onBackClick = { navController.popBackStack() })
    }

    composable(Routes.STATISTICS) {
      StatisticsScreen(
        statistics = statistics,
        chemistryStatistics = chemistryStatistics,
        achievements = achievements,
        onBackClick = { navController.popBackStack() },
        onClearStatsClick = viewModel::clearStatistics,
      )
    }

    composable(Routes.SETTINGS) {
      SettingsScreen(
        settings = settings,
        onBackClick = { navController.popBackStack() },
        onThemeChange = viewModel::setThemeMode,
        onElementThemeChange = viewModel::setElementTheme,
        onSoundToggle = viewModel::setSoundEnabled,
        onVibrationToggle = viewModel::setVibrationEnabled,
        onDefaultFlagModeToggle = viewModel::setDefaultFlagMode,
        onLeftHandedToggle = viewModel::setLeftHandedMode,
        onHowToPlayClick = { navController.navigate(Routes.HOW_TO_PLAY) },
      )
    }

    composable(Routes.HOW_TO_PLAY) {
      HowToPlayScreen(initialTab = 0, onBackClick = { navController.popBackStack() })
    }

    composable(Routes.HOW_TO_PLAY_CHEMISTRY) {
      HowToPlayScreen(initialTab = 1, onBackClick = { navController.popBackStack() })
    }
  }
}
