class_name LevelState
extends RefCounted

## Estado determinista y escalable para cartuchos 2D, 3D e Ilusión Óptica.
## Mantiene historial acotado para Undo / Reset sin perder estado de reglas ni cámara.

const MAX_HISTORY := 256

var level_data: Dictionary = {}
var rule_engine: RuleEngine = RuleEngine.new()
var initial_snapshot: Dictionary = {}
var current: Dictionary = {}
var history: Array[Dictionary] = []


func setup(p_level_data: Dictionary) -> void:
	level_data = p_level_data
	var boxes_copy: Array[Vector3i] = []
	for b in p_level_data.get("boxes", []):
		boxes_copy.append(b)

	var cam_cfg: Dictionary = p_level_data.get("camera", {})
	var init_yaw: float = float(cam_cfg.get("initialYawDeg", 0.0))
	var init_rules: Dictionary = p_level_data.get("rules", RuleEngine.DEFAULT_RULES).duplicate(true)

	initial_snapshot = {
		"player": p_level_data.get("player", Vector3i(1, 1, 0)),
		"boxes": boxes_copy,
		"moves": 0,
		"camera_yaw_deg": init_yaw,
		"optical_aligned": false,
		"rules": init_rules,
		"triggered_ids": [] as Array[String],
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
	return rule_engine.is_completed(level_data, current)


func apply_move(dir: Vector3i) -> Dictionary:
	return _dispatch_action({"type": "MOVE", "dir": dir})


func apply_camera_rotation(delta_deg: float) -> Dictionary:
	return _dispatch_action({"type": "ROTATE_CAMERA", "delta_deg": delta_deg})


func _dispatch_action(action: Dictionary) -> Dictionary:
	var result := rule_engine.evaluate_action(level_data, current, action)
	if not bool(result.get("changed", false)):
		return result

	if history.size() >= MAX_HISTORY:
		history.pop_front()
	history.append(_clone_snapshot(current))
	current = result["snapshot"]
	return result


func _clone_snapshot(snap: Dictionary) -> Dictionary:
	var cloned_boxes: Array[Vector3i] = []
	for b in snap["boxes"]:
		cloned_boxes.append(b)
	var cloned_trigs: Array[String] = []
	for t in snap.get("triggered_ids", []):
		cloned_trigs.append(str(t))
	return {
		"player": snap["player"],
		"boxes": cloned_boxes,
		"moves": int(snap["moves"]),
		"camera_yaw_deg": float(snap.get("camera_yaw_deg", 0.0)),
		"optical_aligned": bool(snap.get("optical_aligned", false)),
		"rules": (snap["rules"] as Dictionary).duplicate(true),
		"triggered_ids": cloned_trigs,
		"rule_broken": bool(snap.get("rule_broken", false)),
	}
