extends Control

## Menú principal escalable para +50 niveles leyendo el catálogo ligero en GameSession.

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
	for entry in GameSession.catalog:
		var rec: Dictionary = records.get(str(entry.get("id", "")), {})
		if bool(rec.get("completed", false)):
			completed += 1

	progress_label.text = "%d / %d completados · 100%% Local" % [completed, GameSession.catalog.size()]

	for i in range(GameSession.catalog.size()):
		var entry: Dictionary = GameSession.catalog[i]
		var rec: Dictionary = records.get(str(entry.get("id", "")), {})
		var is_done := bool(rec.get("completed", false))
		var best = rec.get("best_moves", null)
		var shell_tag := str(entry.get("shellType", "2D"))

		var btn := Button.new()
		btn.custom_minimum_size = Vector2(0, 80)
		btn.add_theme_font_size_override("font_size", 20)
		var suffix := " ✓ (%d)" % int(best) if is_done and best != null else ""
		btn.text = "%02d [%s] · %s%s" % [
			int(entry.get("order", i + 1)),
			shell_tag,
			str(entry.get("title", "")),
			suffix,
		]
		btn.pressed.connect(func(): _open_level(i))
		levels_box.add_child(btn)


func _open_level(index: int) -> void:
	GameSession.selected_level_index = index
	get_tree().change_scene_to_file("res://shells/shell_container.tscn")
