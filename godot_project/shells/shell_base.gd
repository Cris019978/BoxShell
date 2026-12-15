class_name ShellBase
extends Node2D

## Contenedor/módulo base para puzzles dentro de BoxShell.
## Permite conectar distintos renderers (2D, 3D, Ilusión Óptica) al mismo núcleo LevelState.

signal direction_input(dir: Vector2i)


func configure(p_level_data: Dictionary, p_snapshot: Dictionary) -> void:
	pass


func update_snapshot(p_snapshot: Dictionary) -> void:
	pass


func play_rule_break_effect() -> void:
	pass
