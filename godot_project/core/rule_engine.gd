class_name RuleEngine
extends RefCounted

## Motor de reglas modular y desacoplado para BoxShell.
## Evalúa reglas combinables (movement, collision, space_bounds, win_condition)
## y dispara `rule_broken` de forma silenciosa al activarse disparadores en tiempo real.

signal rule_broken(event: Dictionary)

const DEFAULT_RULES := {
	"movement": {
		"step_size": 1,
		"invert_controls": false,
		"invert_horizontal": false,
		"invert_vertical": false,
	},
	"collision": {
		"phase_barriers": false,
		"solid_walls": true,
		"box_ghost_barriers": false,
	},
	"space_bounds": {
		"wrap_around": false,
		"camera_yaw_step": 45.0,
		"lock_camera": false,
	},
	"win_condition": {
		"type": "BOXES_ON_GOALS",
		"target_yaw_deg": 0.0,
		"tolerance_deg": 12.0,
	},
}


static func build_initial_rules(raw_rules: Dictionary, legacy_base_rule: String = "NORMAL") -> Dictionary:
	var merged := _deep_copy_dict(DEFAULT_RULES)
	for category in raw_rules.keys():
		if raw_rules[category] is Dictionary and merged.has(category):
			for k in raw_rules[category].keys():
				merged[category][k] = raw_rules[category][k]
		else:
			merged[category] = raw_rules[category]

	# Compatibilidad con esquema v1
	if legacy_base_rule == "INVERT_CONTROLS":
		merged["movement"]["invert_controls"] = true
	elif legacy_base_rule == "PHASE_BARRIERS":
		merged["collision"]["phase_barriers"] = true

	return merged


func evaluate_action(level_data: Dictionary, snapshot: Dictionary, action: Dictionary) -> Dictionary:
	var rules: Dictionary = snapshot.get("rules", DEFAULT_RULES)
	if is_completed(level_data, snapshot):
		return {"changed": false, "rule_just_broke": false, "completed": true, "snapshot": snapshot}

	var action_type: String = str(action.get("type", "MOVE"))
	var next_player: Vector3i = snapshot["player"]
	var next_boxes: Array[Vector3i] = []
	for b in snapshot["boxes"]:
		next_boxes.append(b)
	var next_moves: int = int(snapshot["moves"])
	var next_yaw: float = float(snapshot.get("camera_yaw_deg", 0.0))
	var next_rules: Dictionary = _deep_copy_dict(rules)
	var next_triggered: Array[String] = []
	for tid in snapshot.get("triggered_ids", []):
		next_triggered.append(str(tid))
	var next_broken: bool = bool(snapshot.get("rule_broken", false))

	var changed := false

	if action_type == "ROTATE_CAMERA":
		var bounds: Dictionary = next_rules.get("space_bounds", {})
		if bool(bounds.get("lock_camera", false)):
			return {"changed": false, "rule_just_broke": false, "completed": false, "snapshot": snapshot}
		var delta_deg: float = float(action.get("delta_deg", 0.0))
		if absf(delta_deg) > 0.01:
			next_yaw = fposmod(next_yaw + delta_deg, 360.0)
			changed = true
	elif action_type == "MOVE":
		var raw_dir: Vector3i = action.get("dir", Vector3i.ZERO)
		if raw_dir == Vector3i.ZERO:
			return {"changed": false, "rule_just_broke": false, "completed": false, "snapshot": snapshot}

		var effective_dir := _apply_movement_rules(raw_dir, next_rules.get("movement", {}))
		var target := _resolve_target_pos(level_data, next_player, effective_dir, next_rules.get("space_bounds", {}))
		if not _is_walkable(level_data, target, next_rules, false):
			return {"changed": false, "rule_just_broke": false, "completed": false, "snapshot": snapshot}

		var box_idx := next_boxes.find(target)
		if box_idx != -1:
			var box_target := _resolve_target_pos(level_data, target, effective_dir, next_rules.get("space_bounds", {}))
			if not _is_walkable(level_data, box_target, next_rules, true) or next_boxes.has(box_target):
				return {"changed": false, "rule_just_broke": false, "completed": false, "snapshot": snapshot}
			next_boxes[box_idx] = box_target

		next_player = target
		next_moves += 1
		changed = true

	if not changed:
		return {"changed": false, "rule_just_broke": false, "completed": false, "snapshot": snapshot}

	var next_aligned := _check_optical_alignment(next_yaw, next_rules.get("win_condition", {}))

	# Evaluar todos los disparadores modulares
	var broke_mutations: Array[Dictionary] = []
	var triggers: Array = level_data.get("triggers", [])
	for trig in triggers:
		if not (trig is Dictionary):
			continue
		var trig_id := str(trig.get("id", ""))
		var once := bool(trig.get("once", true))
		if once and trig_id != "" and next_triggered.has(trig_id):
			continue

		if _is_trigger_satisfied(trig.get("when", {}), level_data, next_player, next_boxes, next_moves, next_yaw, next_aligned):
			if trig_id != "" and not next_triggered.has(trig_id):
				next_triggered.append(trig_id)
			var mutations: Dictionary = trig.get("mutations", {})
			_apply_mutations(next_rules, mutations)
			next_broken = true
			broke_mutations.append({"trigger_id": trig_id, "mutations": mutations})

	# Recalcular alineación óptica por si la mutación cambió target_yaw_deg o tolerance_deg
	next_aligned = _check_optical_alignment(next_yaw, next_rules.get("win_condition", {}))

	var next_snapshot := {
		"player": next_player,
		"boxes": next_boxes,
		"moves": next_moves,
		"camera_yaw_deg": next_yaw,
		"optical_aligned": next_aligned,
		"rules": next_rules,
		"triggered_ids": next_triggered,
		"rule_broken": next_broken,
	}

	var rule_just_broke := not broke_mutations.is_empty()
	if rule_just_broke:
		rule_broken.emit({
			"level_id": level_data.get("id", ""),
			"move": next_moves,
			"events": broke_mutations,
		})

	return {
		"changed": true,
		"rule_just_broke": rule_just_broke,
		"completed": is_completed(level_data, next_snapshot),
		"snapshot": next_snapshot,
	}


