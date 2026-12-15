package com.example.boxshell.core

/**
 * Motor puro de reglas de BoxShell.
 * Evalúa colisiones, empuje de núcleos y fracturas dinámicas de reglas a mitad del puzzle.
 */
object RuleEngine {

  fun step(
    level: LevelDefinition,
    current: LevelSnapshot,
    rawInput: MoveDirection,
  ): MoveOutcome {
    if (isCompleted(level, current)) {
      return MoveOutcome(
        moved = false,
        pushedBox = false,
        ruleJustBroke = false,
        levelCompleted = true,
        snapshot = current,
      )
    }

    val effectiveDir =
      if (current.activeRule == ActiveRule.INVERT_CONTROLS) {
        rawInput.inverted()
      } else {
        rawInput
      }

    val targetPos = current.player + effectiveDir
    if (!isWalkable(level, targetPos, current.activeRule)) {
      return MoveOutcome(
        moved = false,
        pushedBox = false,
        ruleJustBroke = false,
        levelCompleted = false,
        snapshot = current,
      )
    }

    var nextBoxes = current.boxes
    var pushedBox = false

    if (targetPos in current.boxes) {
      val boxTargetPos = targetPos + effectiveDir
      if (!isWalkable(level, boxTargetPos, current.activeRule) || boxTargetPos in current.boxes) {
        return MoveOutcome(
          moved = false,
          pushedBox = false,
          ruleJustBroke = false,
          levelCompleted = false,
          snapshot = current,
        )
      }
      nextBoxes = (current.boxes - targetPos) + boxTargetPos
      pushedBox = true
    }

    val nextMoveCount = current.moveCount + 1
    var nextRule = current.activeRule
    var nextRuleBroken = current.isRuleBroken
    var ruleJustBroke = false

    val spec = level.ruleBreak
    if (spec != null && !current.isRuleBroken) {
      val shouldBreak =
        when (spec.triggerType) {
          RuleBreakTriggerType.ON_MOVE_COUNT -> nextMoveCount >= spec.triggerValue
          RuleBreakTriggerType.ON_TRIGGER_TILE -> targetPos in level.triggerTiles
        }
      if (shouldBreak) {
        nextRule = spec.newRule
        nextRuleBroken = true
        ruleJustBroke = true
      }
    }

    val nextSnapshot =
      LevelSnapshot(
        player = targetPos,
        boxes = nextBoxes,
        moveCount = nextMoveCount,
        activeRule = nextRule,
        isRuleBroken = nextRuleBroken,
      )

    return MoveOutcome(
      moved = true,
      pushedBox = pushedBox,
      ruleJustBroke = ruleJustBroke,
      levelCompleted = isCompleted(level, nextSnapshot),
      snapshot = nextSnapshot,
    )
  }

  fun isCompleted(level: LevelDefinition, snapshot: LevelSnapshot): Boolean =
    level.goals.isNotEmpty() && level.goals.all { it in snapshot.boxes }

  private fun isWalkable(
    level: LevelDefinition,
    pos: GridPos,
    activeRule: ActiveRule,
  ): Boolean {
    if (pos.y !in 0 until level.height || pos.x !in 0 until level.width) {
      return false
    }
    return when (level.tiles[pos.y][pos.x]) {
      TileType.WALL -> false
      TileType.PHASE_BARRIER -> activeRule == ActiveRule.PHASE_BARRIERS
      TileType.FLOOR,
      TileType.GOAL,
      TileType.TRIGGER_NODE -> true
    }
  }
}
