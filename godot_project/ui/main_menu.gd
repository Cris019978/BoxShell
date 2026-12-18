extends Control

## Interfaz redondeada y suave de BoxShell en Godot 4, calibrada 1:1 con la vista Android:
## - Tarjeta central 1:1 sin deformaciones ni estiramientos verticales
## - Dock inferior con círculos exactos y botón central flotante
## - Portadas generadas por nivel, botones X de salida, sin recuadros al tocar
## - Deslizar hacia abajo para cerrar en la pantalla de detalle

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


func _safe_top_px() -> int:
	var win_h := float(DisplayServer.window_get_size().y)
	var vp_h := maxf(get_viewport_rect().size.y, 1280.0)
	var safe_pos_y := float(DisplayServer.get_display_safe_area().position.y)
	if win_h > 0.0 and safe_pos_y > 0.0:
		return int(clampf((safe_pos_y / win_h) * vp_h + 16.0, 48.0, 140.0))
	return 52


func _safe_bottom_px() -> int:
	var win_size := DisplayServer.window_get_size()
	var safe := DisplayServer.get_display_safe_area()
	var vp_h := maxf(get_viewport_rect().size.y, 1280.0)
	if win_size.y > 0 and safe.size.y > 0:
		var inset_px := float(win_size.y - (safe.position.y + safe.size.y))
		if inset_px > 0.0:
			return int(clampf((inset_px / float(win_size.y)) * vp_h + 12.0, 20.0, 96.0))
	return 28


func _side_frame_padding() -> int:
	var vp_w := get_viewport_rect().size.x
	if vp_w > 980.0:
		return int((vp_w - 940.0) * 0.5)
	return 0


func _make_root_frame() -> Control:
	var side := _side_frame_padding()
	if side <= 0:
		var full := Control.new()
		full.set_anchors_preset(Control.PRESET_FULL_RECT)
		_view_container.add_child(full)
		return full

	var m := MarginContainer.new()
	m.set_anchors_preset(Control.PRESET_FULL_RECT)
	m.add_theme_constant_override("margin_left", side)
	m.add_theme_constant_override("margin_right", side)
	_view_container.add_child(m)

	var inner := Control.new()
	m.add_child(inner)
	return inner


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


func _make_action_pill(
	text: String,
	min_w: float,
	h: float,
	font_size: int = 22,
	bg: Color = SoftUiStyle.SOFT_PILL,
	fg: Color = SoftUiStyle.MATTE_CHARCOAL,
	align_left: bool = true
) -> Button:
	var btn := Button.new()
	btn.text = text
	btn.custom_minimum_size = Vector2(min_w, h)
	btn.size_flags_vertical = Control.SIZE_SHRINK_CENTER
	btn.add_theme_font_size_override("font_size", font_size)
	btn.alignment = HORIZONTAL_ALIGNMENT_LEFT if align_left else HORIZONTAL_ALIGNMENT_CENTER
	btn.text_overrun_behavior = TextServer.OVERRUN_TRIM_ELLIPSIS
	var sb := SoftUiStyle.make_box(bg, int(ceilf(h * 0.5)))
	sb.content_margin_left = 24
	sb.content_margin_right = 24
	btn.add_theme_stylebox_override("normal", sb)
	btn.add_theme_stylebox_override("hover", sb)
	btn.add_theme_stylebox_override("pressed", sb)
	btn.add_theme_stylebox_override("disabled", SoftUiStyle.make_box(Color(bg.r, bg.g, bg.b, 0.45), int(ceilf(h * 0.5))))
	btn.add_theme_stylebox_override("focus", StyleBoxEmpty.new())
	btn.add_theme_color_override("font_color", fg)
	btn.add_theme_color_override("font_hover_color", fg)
	btn.add_theme_color_override("font_pressed_color", fg)
	btn.add_theme_color_override("font_focus_color", fg)
	btn.focus_mode = Control.FOCUS_NONE
	return btn


func _make_cover_rect(level_id: String, radius: int = 48) -> PanelContainer:
	var panel := PanelContainer.new()
	panel.clip_children = CanvasItem.CLIP_CHILDREN_AND_DRAW
	panel.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.MATTE_CHARCOAL, radius))
	var tex_rect := TextureRect.new()
	tex_rect.texture = SoftUiStyle.get_cover_texture(level_id)
	tex_rect.expand_mode = TextureRect.EXPAND_IGNORE_SIZE
	tex_rect.stretch_mode = TextureRect.STRETCH_KEEP_ASPECT_COVERED
	tex_rect.set_anchors_preset(Control.PRESET_FULL_RECT)
	tex_rect.mouse_filter = Control.MOUSE_FILTER_IGNORE
	panel.add_child(tex_rect)
	return panel


func _make_overlay_button(parent: Control, callback: Callable) -> Button:
	var btn := Button.new()
	btn.set_anchors_preset(Control.PRESET_FULL_RECT)
	SoftUiStyle.clear_button_chrome(btn)
	btn.pressed.connect(callback)
	parent.add_child(btn)
	return btn


