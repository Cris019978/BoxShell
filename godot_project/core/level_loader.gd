class_name LevelLoader
extends RefCounted

## Cargador local de niveles desde archivos JSON en res://data/levels/.

const INDEX_PATH := "res://data/levels/levels_index.json"


static func load_all_levels() -> Array[Dictionary]:
	var levels: Array[Dictionary] = []
	var index_json := _read_json(INDEX_PATH)
	if index_json.is_empty():
		return levels

	for rel_path in index_json.get("levels", []):
		var full_path := "res://data/%s" % str(rel_path)
		var raw := _read_json(full_path)
		if not raw.is_empty():
			levels.append(_parse_level(raw))

	levels.sort_custom(func(a, b): return int(a.get("order", 0)) < int(b.get("order", 0)))
	return levels


static func _read_json(path: String) -> Dictionary:
	if not FileAccess.file_exists(path):
		push_error("BoxShell LevelLoader: No se encontró %s" % path)
		return {}
	var file := FileAccess.open(path, FileAccess.READ)
	if file == null:
		return {}
	var text := file.get_as_text()
	file.close()
	var parsed = JSON.parse_string(text)
	if parsed is Dictionary:
		return parsed
	return {}


static func _parse_level(raw: Dictionary) -> Dictionary:
	var grid_rows: Array = raw.get("grid", [])
	var tiles: Array = []
	var player := Vector2i(1, 1)
	var boxes: Array[Vector2i] = []
	var goals: Array[Vector2i] = []
	var triggers: Array[Vector2i] = []

	for y in range(grid_rows.size()):
		var line: String = str(grid_rows[y])
		var row: Array[String] = []
		for x in range(line.length()):
			var ch := line.substr(x, 1)
			var pos := Vector2i(x, y)
			match ch:
				"P":
					player = pos
					row.append(".")
				"B":
					boxes.append(pos)
					row.append(".")
				"G":
					goals.append(pos)
					row.append("G")
				"T":
					triggers.append(pos)
					row.append("T")
				_:
					row.append(ch)
		tiles.append(row)

	return {
		"id": str(raw.get("id", "level_01")),
		"order": int(raw.get("order", 1)),
		"title": str(raw.get("title", "Cápsula")),
		"subtitle": str(raw.get("subtitle", "")),
		"shellMode": str(raw.get("shellMode", "MODE_2D")),
		"baseRule": str(raw.get("baseRule", "NORMAL")),
		"baseRuleDescription": str(raw.get("baseRuleDescription", "")),
		"ruleBreak": raw.get("ruleBreak", null),
		"width": int(tiles[0].size()) if tiles.size() > 0 else 0,
		"height": tiles.size(),
		"tiles": tiles,
		"player": player,
		"boxes": boxes,
		"goals": goals,
		"triggers": triggers,
	}
