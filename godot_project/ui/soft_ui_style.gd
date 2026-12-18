class_name SoftUiStyle
extends RefCounted

## Estilos redondeados suaves y portadas de nivel para BoxShell en Godot 4.
## Proporciones calibradas al viewport 720x1280 (~2x dp) para igualar 1:1 la vista móvil.
## Desactiva recuadros de enfoque/toque (focus/hover/pressed) para una respuesta limpia.

const MATTE_CHARCOAL := Color("#2D2D2F")
const MID_GRAPHITE := Color("#606062")
const SOFT_GRAPHITE := Color("#4A4A4D")
const SOFT_PILL := Color("#DFDFDF")
const SOFT_BORDER := Color("#8C8C90")


static func make_box(
	bg: Color,
	radius: int = 48,
	border_w: int = 0,
	border_col: Color = SOFT_BORDER
) -> StyleBoxFlat:
	var sb := StyleBoxFlat.new()
	sb.bg_color = bg
	sb.set_corner_radius_all(radius)
	if border_w > 0:
		sb.border_color = border_col
		sb.set_border_width_all(border_w)
	return sb


static func make_custom_box(
	bg: Color,
	tl: int,
	tr: int,
	br: int,
	bl: int,
	border_w: int = 0,
	border_col: Color = SOFT_BORDER
) -> StyleBoxFlat:
	var sb := StyleBoxFlat.new()
	sb.bg_color = bg
	sb.corner_radius_top_left = tl
	sb.corner_radius_top_right = tr
	sb.corner_radius_bottom_right = br
	sb.corner_radius_bottom_left = bl
	if border_w > 0:
		sb.border_color = border_col
		sb.set_border_width_all(border_w)
	return sb


static func make_top_rounded_box(bg: Color, radius: int = 56) -> StyleBoxFlat:
	return make_custom_box(bg, radius, radius, 0, 0)


static func clear_button_chrome(btn: Button) -> void:
	var empty := StyleBoxEmpty.new()
	btn.add_theme_stylebox_override("normal", empty)
	btn.add_theme_stylebox_override("hover", empty)
	btn.add_theme_stylebox_override("pressed", empty)
	btn.add_theme_stylebox_override("disabled", empty)
	btn.add_theme_stylebox_override("focus", empty)
	btn.focus_mode = Control.FOCUS_NONE
	btn.flat = true


static func style_flat_button(
	btn: Button,
	bg: Color,
	text_col: Color,
	radius: int = 999,
	border_w: int = 0,
	border_col: Color = SOFT_PILL
) -> void:
	var normal := make_box(bg, radius, border_w, border_col)
	btn.add_theme_stylebox_override("normal", normal)
	btn.add_theme_stylebox_override("hover", normal)
	btn.add_theme_stylebox_override("pressed", normal)
	btn.add_theme_stylebox_override("disabled", make_box(Color(bg.r, bg.g, bg.b, 0.45), radius))
	btn.add_theme_stylebox_override("focus", StyleBoxEmpty.new())
	btn.add_theme_color_override("font_color", text_col)
	btn.add_theme_color_override("font_hover_color", text_col)
	btn.add_theme_color_override("font_pressed_color", text_col)
	btn.add_theme_color_override("font_focus_color", text_col)
	btn.add_theme_color_override("font_disabled_color", Color(text_col.r, text_col.g, text_col.b, 0.55))
	btn.focus_mode = Control.FOCUS_NONE


static func make_pill_panel(
	text: String,
	min_w: float,
	h: float,
	font_size: int = 22,
	bg: Color = SOFT_PILL,
	fg: Color = MATTE_CHARCOAL,
	align_left: bool = true
) -> PanelContainer:
	var panel := PanelContainer.new()
	panel.custom_minimum_size = Vector2(min_w, h)
	panel.mouse_filter = Control.MOUSE_FILTER_IGNORE
	panel.add_theme_stylebox_override("panel", make_box(bg, int(ceilf(h * 0.5))))

	if not text.is_empty():
		var margin := MarginContainer.new()
		margin.mouse_filter = Control.MOUSE_FILTER_IGNORE
		margin.add_theme_constant_override("margin_left", 24)
		margin.add_theme_constant_override("margin_right", 24)
		panel.add_child(margin)

		var lbl := Label.new()
		lbl.text = text
		lbl.mouse_filter = Control.MOUSE_FILTER_IGNORE
		lbl.add_theme_font_size_override("font_size", font_size)
		lbl.add_theme_color_override("font_color", fg)
		lbl.horizontal_alignment = HORIZONTAL_ALIGNMENT_LEFT if align_left else HORIZONTAL_ALIGNMENT_CENTER
		lbl.vertical_alignment = VERTICAL_ALIGNMENT_CENTER
		lbl.text_overrun_behavior = TextServer.OVERRUN_TRIM_ELLIPSIS
		margin.add_child(lbl)

	return panel


