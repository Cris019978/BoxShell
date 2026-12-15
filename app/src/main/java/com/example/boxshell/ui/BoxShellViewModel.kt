package com.example.boxshell.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.boxshell.core.LevelDefinition
import com.example.boxshell.core.LevelSnapshot
import com.example.boxshell.core.LevelStateManager
import com.example.boxshell.core.LocalLevelLoader
import com.example.boxshell.core.LocalProgressStore
import com.example.boxshell.core.MoveDirection
import com.example.boxshell.core.SaveProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
  SPLASH,
  HOME,
  SHELL_PLAY,
}

data class BoxShellUiState(
  val screen: AppScreen = AppScreen.SPLASH,
  val levels: List<LevelDefinition> = emptyList(),
  val progress: SaveProgress = SaveProgress(),
  val activeLevel: LevelDefinition? = null,
  val activeSnapshot: LevelSnapshot? = null,
  val canUndo: Boolean = false,
  val historyDepth: Int = 0,
  val isLevelCompleted: Boolean = false,
  val ruleBreakEffectKey: Int = 0,
  val showArchitectureSheet: Boolean = false,
)

class BoxShellViewModel(application: Application) : AndroidViewModel(application) {

  private val levelLoader = LocalLevelLoader(application.applicationContext)
  private val progressStore = LocalProgressStore(application.applicationContext)

  private var stateManager: LevelStateManager? = null

  private val _uiState = MutableStateFlow(BoxShellUiState())
  val uiState: StateFlow<BoxShellUiState> = _uiState.asStateFlow()

  init {
    val loadedLevels = levelLoader.loadAllLevels()
    _uiState.update { it.copy(levels = loadedLevels) }
    viewModelScope.launch {
      val saved = progressStore.load()
      _uiState.update { it.copy(progress = saved) }
    }
  }

  fun finishSplash() {
    _uiState.update {
      if (it.screen == AppScreen.SPLASH) it.copy(screen = AppScreen.HOME) else it
    }
  }

  fun startRecommendedLevel() {
    val state = _uiState.value
    val nextLevel =
      state.levels.firstOrNull { it.order == state.progress.unlockedOrder }
        ?: state.levels.firstOrNull()
    if (nextLevel != null) {
      openLevel(nextLevel)
    }
  }

  fun openLevel(level: LevelDefinition) {
    val manager = LevelStateManager(level)
    stateManager = manager
    _uiState.update {
      it.copy(
        screen = AppScreen.SHELL_PLAY,
        activeLevel = level,
        activeSnapshot = manager.current,
        canUndo = manager.canUndo,
        historyDepth = manager.historyDepth,
        isLevelCompleted = manager.isCompleted,
        ruleBreakEffectKey = 0,
      )
    }
  }

  fun onMove(direction: MoveDirection) {
    val manager = stateManager ?: return
    val outcome = manager.applyMove(direction)
    if (!outcome.moved) return

    val level = manager.level
    val currentEffectKey = _uiState.value.ruleBreakEffectKey
    _uiState.update {
      it.copy(
        activeSnapshot = outcome.snapshot,
        canUndo = manager.canUndo,
        historyDepth = manager.historyDepth,
        isLevelCompleted = outcome.levelCompleted,
        ruleBreakEffectKey = if (outcome.ruleJustBroke) currentEffectKey + 1 else currentEffectKey,
      )
    }

    if (outcome.levelCompleted) {
      val totalLevels = _uiState.value.levels.size.coerceAtLeast(1)
      viewModelScope.launch {
        val updated =
          progressStore.recordLevelCompletion(
            levelId = level.id,
            levelOrder = level.order,
            moves = outcome.snapshot.moveCount,
            totalLevels = totalLevels,
          )
        _uiState.update { it.copy(progress = updated) }
      }
    }
  }

  fun onUndo() {
    val manager = stateManager ?: return
    if (manager.undo()) {
      _uiState.update {
        it.copy(
          activeSnapshot = manager.current,
          canUndo = manager.canUndo,
          historyDepth = manager.historyDepth,
          isLevelCompleted = manager.isCompleted,
        )
      }
    }
  }

  fun onReset() {
    val manager = stateManager ?: return
    manager.reset()
    _uiState.update {
      it.copy(
        activeSnapshot = manager.current,
        canUndo = manager.canUndo,
        historyDepth = manager.historyDepth,
        isLevelCompleted = manager.isCompleted,
        ruleBreakEffectKey = 0,
      )
    }
  }

  fun goToNextLevel() {
    val state = _uiState.value
    val currentOrder = state.activeLevel?.order ?: return
    val next = state.levels.firstOrNull { it.order == currentOrder + 1 }
    if (next != null) {
      openLevel(next)
    } else {
      backToHome()
    }
  }

  fun backToHome() {
    stateManager = null
    _uiState.update {
      it.copy(
        screen = AppScreen.HOME,
        activeLevel = null,
        activeSnapshot = null,
        canUndo = false,
        historyDepth = 0,
        isLevelCompleted = false,
      )
    }
  }

  fun setArchitectureSheetVisible(visible: Boolean) {
    _uiState.update { it.copy(showArchitectureSheet = visible) }
  }
}
