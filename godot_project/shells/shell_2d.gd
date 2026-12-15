extends ShellBase

## Módulo Shell 2D básico con dibujo vectorial rápido (GL Compatibility),
## gestos swipe táctiles y efecto visual al romperse una regla a mitad del puzzle.

var level_data: Dictionary = {}
var snapshot: Dictionary = {}

var _glitch_alpha: float = 0.0
var _shake_strength: float = 0.0
var _pulse_time: float = 0.0
var _drag_active: bool = false
var _drag_start: Vector2 = Vector2.ZERO
var _drag_consumed: bool = false


func configure(p_level_data: Dictionary, p_snapshot: Dictionary) -> void:
	level_data = p_level_data
	snapshot = p_snapshot
	_glitch_alpha = 0.0
	_shake_strength = 0.0
	queue_redraw()


func update_snapshot(p_snapshot: Dictionary) -> void:
	snapshot = p_snapshot
	queue_redraw()


func play_rule_break_effect() -> void:
	_glitch_alpha = 1.0
	_shake_strength = 16.0
	queue_redraw()


func _process(delta: float) -> void:
	_pulse_time += delta * 3.0
	if _glitch_alpha > 0.0:
		_glitch_alpha = maxf(0.0, _glitch_alpha - delta * 1.8)
	if _shake_strength > 0.0:
		_shake_strength = maxf(0.0, _shake_strength - delta * 42.0)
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
			if absf(delta_vec.x) > absf(delta_vec.y):
				direction_input.emit(Vector2i(1, 0) if delta_vec.x > 0.0 else Vector2i(-1, 0))
			else:
				direction_input.emit(Vector2i(0, 1) if delta_vec.y > 0.0 else Vector2i(0, -1))
	elif event is InputEventKey and event.pressed and not event.echo:
		if event.keycode == KEY_UP or event.keycode == KEY_W:
			direction_input.emit(Vector2i(0, -1))
		elif event.keycode == KEY_DOWN or event.keycode == KEY_S:
			direction_input.emit(Vector2i(0, 1))
		elif event.keycode == KEY_LEFT or event.keycode == KEY_A:
			direction_input.emit(Vector2i(-1, 0))
		elif event.keycode == KEY_RIGHT or event.keycode == KEY_D:
			direction_input.emit(Vector2i(1, 0))


func _draw() -> void:
	if level_data.is_empty() or snapshot.is_empty():
		return

	var vp_size := get_viewport_rect().size
	var cols: int = int(level_data.get("width", 1))
	var rows: int = int(level_data.get("height", 1))
	if cols <= 0 or rows <= 0:
		return

	var max_w := vp_size.x * 0.86
	var max_h := vp_size.y * 0.44
	var cell := minf(max_w / float(cols), max_h / float(rows))
	var board_w := cell * float(cols)
	var board_h := cell * float(rows)

	var shake_x := sin(_pulse_time * 18.0) * _shake_strength if _shake_strength > 0.1 else 0.0
	var origin := Vector2((vp_size.x - board_w) * 0.5 + shake_x, vp_size.y * 0.25)

	var rule_broken := bool(snapshot.get("rule_broken", false))
	var active_rule := str(snapshot.get("active_rule", "NORMAL"))
	var border_col := Color("#FF2E54") if rule_broken else Color("#2D3142")

	# Marco exterior del Shell
	draw_rect(Rect2(origin - Vector2(10, 10), Vector2(board_w + 20, board_h + 20)), Color("#090A0E"), true)
	draw_rect(Rect2(origin - Vector2(10, 10), Vector2(board_w + 20, board_h + 20)), border_col, false, 3.0)

	var tiles: Array = level_data.get("tiles", [])
	var pulse := 0.55 + 0.45 * sin(_pulse_time)

	for y in range(rows):
		for x in range(cols):
			var cell_pos := origin + Vector2(x * cell, y * cell)
			var pad := cell * 0.06
			var rect := Rect2(cell_pos + Vector2(pad, pad), Vector2(cell - pad * 2.0, cell - pad * 2.0))
			draw_rect(rect, Color("#121318"), true)

			var ch := str(tiles[y][x])
			if ch == "#":
				draw_rect(rect, Color("#242734"), true)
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
				var permeable := active_rule == "PHASE_BARRIERS"
				var w_col := Color(0.0, 0.898, 1.0, 0.45) if permeable else Color("#FFB020")
				draw_rect(rect, Color(w_col.r, w_col.g, w_col.b, 0.14 if permeable else 0.28), true)
				draw_rect(rect, w_col, false, 2.0 if permeable else 3.5)

	# Cajas núcleo
	var goals: Array = level_data.get("goals", [])
	for box in snapshot.get("boxes", []):
		var b_pos: Vector2i = box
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

	# Jugador (hexágono BoxShell)
	var p: Vector2i = snapshot.get("player", Vector2i(1, 1))
	var p_center := origin + Vector2((p.x + 0.5) * cell, (p.y + 0.5) * cell)
	var p_col := Color("#FF2E54") if active_rule == "INVERT_CONTROLS" else Color.WHITE
	var hex_pts := PackedVector2Array()
	for i in range(6):
		var angle := deg_to_rad(60.0 * i - 90.0)
		hex_pts.append(p_center + Vector2(cos(angle), sin(angle)) * (cell * 0.34))
	draw_colored_polygon(hex_pts, p_col)

	# Efecto visual de fractura de regla
	if _glitch_alpha > 0.01:
		draw_rect(Rect2(origin, Vector2(board_w, board_h)), Color(1.0, 0.18, 0.33, 0.28 * _glitch_alpha), true)
		for i in range(6):
			var line_y := origin.y + board_h * ((float(i) + 0.5) / 6.0)
			var col := Color(0.0, 0.9, 1.0, 0.75 * _glitch_alpha) if i % 2 == 0 else Color(1.0, 0.18, 0.33, 0.75 * _glitch_alpha)
			draw_line(Vector2(origin.x, line_y), Vector2(origin.x + board_w, line_y), col, 3.0)