# ---------------------------------------------------------------------------
# PANTALLA 1: INTRO HERO (Portada + Botón Entrar)
# ---------------------------------------------------------------------------
func _build_intro_screen() -> void:
	var frame := _make_root_frame()
	var entry := _selected_entry()

	var margin := MarginContainer.new()
	margin.set_anchors_preset(Control.PRESET_FULL_RECT)
	margin.add_theme_constant_override("margin_left", 48)
	margin.add_theme_constant_override("margin_right", 48)
	margin.add_theme_constant_override("margin_top", _safe_top_px() + 16)
	margin.add_theme_constant_override("margin_bottom", _safe_bottom_px() + 24)
	frame.add_child(margin)

	var vbox := VBoxContainer.new()
	vbox.add_theme_constant_override("separation", 28)
	margin.add_child(vbox)

	var header_col := VBoxContainer.new()
	header_col.add_theme_constant_override("separation", 20)
	vbox.add_child(header_col)

	var row1 := HBoxContainer.new()
	row1.add_theme_constant_override("separation", 18)
	header_col.add_child(row1)

	var dot := Panel.new()
	dot.custom_minimum_size = Vector2(36, 36)
	dot.size_flags_vertical = Control.SIZE_SHRINK_CENTER
	dot.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.SOFT_PILL, 18))
	row1.add_child(dot)

	row1.add_child(SoftUiStyle.make_pill_panel("BOXSHELL", 210, 44, 22))

	var p2 := SoftUiStyle.make_pill_panel("Veyra Team", 340, 48, 22)
	p2.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	header_col.add_child(p2)

	var p3 := SoftUiStyle.make_pill_panel("100% Local", 240, 44, 22)
	p3.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	header_col.add_child(p3)

	var p4 := SoftUiStyle.make_pill_panel("", 196, 16, 16)
	p4.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	header_col.add_child(p4)

	var cover := _make_cover_rect(str(entry.get("id", "level_01")), 48)
	cover.size_flags_vertical = Control.SIZE_EXPAND_FILL
	vbox.add_child(cover)

	# Botón ancho redondeado "Entrar" con círculo oscuro a la derecha
	var cta_wrap := PanelContainer.new()
	cta_wrap.custom_minimum_size = Vector2(0, 108)
	cta_wrap.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.SOFT_PILL, 54))
	vbox.add_child(cta_wrap)

	var cta_margin := MarginContainer.new()
	cta_margin.mouse_filter = Control.MOUSE_FILTER_IGNORE
	cta_margin.add_theme_constant_override("margin_left", 42)
	cta_margin.add_theme_constant_override("margin_right", 20)
	cta_wrap.add_child(cta_margin)

	var cta_row := HBoxContainer.new()
	cta_row.mouse_filter = Control.MOUSE_FILTER_IGNORE
	cta_wrap.get_child(0).add_child(cta_row)

	var cta_lbl := Label.new()
	cta_lbl.text = "Entrar"
	cta_lbl.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	cta_lbl.vertical_alignment = VERTICAL_ALIGNMENT_CENTER
	cta_lbl.add_theme_font_size_override("font_size", 28)
	cta_lbl.add_theme_color_override("font_color", SoftUiStyle.MATTE_CHARCOAL)
	cta_row.add_child(cta_lbl)

	var cta_circle := Panel.new()
	cta_circle.custom_minimum_size = Vector2(56, 56)
	cta_circle.size_flags_vertical = Control.SIZE_SHRINK_CENTER
	cta_circle.mouse_filter = Control.MOUSE_FILTER_IGNORE
	cta_circle.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.MATTE_CHARCOAL, 28))
	cta_row.add_child(cta_circle)

	_make_overlay_button(cta_wrap, func(): _switch_to(Screen.MAIN_HUB))


