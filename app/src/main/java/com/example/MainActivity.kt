package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.boxshell.ui.AppScreen
import com.example.boxshell.ui.BoxShellViewModel
import com.example.boxshell.ui.HomeScreen
import com.example.boxshell.ui.ShellContainerScreen
import com.example.boxshell.ui.SplashScreen
import com.example.ui.theme.BoxShellTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
    )
    setContent {
      BoxShellTheme {
        val viewModel: BoxShellViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        Crossfade(
          targetState = uiState.screen,
          modifier = Modifier.fillMaxSize(),
          label = "boxshell_screen_transition",
        ) { screen ->
          when (screen) {
            AppScreen.SPLASH -> {
              SplashScreen(onSplashFinished = viewModel::finishSplash)
            }
            AppScreen.HOME -> {
              HomeScreen(
                levels = uiState.levels,
                progress = uiState.progress,
                showArchitectureSheet = uiState.showArchitectureSheet,
                onContinueClick = viewModel::startRecommendedLevel,
                onSelectLevel = viewModel::openLevel,
                onToggleArchitectureSheet = viewModel::setArchitectureSheetVisible,
              )
            }
            AppScreen.SHELL_PLAY -> {
              val level = uiState.activeLevel
              val snapshot = uiState.activeSnapshot
              if (level != null && snapshot != null) {
                val hasNext =
                  uiState.levels.any { it.order == level.order + 1 }
                ShellContainerScreen(
                  level = level,
                  snapshot = snapshot,
                  canUndo = uiState.canUndo,
                  historyDepth = uiState.historyDepth,
                  isLevelCompleted = uiState.isLevelCompleted,
                  hasNextLevel = hasNext,
                  ruleBreakEffectKey = uiState.ruleBreakEffectKey,
                  onMove = viewModel::onMove,
                  onUndo = viewModel::onUndo,
                  onReset = viewModel::onReset,
                  onNextLevel = viewModel::goToNextLevel,
                  onBack = viewModel::backToHome,
                )
              }
            }
          }
        }
      }
    }
  }
}
