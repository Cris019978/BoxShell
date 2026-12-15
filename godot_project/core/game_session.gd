extends Node

## Autoload ligero para compartir niveles cargados y progreso entre pantallas.

var levels: Array[Dictionary] = []
var progress: Dictionary = {}
var selected_level_index: int = 0


func _ready() -> void:
	reload_data()


func reload_data() -> void:
	levels = LevelLoader.load_all_levels()
	progress = SaveManager.load_progress()


func get_selected_level() -> Dictionary:
	if levels.is_empty():
		return {}
	selected_level_index = clampi(selected_level_index, 0, levels.size() - 1)
	return levels[selected_level_index]
