extends Node

## Autoload ligero que mantiene solo el catálogo indexado (+50 niveles sin cargar mallas/grillas en memoria).

var catalog: Array[Dictionary] = []
var progress: Dictionary = {}
var selected_level_index: int = 0


func _ready() -> void:
	reload_data()


func reload_data() -> void:
	catalog = LevelLoader.load_catalog()
	progress = SaveManager.load_progress()


func get_selected_level_data() -> Dictionary:
	if catalog.is_empty():
		return {}
	selected_level_index = clampi(selected_level_index, 0, catalog.size() - 1)
	var entry: Dictionary = catalog[selected_level_index]
	return LevelLoader.load_level_from_path(str(entry.get("path", "")))
