package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.boxshell.bridge.LevelLauncher
import com.example.boxshell.ui.hybrid.BoxShellNavGraph
import com.example.boxshell.ui.hybrid.HybridViewModel
import com.example.ui.theme.BoxShellTheme

/**
 * Actividad raíz de BoxShell (Kayrox Studios).
 * Aloja únicamente la interfaz Compose en modo oscuro puro; Godot 4 vive aislado en
 * GodotLevelActivity y se invoca vía LevelLauncher (Intent + ActivityResultLauncher).
 */
class MainActivity : ComponentActivity() {

  private val viewModel: HybridViewModel by viewModels()
  private lateinit var levelLauncher: LevelLauncher

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    levelLauncher =
      LevelLauncher(activity = this) { result ->
        viewModel.handleEngineResult(result)
      }

    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
    )

    setContent {
      BoxShellTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        BoxShellNavGraph(
          uiState = uiState,
          viewModel = viewModel,
          onLaunchLevel = { request ->
            levelLauncher.launch(request)
          },
        )
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.finishEngineTransition()
  }
}
