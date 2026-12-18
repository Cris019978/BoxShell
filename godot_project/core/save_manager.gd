class_name SaveManager
extends RefCounted

## Guardado local atómico en user:// preparado para +50 niveles en 2D, 3D e Ilusiones Ópticas.

const SAVE_PATH := "user://boxshell_progress.json"
const SAVE_TMP_PATH := "user://boxshell_progress.tmp.json"


static func load_progress() -> Dictionary:
	if not FileAccess.file_exists(SAVE_PATH):
		return _default_save()
	var file := FileAccess.open(SAVE_PATH, FileAccess.READ)
	if file == null:
		return _default_save()
	var parsed = JSON.parse_string(file.get_as_text())
	file.close()
	if parsed is Dictionary:
		if not parsed.has("records"):
			parsed["records"] = {}
		if not parsed.has("stats"):
			parsed["stats"] = {"completed_total": 0, "by_shell_type": {}}
		return parsed
	return _default_save()


static func record_completion(
	level_id: String,
	level_order: int,
	shell_type: String,
	moves: int,
	total_levels: int,
) -> Dictionary:
	var data := load_progress()
	var records: Dictionary = data.get("records", {})
	var prev: Dictionary = records.get(level_id, {})
	var prev_best = prev.get("best_moves", null)
	var best_moves: int = moves if prev_best == null else mini(int(prev_best), moves)

	records[level_id] = {
		"completed": true,
		"best_moves": best_moves,
		"shell_type": shell_type,
	}
	data["records"] = records
	data["unlocked_order"] = maxi(int(data.get("unlocked_order", 1)), mini(level_order + 1, total_levels))
	data["stats"] = _compute_stats(records)

	_write_atomic(data)
	return data


static func _compute_stats(records: Dictionary) -> Dictionary:
	var total := 0
	var by_type := {"2D": 0, "3D": 0, "OPTICAL_ILLUSION": 0}
	for id in records.keys():
		var rec: Dictionary = records[id]
		if bool(rec.get("completed", false)):
			total += 1
			var st := str(rec.get("shell_type", "2D"))
			by_type[st] = int(by_type.get(st, 0)) + 1
	return {"completed_total": total, "by_shell_type": by_type}


static func _write_atomic(data: Dictionary) -> void:
	var file := FileAccess.open(SAVE_TMP_PATH, FileAccess.WRITE)
	if file == null:
		return
	file.store_string(JSON.stringify(data))
	file.close()

	var abs_tmp := ProjectSettings.globalize_path(SAVE_TMP_PATH)
	var abs_dst := ProjectSettings.globalize_path(SAVE_PATH)
	var err := DirAccess.rename_absolute(abs_tmp, abs_dst)
	if err != OK:
		# Fallback si la plataforma restringe rename entre rutas
		var fallback := FileAccess.open(SAVE_PATH, FileAccess.WRITE)
		if fallback != null:
			fallback.store_string(JSON.stringify(data))
			fallback.close()


static func _default_save() -> Dictionary:
	return {
		"schema_version": 2,
		"unlocked_order": 1,
		"stats": {"completed_total": 0, "by_shell_type": {"2D": 0, "3D": 0, "OPTICAL_ILLUSION": 0}},
		"records": {},
	}
