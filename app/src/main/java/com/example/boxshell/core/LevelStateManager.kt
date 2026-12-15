package com.example.boxshell.core

/**
 * Gestiona el estado del nivel actual con pila de historial para Undo y reinicio limpio (Reset).
 * Incluso después de una "regla rota", deshacer restaura el estado previo de la regla y Reset
 * devuelve el nivel intacto a su configuración original.
 */
class LevelStateManager(val level: LevelDefinition) {

  private val initialSnapshot =
    LevelSnapshot(
      player = level.initialPlayer,
      boxes = level.initialBoxes,
      moveCount = 0,
      activeRule = level.baseRule,
      isRuleBroken = false,
    )

  private val undoStack = ArrayDeque<LevelSnapshot>()

  var current: LevelSnapshot = initialSnapshot
    private set

  val canUndo: Boolean
    get() = undoStack.isNotEmpty()

  val historyDepth: Int
    get() = undoStack.size

  val isCompleted: Boolean
    get() = RuleEngine.isCompleted(level, current)

  fun applyMove(direction: MoveDirection): MoveOutcome {
    val outcome = RuleEngine.step(level, current, direction)
    if (outcome.moved) {
      undoStack.addLast(current)
      current = outcome.snapshot
    }
    return outcome
  }

  fun undo(): Boolean {
    val previous = undoStack.removeLastOrNull() ?: return false
    current = previous
    return true
  }

  fun reset() {
    undoStack.clear()
    current = initialSnapshot
  }
}
