extends Control

## Contenedor principal "Shell": conecta el módulo activo (2D / futuro 3D / Ilusión)
## con LevelState (Undo / Reset), HUD táctil y guardado local en user://.

const SHELL_2D_SCENE := preload("res://shells/shell_2d.tscn")

var state: LevelState = LevelState.new()
var level_data: Dictionary = {}
var active_shell: ShellBase = null

@onready var title_label: Label = $TopBar/TitleLabel
@onready var moves_label: Label = $TopBar/MovesLabel
@onready var rule_label: Label = $RuleBanner/RuleLabel
@onready var undo_btn: Button = $Controls/ActionRow/UndoButton
@onready var reset_btn: Button = $Controls/ActionRow/ResetButton
@onready var victory_panel: PanelContainer = $VictoryOverlay
@onready var victory_moves_label: Label = $VictoryOverlay/VBox/VictoryMovesLabel
@onready var next_btn: Button = $VictoryOverlay/VBox/NextButton


func _ready() -> void:
	level_data = GameSession.get_selected_level()
	if level_data.is_empty():
		get_tree().change_scene_to_file("res://ui/main_menu.tscn")
		return

	state.setup(level_data)
	_mount_shell_module()
	_refresh_hud()


func _mount_shell_module() -> void:
	if active_shell != null:
		active_shell.queue_free()

	var mode := str(level_data.get("shellMode", "MODE_2D"))
	if mode == "MODE_2D":
		active_shell = SHELL_2D_SCENE.instantiate()
	else:
		active_shell = SHELL_2D_SCENE.instantiate()

	$ShellViewport.add_child(active_shell)
	active_shell.direction_input.connect(_on_direction_input)
	active_shell.configure(level_data, state.current)


func _on_direction_input(dir: Vector2i) -> void:
	var outcome := state.step(dir)
	if not bool(outcome.get("moved", false)):
		return

	active_shell.update_snapshot(state.current)
	if bool(outcome.get("rule_just_broke", false)):
		active_shell.play_rule_break_effect()

	_refresh_hud()

	if bool(outcome.get("completed", false)):
		GameSession.progress = SaveManager.record_completion(
			str(level_data.get("id", "level_01")),
			int(level_data.get("order", 1)),
			int(state.current.get("moves", 0)),
			GameSession.levels.size()
		)
		victory_moves_label.text = "Completado en %d pasos" % int(state.current.get("moves", 0))
		next_btn.visible = GameSession.selected_level_index + 1 < GameSession.levels.size()
		victory_panel.visible = true


func _refresh_hud() -> void:
	title_label.text = "%02d · %s" % [int(level_data.get("order", 1)), str(level_data.get("title", ""))]
	moves_label.text = "Pasos: %d" % int(state.current.get("moves", 0))
	undo_btn.disabled = not state.can_undo()
	undo_btn.text = "Deshacer (%d)" % state.history.size() if state.can_undo() else "Deshacer"

	var broken := bool(state.current.get("rule_broken", false))
	var rb = level_data.get("ruleBreak", null)
	if broken and rb is Dictionary:
		rule_label.text = "%s\n%s" % [str(rb.get("headline", "¡REGLA ROTA!")), str(rb.get("description", ""))]
		rule_label.add_theme_color_override("font_color", Color("#FF2E54"))
	else:
		rule_label.text = "Regla Base: %s" % str(level_data.get("baseRuleDescription", ""))
		rule_label.add_theme_color_override("font_color", Color("#00E5FF"))

	victory_panel.visible = state.is_completed()


func _on_undo_pressed() -> void:
	if state.undo():
		active_shell.update_snapshot(state.current)
		_refresh_hud()


func _on_reset_pressed() -> void:
	state.reset()
	active_shell.configure(level_data, state.current)
	_refresh_hud()


func _on_back_pressed() -> void:
	get_tree().change_scene_to_file("res://ui/main_menu.tscn")


func _on_next_pressed() -> void:
	if GameSession.selected_level_index + 1 < GameSession.levels.size():
		GameSession.selected_level_index += 1
		get_tree().reload_current_scene()


func _on_up_pressed() -> void:
	_on_direction_input(Vector2i(0, -1))


func _on_down_pressed() -> void:
	_on_direction_input(Vector2i(0, 1))


func _on_left_pressed() -> void:
	_on_direction_input(Vector2i(-1, 0))


func _on_right_pressed() -> void:
	_on_direction_input(Vector2i(1, 0))
