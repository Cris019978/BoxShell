extends Control

## Contenedor principal "Shell":
## - Instancia y libera cartuchos (2D / 3D / Ilusión Óptica) mediante ShellFactory.
## - Conecta la señal `rule_broken` de RuleEngine al CanvasLayer global sin pausar ni mostrar textos.

var state: LevelState = LevelState.new()
var level_data: Dictionary = {}
var active_shell: ShellBase = null

@onready var shell_host: Control = $ShellHost
@onready var title_label: Label = $TopBar/TitleLabel
@onready var moves_label: Label = $TopBar/MovesLabel
@onready var undo_btn: Button = $Controls/ActionRow/UndoButton
@onready var reset_btn: Button = $Controls/ActionRow/ResetButton
@onready var cam_row: HBoxContainer = $Controls/CameraRow
@onready var victory_panel: PanelContainer = $VictoryOverlay
@onready var victory_moves_label: Label = $VictoryOverlay/VBox/VictoryMovesLabel
@onready var next_btn: Button = $VictoryOverlay/VBox/NextButton


func _ready() -> void:
	level_data = GameSession.get_selected_level_data()
	if level_data.is_empty():
		get_tree().change_scene_to_file("res://ui/main_menu.tscn")
		return

	if not state.rule_engine.rule_broken.is_connected(RuleBreakOverlay.play_flash):
		state.rule_engine.rule_broken.connect(RuleBreakOverlay.play_flash)

	$Background.color = SoftUiStyle.MID_GRAPHITE
	$TopBar/BackButton.text = "X"
	SoftUiStyle.style_flat_button($TopBar/BackButton, SoftUiStyle.SOFT_PILL, SoftUiStyle.MATTE_CHARCOAL, 18)

	var title_box := SoftUiStyle.make_box(SoftUiStyle.MATTE_CHARCOAL, 28)
	title_box.content_margin_left = 24
	title_box.content_margin_right = 24
	title_label.add_theme_stylebox_override("normal", title_box)
	title_label.add_theme_color_override("font_color", SoftUiStyle.SOFT_PILL)

	var moves_box := SoftUiStyle.make_box(SoftUiStyle.SOFT_PILL, 28)
	moves_box.content_margin_left = 20
	moves_box.content_margin_right = 20
	moves_label.add_theme_stylebox_override("normal", moves_box)
	moves_label.add_theme_color_override("font_color", SoftUiStyle.MATTE_CHARCOAL)

	SoftUiStyle.style_flat_button(undo_btn, SoftUiStyle.SOFT_PILL, SoftUiStyle.MATTE_CHARCOAL, 44)
	SoftUiStyle.style_flat_button(reset_btn, SoftUiStyle.MATTE_CHARCOAL, SoftUiStyle.SOFT_PILL, 44)
	SoftUiStyle.style_flat_button($Controls/CameraRow/CamLeftButton, SoftUiStyle.MATTE_CHARCOAL, SoftUiStyle.SOFT_PILL, 32)
	SoftUiStyle.style_flat_button($Controls/CameraRow/CamRightButton, SoftUiStyle.MATTE_CHARCOAL, SoftUiStyle.SOFT_PILL, 32)
	for btn in [$Controls/DPad/UpRow/UpButton, $Controls/DPad/BottomRow/LeftButton, $Controls/DPad/BottomRow/DownButton, $Controls/DPad/BottomRow/RightButton]:
		SoftUiStyle.style_flat_button(btn, SoftUiStyle.MATTE_CHARCOAL, SoftUiStyle.SOFT_PILL, 52)

	var v_box := SoftUiStyle.make_box(SoftUiStyle.MATTE_CHARCOAL, 44)
	v_box.content_margin_left = 36
	v_box.content_margin_right = 36
	v_box.content_margin_top = 36
	v_box.content_margin_bottom = 36
	victory_panel.add_theme_stylebox_override("panel", v_box)
	SoftUiStyle.style_flat_button(next_btn, SoftUiStyle.SOFT_PILL, SoftUiStyle.MATTE_CHARCOAL, 42)
	SoftUiStyle.style_flat_button($VictoryOverlay/VBox/MenuButton, SoftUiStyle.MID_GRAPHITE, SoftUiStyle.SOFT_PILL, 42)

	state.setup(level_data)
	_mount_shell_module()
	_refresh_hud()


