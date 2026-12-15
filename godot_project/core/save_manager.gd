class_name SaveManager
extends RefCounted

## Guardado 100% local y sin conexión en user://boxshell_progress.json.

const SAVE_PATH := "user://boxshell_progress.json"


static func load_progress() -> Dictionary:
	if not FileAccess.file_exists(SAVE_PATH):
		return {"unlocked_order": 1, "records": {}}
	var file := FileAccess.open(SAVE_PATH, FileAccess.READ)
	if file == null:
		return {"unlocked_order": 1, "records": {}}
	var parsed = JSON.parse_string(file.get_as_text())
	file.close()
	if parsed is Dictionary:
		return parsed
	return {"unlocked_order": 1, "records": {}}


static func record_completion(level_id: String, level_order: int, moves: int, total_levels: int) -> Dictionary:
	var data := load_progress()
	var records: Dictionary = data.get("records", {})
	var prev: Dictionary = records.get(level_id, {})
	var prev_best = prev.get("best_moves", null)
	var best_moves: int = moves if prev_best == null else mini(int(prev_best), moves)

	records[level_id] = {
		"completed": true,
		"best_moves": best_moves,
	}
	data["records"] = records
	data["unlocked_order"] = maxi(int(data.get("unlocked_order", 1)), mini(level_order + 1, total_levels))

	var file := FileAccess.open(SAVE_PATH, FileAccess.WRITE)
	if file != null:
		file.store_string(JSON.stringify(data, "\t"))
		file.close()
	return data
