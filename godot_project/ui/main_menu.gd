extends Control

## Interfaz nueva redondeada y suave de BoxShell (5 vistas fieles a los mockups),
## con portadas generadas por nivel, botones X de salida, sin recuadros al tocar
## y deslizar hacia abajo para cerrar la pantalla de detalle.

enum Screen { INTRO, MAIN_HUB, OVERVIEW, DETAIL, CONFIG }

var current_screen: Screen = Screen.INTRO
var selected_category: int = 0
var selected_shell_slot: int = 0

var _root_bg: ColorRect = null
var _view_container: Control = null
var _detail_sheet: Control = null
var _detail_drag_active: bool = false
var _detail_drag_y: float = 0.0


func _ready() -> void:
	GameSession.reload_data()
	_root_bg = ColorRect.new()
	_root_bg.set_anchors_preset(Control.PRESET_FULL_RECT)
	_root_bg.color = SoftUiStyle.MATTE_CHARCOAL
	add_child(_root_bg)

	_view_container = Control.new()
	_view_container.set_anchors_preset(Control.PRESET_FULL_RECT)
	add_child(_view_container)

	_render_screen()


func _switch_to(screen: Screen) -> void:
	current_screen = screen
	_render_screen()


func _render_screen() -> void:
	for c in _view_container.get_children():
		c.queue_free()
	_detail_sheet = null

	match current_screen:
		Screen.INTRO:
			_root_bg.color = SoftUiStyle.MATTE_CHARCOAL
			_build_intro_screen()
		Screen.MAIN_HUB:
			_root_bg.color = SoftUiStyle.MID_GRAPHITE
			_build_main_hub()
		Screen.OVERVIEW:
			_root_bg.color = SoftUiStyle.MATTE_CHARCOAL
			_build_overview_screen()
		Screen.DETAIL:
			_root_bg.color = SoftUiStyle.MATTE_CHARCOAL
			_build_detail_screen()
		Screen.CONFIG:
			_root_bg.color = SoftUiStyle.MID_GRAPHITE
			_build_config_screen()


func _selected_entry() -> Dictionary:
	if GameSession.catalog.is_empty():
		return {"id": "level_01", "order": 1, "title": "Primera Cápsula", "shellType": "2D"}
	var idx := clampi(GameSession.selected_level_index, 0, GameSession.catalog.size() - 1)
	return GameSession.catalog[idx]


func _completed_count() -> int:
	var records: Dictionary = GameSession.progress.get("records", {})
	var count := 0
	for e in GameSession.catalog:
		var rec: Dictionary = records.get(str(e.get("id", "")), {})
		if bool(rec.get("completed", false)):
			count += 1
	return count


func _make_pill(text: String, min_w: float, h: float = 28.0, bg: Color = SoftUiStyle.SOFT_PILL, fg: Color = SoftUiStyle.MATTE_CHARCOAL) -> Button:
	var btn := Button.new()
	btn.text = text
	btn.custom_minimum_size = Vector2(min_w, h)
	btn.add_theme_font_size_override("font_size", 14)
	SoftUiStyle.style_flat_button(btn, bg, fg, 50)
	return btn


func _make_cover_rect(level_id: String, radius: int = 24) -> Control:
	var panel := PanelContainer.new()
	panel.clip_children = CanvasItem.CLIP_CHILDREN_AND_DRAW
	panel.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.MATTE_CHARCOAL, radius))
	var tex_rect := TextureRect.new()
	tex_rect.texture = SoftUiStyle.get_cover_texture(level_id)
	tex_rect.expand_mode = TextureRect.EXPAND_IGNORE_SIZE
	tex_rect.stretch_mode = TextureRect.STRETCH_KEEP_ASPECT_COVERED
	tex_rect.set_anchors_preset(Control.PRESET_FULL_RECT)
	panel.add_child(tex_rect)
	return panel


