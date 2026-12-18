extends ShellBase

## Cartucho 2D ligero compatible con GL Compatibility.
## Lee reglas modulares desde snapshot.rules sin mostrar alertas ni textos en pantalla.

var level_data: Dictionary = {}
var snapshot: Dictionary = {}

var _pulse_time: float = 0.0
var _drag_active: bool = false
var _drag_start: Vector2 = Vector2.ZERO
var _drag_consumed: bool = false


func configure(p_level_data: Dictionary, p_snapshot: Dictionary) -> void:
	level_data = p_level_data
	snapshot = p_snapshot
	queue_redraw()


func apply_snapshot(p_snapshot: Dictionary) -> void:
	snapshot = p_snapshot
	queue_redraw()


func cleanup() -> void:
	super.cleanup()
	level_data = {}
	snapshot = {}


func _process(delta: float) -> void:
	_pulse_time += delta * 2.8
	queue_redraw()


func _unhandled_input(event: InputEvent) -> void:
	if event is InputEventScreenTouch:
		if event.pressed:
			_drag_active = true
			_drag_start = event.position
			_drag_consumed = false
		else:
			_drag_active = false
	elif event is InputEventScreenDrag and _drag_active and not _drag_consumed:
		var delta_vec: Vector2 = event.position - _drag_start
		if delta_vec.length() >= 48.0:
			_drag_consumed = true
			var dir := Vector3i.ZERO
			if absf(delta_vec.x) > absf(delta_vec.y):
				dir = Vector3i(1, 0, 0) if delta_vec.x > 0.0 else Vector3i(-1, 0, 0)
			else:
				dir = Vector3i(0, 1, 0) if delta_vec.y > 0.0 else Vector3i(0, -1, 0)
			action_requested.emit({"type": "MOVE", "dir": dir})
	elif event is InputEventKey and event.pressed and not event.echo:
		if event.keycode == KEY_UP or event.keycode == KEY_W:
			action_requested.emit({"type": "MOVE", "dir": Vector3i(0, -1, 0)})
		elif event.keycode == KEY_DOWN or event.keycode == KEY_S:
			action_requested.emit({"type": "MOVE", "dir": Vector3i(0, 1, 0)})
		elif event.keycode == KEY_LEFT or event.keycode == KEY_A:
			action_requested.emit({"type": "MOVE", "dir": Vector3i(-1, 0, 0)})
		elif event.keycode == KEY_RIGHT or event.keycode == KEY_D:
			action_requested.emit({"type": "MOVE", "dir": Vector3i(1, 0, 0)})


func _draw() -> void:
	if level_data.is_empty() or snapshot.is_empty():
		return

	var view_size := size
	var cols: int = int(level_data.get("width", 1))
	var rows: int = int(level_data.get("height", 1))
	if cols <= 0 or rows <= 0:
		return

	var max_w := view_size.x * 0.88
	var max_h := view_size.y * 0.92
	var cell := minf(max_w / float(cols), max_h / float(rows))
	var board_w := cell * float(cols)
	var board_h := cell * float(rows)
	var origin := Vector2((view_size.x - board_w) * 0.5, (view_size.y - board_h) * 0.5)

	var rules: Dictionary = snapshot.get("rules", {})
	var move_rules: Dictionary = rules.get("movement", {})
	var collision_rules: Dictionary = rules.get("collision", {})
	var rule_broken := bool(snapshot.get("rule_broken", false))
	var border_col := Color("#FF2E54") if rule_broken else Color("#2D3142")

	draw_rect(Rect2(origin - Vector2(10, 10), Vector2(board_w + 20, board_h + 20)), Color("#090A0E"), true)
	draw_rect(Rect2(origin - Vector2(10, 10), Vector2(board_w + 20, board_h + 20)), border_col, false, 3.0)

	var layers: Array = level_data.get("layers", [])
	if layers.is_empty():
		return
	var tiles: Array = layers[0]
	var pulse := 0.55 + 0.45 * sin(_pulse_time)
	var permeable := bool(collision_rules.get("phase_barriers", false))

	for y in range(tiles.size()):
		for x in range(tiles[y].size()):
			var cell_pos := origin + Vector2(x * cell, y * cell)
			var pad := cell * 0.06
			var rect := Rect2(cell_pos + Vector2(pad, pad), Vector2(cell - pad * 2.0, cell - pad * 2.0))
			draw_rect(rect, Color("#121318"), true)

			var ch := str(tiles[y][x])
			if ch == "#":
				var solid := bool(collision_rules.get("solid_walls", true))
				draw_rect(rect, Color("#242734") if solid else Color(0.14, 0.15, 0.2, 0.35), true)
				draw_rect(rect, Color("#3A3E52"), false, 1.5)
			elif ch == "G":
				var center := cell_pos + Vector2(cell * 0.5, cell * 0.5)
				draw_circle(center, cell * 0.34, Color(0.0, 0.898, 1.0, 0.22 * pulse))
				draw_arc(center, cell * 0.28, 0.0, TAU, 24, Color("#00E5FF"), 3.0)
			elif ch == "T":
				var center := cell_pos + Vector2(cell * 0.5, cell * 0.5)
				var t_col := Color("#FF2E54") if rule_broken else Color("#00E5FF")
				var r := cell * 0.26
				var pts := PackedVector2Array([
					center + Vector2(0, -r),
					center + Vector2(r, 0),
					center + Vector2(0, r),
					center + Vector2(-r, 0),
				])
				draw_colored_polygon(pts, Color(t_col.r, t_col.g, t_col.b, 0.25 * pulse))
				draw_polyline(pts + PackedVector2Array([pts[0]]), t_col, 2.5)
			elif ch == "W":
				var w_col := Color(0.0, 0.898, 1.0, 0.45) if permeable else Color("#FFB020")
				draw_rect(rect, Color(w_col.r, w_col.g, w_col.b, 0.14 if permeable else 0.28), true)
				draw_rect(rect, w_col, false, 2.0 if permeable else 3.5)

	var goals: Array = level_data.get("goals", [])
	for box in snapshot.get("boxes", []):
		var b_pos: Vector3i = box
		var on_goal := goals.has(b_pos)
		var b_rect := Rect2(
			origin + Vector2(b_pos.x * cell + cell * 0.15, b_pos.y * cell + cell * 0.15),
			Vector2(cell * 0.70, cell * 0.70)
		)
		draw_rect(b_rect, Color("#00E5FF") if on_goal else Color("#F4F5F7"), true)
		var inner := Rect2(
			origin + Vector2(b_pos.x * cell + cell * 0.34, b_pos.y * cell + cell * 0.34),
			Vector2(cell * 0.32, cell * 0.32)
		)
		draw_rect(inner, Color("#090A0E"), false, 2.5)

	var p: Vector3i = snapshot.get("player", Vector3i(1, 1, 0))
	var p_center := origin + Vector2((p.x + 0.5) * cell, (p.y + 0.5) * cell)
	var inverted := bool(move_rules.get("invert_controls", false)) or bool(move_rules.get("invert_horizontal", false))
	var p_col := Color("#FF2E54") if inverted else Color.WHITE
	var hex_pts := PackedVector2Array()
	for i in range(6):
		var angle := deg_to_rad(60.0 * i - 90.0)
		hex_pts.append(p_center + Vector2(cos(angle), sin(angle)) * (cell * 0.34))
	draw_colored_polygon(hex_pts, p_col)
