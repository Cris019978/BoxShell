package com.example.boxshell.ui.hybrid

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.boxshell.data.BoxShellPreferencesStore
import com.example.boxshell.data.BoxShellSettings
import com.example.boxshell.data.GameMode
import com.example.boxshell.data.LevelCatalog
import com.example.boxshell.data.LevelCatalogItem
import com.example.boxshell.data.LevelLaunchRequest
import com.example.boxshell.data.LevelResult
import com.example.boxshell.data.UserProgressSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HybridUiState(
  val selectedMode: GameMode = GameMode.MODE_2D,
  val activeFilter: GameMode? = null,
  val levels: List<LevelCatalogItem> = LevelCatalog.mergeWithProgress(UserProgressSnapshot()),
  val settings: BoxShellSettings = BoxShellSettings(),
  val lastResult: LevelResult? = null,
  val isTransitioningToEngine: Boolean = false,
) {
  val completedCount: Int
    get() = levels.count { it.isCompleted }

  val totalLevels: Int
    get() = levels.size
}

class HybridViewModel(application: Application) : AndroidViewModel(application) {

  private val store = BoxShellPreferencesStore(application.applicationContext)

  private val selectedMode = MutableStateFlow(GameMode.MODE_2D)
  private val activeFilter = MutableStateFlow<GameMode?>(null)
  private val lastResult = MutableStateFlow<LevelResult?>(null)
  private val isTransitioning = MutableStateFlow(false)
  private var pendingLaunchRequest: LevelLaunchRequest? = null

  val uiState: StateFlow<HybridUiState> =
    combine(
        store.progressFlow,
        selectedMode,
        activeFilter,
        lastResult,
        isTransitioning,
      ) { progress, mode, filter, result, transitioning ->
        HybridUiState(
          selectedMode = mode,
          activeFilter = filter,
          levels = LevelCatalog.mergeWithProgress(progress),
          settings = progress.settings,
          lastResult = result,
          isTransitioningToEngine = transitioning,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HybridUiState(),
      )

  fun selectMode(mode: GameMode) {
    selectedMode.value = mode
  }

  fun selectFilter(filter: GameMode?) {
    activeFilter.value = filter
  }

  fun setAudioEnabled(enabled: Boolean) {
    viewModelScope.launch { store.setAudioEnabled(enabled) }
  }

  fun setVibrationEnabled(enabled: Boolean) {
    viewModelScope.launch { store.setVibrationEnabled(enabled) }
  }

  fun clearAllProgress() {
    viewModelScope.launch { store.clearAllProgress() }
  }

  fun requestLaunch(request: LevelLaunchRequest) {
    pendingLaunchRequest = request
    isTransitioning.value = true
  }

  fun consumePendingLaunchRequest(): LevelLaunchRequest? {
    val req = pendingLaunchRequest
    pendingLaunchRequest = null
    return req
  }

  fun finishEngineTransition() {
    pendingLaunchRequest = null
    isTransitioning.value = false
  }

  fun buildLaunchRequestForMode(mode: GameMode): LevelLaunchRequest {
    val state = uiState.value
    val target =
      state.levels.firstOrNull { it.mode == mode && it.isUnlocked && !it.isCompleted }
        ?: state.levels.firstOrNull { it.mode == mode && it.isUnlocked }
        ?: state.levels.firstOrNull { it.isUnlocked }
        ?: state.levels.first()
    return buildLaunchRequestForLevel(target)
  }

  fun buildLaunchRequestForLevel(item: LevelCatalogItem): LevelLaunchRequest {
    val settings = uiState.value.settings
    return LevelLaunchRequest(
      levelId = item.id,
      levelOrder = item.order,
      mode = item.mode,
      audioEnabled = settings.audioEnabled,
      vibrationEnabled = settings.vibrationEnabled,
    )
  }

  fun handleEngineResult(result: LevelResult) {
    lastResult.value = result
    isTransitioning.value = false
    if (result.completed) {
      val order = LevelCatalog.findById(result.levelId)?.order ?: 1
      viewModelScope.launch {
        store.recordLevelResult(
          levelId = result.levelId,
          levelOrder = order,
          elapsedMs = result.elapsedMs,
          moves = result.moves,
        )
      }
    }
  }
}
