package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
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
import com.example.boxshell.ui.CapsuleDetailScreen
import com.example.boxshell.ui.IntroHeroScreen
import com.example.boxshell.ui.LevelConfigScreen
import com.example.boxshell.ui.MainHubScreen
import com.example.boxshell.ui.OverviewHubScreen
import com.example.boxshell.ui.ShellContainerScreen
import com.example.ui.theme.BoxShellTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#2D2D2F")),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#2D2D2F")),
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
            AppScreen.INTRO -> {
              IntroHeroScreen(
                featuredLevel = uiState.levels.getOrNull(uiState.selectedLevelIndex),
                onEnterHub = { viewModel.navigateTo(AppScreen.MAIN_HUB) },
              )
            }
            AppScreen.MAIN_HUB -> {
              MainHubScreen(
                levels = uiState.levels,
                selectedIndex = uiState.selectedLevelIndex,
                selectedCategoryIndex = uiState.selectedCategoryIndex,
                progress = uiState.progress,
                onSelectCategory = viewModel::selectCategory,
                onOpenIntro = { viewModel.navigateTo(AppScreen.INTRO) },
                onOpenOverview = { viewModel.navigateTo(AppScreen.OVERVIEW) },
                onOpenDetail = { viewModel.navigateTo(AppScreen.CAPSULE_DETAIL) },
                onOpenConfig = { viewModel.navigateTo(AppScreen.LEVEL_CONFIG) },
                onPlayCurrent = viewModel::playSelectedLevel,
              )
            }
            AppScreen.OVERVIEW -> {
              BackHandler { viewModel.navigateTo(AppScreen.MAIN_HUB) }
              OverviewHubScreen(
                levels = uiState.levels,
                selectedIndex = uiState.selectedLevelIndex,
                progress = uiState.progress,
                onBack = { viewModel.navigateTo(AppScreen.MAIN_HUB) },
                onOpenDetail = { viewModel.navigateTo(AppScreen.CAPSULE_DETAIL) },
                onOpenLevelConfig = { idx ->
                  viewModel.selectLevelIndex(idx)
                  viewModel.navigateTo(AppScreen.LEVEL_CONFIG)
                },
              )
            }
            AppScreen.CAPSULE_DETAIL -> {
              BackHandler { viewModel.navigateTo(AppScreen.MAIN_HUB) }
              CapsuleDetailScreen(
                level = uiState.levels.getOrNull(uiState.selectedLevelIndex),
                levelsCount = uiState.levels.size,
                completedCount = uiState.progress.records.values.count { it.completed },
                onBack = { viewModel.navigateTo(AppScreen.MAIN_HUB) },
                onOpenConfig = { viewModel.navigateTo(AppScreen.LEVEL_CONFIG) },
              )
            }
            AppScreen.LEVEL_CONFIG -> {
              BackHandler { viewModel.navigateTo(AppScreen.MAIN_HUB) }
              LevelConfigScreen(
                levels = uiState.levels,
                selectedIndex = uiState.selectedLevelIndex,
                selectedShellSlot = uiState.selectedShellSlot,
                onSelectShellSlot = viewModel::selectShellSlot,
                onSelectLevelIndex = viewModel::selectLevelIndex,
                onBack = { viewModel.navigateTo(AppScreen.MAIN_HUB) },
                onOpenDetail = { viewModel.navigateTo(AppScreen.CAPSULE_DETAIL) },
                onStartPlay = viewModel::playSelectedLevel,
              )
            }
            AppScreen.SHELL_PLAY -> {
              val level = uiState.activeLevel
              val snapshot = uiState.activeSnapshot
              if (level != null && snapshot != null) {
                val hasNext = uiState.levels.any { it.order == level.order + 1 }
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
                  onBack = viewModel::backToHub,
                )
              }
            }
          }
        }
      }
    }
  }
}
