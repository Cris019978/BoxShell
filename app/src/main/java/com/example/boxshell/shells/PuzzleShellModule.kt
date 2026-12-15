package com.example.boxshell.shells

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.boxshell.core.LevelDefinition
import com.example.boxshell.core.LevelSnapshot
import com.example.boxshell.core.MoveDirection
import com.example.boxshell.core.ShellMode

/**
 * Contrato base del contenedor "Shell".
 * Permite enchufar distintos motores de renderizado e interacción (2D, 3D, Ilusiones Ópticas)
 * consumiendo el mismo núcleo de estado, Undo/Reset y RuleEngine.
 */
interface PuzzleShellModule {
  val mode: ShellMode
  val badgeLabel: String
  val summary: String
  val isImplemented: Boolean

  @Composable
  fun RenderViewport(
    level: LevelDefinition,
    snapshot: LevelSnapshot,
    ruleBreakEffectKey: Int,
    onDirectionInput: (MoveDirection) -> Unit,
    modifier: Modifier,
  )
}

object ShellRegistry {
  private val modules: Map<ShellMode, PuzzleShellModule> =
    listOf(
        Shell2DModule,
        Shell3DModule,
        ShellOpticalIllusionModule,
      )
      .associateBy { it.mode }

  fun resolve(mode: ShellMode): PuzzleShellModule = modules[mode] ?: Shell2DModule

  fun allModules(): List<PuzzleShellModule> =
    listOf(Shell2DModule, Shell3DModule, ShellOpticalIllusionModule)
}
