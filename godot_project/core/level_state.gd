class_name LevelState
extends RefCounted

## Estado mínimo e inmutable por paso del nivel actual con pila de historial para Undo y Reset.

var level_data: Dictionary = {}
var initial_snapshot: Dictionary = {}
var current: Dictionary = {}
var history: Array[Dictionary] = []


func setup(p_level_data: Dictionary) -> void:
	level_data = p_level_data
	var boxes_copy: Array[Vector2i] = []
	for b in p_level_data.get("boxes", []):
		boxes_copy.append(b)

	initial_snapshot = {
		"player": p_level_data.get("player", Vector2i(1, 1)),
		"boxes": boxes_copy,
		"moves": 0,
		"active_rule": p_level_data.get("baseRule", "NORMAL"),
		"rule_broken": false,
	}
	reset()


func reset() -> void:
	history.clear()
	current = _clone_snapshot(initial_snapshot)


func can_undo() -> bool:
	return not history.is_empty()


func undo() -> bool:
	if history.is_empty():
		return false
	current = history.pop_back()
	return true


func is_completed() -> bool:
	var goals: Array = level_data.get("goals", [])
	if goals.is_empty():
		return false
	var boxes: Array = current.get("boxes", [])
	for g in goals:
		if not boxes.has(g):
			return false
	return true


func step(raw_dir: Vector2i) -> Dictionary:
	if is_completed():
		return {"moved": false, "rule_just_broke": false, "completed": true}

	var active_rule: String = current["active_rule"]
	var effective_dir: Vector2i = -raw_dir if active_rule == "INVERT_CONTROLS" else raw_dir
	var player_pos: Vector2i = current["player"]
	var target: Vector2i = player_pos + effective_dir

	if not _is_walkable(target, active_rule):
		return {"moved": false, "rule_just_broke": false, "completed": false}

	var next_boxes: Array[Vector2i] = []
	for b in current["boxes"]:
		next_boxes.append(b)

	var box_idx: int = next_boxes.find(target)
	if box_idx != -1:
		var box_target: Vector2i = target + effective_dir
		if not _is_walkable(box_target, active_rule) or next_boxes.has(box_target):
			return {"moved": false, "rule_just_broke": false, "completed": false}
		next_boxes[box_idx] = box_target

	history.append(_clone_snapshot(current))

	var next_moves: int = int(current["moves"]) + 1
	var next_rule: String = active_rule
	var next_broken: bool = bool(current["rule_broken"])
	var rule_just_broke: bool = false

	var rb = level_data.get("ruleBreak", null)
	if rb is Dictionary and not next_broken:
		var trigger_type: String = rb.get("triggerType", "")
		var should_break: bool = false
		if trigger_type == "ON_MOVE_COUNT":
			should_break = next_moves >= int(rb.get("triggerValue", 3))
		elif trigger_type == "ON_TRIGGER_TILE":
			var triggers: Array = level_data.get("triggers", [])
			should_break = triggers.has(target)

		if should_break:
			next_rule = rb.get("newRule", active_rule)
			next_broken = true
			rule_just_broke = true

	current = {
		"player": target,
		"boxes": next_boxes,
		"moves": next_moves,
		"active_rule": next_rule,
		"rule_broken": next_broken,
	}

	return {
		"moved": true,
		"rule_just_broke": rule_just_broke,
		"completed": is_completed(),
	}


func _is_walkable(pos: Vector2i, active_rule: String) -> bool:
	var grid: Array = level_data.get("tiles", [])
	if pos.y < 0 or pos.y >= grid.size():
		return false
	var row: Array = grid[pos.y]
	if pos.x < 0 or pos.x >= row.size():
		return false

	var cell: String = row[pos.x]
	if cell == "#":
		return false
	if cell == "W":
		return active_rule == "PHASE_BARRIERS"
	return true


func _clone_snapshot(snap: Dictionary) -> Dictionary:
	var cloned_boxes: Array[Vector2i] = []
	for b in snap["boxes"]:
		cloned_boxes.append(b)
	return {
		"player": snap["player"],
		"boxes": cloned_boxes,
		"moves": int(snap["moves"]),
		"active_rule": str(snap["active_rule"]),
		"rule_broken": bool(snap["rule_broken"]),
	}