# ---------------------------------------------------------------------------
# PANTALLA 2: MAIN HUB (Calibrada 1:1 con el Preview de Android)
# ---------------------------------------------------------------------------
func _build_main_hub() -> void:
	var frame := _make_root_frame()
	var entry := _selected_entry()

	var outer := VBoxContainer.new()
	outer.set_anchors_preset(Control.PRESET_FULL_RECT)
	outer.add_theme_constant_override("separation", 0)
	frame.add_child(outer)

	var body_margin := MarginContainer.new()
	body_margin.size_flags_vertical = Control.SIZE_EXPAND_FILL
	body_margin.add_theme_constant_override("margin_left", 40)
	body_margin.add_theme_constant_override("margin_right", 40)
	body_margin.add_theme_constant_override("margin_top", _safe_top_px())
	body_margin.add_theme_constant_override("margin_bottom", 28)
	outer.add_child(body_margin)

	var col := VBoxContainer.new()
	col.add_theme_constant_override("separation", 28)
	body_margin.add_child(col)

	# Cuadro redondeado superior izquierdo (sin estiramiento)
	var top_sq := SoftUiStyle.make_squircle_button(60, 18, 84, SoftUiStyle.SOFT_PILL)
	top_sq.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	top_sq.pressed.connect(func(): _switch_to(Screen.OVERVIEW))
	col.add_child(top_sq)

	# Tarjeta oscura superior con 3 píldoras
	var banner := PanelContainer.new()
	banner.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.MATTE_CHARCOAL, 44))
	col.add_child(banner)

	var b_margin := MarginContainer.new()
	b_margin.mouse_filter = Control.MOUSE_FILTER_IGNORE
	b_margin.add_theme_constant_override("margin_left", 40)
	b_margin.add_theme_constant_override("margin_right", 40)
	b_margin.add_theme_constant_override("margin_top", 40)
	b_margin.add_theme_constant_override("margin_bottom", 40)
	banner.add_child(b_margin)

	var b_col := VBoxContainer.new()
	b_col.mouse_filter = Control.MOUSE_FILTER_IGNORE
	b_col.add_theme_constant_override("separation", 22)
	b_margin.add_child(b_col)

	var bp1 := SoftUiStyle.make_pill_panel("BOXSHELL", 176, 40, 22)
	bp1.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	b_col.add_child(bp1)

	var bp2 := SoftUiStyle.make_pill_panel("Veyra Team · %d/%d" % [_completed_count(), GameSession.catalog.size()], 340, 44, 22)
	bp2.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	b_col.add_child(bp2)

	var bp3 := SoftUiStyle.make_pill_panel("Sin conexión", 228, 44, 22)
	bp3.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	b_col.add_child(bp3)

	_make_overlay_button(banner, func(): _switch_to(Screen.CONFIG))

	# Fila de 4 píldoras de filtro
	var cat_row := HBoxContainer.new()
	cat_row.add_theme_constant_override("separation", 18)
	col.add_child(cat_row)
	var cats := ["2D", "3D", "Óptica", "Todo"]
	for i in range(cats.size()):
		var bg := SoftUiStyle.SOFT_PILL if i == selected_category else Color(0.875, 0.875, 0.875, 0.72)
		var cb := _make_action_pill(cats[i], 0, 52, 22, bg, SoftUiStyle.MATTE_CHARCOAL, true)
		cb.size_flags_horizontal = Control.SIZE_EXPAND_FILL
		var idx := i
		cb.pressed.connect(func():
			selected_category = idx
			_render_screen()
		)
		cat_row.add_child(cb)

	# Tarjeta central CUADRADA 1:1 centrada en el hueco disponible (nunca estirada)
	var center_zone := MarginContainer.new()
	center_zone.size_flags_vertical = Control.SIZE_EXPAND_FILL
	center_zone.add_theme_constant_override("margin_left", 44)
	center_zone.add_theme_constant_override("margin_right", 44)
	center_zone.add_theme_constant_override("margin_top", 12)
	center_zone.add_theme_constant_override("margin_bottom", 12)
	col.add_child(center_zone)

	var aspect := AspectRatioContainer.new()
	aspect.ratio = 1.0
	aspect.stretch_mode = AspectRatioContainer.STRETCH_FIT
	aspect.alignment_horizontal = AspectRatioContainer.ALIGNMENT_CENTER
	aspect.alignment_vertical = AspectRatioContainer.ALIGNMENT_CENTER
	center_zone.add_child(aspect)

	var center_card := Panel.new()
	center_card.clip_children = CanvasItem.CLIP_CHILDREN_AND_DRAW
	center_card.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.MATTE_CHARCOAL, 48))
	aspect.add_child(center_card)

	# Punto blanco arriba a la izquierda
	var top_dot := Panel.new()
	top_dot.mouse_filter = Control.MOUSE_FILTER_IGNORE
	top_dot.position = Vector2(38, 38)
	top_dot.size = Vector2(46, 46)
	top_dot.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.SOFT_PILL, 23))
	center_card.add_child(top_dot)

	# Dos píldoras abajo a la izquierda
	var cc_col := VBoxContainer.new()
	cc_col.mouse_filter = Control.MOUSE_FILTER_IGNORE
	cc_col.set_anchors_preset(Control.PRESET_BOTTOM_LEFT)
	cc_col.offset_left = 38
	cc_col.offset_bottom = -42
	cc_col.offset_top = -142
	cc_col.offset_right = 380
	cc_col.alignment = BoxContainer.ALIGNMENT_END
	cc_col.add_theme_constant_override("separation", 18)
	center_card.add_child(cc_col)

	var c1 := SoftUiStyle.make_pill_panel(str(entry.get("title", "Primera Cápsula")), 240, 40, 22)
	c1.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	cc_col.add_child(c1)

	var c2 := SoftUiStyle.make_pill_panel("Nivel %d" % int(entry.get("order", 1)), 152, 40, 22)
	c2.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	cc_col.add_child(c2)

	# Pestaña vertical inferior derecha con aro oscuro (igual que el Preview)
	var tab_pill := Panel.new()
	tab_pill.mouse_filter = Control.MOUSE_FILTER_IGNORE
	tab_pill.set_anchors_preset(Control.PRESET_BOTTOM_RIGHT)
	tab_pill.offset_left = -118
	tab_pill.offset_right = -42
	tab_pill.offset_top = -126
	tab_pill.offset_bottom = 0
	tab_pill.add_theme_stylebox_override("panel", SoftUiStyle.make_custom_box(SoftUiStyle.SOFT_PILL, 38, 38, 0, 0))
	center_card.add_child(tab_pill)

	var tab_ring := Panel.new()
	tab_ring.mouse_filter = Control.MOUSE_FILTER_IGNORE
	tab_ring.position = Vector2(12, 12)
	tab_ring.size = Vector2(52, 52)
	tab_ring.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.MATTE_CHARCOAL, 26, 4, SoftUiStyle.SOFT_PILL))
	tab_pill.add_child(tab_ring)

	_make_overlay_button(center_card, func(): _switch_to(Screen.CONFIG))

	# Dock inferior oscuro con 4 círculos exactos + botón central flotante
	var dock_wrap := Control.new()
	dock_wrap.custom_minimum_size = Vector2(0, 152 + _safe_bottom_px())
	outer.add_child(dock_wrap)

	var dock_bar := PanelContainer.new()
	dock_bar.set_anchors_preset(Control.PRESET_BOTTOM_WIDE)
	dock_bar.offset_top = -(132 + _safe_bottom_px())
	dock_bar.offset_bottom = 0
	dock_bar.add_theme_stylebox_override("panel", SoftUiStyle.make_top_rounded_box(SoftUiStyle.MATTE_CHARCOAL, 44))
	dock_wrap.add_child(dock_bar)

	var dock_margin := MarginContainer.new()
	dock_margin.add_theme_constant_override("margin_left", 36)
	dock_margin.add_theme_constant_override("margin_right", 36)
	dock_margin.add_theme_constant_override("margin_bottom", _safe_bottom_px())
	dock_bar.add_child(dock_margin)

	var dock_row := HBoxContainer.new()
	dock_margin.add_child(dock_row)

	var left_pair := HBoxContainer.new()
	left_pair.size_flags_vertical = Control.SIZE_SHRINK_CENTER
	left_pair.add_theme_constant_override("separation", 18)
	dock_row.add_child(left_pair)

	var b_intro := SoftUiStyle.make_circle_button(44, 72)
	b_intro.pressed.connect(func(): _switch_to(Screen.INTRO))
	left_pair.add_child(b_intro)

	var b_over := SoftUiStyle.make_circle_button(44, 72)
	b_over.pressed.connect(func(): _switch_to(Screen.OVERVIEW))
	left_pair.add_child(b_over)

	var dock_spacer := Control.new()
	dock_spacer.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	dock_spacer.mouse_filter = Control.MOUSE_FILTER_IGNORE
	dock_row.add_child(dock_spacer)

	var right_pair := HBoxContainer.new()
	right_pair.size_flags_vertical = Control.SIZE_SHRINK_CENTER
	right_pair.add_theme_constant_override("separation", 18)
	dock_row.add_child(right_pair)

	var b_det := SoftUiStyle.make_circle_button(44, 72)
	b_det.pressed.connect(func(): _switch_to(Screen.DETAIL))
	right_pair.add_child(b_det)

	var b_cfg := SoftUiStyle.make_circle_button(44, 72)
	b_cfg.pressed.connect(func(): _switch_to(Screen.CONFIG))
	right_pair.add_child(b_cfg)

	# Botón central grande circular flotando sobre el borde del dock
	var play_center := CenterContainer.new()
	play_center.set_anchors_preset(Control.PRESET_TOP_WIDE)
	play_center.offset_top = -18
	play_center.offset_bottom = 114
	play_center.mouse_filter = Control.MOUSE_FILTER_IGNORE
	dock_wrap.add_child(play_center)

	var b_play := SoftUiStyle.make_circle_button(122, 132, SoftUiStyle.SOFT_PILL)
	b_play.pressed.connect(_start_selected_level)
	play_center.add_child(b_play)


