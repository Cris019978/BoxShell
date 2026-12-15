extends Control

## Menú principal local de BoxShell con el logo oficial, progreso guardado y lista de cápsulas.

@onready var progress_label: Label = $Scroll/VBox/HeaderCard/HBox/InfoVBox/ProgressLabel
@onready var levels_box: VBoxContainer = $Scroll/VBox/LevelsList


func _ready() -> void:
	GameSession.reload_data()
	_populate_levels()


func _populate_levels() -> void:
	for child in levels_box.get_children():
		child.queue_free()

	var records: Dictionary = GameSession.progress.get("records", {})
	var completed := 0
	for lvl in GameSession.levels:
		var rec: Dictionary = records.get(str(lvl.get("id", "")), {})
		if bool(rec.get("completed", false)):
			completed += 1

	progress_label.text = "%d / %d completados · 100%% Local" % [completed, GameSession.levels.size()]

	for i in range(GameSession.levels.size()):
		var lvl: Dictionary = GameSession.levels[i]
		var rec: Dictionary = records.get(str(lvl.get("id", "")), {})
		var is_done := bool(rec.get("completed", false))
		var best = rec.get("best_moves", null)

		var btn := Button.new()
		btn.custom_minimum_size = Vector2(0, 84)
		btn.add_theme_font_size_override("font_size", 22)
		var suffix := " ✓ (Récord: %d)" % int(best) if is_done and best != null else ""
		btn.text = "%02d · %s%s" % [int(lvl.get("order", i + 1)), str(lvl.get("title", "")), suffix]
		btn.pressed.connect(func(): _open_level(i))
		levels_box.add_child(btn)


func _open_level(index: int) -> void:
	GameSession.selected_level_index = index
	get_tree().change_scene_to_file("res://shells/shell_container.tscn")