func _build_intro_screen() -> void:
	var entry := _selected_entry()
	var margin := MarginContainer.new()
	margin.set_anchors_preset(Control.PRESET_FULL_RECT)
	margin.add_theme_constant_override("margin_left", 28)
	margin.add_theme_constant_override("margin_right", 28)
	margin.add_theme_constant_override("margin_top", 56)
	margin.add_theme_constant_override("margin_bottom", 36)
	_view_container.add_child(margin)

	var vbox := VBoxContainer.new()
	vbox.add_theme_constant_override("separation", 14)
	margin.add_child(vbox)

	var header_col := VBoxContainer.new()
	header_col.add_theme_constant_override("separation", 10)
	vbox.add_child(header_col)

	var p1 := _make_pill("BOXSHELL", 130, 30)
	p1.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	header_col.add_child(p1)
	var p2 := _make_pill("Veyra Team", 190, 30)
	p2.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	header_col.add_child(p2)
	var p3 := _make_pill("100% Local", 140, 26)
	p3.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	header_col.add_child(p3)

	var cover := _make_cover_rect(str(entry.get("id", "level_01")), 28)
	cover.size_flags_vertical = Control.SIZE_EXPAND_FILL
	vbox.add_child(cover)

	var enter_btn := _make_pill("Entrar", 0, 64)
	enter_btn.add_theme_font_size_override("font_size", 18)
	enter_btn.pressed.connect(func(): _switch_to(Screen.MAIN_HUB))
	vbox.add_child(enter_btn)