# ---------------------------------------------------------------------------
# PANTALLA 3: OVERVIEW HUB
# ---------------------------------------------------------------------------
func _build_overview_screen() -> void:
	var frame := _make_root_frame()
	var entry := _selected_entry()

	var outer := VBoxContainer.new()
	outer.set_anchors_preset(Control.PRESET_FULL_RECT)
	outer.add_theme_constant_override("separation", 0)
	frame.add_child(outer)

	var top_margin := MarginContainer.new()
	top_margin.size_flags_vertical = Control.SIZE_EXPAND_FILL
	top_margin.add_theme_constant_override("margin_left", 32)
	top_margin.add_theme_constant_override("margin_right", 32)
	top_margin.add_theme_constant_override("margin_top", _safe_top_px())
	top_margin.add_theme_constant_override("margin_bottom", 32)
	outer.add_child(top_margin)

	var top_box := Control.new()
	top_margin.add_child(top_box)

	var cover := _make_cover_rect(str(entry.get("id", "level_01")), 48)
	cover.set_anchors_preset(Control.PRESET_FULL_RECT)
	top_box.add_child(cover)

	var exit_btn := SoftUiStyle.make_squircle_button(64, 20, 88, Color(0.29, 0.29, 0.30, 0.88), "X", SoftUiStyle.SOFT_PILL, 30)
	exit_btn.position = Vector2(14, 14)
	exit_btn.pressed.connect(func(): _switch_to(Screen.MAIN_HUB))
	top_box.add_child(exit_btn)

	var det_btn := SoftUiStyle.make_squircle_button(64, 20, 88, Color(0.29, 0.29, 0.30, 0.88))
	det_btn.set_anchors_preset(Control.PRESET_TOP_RIGHT)
	det_btn.offset_left = -102
	det_btn.offset_right = -14
	det_btn.offset_top = 14
	det_btn.offset_bottom = 102
	det_btn.pressed.connect(func(): _switch_to(Screen.DETAIL))
	top_box.add_child(det_btn)

	var bottom_sheet := PanelContainer.new()
	bottom_sheet.size_flags_vertical = Control.SIZE_EXPAND_FILL
	bottom_sheet.add_theme_stylebox_override("panel", SoftUiStyle.make_top_rounded_box(SoftUiStyle.MID_GRAPHITE, 56))
	outer.add_child(bottom_sheet)

	var bm := MarginContainer.new()
	bm.add_theme_constant_override("margin_left", 32)
	bm.add_theme_constant_override("margin_right", 32)
	bm.add_theme_constant_override("margin_top", 32)
	bm.add_theme_constant_override("margin_bottom", _safe_bottom_px() + 16)
	bottom_sheet.add_child(bm)

	var bcol := VBoxContainer.new()
	bcol.add_theme_constant_override("separation", 24)
	bm.add_child(bcol)

	# Tarjeta ancha superior
	var hcard := PanelContainer.new()
	hcard.custom_minimum_size = Vector2(0, 144)
	hcard.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.SOFT_GRAPHITE, 36, 2, Color(0.55, 0.55, 0.56, 0.45)))
	bcol.add_child(hcard)

	var hm := MarginContainer.new()
	hm.mouse_filter = Control.MOUSE_FILTER_IGNORE
	hm.add_theme_constant_override("margin_left", 32)
	hm.add_theme_constant_override("margin_right", 32)
	hm.add_theme_constant_override("margin_top", 26)
	hm.add_theme_constant_override("margin_bottom", 26)
	hcard.add_child(hm)

	var hrow := HBoxContainer.new()
	hrow.mouse_filter = Control.MOUSE_FILTER_IGNORE
	hm.add_child(hrow)

	var hleft := VBoxContainer.new()
	hleft.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	hleft.size_flags_vertical = Control.SIZE_SHRINK_CENTER
	hleft.add_theme_constant_override("separation", 14)
	hrow.add_child(hleft)
	hleft.add_child(SoftUiStyle.make_pill_panel("BoxShell", 172, 40, 22))
	var sub_p := SoftUiStyle.make_pill_panel("%d/%d" % [_completed_count(), GameSession.catalog.size()], 112, 32, 20)
	sub_p.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	hleft.add_child(sub_p)

	var hmid := VBoxContainer.new()
	hmid.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	hmid.size_flags_vertical = Control.SIZE_SHRINK_CENTER
	hmid.add_theme_constant_override("separation", 12)
	hrow.add_child(hmid)
	var b1 := SoftUiStyle.make_pill_panel("", 60, 16, 16)
	b1.size_flags_horizontal = Control.SIZE_SHRINK_CENTER
	hmid.add_child(b1)
	var b2 := SoftUiStyle.make_pill_panel("", 36, 16, 16)
	b2.size_flags_horizontal = Control.SIZE_SHRINK_CENTER
	hmid.add_child(b2)

	var hsq := Panel.new()
	hsq.custom_minimum_size = Vector2(68, 68)
	hsq.size_flags_vertical = Control.SIZE_SHRINK_CENTER
	hsq.mouse_filter = Control.MOUSE_FILTER_IGNORE
	hsq.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.SOFT_PILL, 20))
	hrow.add_child(hsq)

	_make_overlay_button(hcard, func(): _switch_to(Screen.CONFIG))

	# Dos tarjetas gemelas inferiores
	var pair_row := HBoxContainer.new()
	pair_row.size_flags_vertical = Control.SIZE_EXPAND_FILL
	pair_row.add_theme_constant_override("separation", 24)
	bcol.add_child(pair_row)

	pair_row.add_child(_make_overview_pair_card("Shell 2D", "%d cápsulas" % GameSession.catalog.size(), "Activa", "Local"))
	pair_row.add_child(_make_overview_pair_card("Shell 3D", "Óptica", "Base", "Lista"))


