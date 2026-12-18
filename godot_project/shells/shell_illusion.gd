extends ShellBase

## Cartucho de Ilusión Óptica:
## Separa segmentos 3D en profundidad Z y evalúa alineación visual por proyección de cámara.
## Soporta rotación táctil horizontal o mediante botones de cámara del contenedor.

var level_data: Dictionary = {}
var snapshot: Dictionary = {}
var _target_yaw_rad: float = 0.0
var _drag_active: bool = false
var _drag_accum: float = 0.0

var _mat_segment: StandardMaterial3D = null
var _mat_aligned: StandardMaterial3D = null

@onready var camera_pivot: Node3D = $ViewportContainer/SubViewport/WorldRoot/CameraPivot
@onready var camera_3d: Camera3D = $ViewportContainer/SubViewport/WorldRoot/CameraPivot/Camera3D
@onready var illusion_root: Node3D = $ViewportContainer/SubViewport/WorldRoot/IllusionGeometry


func supports_camera_rotation() -> bool:
	return true


func configure(p_level_data: Dictionary, p_snapshot: Dictionary) -> void:
	level_data = p_level_data
	snapshot = p_snapshot
	_init_materials()
	_build_illusion_segments()

	var cam_cfg: Dictionary = level_data.get("camera", {})
	camera_3d.fov = float(cam_cfg.get("fov", 22.0))
	camera_pivot.rotation_degrees.x = -float(cam_cfg.get("pitchDeg", 28.0))
	_target_yaw_rad = deg_to_rad(float(snapshot.get("camera_yaw_deg", 0.0)))
	camera_pivot.rotation.y = _target_yaw_rad
	_update_alignment_visuals()


func apply_snapshot(p_snapshot: Dictionary) -> void:
	snapshot = p_snapshot
	_target_yaw_rad = deg_to_rad(float(snapshot.get("camera_yaw_deg", 0.0)))
	_update_alignment_visuals()


func cleanup() -> void:
	super.cleanup()
	for child in illusion_root.get_children():
		child.queue_free()
	level_data = {}
	snapshot = {}


func _process(delta: float) -> void:
	if is_instance_valid(camera_pivot):
		camera_pivot.rotation.y = lerp_angle(camera_pivot.rotation.y, _target_yaw_rad, clampf(delta * 10.0, 0.0, 1.0))


func _unhandled_input(event: InputEvent) -> void:
	if event is InputEventScreenTouch:
		_drag_active = event.pressed
		_drag_accum = 0.0
	elif event is InputEventScreenDrag and _drag_active:
		_drag_accum += event.relative.x
		var step_deg := float(snapshot.get("rules", {}).get("space_bounds", {}).get("camera_yaw_step", 15.0))
		if absf(_drag_accum) >= 52.0:
			var sign_dir := 1.0 if _drag_accum > 0.0 else -1.0
			_drag_accum = 0.0
			action_requested.emit({"type": "ROTATE_CAMERA", "delta_deg": sign_dir * step_deg})


func _init_materials() -> void:
	if _mat_segment != null:
		return
	_mat_segment = StandardMaterial3D.new()
	_mat_segment.albedo_color = Color("#E8EAF0")
	_mat_aligned = StandardMaterial3D.new()
	_mat_aligned.albedo_color = Color("#00E5FF")


func _build_illusion_segments() -> void:
	for child in illusion_root.get_children():
		child.queue_free()

	var ill_cfg: Dictionary = level_data.get("illusion", {})
	var segments: Array = ill_cfg.get("segments", [])
	for seg in segments:
		if not (seg is Dictionary):
			continue
		var pos_arr: Array = seg.get("pos", [0.0, 0.0, 0.0])
		var size_arr: Array = seg.get("size", [1.5, 0.4, 0.6])
		var mesh_inst := MeshInstance3D.new()
		var box := BoxMesh.new()
		box.size = Vector3(float(size_arr[0]), float(size_arr[1]), float(size_arr[2]))
		mesh_inst.mesh = box
		mesh_inst.position = Vector3(float(pos_arr[0]), float(pos_arr[1]), float(pos_arr[2]))
		mesh_inst.material_override = _mat_segment
		illusion_root.add_child(mesh_inst)


func _update_alignment_visuals() -> void:
	var aligned := bool(snapshot.get("optical_aligned", false))
	var mat := _mat_aligned if aligned else _mat_segment
	for child in illusion_root.get_children():
		if child is MeshInstance3D:
			child.material_override = mat
