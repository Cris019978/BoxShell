package com.example.boxshell.bridge

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.example.boxshell.data.GameMode
import com.example.boxshell.data.LevelExitReason
import com.example.boxshell.data.LevelLaunchRequest
import com.example.boxshell.data.LevelResult

/**
 * Eventos mínimos que el motor (Godot 4) puede emitir hacia la capa Kotlin sin acoplamiento.
 */
sealed interface EngineEvent {
  data class Ready(val levelId: String) : EngineEvent
  data class MoveRecorded(val levelId: String, val moves: Int) : EngineEvent
  data class RuleBroken(val levelId: String, val silent: Boolean) : EngineEvent
  data class Completed(val levelId: String, val elapsedMs: Long, val moves: Int) : EngineEvent
  data class Exited(val levelId: String, val reason: LevelExitReason, val elapsedMs: Long) : EngineEvent
  data class Error(val levelId: String, val message: String) : EngineEvent
}

/**
 * Contrato de escucha entre el host Godot (Fragment/Plugin Android) y GodotLevelActivity.
 */
fun interface EngineEventListener {
  fun onEngineEvent(event: EngineEvent)
}

/**
 * Contrato de lanzamiento y retorno de Intent entre MainActivity (Compose) y GodotLevelActivity.
 * Evita que Compose importe clases de Godot y que Godot conozca rutas o menús de Compose.
 */
object GodotEngineContract {
  const val EXTRA_LEVEL_ID = "com.kayrox.boxshell.extra.LEVEL_ID"
  const val EXTRA_LEVEL_ORDER = "com.kayrox.boxshell.extra.LEVEL_ORDER"
  const val EXTRA_GAME_MODE = "com.kayrox.boxshell.extra.GAME_MODE"
  const val EXTRA_AUDIO_ENABLED = "com.kayrox.boxshell.extra.AUDIO_ENABLED"
  const val EXTRA_VIBRATION_ENABLED = "com.kayrox.boxshell.extra.VIBRATION_ENABLED"

  const val RESULT_LEVEL_ID = "com.kayrox.boxshell.result.LEVEL_ID"
  const val RESULT_COMPLETED = "com.kayrox.boxshell.result.COMPLETED"
  const val RESULT_ELAPSED_MS = "com.kayrox.boxshell.result.ELAPSED_MS"
  const val RESULT_MOVES = "com.kayrox.boxshell.result.MOVES"
  const val RESULT_EXIT_REASON = "com.kayrox.boxshell.result.EXIT_REASON"
  const val RESULT_ERROR_MESSAGE = "com.kayrox.boxshell.result.ERROR_MESSAGE"

  fun createLaunchIntent(context: Context, request: LevelLaunchRequest): Intent =
    Intent(context, GodotLevelActivity::class.java).apply {
      putExtra(EXTRA_LEVEL_ID, request.levelId)
      putExtra(EXTRA_LEVEL_ORDER, request.levelOrder)
      putExtra(EXTRA_GAME_MODE, request.mode.name)
      putExtra(EXTRA_AUDIO_ENABLED, request.audioEnabled)
      putExtra(EXTRA_VIBRATION_ENABLED, request.vibrationEnabled)
    }

  fun parseLaunchRequest(intent: Intent): LevelLaunchRequest =
    LevelLaunchRequest(
      levelId = intent.getStringExtra(EXTRA_LEVEL_ID) ?: "level_01",
      levelOrder = intent.getIntExtra(EXTRA_LEVEL_ORDER, 1),
      mode = GameMode.fromName(intent.getStringExtra(EXTRA_GAME_MODE)),
      audioEnabled = intent.getBooleanExtra(EXTRA_AUDIO_ENABLED, true),
      vibrationEnabled = intent.getBooleanExtra(EXTRA_VIBRATION_ENABLED, true),
    )

  fun createResultIntent(result: LevelResult): Intent =
    Intent().apply {
      putExtra(RESULT_LEVEL_ID, result.levelId)
      putExtra(RESULT_COMPLETED, result.completed)
      putExtra(RESULT_ELAPSED_MS, result.elapsedMs)
      putExtra(RESULT_MOVES, result.moves)
      putExtra(RESULT_EXIT_REASON, result.exitReason.name)
      if (!result.errorMessage.isNullOrBlank()) {
        putExtra(RESULT_ERROR_MESSAGE, result.errorMessage)
      }
    }

  fun parseResult(resultCode: Int, data: Intent?, fallbackLevelId: String): LevelResult {
    if (data == null) {
      return LevelResult(
        levelId = fallbackLevelId,
        completed = false,
        elapsedMs = 0L,
        moves = 0,
        exitReason =
          if (resultCode == Activity.RESULT_CANCELED) LevelExitReason.CANCELLED
          else LevelExitReason.USER_EXIT,
      )
    }
    val completed = data.getBooleanExtra(RESULT_COMPLETED, false)
    val exitReason =
      LevelExitReason.fromName(data.getStringExtra(RESULT_EXIT_REASON)).let { parsed ->
        if (completed && parsed == LevelExitReason.CANCELLED) LevelExitReason.COMPLETED else parsed
      }
    return LevelResult(
      levelId = data.getStringExtra(RESULT_LEVEL_ID) ?: fallbackLevelId,
      completed = completed,
      elapsedMs = data.getLongExtra(RESULT_ELAPSED_MS, 0L),
      moves = data.getIntExtra(RESULT_MOVES, 0),
      exitReason = exitReason,
      errorMessage = data.getStringExtra(RESULT_ERROR_MESSAGE),
    )
  }

  /**
   * Argumentos de línea de comandos para pasarle a GodotFragment al instanciar el motor.
   * Ejemplo de lectura en GDScript: `OS.get_cmdline_user_args()`.
   */
  fun buildGodotUserArgs(request: LevelLaunchRequest): List<String> =
    listOf(
      "--level-id=${request.levelId}",
      "--shell-type=${request.mode.godotShellType}",
      "--audio=${if (request.audioEnabled) "1" else "0"}",
      "--vibration=${if (request.vibrationEnabled) "1" else "0"}",
      "--headless-menus=1",
    )
}