func _make_overview_pair_card(title: String, sub: String, foot_a: String, foot_b: String) -> Control:
	var card := PanelContainer.new()
	card.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	card.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.SOFT_GRAPHITE, 40, 2, Color(0.55, 0.55, 0.56, 0.45)))

	var m := MarginContainer.new()
	m.mouse_filter = Control.MOUSE_FILTER_IGNORE
	m.add_theme_constant_override("margin_left", 28)
	m.add_theme_constant_override("margin_right", 28)
	m.add_theme_constant_override("margin_top", 28)
	m.add_theme_constant_override("margin_bottom", 28)
	card.add_child(m)

	var col := VBoxContainer.new()
	col.mouse_filter = Control.MOUSE_FILTER_IGNORE
	m.add_child(col)

	var top_c := VBoxContainer.new()
	top_c.add_theme_constant_override("separation", 14)
	col.add_child(top_c)
	var tp1 := SoftUiStyle.make_pill_panel(title, 168, 40, 22)
	tp1.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	top_c.add_child(tp1)
	var tp2 := SoftUiStyle.make_pill_panel(sub, 136, 32, 20)
	tp2.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	top_c.add_child(tp2)

	var sp := Control.new()
	sp.size_flags_vertical = Control.SIZE_EXPAND_FILL
	sp.mouse_filter = Control.MOUSE_FILTER_IGNORE
	col.add_child(sp)

	var bot_c := VBoxContainer.new()
	bot_c.add_theme_constant_override("separation", 14)
	col.add_child(bot_c)
	var bp1 := SoftUiStyle.make_pill_panel(foot_a, 136, 32, 20)
	bp1.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	bot_c.add_child(bp1)
	var bp2 := SoftUiStyle.make_pill_panel(foot_b, 136, 32, 20)
	bp2.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	bot_c.add_child(bp2)

	_make_overlay_button(card, func(): _switch_to(Screen.CONFIG))
	return card