func is_completed(level_data: Dictionary, snapshot: Dictionary) -> bool:
	var win_cfg: Dictionary = snapshot.get("rules", {}).get("win_condition", {})
	var win_type: String = str(win_cfg.get("type", "BOXES_ON_GOALS"))
	var goals: Array = level_data.get("goals", [])
	var boxes: Array = snapshot.get("boxes", [])

	match win_type:
		"PLAYER_ON_GOAL":
			return goals.has(snapshot.get("player"))
		"OPTICAL_ALIGNMENT":
			return bool(snapshot.get("optical_aligned", false))
		"BOXES_AND_ALIGNMENT":
			return _all_boxes_on_goals(goals, boxes) and bool(snapshot.get("optical_aligned", false))
		_:
			return _all_boxes_on_goals(goals, boxes)


func _all_boxes_on_goals(goals: Array, boxes: Array) -> bool:
	if goals.is_empty():
		return false
	for g in goals:
		if not boxes.has(g):
			return false
	return true


func _apply_movement_rules(raw_dir: Vector3i, move_rules: Dictionary) -> Vector3i:
	var dir := raw_dir
	if bool(move_rules.get("invert_controls", false)):
		dir = -dir
	else:
		if bool(move_rules.get("invert_horizontal", false)):
			dir.x = -dir.x
		if bool(move_rules.get("invert_vertical", false)):
			dir.y = -dir.y
	var step_size: int = maxi(1, int(move_rules.get("step_size", 1)))
	return dir * step_size


