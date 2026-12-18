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
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
  INTRO,
  MAIN_HUB,
  OVERVIEW,
  CAPSULE_DETAIL,
  LEVEL_CONFIG,
  SHELL_PLAY,
}

data class BoxShellUiState(
  val screen: AppScreen = AppScreen.INTRO,
  val levels: List<LevelDefinition> = emptyList(),
  val progress: SaveProgress = SaveProgress(),
  val selectedLevelIndex: Int = 0,
  val selectedCategoryIndex: Int = 0,
  val selectedShellSlot: Int = 0,
  val activeLevel: LevelDefinition? = null,
  val activeSnapshot: LevelSnapshot? = null,
  val canUndo: Boolean = false,
  val historyDepth: Int = 0,
  val isLevelCompleted: Boolean = false,
  val ruleBreakEffectKey: Int = 0,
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
      val recommendedIdx =
        loadedLevels.indexOfFirst { it.order == saved.unlockedOrder }.coerceAtLeast(0)
      _uiState.update {
        it.copy(
          progress = saved,
          selectedLevelIndex = recommendedIdx,
        )
      }
    }
  }

  fun navigateTo(screen: AppScreen) {
    if (screen != AppScreen.SHELL_PLAY) {
      stateManager = null
    }
    _uiState.update { it.copy(screen = screen) }
  }

  fun selectCategory(index: Int) {
    _uiState.update { it.copy(selectedCategoryIndex = index) }
  }

  fun selectShellSlot(index: Int) {
    _uiState.update { it.copy(selectedShellSlot = index) }
  }

  fun selectLevelIndex(index: Int) {
    _uiState.update { state ->
      val clamped = index.coerceIn(0, (state.levels.size - 1).coerceAtLeast(0))
      state.copy(selectedLevelIndex = clamped)
    }
  }

  fun playSelectedLevel() {
    val state = _uiState.value
    val level = state.levels.getOrNull(state.selectedLevelIndex) ?: state.levels.firstOrNull() ?: return
    openLevel(level)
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
    val shouldFlash = outcome.ruleJustBroke && Random.nextFloat() >= 0.25f
    _uiState.update {
      it.copy(
        activeSnapshot = outcome.snapshot,
        canUndo = manager.canUndo,
        historyDepth = manager.historyDepth,
        isLevelCompleted = outcome.levelCompleted,
        ruleBreakEffectKey = if (shouldFlash) currentEffectKey + 1 else currentEffectKey,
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
    val nextIdx = state.levels.indexOfFirst { it.order == currentOrder + 1 }
    if (nextIdx >= 0) {
      _uiState.update { it.copy(selectedLevelIndex = nextIdx) }
      openLevel(state.levels[nextIdx])
    } else {
      navigateTo(AppScreen.MAIN_HUB)
    }
  }

  fun backToHub() {
    navigateTo(AppScreen.MAIN_HUB)
  }
}