# ---------------------------------------------------------------------------
# PANTALLA 4: CAPSULE DETAIL (Recorte L inferior izquierdo + Deslizar abajo)
# ---------------------------------------------------------------------------
func _build_detail_screen() -> void:
	var frame := _make_root_frame()
	var entry := _selected_entry()

	_detail_sheet = VBoxContainer.new()
	_detail_sheet.set_anchors_preset(Control.PRESET_FULL_RECT)
	(_detail_sheet as VBoxContainer).add_theme_constant_override("separation", 0)
	frame.add_child(_detail_sheet)

	var handle_wrap := CenterContainer.new()
	handle_wrap.custom_minimum_size = Vector2(0, _safe_top_px() + 44)
	_detail_sheet.add_child(handle_wrap)

	var handle_btn := Button.new()
	handle_btn.custom_minimum_size = Vector2(180, 72)
	SoftUiStyle.clear_button_chrome(handle_btn)
	handle_btn.pressed.connect(func(): _switch_to(Screen.MAIN_HUB))
	handle_wrap.add_child(handle_btn)

	var hc := CenterContainer.new()
	hc.set_anchors_preset(Control.PRESET_FULL_RECT)
	hc.mouse_filter = Control.MOUSE_FILTER_IGNORE
	handle_btn.add_child(hc)

	var handle_bar := Panel.new()
	handle_bar.custom_minimum_size = Vector2(88, 10)
	handle_bar.mouse_filter = Control.MOUSE_FILTER_IGNORE
	handle_bar.add_theme_stylebox_override("panel", SoftUiStyle.make_box(SoftUiStyle.SOFT_BORDER, 5))
	hc.add_child(handle_bar)

	var sheet := PanelContainer.new()
	sheet.size_flags_vertical = Control.SIZE_EXPAND_FILL
	sheet.add_theme_stylebox_override("panel", SoftUiStyle.make_top_rounded_box(SoftUiStyle.MID_GRAPHITE, 56))
	_detail_sheet.add_child(sheet)

	var sm := MarginContainer.new()
	sm.add_theme_constant_override("margin_left", 40)
	sm.add_theme_constant_override("margin_right", 40)
	sm.add_theme_constant_override("margin_top", 40)
	sm.add_theme_constant_override("margin_bottom", _safe_bottom_px() + 24)
	sheet.add_child(sm)

	var scol := VBoxContainer.new()
	scol.add_theme_constant_override("separation", 40)
	sm.add_child(scol)

	# Tarjeta de portada con recorte L inferior izquierdo
	var art_wrap := Control.new()
	art_wrap.size_flags_vertical = Control.SIZE_EXPAND_FILL
	scol.add_child(art_wrap)

	var cover := _make_cover_rect(str(entry.get("id", "level_01")), 48)
	cover.set_anchors_preset(Control.PRESET_FULL_RECT)
	art_wrap.add_child(cover)

	var notch := Panel.new()
	notch.set_anchors_preset(Control.PRESET_BOTTOM_LEFT)
	notch.offset_left = 0
	notch.offset_right = 216
	notch.offset_top = -156
	notch.offset_bottom = 0
	notch.add_theme_stylebox_override("panel", SoftUiStyle.make_custom_box(SoftUiStyle.MID_GRAPHITE, 0, 44, 0, 0))
	art_wrap.add_child(notch)

	var notch_col := VBoxContainer.new()
	notch_col.set_anchors_preset(Control.PRESET_BOTTOM_LEFT)
	notch_col.offset_left = 0
	notch_col.offset_right = 200
	notch_col.offset_top = -136
	notch_col.offset_bottom = -8
	notch_col.alignment = BoxContainer.ALIGNMENT_END
	notch_col.add_theme_constant_override("separation", 16)
	art_wrap.add_child(notch_col)

	var id_pill := SoftUiStyle.make_pill_panel("#0%d" % int(entry.get("order", 1)), 124, 40, 22)
	id_pill.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	notch_col.add_child(id_pill)

	var open_btn := _make_action_pill("Abrir", 164, 56, 24)
	open_btn.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	open_btn.pressed.connect(func(): _switch_to(Screen.CONFIG))
	notch_col.add_child(open_btn)

	# Filas de datos en 2 columnas sin revelar mecánicas
	var info_row := HBoxContainer.new()
	info_row.add_theme_constant_override("separation", 24)
	scol.add_child(info_row)

	var left_col := VBoxContainer.new()
	left_col.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	left_col.add_theme_constant_override("separation", 22)
	info_row.add_child(left_col)

	var right_col := VBoxContainer.new()
	right_col.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	right_col.add_theme_constant_override("separation", 22)
	info_row.add_child(right_col)

	for lbl in ["Núcleo", "Cápsula", "Hechos", "Guardado"]:
		var p := SoftUiStyle.make_pill_panel(lbl, 168, 44, 22)
		p.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
		left_col.add_child(p)

	var vals := [
		str(entry.get("title", "Primera Cápsula")),
		"#0%d" % int(entry.get("order", 1)),
		"%d / %d" % [_completed_count(), GameSession.catalog.size()],
		"Local",
	]
	for v in vals:
		var p := SoftUiStyle.make_pill_panel(v, 208, 44, 22)
		p.size_flags_horizontal = Control.SIZE_SHRINK_END
		right_col.add_child(p)


