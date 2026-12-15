package com.example.boxshell.core

/**
 * Representa una coordenada discreta dentro de la grilla de un nivel.
 */
data class GridPos(val x: Int, val y: Int) {
  operator fun plus(dir: MoveDirection): GridPos = GridPos(x + dir.dx, y + dir.dy)
}

/**
 * Direcciones táctiles / de entrada soportadas por el Shell.
 */
enum class MoveDirection(val dx: Int, val dy: Int) {
  UP(0, -1),
  DOWN(0, 1),
  LEFT(-1, 0),
  RIGHT(1, 0);

  fun inverted(): MoveDirection =
    when (this) {
      UP -> DOWN
      DOWN -> UP
      LEFT -> RIGHT
      RIGHT -> LEFT
    }
}

/**
 * Modos de contenedor "Shell" preparados para escalar de 2D a 3D e ilusiones ópticas.
 */
enum class ShellMode {
  MODE_2D,
  MODE_3D,
  MODE_OPTICAL_ILLUSION,
}

/**
 * Reglas activas que gobiernan la física e interpretación de entradas del nivel.
 */
enum class ActiveRule {
  NORMAL,
  INVERT_CONTROLS,
  PHASE_BARRIERS,
}

enum class RuleBreakTriggerType {
  ON_MOVE_COUNT,
  ON_TRIGGER_TILE,
}

data class RuleBreakSpec(
  val triggerType: RuleBreakTriggerType,
  val triggerValue: Int,
  val newRule: ActiveRule,
  val headline: String,
  val description: String,
)

enum class TileType {
  WALL,
  FLOOR,
  GOAL,
  TRIGGER_NODE,
  PHASE_BARRIER,
}

data class LevelDefinition(
  val id: String,
  val order: Int,
  val title: String,
  val subtitle: String,
  val shellMode: ShellMode,
  val baseRule: ActiveRule,
  val baseRuleDescription: String,
  val ruleBreak: RuleBreakSpec?,
  val width: Int,
  val height: Int,
  val tiles: List<List<TileType>>,
  val initialPlayer: GridPos,
  val initialBoxes: Set<GridPos>,
  val goals: Set<GridPos>,
  val triggerTiles: Set<GridPos>,
)

/**
 * Instantánea inmutable del estado del nivel para soportar Undo y Reset sin corrupción.
 */
data class LevelSnapshot(
  val player: GridPos,
  val boxes: Set<GridPos>,
  val moveCount: Int,
  val activeRule: ActiveRule,
  val isRuleBroken: Boolean,
)

data class MoveOutcome(
  val moved: Boolean,
  val pushedBox: Boolean,
  val ruleJustBroke: Boolean,
  val levelCompleted: Boolean,
  val snapshot: LevelSnapshot,
)

data class LevelRecord(
  val completed: Boolean,
  val bestMoves: Int?,
)

data class SaveProgress(
  val unlockedOrder: Int = 1,
  val records: Map<String, LevelRecord> = emptyMap(),
)