static func make_circle_button(
	visual_diameter: float,
	touch_size: float = 84.0,
	bg: Color = SOFT_PILL,
	icon_text: String = "",
	icon_color: Color = MATTE_CHARCOAL,
	icon_font_size: int = 26
) -> Button:
	var btn := Button.new()
	btn.custom_minimum_size = Vector2(touch_size, touch_size)
	btn.size_flags_horizontal = Control.SIZE_SHRINK_CENTER
	btn.size_flags_vertical = Control.SIZE_SHRINK_CENTER
	clear_button_chrome(btn)

	var center := CenterContainer.new()
	center.set_anchors_preset(Control.PRESET_FULL_RECT)
	center.mouse_filter = Control.MOUSE_FILTER_IGNORE
	btn.add_child(center)

	var dot := PanelContainer.new()
	dot.custom_minimum_size = Vector2(visual_diameter, visual_diameter)
	dot.mouse_filter = Control.MOUSE_FILTER_IGNORE
	dot.add_theme_stylebox_override("panel", make_box(bg, int(ceilf(visual_diameter * 0.5))))
	center.add_child(dot)

	if not icon_text.is_empty():
		var lbl := Label.new()
		lbl.text = icon_text
		lbl.mouse_filter = Control.MOUSE_FILTER_IGNORE
		lbl.add_theme_font_size_override("font_size", icon_font_size)
		lbl.add_theme_color_override("font_color", icon_color)
		lbl.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
		lbl.vertical_alignment = VERTICAL_ALIGNMENT_CENTER
		dot.add_child(lbl)

	return btn


static func make_squircle_button(
	visual_size: float = 60.0,
	corner_radius: int = 18,
	touch_size: float = 84.0,
	bg: Color = SOFT_PILL,
	icon_text: String = "",
	icon_color: Color = MATTE_CHARCOAL,
	icon_font_size: int = 28
) -> Button:
	var btn := Button.new()
	btn.custom_minimum_size = Vector2(touch_size, touch_size)
	btn.size_flags_horizontal = Control.SIZE_SHRINK_CENTER
	btn.size_flags_vertical = Control.SIZE_SHRINK_CENTER
	clear_button_chrome(btn)

	var center := CenterContainer.new()
	center.set_anchors_preset(Control.PRESET_FULL_RECT)
	center.mouse_filter = Control.MOUSE_FILTER_IGNORE
	btn.add_child(center)

	var sq := PanelContainer.new()
	sq.custom_minimum_size = Vector2(visual_size, visual_size)
	sq.mouse_filter = Control.MOUSE_FILTER_IGNORE
	sq.add_theme_stylebox_override("panel", make_box(bg, corner_radius))
	center.add_child(sq)

	if not icon_text.is_empty():
		var lbl := Label.new()
		lbl.text = icon_text
		lbl.mouse_filter = Control.MOUSE_FILTER_IGNORE
		lbl.add_theme_font_size_override("font_size", icon_font_size)
		lbl.add_theme_color_override("font_color", icon_color)
		lbl.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
		lbl.vertical_alignment = VERTICAL_ALIGNMENT_CENTER
		sq.add_child(lbl)

	return btn


static func get_cover_texture(level_id: String) -> Texture2D:
	match level_id:
		"level_02":
			return load("res://assets/covers/level_02.jpg")
		"level_03":
			return load("res://assets/covers/level_03.jpg")
		_:
			return load("res://assets/covers/level_01.jpg")
