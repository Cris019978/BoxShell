class_name LevelLoader
extends RefCounted

## Cargador escalable de niveles JSON (+50 niveles) con índice ligero y caché acotada.

const INDEX_PATH := "res://data/levels/levels_index.json"
const MAX_CACHE_ENTRIES := 12

static var _cache: Dictionary = {}
static var _cache_order: Array[String] = []


static func load_catalog() -> Array[Dictionary]:
	var catalog: Array[Dictionary] = []
	var index_json := _read_json(INDEX_PATH)
	if index_json.is_empty():
		return catalog

	var entries: Array = index_json.get("levels", [])
	for i in range(entries.size()):
		var item = entries[i]
		if item is Dictionary:
			var rel_path := str(item.get("path", ""))
			catalog.append({
				"id": str(item.get("id", "level_%02d" % (i + 1))),
				"order": int(item.get("order", i + 1)),
				"title": str(item.get("title", "Cápsula %02d" % (i + 1))),
				"shellType": normalize_shell_type(str(item.get("shellType", "2D"))),
				"path": "res://data/%s" % rel_path,
			})
		elif item is String:
			var full_path := "res://data/%s" % item
			var raw := _read_json(full_path)
			if not raw.is_empty():
				catalog.append({
					"id": str(raw.get("id", "level_%02d" % (i + 1))),
					"order": int(raw.get("order", i + 1)),
					"title": str(raw.get("title", "Cápsula %02d" % (i + 1))),
					"shellType": normalize_shell_type(str(raw.get("shellType", raw.get("shellMode", "2D")))),
					"path": full_path,
				})

	catalog.sort_custom(func(a, b): return int(a.get("order", 0)) < int(b.get("order", 0)))
	return catalog


static func load_level_from_path(full_path: String) -> Dictionary:
	if _cache.has(full_path):
		return _cache[full_path].duplicate(true)

	var raw := _read_json(full_path)
	if raw.is_empty():
		return {}

	var parsed := parse_level(raw)
	_put_cache(full_path, parsed)
	return parsed.duplicate(true)


static func clear_cache() -> void:
	_cache.clear()
	_cache_order.clear()


static func _put_cache(key: String, value: Dictionary) -> void:
	if _cache.has(key):
		return
	if _cache_order.size() >= MAX_CACHE_ENTRIES:
		var oldest: String = _cache_order.pop_front()
		_cache.erase(oldest)
	_cache_order.append(key)
	_cache[key] = value


static func parse_level(raw: Dictionary) -> Dictionary:
	var raw_layers: Array = []
	if raw.has("layers") and raw["layers"] is Array:
		raw_layers = raw["layers"]
	elif raw.has("grid") and raw["grid"] is Array:
		raw_layers = [raw["grid"]]

	var layers: Array = []
	var player := Vector3i(1, 1, 0)
	var boxes: Array[Vector3i] = []
	var goals: Array[Vector3i] = []
	var triggers_pos: Array[Vector3i] = []
	var max_w := 0
	var max_h := 0

	for z in range(raw_layers.size()):
		var grid_rows: Array = raw_layers[z]
		max_h = maxi(max_h, grid_rows.size())
		var grid: Array = []
		for y in range(grid_rows.size()):
			var line := str(grid_rows[y])
			max_w = maxi(max_w, line.length())
			var row: Array[String] = []
			for x in range(line.length()):
				var ch := line.substr(x, 1)
				var pos := Vector3i(x, y, z)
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
						triggers_pos.append(pos)
						row.append("T")
					_:
						row.append(ch)
			grid.append(row)
		layers.append(grid)

	var triggers: Array = []
	if raw.has("triggers") and raw["triggers"] is Array:
		triggers = raw["triggers"]
	elif raw.get("ruleBreak", null) is Dictionary:
		# Compatibilidad automática con formato v1
		var rb: Dictionary = raw["ruleBreak"]
		var trig_type := str(rb.get("triggerType", "ON_MOVE_COUNT"))
		var new_rule := str(rb.get("newRule", "NORMAL"))
		var mut := {}
		if new_rule == "INVERT_CONTROLS":
			mut = {"movement.invert_controls": true}
		elif new_rule == "PHASE_BARRIERS":
			mut = {"collision.phase_barriers": true}
		triggers = [{
			"id": "legacy_break",
			"once": true,
			"when": {"type": trig_type, "value": int(rb.get("triggerValue", 3))},
			"mutations": mut,
		}]

	var initial_rules := RuleEngine.build_initial_rules(
		raw.get("rules", {}) if raw.get("rules", {}) is Dictionary else {},
		str(raw.get("baseRule", "NORMAL"))
	)

	var camera_cfg: Dictionary = raw.get("camera", {}) if raw.get("camera", {}) is Dictionary else {}
	var illusion_cfg: Dictionary = raw.get("illusion", {}) if raw.get("illusion", {}) is Dictionary else {}
	var shell_type := normalize_shell_type(str(raw.get("shellType", raw.get("shellMode", "2D"))))

	return {
		"schemaVersion": int(raw.get("schemaVersion", 2)),
		"id": str(raw.get("id", "level_01")),
		"order": int(raw.get("order", 1)),
		"title": str(raw.get("title", "Cápsula")),
		"shellType": shell_type,
		"rules": initial_rules,
		"triggers": triggers,
		"camera": {
			"initialYawDeg": float(camera_cfg.get("initialYawDeg", 0.0)),
			"pitchDeg": float(camera_cfg.get("pitchDeg", 38.0)),
			"fov": float(camera_cfg.get("fov", 32.0)),
		},
		"illusion": illusion_cfg,
		"width": max_w,
		"height": max_h,
		"depth": layers.size(),
		"layers": layers,
		"player": player,
		"boxes": boxes,
		"goals": goals,
		"triggers_pos": triggers_pos,
	}


static func normalize_shell_type(raw_type: String) -> String:
	match raw_type.to_upper():
		"MODE_3D", "3D":
			return "3D"
		"MODE_OPTICAL_ILLUSION", "OPTICAL_ILLUSION", "ILLUSION":
			return "OPTICAL_ILLUSION"
		_:
			return "2D"


static func _read_json(path: String) -> Dictionary:
	if not FileAccess.file_exists(path):
		push_error("BoxShell LevelLoader: No se encontró %s" % path)
		return {}
	var file := FileAccess.open(path, FileAccess.READ)
	if file == null:
		return {}
	var parsed = JSON.parse_string(file.get_as_text())
	file.close()
	return parsed if parsed is Dictionary else {}
