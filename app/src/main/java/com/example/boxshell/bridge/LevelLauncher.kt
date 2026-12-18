package com.example.boxshell.bridge

import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.example.boxshell.data.LevelLaunchRequest
import com.example.boxshell.data.LevelResult

/**
 * Puente seguro basado en ActivityResultLauncher para lanzar GodotLevelActivity
 * desde MainActivity sin acoplar la UI Compose con el ciclo de vida del motor.
 */
class LevelLauncher(
  private val activity: ComponentActivity,
  private val onResult: (LevelResult) -> Unit,
) {
  private var lastLevelId: String = "level_01"

  private val launcher: ActivityResultLauncher<android.content.Intent> =
    activity.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      val parsed =
        GodotEngineContract.parseResult(
          resultCode = result.resultCode,
          data = result.data,
          fallbackLevelId = lastLevelId,
        )
      onResult(parsed)
    }

  fun launch(request: LevelLaunchRequest) {
    lastLevelId = request.levelId
    val intent = GodotEngineContract.createLaunchIntent(activity, request)
    launcher.launch(intent)
    // Oculta cualquier transición del sistema para empatar con el fade a negro puro de Compose.
    @Suppress("DEPRECATION")
    activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
  }
}
