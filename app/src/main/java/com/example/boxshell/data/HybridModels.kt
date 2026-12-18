package com.example.boxshell.data

/**
 * Modos principales de BoxShell mostrados en las cápsulas de selección.
 */
enum class GameMode(val label: String, val godotShellType: String) {
  MODE_2D("2D Mode", "2D"),
  MODE_3D("3D Space", "3D"),
  ILLUSIONS("Illusions", "OPTICAL_ILLUSION"),
  RULE_BREAK("Rule Break", "RULE_BREAK"),
  ;

  companion object {
    fun fromName(raw: String?): GameMode =
      entries.firstOrNull { it.name == raw } ?: MODE_2D
  }
}

/**
 * Entrada del catálogo escalable a 50+ niveles.
 * No expone pistas ni spoilers de mecánicas internas al jugador.
 */
data class LevelCatalogItem(
  val id: String,
  val order: Int,
  val title: String,
  val mode: GameMode,
  val isLocalShellPlayable: Boolean,
  val isUnlocked: Boolean = false,
  val isCompleted: Boolean = false,
  val bestElapsedMs: Long? = null,
  val bestMoves: Int? = null,
)

/**
 * Preferencias locales de BoxShell.
 */
data class BoxShellSettings(
  val audioEnabled: Boolean = true,
  val vibrationEnabled: Boolean = true,
)

/**
 * Razón de salida devuelta desde GodotLevelActivity hacia MainActivity.
 */
enum class LevelExitReason {
  COMPLETED,
  USER_EXIT,
  RESTART_REQUESTED,
  ENGINE_ERROR,
  CANCELLED,
  ;

  companion object {
    fun fromName(raw: String?): LevelExitReason =
      entries.firstOrNull { it.name == raw } ?: CANCELLED
  }
}

/**
 * Solicitud desacoplada para lanzar un nivel en Godot 4.
 */
data class LevelLaunchRequest(
  val levelId: String,
  val levelOrder: Int,
  val mode: GameMode,
  val audioEnabled: Boolean,
  val vibrationEnabled: Boolean,
)

/**
 * Resultado estructurado devuelto por GodotLevelActivity vía ActivityResultLauncher.
 */
data class LevelResult(
  val levelId: String,
  val completed: Boolean,
  val elapsedMs: Long,
  val moves: Int,
  val exitReason: LevelExitReason,
  val errorMessage: String? = null,
)

/**
 * Estado persistido en DataStore Preferences (100% local en el dispositivo).
 */
data class UserProgressSnapshot(
  val unlockedOrder: Int = 1,
  val completedIds: Set<String> = emptySet(),
  val bestElapsedByLevel: Map<String, Long> = emptyMap(),
  val bestMovesByLevel: Map<String, Int> = emptyMap(),
  val settings: BoxShellSettings = BoxShellSettings(),
)