func _resolve_target_pos(level_data: Dictionary, origin: Vector3i, delta: Vector3i, bounds: Dictionary) -> Vector3i:
	var pos := origin + delta
	if bool(bounds.get("wrap_around", false)):
		var w: int = int(level_data.get("width", 1))
		var h: int = int(level_data.get("height", 1))
		var d: int = int(level_data.get("depth", 1))
		if w > 2 and pos.x <= 0:
			pos.x = w - 2
		elif w > 2 and pos.x >= w - 1:
			pos.x = 1
		if h > 2 and pos.y <= 0:
			pos.y = h - 2
		elif h > 2 and pos.y >= h - 1:
			pos.y = 1
		if d > 1:
			pos.z = posmod(pos.z, d)
	return pos


func _is_walkable(level_data: Dictionary, pos: Vector3i, rules: Dictionary, is_box: bool) -> bool:
	var layers: Array = level_data.get("layers", [])
	if pos.z < 0 or pos.z >= layers.size():
		return false
	var grid: Array = layers[pos.z]
	if pos.y < 0 or pos.y >= grid.size():
		return false
	var row: Array = grid[pos.y]
	if pos.x < 0 or pos.x >= row.size():
		return false

	var cell: String = str(row[pos.x])
	var collision: Dictionary = rules.get("collision", {})
	if cell == "#":
		return not bool(collision.get("solid_walls", true))
	if cell == "W":
		if is_box and bool(collision.get("box_ghost_barriers", false)):
			return true
		return bool(collision.get("phase_barriers", false))
	if cell == " ":
		return false
	return true


func _is_trigger_satisfied(
	when_cfg: Dictionary,
	level_data: Dictionary,
	player: Vector3i,
	boxes: Array[Vector3i],
	moves: int,
	yaw_deg: float,
	aligned: bool,
) -> bool:
	var t_type := str(when_cfg.get("type", ""))
	match t_type:
		"ON_MOVE_COUNT":
			return moves >= int(when_cfg.get("value", 1))
		"ON_TRIGGER_TILE":
			return level_data.get("triggers_pos", []).has(player)
		"ON_OPTICAL_ALIGNMENT":
			return aligned
		"ON_CAMERA_ANGLE":
			var target_deg := float(when_cfg.get("target_deg", 0.0))
			var tol := float(when_cfg.get("tolerance_deg", 15.0))
			return _angular_distance_deg(yaw_deg, target_deg) <= tol
		"ON_BOX_ON_GOAL":
			var goals: Array = level_data.get("goals", [])
			var count := 0
			for b in boxes:
				if goals.has(b):
					count += 1
			return count >= int(when_cfg.get("count", 1))
		_:
			return false


func _apply_mutations(rules: Dictionary, mutations: Dictionary) -> void:
	for path_key in mutations.keys():
		var key_str := str(path_key)
		if key_str == "toggle" and mutations[path_key] is Array:
			for toggle_path in mutations[path_key]:
				_toggle_rule_path(rules, str(toggle_path))
			continue

		var parts := key_str.split(".")
		if parts.size() == 2:
			var cat := parts[0]
			var prop := parts[1]
			if not rules.has(cat) or not (rules[cat] is Dictionary):
				rules[cat] = {}
			rules[cat][prop] = mutations[path_key]


func _toggle_rule_path(rules: Dictionary, path_str: String) -> void:
	var parts := path_str.split(".")
	if parts.size() == 2 and rules.has(parts[0]) and rules[parts[0]] is Dictionary:
		var current_val = rules[parts[0]].get(parts[1], false)
		if current_val is bool:
			rules[parts[0]][parts[1]] = not current_val


func _check_optical_alignment(yaw_deg: float, win_cfg: Dictionary) -> bool:
	var win_type := str(win_cfg.get("type", "BOXES_ON_GOALS"))
	if win_type != "OPTICAL_ALIGNMENT" and win_type != "BOXES_AND_ALIGNMENT":
		return false
	var target := float(win_cfg.get("target_yaw_deg", 0.0))
	var tol := float(win_cfg.get("tolerance_deg", 12.0))
	return _angular_distance_deg(yaw_deg, target) <= tol


static func _angular_distance_deg(a: float, b: float) -> float:
	var diff := fposmod(a - b + 180.0, 360.0) - 180.0
	return absf(diff)


static func _deep_copy_dict(src: Dictionary) -> Dictionary:
	return src.duplicate(true)
