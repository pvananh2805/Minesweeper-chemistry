package com.example.di

import android.content.Context
import com.example.data.chemistry.ChemistryQuestionBank
import com.example.data.local.db.MinesweeperDatabase
import com.example.data.local.prefs.SettingsRepository
import com.example.data.repository.MinesweeperRepository
import com.example.domain.engine.MinesweeperEngine
import com.example.feedback.HapticManager
import com.example.feedback.SoundManager

class AppContainer(context: Context) {
  private val appContext = context.applicationContext
  private val database: MinesweeperDatabase by lazy { MinesweeperDatabase.getInstance(appContext) }

  val engine: MinesweeperEngine by lazy { MinesweeperEngine() }
  val questionBank: ChemistryQuestionBank by lazy { ChemistryQuestionBank.fromAssets(appContext) }
  val repository: MinesweeperRepository by lazy {
    MinesweeperRepository(
      historyDao = database.gameHistoryDao(),
      savedGameDao = database.savedGameDao(),
      chemistryAttemptDao = database.chemistryAttemptDao(),
      favoriteQuestionDao = database.favoriteQuestionDao(),
      achievementDao = database.achievementDao(),
    )
  }
  val settingsRepository: SettingsRepository by lazy { SettingsRepository(appContext) }
  val soundManager: SoundManager by lazy { SoundManager() }
  val hapticManager: HapticManager by lazy { HapticManager(appContext) }
}
