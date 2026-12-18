class_name ShellFactory
extends RefCounted

## Fábrica de cartuchos Shell con limpieza garantizada entre transiciones de nivel.

const SHELL_PATHS := {
	"2D": "res://shells/shell_2d.tscn",
	"3D": "res://shells/shell_3d.tscn",
	"OPTICAL_ILLUSION": "res://shells/shell_illusion.tscn",
}


static func mount_cartridge(host: Node, shell_type: String, previous: ShellBase = null) -> ShellBase:
	unmount_cartridge(host, previous)

	var scene_path: String = SHELL_PATHS.get(shell_type, SHELL_PATHS["2D"])
	var packed := ResourceLoader.load(scene_path, "PackedScene") as PackedScene
	if packed == null:
		packed = ResourceLoader.load(SHELL_PATHS["2D"], "PackedScene") as PackedScene

	var instance := packed.instantiate() as ShellBase
	host.add_child(instance)
	return instance


static func unmount_cartridge(host: Node, cartridge: ShellBase) -> void:
	if cartridge == null or not is_instance_valid(cartridge):
		return
	cartridge.cleanup()
	if cartridge.get_parent() == host:
		host.remove_child(cartridge)
	cartridge.queue_free()
