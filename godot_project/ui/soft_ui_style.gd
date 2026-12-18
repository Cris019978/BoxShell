class_name SoftUiStyle
extends RefCounted

## Estilos redondeados suaves y portadas de nivel para BoxShell en Godot 4.
## Desactiva recuadros de enfoque/toque (focus/hover/pressed) para una respuesta limpia.

const MATTE_CHARCOAL := Color("#2D2D2F")
const MID_GRAPHITE := Color("#606062")
const SOFT_GRAPHITE := Color("#4A4A4D")
const SOFT_PILL := Color("#DFDFDF")
const SOFT_BORDER := Color("#8C8C90")


static func make_box(bg: Color, radius: int = 24, border_w: int = 0, border_col: Color = SOFT_BORDER) -> StyleBoxFlat:
	var sb := StyleBoxFlat.new()
	sb.bg_color = bg
	sb.set_corner_radius_all(radius)
	if border_w > 0:
		sb.border_color = border_col
		sb.set_border_width_all(border_w)
	return sb


static func make_top_rounded_box(bg: Color, radius: int = 28) -> StyleBoxFlat:
	var sb := StyleBoxFlat.new()
	sb.bg_color = bg
	sb.corner_radius_top_left = radius
	sb.corner_radius_top_right = radius
	sb.corner_radius_bottom_left = 0
	sb.corner_radius_bottom_right = 0
	return sb


static func style_flat_button(btn: Button, bg: Color, text_col: Color, radius: int = 50, border_w: int = 0) -> void:
	var normal := make_box(bg, radius, border_w, SOFT_PILL)
	btn.add_theme_stylebox_override("normal", normal)
	btn.add_theme_stylebox_override("hover", normal)
	btn.add_theme_stylebox_override("pressed", normal)
	btn.add_theme_stylebox_override("disabled", make_box(Color(bg.r, bg.g, bg.b, 0.45), radius))
	btn.add_theme_stylebox_override("focus", StyleBoxEmpty.new())
	btn.add_theme_color_override("font_color", text_col)
	btn.add_theme_color_override("font_hover_color", text_col)
	btn.add_theme_color_override("font_pressed_color", text_col)
	btn.add_theme_color_override("font_focus_color", text_col)
	btn.focus_mode = Control.FOCUS_NONE


static func get_cover_texture(level_id: String) -> Texture2D:
	match level_id:
		"level_02":
			return load("res://assets/covers/level_02.jpg")
		"level_03":
			return load("res://assets/covers/level_03.jpg")
		_:
			return load("res://assets/covers/level_01.jpg")
