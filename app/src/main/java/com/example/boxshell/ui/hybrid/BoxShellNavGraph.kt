package com.example.boxshell.ui.hybrid

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.boxshell.data.LevelLaunchRequest
import com.example.ui.theme.PureBlack
import kotlinx.coroutines.delay

object BoxShellRoutes {
  const val ROUTE_HOME = "home"
  const val ROUTE_LEVEL_SELECT = "levels"
  const val ROUTE_SETTINGS = "settings"
}

/**
 * NavGraph principal de la capa Jetpack Compose (fuera del nivel).
 * Incluye una cortina de fade a negro puro (#000000) que oculta la inicialización de Godot 4
 * al entrar a un nivel.
 */
@Composable
fun BoxShellNavGraph(
  uiState: HybridUiState,
  viewModel: HybridViewModel,
  onLaunchLevel: (LevelLaunchRequest) -> Unit,
  navController: NavHostController = rememberNavController(),
) {
  Box(modifier = Modifier.fillMaxSize().background(PureBlack)) {
    NavHost(
      navController = navController,
      startDestination = BoxShellRoutes.ROUTE_HOME,
      enterTransition = { fadeIn(animationSpec = tween(220)) },
      exitTransition = { fadeOut(animationSpec = tween(180)) },
      popEnterTransition = { fadeIn(animationSpec = tween(200)) },
      popExitTransition = { fadeOut(animationSpec = tween(180)) },
    ) {
      composable(BoxShellRoutes.ROUTE_HOME) {
        HomeScreen(
          selectedMode = uiState.selectedMode,
          completedCount = uiState.completedCount,
          totalLevels = uiState.totalLevels,
          onSelectMode = viewModel::selectMode,
          onEnterClick = {
            viewModel.requestLaunch(viewModel.buildLaunchRequestForMode(uiState.selectedMode))
          },
          onOpenLevelsClick = {
            viewModel.selectFilter(null)
            navController.navigate(BoxShellRoutes.ROUTE_LEVEL_SELECT)
          },
          onOpenSettingsClick = {
            navController.navigate(BoxShellRoutes.ROUTE_SETTINGS)
          },
        )
      }

      composable(BoxShellRoutes.ROUTE_LEVEL_SELECT) {
        LevelSelectScreen(
          levels = uiState.levels,
          activeFilter = uiState.activeFilter,
          onSelectFilter = viewModel::selectFilter,
          onSelectLevel = { level ->
            viewModel.requestLaunch(viewModel.buildLaunchRequestForLevel(level))
          },
          onBack = { navController.popBackStack() },
          onOpenSettings = { navController.navigate(BoxShellRoutes.ROUTE_SETTINGS) },
        )
      }

      composable(BoxShellRoutes.ROUTE_SETTINGS) {
        SettingsScreen(
          settings = uiState.settings,
          completedCount = uiState.completedCount,
          totalLevels = uiState.totalLevels,
          onToggleAudio = viewModel::setAudioEnabled,
          onToggleVibration = viewModel::setVibrationEnabled,
          onResetProgress = viewModel::clearAllProgress,
          onBack = { navController.popBackStack() },
        )
      }
    }

    // Fade a negro puro (#000000) antes de invocar GodotLevelActivity
    LaunchedEffect(uiState.isTransitioningToEngine) {
      if (uiState.isTransitioningToEngine) {
        delay(240L)
        val req = viewModel.consumePendingLaunchRequest()
        if (req != null) {
          onLaunchLevel(req)
        } else {
          viewModel.finishEngineTransition()
        }
      }
    }

    AnimatedVisibility(
      visible = uiState.isTransitioningToEngine,
      enter = fadeIn(animationSpec = tween(200)),
      exit = fadeOut(animationSpec = tween(220)),
    ) {
      Box(modifier = Modifier.fillMaxSize().background(PureBlack))
    }
  }
}
