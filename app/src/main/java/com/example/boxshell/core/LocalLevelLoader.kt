package com.example.boxshell.core

import android.content.Context
import org.json.JSONObject

/**
 * Cargador local de niveles desde archivos JSON en assets (equivalente a res://levels/).
 */
class LocalLevelLoader(private val context: Context) {

  fun loadAllLevels(): List<LevelDefinition> {
    val indexJson = readAssetText("levels/levels_index.json")
    val indexObj = JSONObject(indexJson)
    val pathsArray = indexObj.getJSONArray("levels")
    val result = mutableListOf<LevelDefinition>()
    for (i in 0 until pathsArray.length()) {
      val path = pathsArray.getString(i)
      val levelJson = readAssetText(path)
      result.add(parseLevelJson(levelJson))
    }
    return result.sortedBy { it.order }
  }

  private fun readAssetText(assetPath: String): String =
    context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }

  companion object {
    fun parseLevelJson(rawJson: String): LevelDefinition {
      val obj = JSONObject(rawJson)
      val id = obj.getString("id")
      val order = obj.getInt("order")
      val title = obj.getString("title")
      val subtitle = obj.getString("subtitle")
      val shellMode = ShellMode.valueOf(obj.getString("shellMode"))
      val baseRule = ActiveRule.valueOf(obj.getString("baseRule"))
      val baseRuleDescription = obj.getString("baseRuleDescription")

      val ruleBreak =
        if (obj.isNull("ruleBreak")) {
          null
        } else {
          val rb = obj.getJSONObject("ruleBreak")
          RuleBreakSpec(
            triggerType = RuleBreakTriggerType.valueOf(rb.getString("triggerType")),
            triggerValue = rb.getInt("triggerValue"),
            newRule = ActiveRule.valueOf(rb.getString("newRule")),
            headline = rb.getString("headline"),
            description = rb.getString("description"),
          )
        }

      val gridArray = obj.getJSONArray("grid")
      val rows = mutableListOf<String>()
      for (r in 0 until gridArray.length()) {
        rows.add(gridArray.getString(r))
      }

      val height = rows.size
      val width = rows.maxOfOrNull { it.length } ?: 0

      var playerPos = GridPos(1, 1)
      val boxes = mutableSetOf<GridPos>()
      val goals = mutableSetOf<GridPos>()
      val triggerTiles = mutableSetOf<GridPos>()

      val tiles =
        rows.mapIndexed { y, rowStr ->
          List(width) { x ->
            val ch = rowStr.getOrElse(x) { '#' }
            val pos = GridPos(x, y)
            when (ch) {
              '#' -> TileType.WALL
              'G' -> {
                goals.add(pos)
                TileType.GOAL
              }
              'T' -> {
                triggerTiles.add(pos)
                TileType.TRIGGER_NODE
              }
              'W' -> TileType.PHASE_BARRIER
              'P' -> {
                playerPos = pos
                TileType.FLOOR
              }
              'B' -> {
                boxes.add(pos)
                TileType.FLOOR
              }
              else -> TileType.FLOOR
            }
          }
        }

      return LevelDefinition(
        id = id,
        order = order,
        title = title,
        subtitle = subtitle,
        shellMode = shellMode,
        baseRule = baseRule,
        baseRuleDescription = baseRuleDescription,
        ruleBreak = ruleBreak,
        width = width,
        height = height,
        tiles = tiles,
        initialPlayer = playerPos,
        initialBoxes = boxes,
        goals = goals,
        triggerTiles = triggerTiles,
      )
    }
  }
}