func _build_main_hub() -> void:
	var entry := _selected_entry()
	var outer := VBoxContainer.new()
	outer.set_anchors_preset(Control.PRESET_FULL_RECT)
	outer.add_theme_constant_override("separation", 0)
	_view_container.add_child(outer)

	var body_margin := MarginContainer.new()
	body_margin.size_flags_vertical = Control.SIZE_EXPAND_FILL
	body_margin.add_theme_constant_override("margin_left", 24)
	body_margin.add_theme_constant_override("margin_right", 24)
	body_margin.add_theme_constant_override("margin_top", 52)
	body_margin.add_theme_constant_override("margin_bottom", 18)
	outer.add_child(body_margin)

	var col := VBoxContainer.new()
	col.add_theme_constant_override("separation", 18)
	body_margin.add_child(col)

	var top_sq := _make_pill("", 44, 44)
	SoftUiStyle.style_flat_button(top_sq, SoftUiStyle.SOFT_PILL, SoftUiStyle.MATTE_CHARCOAL, 12)
	top_sq.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	top_sq.pressed.connect(func(): _switch_to(Screen.OVERVIEW))
	col.add_child(top_sq)

	var banner := PanelContainer.new()
	banner.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.MATTE_CHARCOAL, 26))
	col.add_child(banner)

	var b_margin := MarginContainer.new()
	b_margin.add_theme_constant_override("margin_left", 22)
	b_margin.add_theme_constant_override("margin_right", 22)
	b_margin.add_theme_constant_override("margin_top", 22)
	b_margin.add_theme_constant_override("margin_bottom", 22)
	banner.add_child(b_margin)

	var b_col := VBoxContainer.new()
	b_col.add_theme_constant_override("separation", 10)
	b_margin.add_child(b_col)

	var bp1 := _make_pill("BOXSHELL", 110, 26)
	bp1.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	bp1.pressed.connect(func(): _switch_to(Screen.CONFIG))
	b_col.add_child(bp1)

	var bp2 := _make_pill("Veyra Team · %d/%d" % [_completed_count(), GameSession.catalog.size()], 190, 28)
	bp2.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	bp2.pressed.connect(func(): _switch_to(Screen.CONFIG))
	b_col.add_child(bp2)

	var bp3 := _make_pill("Sin conexión", 130, 28)
	bp3.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	bp3.pressed.connect(func(): _switch_to(Screen.CONFIG))
	b_col.add_child(bp3)

	var cat_row := HBoxContainer.new()
	cat_row.add_theme_constant_override("separation", 10)
	col.add_child(cat_row)
	var cats := ["2D", "3D", "Óptica", "Todo"]
	for i in range(cats.size()):
		var cb := _make_pill(cats[i], 0, 32, SoftUiStyle.SOFT_PILL if i == selected_category else Color(0.87, 0.87, 0.87, 0.72))
		cb.size_flags_horizontal = Control.SIZE_EXPAND_FILL
		var idx := i
		cb.pressed.connect(func():
			selected_category = idx
			_render_screen()
		)
		cat_row.add_child(cb)

	var center_card := PanelContainer.new()
	center_card.size_flags_vertical = Control.SIZE_EXPAND_FILL
	center_card.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.MATTE_CHARCOAL, 28))
	col.add_child(center_card)

	var cc_margin := MarginContainer.new()
	cc_margin.add_theme_constant_override("margin_left", 24)
	cc_margin.add_theme_constant_override("margin_right", 24)
	cc_margin.add_theme_constant_override("margin_top", 24)
	cc_margin.add_theme_constant_override("margin_bottom", 24)
	center_card.add_child(cc_margin)

	var cc_col := VBoxContainer.new()
	cc_col.alignment = BoxContainer.ALIGNMENT_END
	cc_col.add_theme_constant_override("separation", 10)
	cc_margin.add_child(cc_col)

	var c1 := _make_pill(str(entry.get("title", "Primera Cápsula")), 160, 28)
	c1.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	c1.pressed.connect(func(): _switch_to(Screen.CONFIG))
	cc_col.add_child(c1)

	var c2 := _make_pill("Nivel %d" % int(entry.get("order", 1)), 96, 28)
	c2.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	c2.pressed.connect(func(): _switch_to(Screen.CONFIG))
	cc_col.add_child(c2)

	# Dock inferior oscuro con 4 botones circulares + botón central de juego
	var dock := PanelContainer.new()
	dock.custom_minimum_size = Vector2(0, 96)
	dock.add_theme_stylebox_override("panel", SoftUiStyle.make_top_rounded_box(SoftUiStyle.MATTE_CHARCOAL, 26))
	outer.add_child(dock)

	var dock_row := HBoxContainer.new()
	dock_row.alignment = BoxContainer.ALIGNMENT_CENTER
	dock_row.add_theme_constant_override("separation", 24)
	dock.add_child(dock_row)

	var b_intro := _make_pill("", 34, 34)
	b_intro.pressed.connect(func(): _switch_to(Screen.INTRO))
	dock_row.add_child(b_intro)

	var b_over := _make_pill("", 34, 34)
	b_over.pressed.connect(func(): _switch_to(Screen.OVERVIEW))
	dock_row.add_child(b_over)

	var b_play := _make_pill("", 68, 68)
	b_play.pressed.connect(_start_selected_level)
	dock_row.add_child(b_play)

	var b_det := _make_pill("", 34, 34)
	b_det.pressed.connect(func(): _switch_to(Screen.DETAIL))
	dock_row.add_child(b_det)

	var b_cfg := _make_pill("", 34, 34)
	b_cfg.pressed.connect(func(): _switch_to(Screen.CONFIG))
	dock_row.add_child(b_cfg)


