class_name ShellBase
extends Control

## Contrato base para cartuchos/módulos de BoxShell (2D, 3D, Ilusión Óptica).
## Desacoplado del árbol principal para instanciarse y liberarse limpiamente sin fugas.

signal action_requested(action: Dictionary)


func configure(_p_level_data: Dictionary, _p_snapshot: Dictionary) -> void:
	pass


func apply_snapshot(_p_snapshot: Dictionary) -> void:
	pass


func supports_camera_rotation() -> bool:
	return false


func cleanup() -> void:
	for conn in action_requested.get_connections():
		action_requested.disconnect(conn["callable"])
