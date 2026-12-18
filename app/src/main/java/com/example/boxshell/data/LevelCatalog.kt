package com.example.boxshell.data

/**
 * Catálogo base de 52 niveles listo para escalar más allá de 50 cápsulas.
 * Los niveles 01-03 cuentan con JSON jugable local en assets/levels/ para pruebas inmediatas;
 * del 04 al 52 están indexados por id para cargarse dentro de Godot 4 (`res://data/levels/`).
 */
object LevelCatalog {

  const val TOTAL_LEVELS = 52

  private val baseEntries: List<LevelCatalogItem> = buildList {
    for (order in 1..TOTAL_LEVELS) {
      val id = "level_${order.toString().padStart(2, '0')}"
      val mode =
        when (order) {
          in 1..14 -> GameMode.MODE_2D
          in 15..28 -> GameMode.MODE_3D
          in 29..40 -> GameMode.ILLUSIONS
          else -> GameMode.RULE_BREAK
        }
      val title =
        when (order) {
          1 -> "Cápsula 01"
          2 -> "Cápsula 02"
          3 -> "Cápsula 03"
          else -> "Cápsula ${order.toString().padStart(2, '0')}"
        }
      add(
        LevelCatalogItem(
          id = id,
          order = order,
          title = title,
          mode = mode,
          isLocalShellPlayable = order in 1..3,
        ),
      )
    }
  }

  fun all(): List<LevelCatalogItem> = baseEntries

  fun findById(levelId: String): LevelCatalogItem? = baseEntries.firstOrNull { it.id == levelId }

  fun mergeWithProgress(progress: UserProgressSnapshot): List<LevelCatalogItem> =
    baseEntries.map { item ->
      item.copy(
        isUnlocked = item.order <= progress.unlockedOrder,
        isCompleted = item.id in progress.completedIds,
        bestElapsedMs = progress.bestElapsedByLevel[item.id],
        bestMoves = progress.bestMovesByLevel[item.id],
      )
    }
}