func _build_overview_screen() -> void:
	var entry := _selected_entry()
	var outer := VBoxContainer.new()
	outer.set_anchors_preset(Control.PRESET_FULL_RECT)
	outer.add_theme_constant_override("separation", 0)
	_view_container.add_child(outer)

	var top_margin := MarginContainer.new()
	top_margin.size_flags_vertical = Control.SIZE_EXPAND_FILL
	top_margin.add_theme_constant_override("margin_left", 20)
	top_margin.add_theme_constant_override("margin_right", 20)
	top_margin.add_theme_constant_override("margin_top", 52)
	top_margin.add_theme_constant_override("margin_bottom", 20)
	outer.add_child(top_margin)

	var top_box := Control.new()
	top_margin.add_child(top_box)

	var cover := _make_cover_rect(str(entry.get("id", "level_01")), 24)
	cover.set_anchors_preset(Control.PRESET_FULL_RECT)
	top_box.add_child(cover)

	var exit_btn := _make_pill("X", 44, 44, SoftUiStyle.SOFT_GRAPHITE, SoftUiStyle.SOFT_PILL)
	SoftUiStyle.style_flat_button(exit_btn, SoftUiStyle.SOFT_GRAPHITE, SoftUiStyle.SOFT_PILL, 12)
	exit_btn.position = Vector2(10, 10)
	exit_btn.pressed.connect(func(): _switch_to(Screen.MAIN_HUB))
	top_box.add_child(exit_btn)

	var det_btn := _make_pill("", 44, 44, SoftUiStyle.SOFT_GRAPHITE, SoftUiStyle.SOFT_PILL)
	SoftUiStyle.style_flat_button(det_btn, SoftUiStyle.SOFT_GRAPHITE, SoftUiStyle.SOFT_PILL, 12)
	det_btn.set_anchors_preset(Control.PRESET_TOP_RIGHT)
	det_btn.offset_left = -54
	det_btn.offset_right = -10
	det_btn.offset_top = 10
	det_btn.offset_bottom = 54
	det_btn.pressed.connect(func(): _switch_to(Screen.DETAIL))
	top_box.add_child(det_btn)

	var bottom_sheet := PanelContainer.new()
	bottom_sheet.size_flags_vertical = Control.SIZE_EXPAND_FILL
	bottom_sheet.add_theme_stylebox_override("panel", SoftUiStyle.make_top_rounded_box(SoftUiStyle.MID_GRAPHITE, 30))
	outer.add_child(bottom_sheet)

	var bm := MarginContainer.new()
	bm.add_theme_constant_override("margin_left", 20)
	bm.add_theme_constant_override("margin_right", 20)
	bm.add_theme_constant_override("margin_top", 20)
	bm.add_theme_constant_override("margin_bottom", 24)
	bottom_sheet.add_child(bm)

	var bcol := VBoxContainer.new()
	bcol.add_theme_constant_override("separation", 14)
	bm.add_child(bcol)

	var hcard := _make_pill("BoxShell · %d/%d" % [_completed_count(), GameSession.catalog.size()], 0, 74, SoftUiStyle.SOFT_GRAPHITE, SoftUiStyle.SOFT_PILL)
	SoftUiStyle.style_flat_button(hcard, SoftUiStyle.SOFT_GRAPHITE, SoftUiStyle.SOFT_PILL, 20, 1)
	hcard.pressed.connect(func(): _switch_to(Screen.CONFIG))
	bcol.add_child(hcard)

	var pair_row := HBoxContainer.new()
	pair_row.size_flags_vertical = Control.SIZE_EXPAND_FILL
	pair_row.add_theme_constant_override("separation", 14)
	bcol.add_child(pair_row)

	var c_left := _make_pill("Shell 2D", 0, 0, SoftUiStyle.SOFT_GRAPHITE, SoftUiStyle.SOFT_PILL)
	SoftUiStyle.style_flat_button(c_left, SoftUiStyle.SOFT_GRAPHITE, SoftUiStyle.SOFT_PILL, 22, 1)
	c_left.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	c_left.pressed.connect(func(): _switch_to(Screen.CONFIG))
	pair_row.add_child(c_left)

	var c_right := _make_pill("Shell 3D", 0, 0, SoftUiStyle.SOFT_GRAPHITE, SoftUiStyle.SOFT_PILL)
	SoftUiStyle.style_flat_button(c_right, SoftUiStyle.SOFT_GRAPHITE, SoftUiStyle.SOFT_PILL, 22, 1)
	c_right.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	c_right.pressed.connect(func(): _switch_to(Screen.CONFIG))
	pair_row.add_child(c_right)