# ---------------------------------------------------------------------------
# PANTALLA 5: LEVEL CONFIG
# ---------------------------------------------------------------------------
func _build_config_screen() -> void:
	var frame := _make_root_frame()
	var entry := _selected_entry()
	var slots := ["2D", "3D", "Óptica"]

	var outer := VBoxContainer.new()
	outer.set_anchors_preset(Control.PRESET_FULL_RECT)
	outer.add_theme_constant_override("separation", 24)
	frame.add_child(outer)

	# Cabecera oscura con recorte L inferior izquierdo
	var header_wrap := Control.new()
	header_wrap.size_flags_vertical = Control.SIZE_EXPAND_FILL
	header_wrap.size_flags_stretch_ratio = 0.88
	outer.add_child(header_wrap)

	var header := PanelContainer.new()
	header.set_anchors_preset(Control.PRESET_FULL_RECT)
	header.add_theme_stylebox_override("panel", SoftUiStyle.make_custom_box(SoftUiStyle.MATTE_CHARCOAL, 0, 0, 48, 48))
	header_wrap.add_child(header)

	var hm := MarginContainer.new()
	hm.add_theme_constant_override("margin_left", 40)
	hm.add_theme_constant_override("margin_right", 40)
	hm.add_theme_constant_override("margin_top", _safe_top_px())
	hm.add_theme_constant_override("margin_bottom", 40)
	header.add_child(hm)

	var hcol := VBoxContainer.new()
	hcol.add_theme_constant_override("separation", 28)
	hm.add_child(hcol)

	var top_btns := HBoxContainer.new()
	hcol.add_child(top_btns)

	var exit_btn := SoftUiStyle.make_squircle_button(60, 18, 84, SoftUiStyle.SOFT_PILL, "X", SoftUiStyle.MATTE_CHARCOAL, 28)
	exit_btn.pressed.connect(func(): _switch_to(Screen.MAIN_HUB))
	top_btns.add_child(exit_btn)

	var spacer := Control.new()
	spacer.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	top_btns.add_child(spacer)

	var det_btn := SoftUiStyle.make_squircle_button(60, 18, 84, SoftUiStyle.SOFT_PILL)
	det_btn.pressed.connect(func(): _switch_to(Screen.DETAIL))
	top_btns.add_child(det_btn)

	var t_pill := SoftUiStyle.make_pill_panel(str(entry.get("title", "Cápsula")), 300, 44, 22)
	t_pill.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	hcol.add_child(t_pill)

	var sub_pill := SoftUiStyle.make_pill_panel("Cápsula #0%d" % int(entry.get("order", 1)), 190, 36, 20)
	sub_pill.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	hcol.add_child(sub_pill)

	# Recorte escalonado inferior izquierdo con 2 píldoras
	var notch := Panel.new()
	notch.set_anchors_preset(Control.PRESET_BOTTOM_LEFT)
	notch.offset_left = 0
	notch.offset_right = 200
	notch.offset_top = -148
	notch.offset_bottom = 0
	notch.add_theme_stylebox_override("panel", SoftUiStyle.make_custom_box(SoftUiStyle.MID_GRAPHITE, 0, 44, 0, 0))
	header_wrap.add_child(notch)

	var notch_col := VBoxContainer.new()
	notch_col.set_anchors_preset(Control.PRESET_BOTTOM_LEFT)
	notch_col.offset_left = 40
	notch_col.offset_right = 200
	notch_col.offset_top = -126
	notch_col.offset_bottom = -16
	notch_col.alignment = BoxContainer.ALIGNMENT_END
	notch_col.add_theme_constant_override("separation", 14)
	header_wrap.add_child(notch_col)

	var np1 := SoftUiStyle.make_pill_panel("0%d" % int(entry.get("order", 1)), 84, 32, 20)
	np1.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	notch_col.add_child(np1)

	var np2 := SoftUiStyle.make_pill_panel(slots[selected_shell_slot], 112, 40, 22)
	np2.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	notch_col.add_child(np2)

	# Cuerpo de selección
	var body_m := MarginContainer.new()
	body_m.size_flags_vertical = Control.SIZE_EXPAND_FILL
	body_m.size_flags_stretch_ratio = 1.25
	body_m.add_theme_constant_override("margin_left", 40)
	body_m.add_theme_constant_override("margin_right", 40)
	body_m.add_theme_constant_override("margin_bottom", _safe_bottom_px() + 16)
	outer.add_child(body_m)

	var bcol := VBoxContainer.new()
	bcol.add_theme_constant_override("separation", 24)
	body_m.add_child(bcol)

	var info_sec := VBoxContainer.new()
	info_sec.add_theme_constant_override("separation", 14)
	bcol.add_child(info_sec)
	var lbl_cap := SoftUiStyle.make_pill_panel("Cápsula", 172, 36, 20)
	lbl_cap.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	info_sec.add_child(lbl_cap)
	info_sec.add_child(SoftUiStyle.make_pill_panel(str(entry.get("title", "BoxShell")), 0, 36, 20))
	info_sec.add_child(SoftUiStyle.make_pill_panel("", 0, 26, 18))

	var shell_sec := VBoxContainer.new()
	shell_sec.add_theme_constant_override("separation", 18)
	bcol.add_child(shell_sec)
	var lbl_sh := SoftUiStyle.make_pill_panel("Shell", 164, 36, 20)
	lbl_sh.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	shell_sec.add_child(lbl_sh)

	var slot_row := HBoxContainer.new()
	slot_row.add_theme_constant_override("separation", 20)
	shell_sec.add_child(slot_row)
	for i in range(slots.size()):
		var sb := Button.new()
		sb.text = slots[i]
		sb.custom_minimum_size = Vector2(0, 114)
		sb.size_flags_horizontal = Control.SIZE_EXPAND_FILL
		sb.add_theme_font_size_override("font_size", 26)
		var fg := SoftUiStyle.SOFT_PILL if i == selected_shell_slot else Color(0.875, 0.875, 0.875, 0.55)
		SoftUiStyle.style_flat_button(sb, SoftUiStyle.MATTE_CHARCOAL, fg, 28, 3 if i == selected_shell_slot else 0)
		var s_idx := i
		sb.pressed.connect(func():
			selected_shell_slot = s_idx
			_render_screen()
		)
		slot_row.add_child(sb)

	var lvl_sec := VBoxContainer.new()
	lvl_sec.add_theme_constant_override("separation", 18)
	bcol.add_child(lvl_sec)
	var lbl_lv := SoftUiStyle.make_pill_panel("Niveles", 136, 36, 20)
	lbl_lv.size_flags_horizontal = Control.SIZE_SHRINK_BEGIN
	lvl_sec.add_child(lbl_lv)

	var lvl_scroll := ScrollContainer.new()
	lvl_scroll.custom_minimum_size = Vector2(0, 102)
	lvl_scroll.vertical_scroll_mode = ScrollContainer.SCROLL_MODE_DISABLED
	lvl_sec.add_child(lvl_scroll)

	var lvl_row := HBoxContainer.new()
	lvl_row.add_theme_constant_override("separation", 18)
	lvl_scroll.add_child(lvl_row)
	var total_slots := maxi(6, GameSession.catalog.size())
	for i in range(total_slots):
		var exists := i < GameSession.catalog.size()
		var lb := Button.new()
		lb.custom_minimum_size = Vector2(96, 96)
		lb.size_flags_vertical = Control.SIZE_SHRINK_CENTER
		lb.add_theme_font_size_override("font_size", 26)
		if exists:
			var lvl: Dictionary = GameSession.catalog[i]
			lb.text = "%d" % int(lvl.get("order", i + 1))
			SoftUiStyle.style_flat_button(lb, SoftUiStyle.MATTE_CHARCOAL, SoftUiStyle.SOFT_PILL, 24, 3 if i == GameSession.selected_level_index else 0)
			var l_idx := i
			lb.pressed.connect(func():
				GameSession.selected_level_index = l_idx
				_render_screen()
			)
		else:
			lb.disabled = true
			SoftUiStyle.style_flat_button(lb, Color(0.176, 0.176, 0.184, 0.5), SoftUiStyle.SOFT_PILL, 24)
		lvl_row.add_child(lb)

	var sp_bot := Control.new()
	sp_bot.size_flags_vertical = Control.SIZE_EXPAND_FILL
	bcol.add_child(sp_bot)

	var cta_row := HBoxContainer.new()
	cta_row.add_theme_constant_override("separation", 24)
	bcol.add_child(cta_row)

	var close_circle := SoftUiStyle.make_circle_button(96, 96, SoftUiStyle.SOFT_PILL, "X", SoftUiStyle.MATTE_CHARCOAL, 32)
	close_circle.pressed.connect(func(): _switch_to(Screen.MAIN_HUB))
	cta_row.add_child(close_circle)

	var play_pill := _make_action_pill("Jugar", 0, 96, 28, SoftUiStyle.SOFT_PILL, SoftUiStyle.MATTE_CHARCOAL, false)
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
			if _detail_drag_active and _detail_drag_y >= 220.0:
				_switch_to(Screen.MAIN_HUB)
			else:
				_detail_sheet.position.y = 0.0
			_detail_drag_active = false
	elif event is InputEventScreenDrag and _detail_drag_active:
		_detail_drag_y = maxf(0.0, _detail_drag_y + event.relative.y)
		_detail_sheet.position.y = _detail_drag_y


func _start_selected_level() -> void:
	get_tree().change_scene_to_file("res://shells/shell_container.tscn")
