package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.di.AppContainer
import com.example.ui.MinesweeperViewModel
import com.example.ui.navigation.MinesweeperNavGraph
import com.example.ui.theme.MinesweeperTheme
import com.example.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
  private val appContainer by lazy { AppContainer(applicationContext) }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      val viewModel: MinesweeperViewModel =
        viewModel(
          factory =
            MinesweeperViewModel.Factory(
              engine = appContainer.engine,
              questionBank = appContainer.questionBank,
              repository = appContainer.repository,
              settingsRepository = appContainer.settingsRepository,
              soundManager = appContainer.soundManager,
              hapticManager = appContainer.hapticManager,
            )
        )

      val settings by viewModel.settings.collectAsStateWithLifecycle()
      val isDark =
        when (settings.themeMode) {
          ThemeMode.DARK -> true
          ThemeMode.LIGHT -> false
          ThemeMode.SYSTEM -> isSystemInDarkTheme()
        }

      LaunchedEffect(isDark) {
        val style =
          if (isDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
          } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
          }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
      }

      val lifecycleOwner = LocalLifecycleOwner.current
      DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
          if (event == Lifecycle.Event.ON_STOP) {
            viewModel.onAppBackgrounded()
          }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
      }

      MinesweeperTheme(
        themeMode = settings.themeMode,
        elementTheme = settings.elementTheme,
      ) {
        MinesweeperNavGraph(viewModel = viewModel)
      }
    }
  }
}