func _exit_tree() -> void:
	if state.rule_engine.rule_broken.is_connected(RuleBreakOverlay.play_flash):
		state.rule_engine.rule_broken.disconnect(RuleBreakOverlay.play_flash)
	ShellFactory.unmount_cartridge(shell_host, active_shell)
	active_shell = null


func _mount_shell_module() -> void:
	var shell_type := str(level_data.get("shellType", "2D"))
	active_shell = ShellFactory.mount_cartridge(shell_host, shell_type, active_shell)
	active_shell.action_requested.connect(_on_shell_action)
	active_shell.configure(level_data, state.current)
	cam_row.visible = active_shell.supports_camera_rotation()


func _on_shell_action(action: Dictionary) -> void:
	var action_type := str(action.get("type", "MOVE"))
	var outcome: Dictionary
	if action_type == "ROTATE_CAMERA":
		outcome = state.apply_camera_rotation(float(action.get("delta_deg", 0.0)))
	else:
		outcome = state.apply_move(action.get("dir", Vector3i.ZERO))

	if not bool(outcome.get("changed", false)):
		return

	active_shell.apply_snapshot(state.current)
	_refresh_hud()

	if bool(outcome.get("completed", false)):
		GameSession.progress = SaveManager.record_completion(
			str(level_data.get("id", "level_01")),
			int(level_data.get("order", 1)),
			str(level_data.get("shellType", "2D")),
			int(state.current.get("moves", 0)),
			GameSession.catalog.size()
		)
		victory_moves_label.text = "Completado en %d pasos" % int(state.current.get("moves", 0))
		next_btn.visible = GameSession.selected_level_index + 1 < GameSession.catalog.size()
		victory_panel.visible = true


func _refresh_hud() -> void:
	title_label.text = "%02d · %s" % [int(level_data.get("order", 1)), str(level_data.get("title", ""))]
	moves_label.text = "%d" % int(state.current.get("moves", 0))
	undo_btn.disabled = not state.can_undo()
	undo_btn.text = "Deshacer (%d)" % state.history.size() if state.can_undo() else "Deshacer"
	victory_panel.visible = state.is_completed()


func _on_undo_pressed() -> void:
	if state.undo():
		active_shell.apply_snapshot(state.current)
		_refresh_hud()


func _on_reset_pressed() -> void:
	state.reset()
	active_shell.configure(level_data, state.current)
	_refresh_hud()


func _on_back_pressed() -> void:
	ShellFactory.unmount_cartridge(shell_host, active_shell)
	active_shell = null
	get_tree().change_scene_to_file("res://ui/main_menu.tscn")


func _on_next_pressed() -> void:
	if GameSession.selected_level_index + 1 < GameSession.catalog.size():
		GameSession.selected_level_index += 1
		level_data = GameSession.get_selected_level_data()
		state.setup(level_data)
		_mount_shell_module()
		_refresh_hud()


func _on_up_pressed() -> void:
	_on_shell_action({"type": "MOVE", "dir": Vector3i(0, -1, 0)})


func _on_down_pressed() -> void:
	_on_shell_action({"type": "MOVE", "dir": Vector3i(0, 1, 0)})


func _on_left_pressed() -> void:
	_on_shell_action({"type": "MOVE", "dir": Vector3i(-1, 0, 0)})


func _on_right_pressed() -> void:
	_on_shell_action({"type": "MOVE", "dir": Vector3i(1, 0, 0)})


func _on_cam_left_pressed() -> void:
	var step_deg := float(state.current.get("rules", {}).get("space_bounds", {}).get("camera_yaw_step", 45.0))
	_on_shell_action({"type": "ROTATE_CAMERA", "delta_deg": -step_deg})


func _on_cam_right_pressed() -> void:
	var step_deg := float(state.current.get("rules", {}).get("space_bounds", {}).get("camera_yaw_step", 45.0))
	_on_shell_action({"type": "ROTATE_CAMERA", "delta_deg": step_deg})
