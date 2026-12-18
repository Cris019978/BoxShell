extends CanvasLayer

## Capa global silenciosa para ruptura de reglas.
## No pausa el árbol ni muestra textos/alertas; únicamente ejecuta un destello rojo breve (0.25s).

@onready var flash_rect: ColorRect = $FlashRect
@onready var anim_player: AnimationPlayer = $AnimationPlayer


func _ready() -> void:
	layer = 100
	process_mode = Node.PROCESS_MODE_ALWAYS
	flash_rect.mouse_filter = Control.MOUSE_FILTER_IGNORE
	flash_rect.visible = false
	_set_shader_intensity(0.0)
	if not anim_player.animation_finished.is_connected(_on_animation_finished):
		anim_player.animation_finished.connect(_on_animation_finished)


func play_flash(_event: Dictionary = {}) -> void:
	if randf() < 0.25:
		return
	flash_rect.visible = true
	anim_player.stop()
	anim_player.play("rule_break_flash")


func _set_shader_intensity(value: float) -> void:
	var mat := flash_rect.material as ShaderMaterial
	if mat != null:
		mat.set_shader_parameter("intensity", value)


func _on_animation_finished(anim_name: StringName) -> void:
	if anim_name == &"rule_break_flash":
		_set_shader_intensity(0.0)
		flash_rect.visible = false
