package com.example.boxshell.shells

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.boxshell.core.LevelDefinition
import com.example.boxshell.core.LevelSnapshot
import com.example.boxshell.core.MoveDirection
import com.example.boxshell.core.ShellMode

/**
 * Módulo estructural listo para futuras cápsulas 3D (rotación de cámara / cubos espaciales)
 * usando el mismo núcleo de estado, Undo/Reset y cargador JSON.
 */
object Shell3DModule : PuzzleShellModule {
  override val mode: ShellMode = ShellMode.MODE_3D
  override val badgeLabel: String = "SHELL 3D"
  override val summary: String =
    "Arquitectura preparada para puzzles espaciales en 3D con perspectiva rotatoria."
  override val isImplemented: Boolean = false

  @Composable
  override fun RenderViewport(
    level: LevelDefinition,
    snapshot: LevelSnapshot,
    ruleBreakEffectKey: Int,
    onDirectionInput: (MoveDirection) -> Unit,
    modifier: Modifier,
  ) {
    ShellModulePlaceholderCard(
      badgeLabel = badgeLabel,
      summary = summary,
      modifier = modifier,
    )
  }
}

/**
 * Módulo estructural listo para ilusiones ópticas (geometría imposible / cambio de plano).
 */
object ShellOpticalIllusionModule : PuzzleShellModule {
  override val mode: ShellMode = ShellMode.MODE_OPTICAL_ILLUSION
  override val badgeLabel: String = "ILUSIÓN ÓPTICA"
  override val summary: String =
    "Módulo reservado para puzzles de perspectiva forzada y uniones imposibles."
  override val isImplemented: Boolean = false

  @Composable
  override fun RenderViewport(
    level: LevelDefinition,
    snapshot: LevelSnapshot,
    ruleBreakEffectKey: Int,
    onDirectionInput: (MoveDirection) -> Unit,
    modifier: Modifier,
  ) {
    ShellModulePlaceholderCard(
      badgeLabel = badgeLabel,
      summary = summary,
      modifier = modifier,
    )
  }
}

@Composable
private fun ShellModulePlaceholderCard(
  badgeLabel: String,
  summary: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(20.dp))
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
        .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = badgeLabel,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.secondary,
    )
    Text(
      text = summary,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