func _build_detail_screen() -> void:
	var entry := _selected_entry()
	_detail_sheet = VBoxContainer.new()
	_detail_sheet.set_anchors_preset(Control.PRESET_FULL_RECT)
	(_detail_sheet as VBoxContainer).add_theme_constant_override("separation", 0)
	_view_container.add_child(_detail_sheet)

	var handle_wrap := CenterContainer.new()
	handle_wrap.custom_minimum_size = Vector2(0, 72)
	_detail_sheet.add_child(handle_wrap)

	var handle := _make_pill("", 56, 7, SoftUiStyle.SOFT_BORDER)
	handle.pressed.connect(func(): _switch_to(Screen.MAIN_HUB))
	handle_wrap.add_child(handle)

	var sheet := PanelContainer.new()
	sheet.size_flags_vertical = Control.SIZE_EXPAND_FILL
	sheet.add_theme_stylebox_override("panel", SoftUiStyle.make_top_rounded_box(SoftUiStyle.MID_GRAPHITE, 30))
	_detail_sheet.add_child(sheet)

	var sm := MarginContainer.new()
	sm.add_theme_constant_override("margin_left", 22)
	sm.add_theme_constant_override("margin_right", 22)
	sm.add_theme_constant_override("margin_top", 22)
	sm.add_theme_constant_override("margin_bottom", 28)
	sheet.add_child(sm)

	var scol := VBoxContainer.new()
	scol.add_theme_constant_override("separation", 20)
	sm.add_child(scol)

	var cover := _make_cover_rect(str(entry.get("id", "level_01")), 24)
	cover.size_flags_vertical = Control.SIZE_EXPAND_FILL
	scol.add_child(cover)

	var open_btn := _make_pill("#0%d · Abrir" % int(entry.get("order", 1)), 140, 38)
	open_btn.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	open_btn.pressed.connect(func(): _switch_to(Screen.CONFIG))
	scol.add_child(open_btn)

	var info_row := HBoxContainer.new()
	info_row.add_theme_constant_override("separation", 16)
	scol.add_child(info_row)

	var left_col := VBoxContainer.new()
	left_col.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	left_col.add_theme_constant_override("separation", 10)
	info_row.add_child(left_col)

	var right_col := VBoxContainer.new()
	right_col.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	right_col.add_theme_constant_override("separation", 10)
	info_row.add_child(right_col)

	for lbl in ["Núcleo", "Modo", "Hechos", "Guardado"]:
		var p := _make_pill(lbl, 96, 26)
		p.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
		left_col.add_child(p)

	var vals := [
		str(entry.get("title", "Primera Cápsula")),
		"---",
		"%d / %d" % [_completed_count(), GameSession.catalog.size()],
		"Local",
	]
	for v in vals:
		var p := _make_pill(v, 120, 26)
		p.size_flags_horizontal = Control.SIZE_SHRINK_END
		right_col.add_child(p)


