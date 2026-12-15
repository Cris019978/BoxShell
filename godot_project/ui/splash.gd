extends Control

## Pantalla inicial que reproduce la animación del GIF de BoxShell (spritesheet 6x5)
## sobre fondo negro antes de entrar al menú principal.

const SHEET_COLS := 6
const SHEET_ROWS := 5
const TOTAL_FRAMES := 30
const FRAME_SIZE := 240.0
const FPS := 10.0

var _elapsed: float = 0.0
var _frame: int = 0
var _atlas: AtlasTexture = null

@onready var anim_rect: TextureRect = $CenterBox/VBox/AnimRect


func _ready() -> void:
	var sheet: Texture2D = load("res://assets/boxshell_intro_sheet.png")
	_atlas = AtlasTexture.new()
	_atlas.atlas = sheet
	_atlas.region = Rect2(0, 0, FRAME_SIZE, FRAME_SIZE)
	anim_rect.texture = _atlas


func _process(delta: float) -> void:
	_elapsed += delta
	var next_frame := mini(int(_elapsed * FPS), TOTAL_FRAMES - 1)
	if next_frame != _frame:
		_frame = next_frame
		var col := _frame % SHEET_COLS
		var row := _frame / SHEET_COLS
		_atlas.region = Rect2(col * FRAME_SIZE, row * FRAME_SIZE, FRAME_SIZE, FRAME_SIZE)

	if _elapsed >= 3.2:
		_go_to_menu()


func _gui_input(event: InputEvent) -> void:
	if event is InputEventScreenTouch and event.pressed:
		_go_to_menu()
	elif event is InputEventMouseButton and event.pressed:
		_go_to_menu()


func _go_to_menu() -> void:
	set_process(false)
	get_tree().change_scene_to_file("res://ui/main_menu.tscn")