func _build_config_screen() -> void:
	var entry := _selected_entry()
	var outer := VBoxContainer.new()
	outer.set_anchors_preset(Control.PRESET_FULL_RECT)
	outer.add_theme_constant_override("separation", 16)
	_view_container.add_child(outer)

	var header := PanelContainer.new()
	header.size_flags_vertical = Control.SIZE_EXPAND_FILL
	header.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.MATTE_CHARCOAL, 28))
	outer.add_child(header)

	var hm := MarginContainer.new()
	hm.add_theme_constant_override("margin_left", 24)
	hm.add_theme_constant_override("margin_right", 24)
	hm.add_theme_constant_override("margin_top", 52)
	hm.add_theme_constant_override("margin_bottom", 24)
	header.add_child(hm)

	var hcol := VBoxContainer.new()
	hcol.add_theme_constant_override("separation", 18)
	hm.add_child(hcol)

	var top_btns := HBoxContainer.new()
	hcol.add_child(top_btns)

	var exit_btn := _make_pill("X", 44, 44)
	SoftUiStyle.style_flat_button(exit_btn, SoftUiStyle.SOFT_PILL, SoftUiStyle.MATTE_CHARCOAL, 12)
	exit_btn.pressed.connect(func(): _switch_to(Screen.MAIN_HUB))
	top_btns.add_child(exit_btn)

	var spacer := Control.new()
	spacer.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	top_btns.add_child(spacer)

	var det_btn := _make_pill("", 44, 44)
	SoftUiStyle.style_flat_button(det_btn, SoftUiStyle.SOFT_PILL, SoftUiStyle.MATTE_CHARCOAL, 12)
	det_btn.pressed.connect(func(): _switch_to(Screen.DETAIL))
	top_btns.add_child(det_btn)

	var t_pill := _make_pill(str(entry.get("title", "Cápsula")), 180, 28)
	t_pill.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	hcol.add_child(t_pill)

	var body_m := MarginContainer.new()
	body_m.size_flags_vertical = Control.SIZE_EXPAND_FILL
	body_m.add_theme_constant_override("margin_left", 24)
	body_m.add_theme_constant_override("margin_right", 24)
	body_m.add_theme_constant_override("margin_bottom", 32)
	outer.add_child(body_m)

	var bcol := VBoxContainer.new()
	bcol.add_theme_constant_override("separation", 16)
	body_m.add_child(bcol)

	# 3 botones de módulo Shell sin especificar qué pasará en el nivel
	var slot_row := HBoxContainer.new()
	slot_row.add_theme_constant_override("separation", 12)
	bcol.add_child(slot_row)
	var slots := ["2D", "3D", "Óptica"]
	for i in range(slots.size()):
		var sb := _make_pill(slots[i], 0, 64, SoftUiStyle.MATTE_CHARCOAL, SoftUiStyle.SOFT_PILL)
		SoftUiStyle.style_flat_button(sb, SoftUiStyle.MATTE_CHARCOAL, SoftUiStyle.SOFT_PILL, 16, 2 if i == selected_shell_slot else 0)
		sb.size_flags_horizontal = Control.SIZE_EXPAND_FILL
		var s_idx := i
		sb.pressed.connect(func():
			selected_shell_slot = s_idx
			_render_screen()
		)
		slot_row.add_child(sb)

	# Cuadros de selección de nivel
	var lvl_row := HBoxContainer.new()
	lvl_row.add_theme_constant_override("separation", 10)
	bcol.add_child(lvl_row)
	for i in range(GameSession.catalog.size()):
		var lvl: Dictionary = GameSession.catalog[i]
		var lb := _make_pill("%d" % int(lvl.get("order", i + 1)), 54, 54, SoftUiStyle.MATTE_CHARCOAL, SoftUiStyle.SOFT_PILL)
		SoftUiStyle.style_flat_button(lb, SoftUiStyle.MATTE_CHARCOAL, SoftUiStyle.SOFT_PILL, 14, 2 if i == GameSession.selected_level_index else 0)
		var l_idx := i
		lb.pressed.connect(func():
			GameSession.selected_level_index = l_idx
			_render_screen()
		)
		lvl_row.add_child(lb)

	var cta_row := HBoxContainer.new()
	cta_row.add_theme_constant_override("separation", 14)
	bcol.add_child(cta_row)

	var close_circle := _make_pill("X", 54, 54)
	close_circle.pressed.connect(func(): _switch_to(Screen.MAIN_HUB))
	cta_row.add_child(close_circle)

	var play_pill := _make_pill("Jugar", 0, 54)
	play_pill.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	play_pill.pressed.connect(_start_selected_level)
	cta_row.add_child(play_pill)


func _unhandled_input(event: InputEvent) -> void:
	if current_screen != Screen.DETAIL or _detail_sheet == null:
		return
	if event is InputEventScreenTouch:
		if event.pressed:
			_detail_drag_active = true
			_detail_drag_y = 0.0
		else:
			if _detail_drag_active and _detail_drag_y >= 120.0:
				_switch_to(Screen.MAIN_HUB)
			else:
				_detail_sheet.position.y = 0.0
			_detail_drag_active = false
	elif event is InputEventScreenDrag and _detail_drag_active:
		_detail_drag_y = maxf(0.0, _detail_drag_y + event.relative.y)
		_detail_sheet.position.y = _detail_drag_y


func _start_selected_level() -> void:
	get_tree().change_scene_to_file("res://shells/shell_container.tscn")
