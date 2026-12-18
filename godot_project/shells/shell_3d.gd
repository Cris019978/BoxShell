extends ShellBase

## Cartucho 3D ligero para Android Compatibility (SubViewport con own_world_3d).
## Construye bloques reutilizando materiales compartidos y se libera limpiamente en cleanup().

var level_data: Dictionary = {}
var snapshot: Dictionary = {}

var _player_mesh: MeshInstance3D = null
var _box_meshes: Array[MeshInstance3D] = []
var _barrier_meshes: Array[MeshInstance3D] = []
var _target_yaw_rad: float = 0.0

var _mat_wall: StandardMaterial3D = null
var _mat_floor: StandardMaterial3D = null
var _mat_goal: StandardMaterial3D = null
var _mat_trigger: StandardMaterial3D = null
var _mat_barrier_solid: StandardMaterial3D = null
var _mat_barrier_phase: StandardMaterial3D = null
var _mat_player: StandardMaterial3D = null
var _mat_box: StandardMaterial3D = null
var _mat_box_goal: StandardMaterial3D = null

@onready var sub_viewport: SubViewport = $ViewportContainer/SubViewport
@onready var world_root: Node3D = $ViewportContainer/SubViewport/WorldRoot
@onready var camera_pivot: Node3D = $ViewportContainer/SubViewport/WorldRoot/CameraPivot
@onready var camera_3d: Camera3D = $ViewportContainer/SubViewport/WorldRoot/CameraPivot/Camera3D
@onready var static_grid_root: Node3D = $ViewportContainer/SubViewport/WorldRoot/StaticGrid
@onready var dynamic_root: Node3D = $ViewportContainer/SubViewport/WorldRoot/DynamicEntities


func supports_camera_rotation() -> bool:
	return true


func configure(p_level_data: Dictionary, p_snapshot: Dictionary) -> void:
	level_data = p_level_data
	snapshot = p_snapshot
	_init_shared_materials()
	_build_static_board()
	_sync_dynamic_entities()

	var cam_cfg: Dictionary = level_data.get("camera", {})
	camera_3d.fov = float(cam_cfg.get("fov", 42.0))
	camera_pivot.rotation_degrees.x = -float(cam_cfg.get("pitchDeg", 42.0))
	_target_yaw_rad = deg_to_rad(float(snapshot.get("camera_yaw_deg", 0.0)))
	camera_pivot.rotation.y = _target_yaw_rad


func apply_snapshot(p_snapshot: Dictionary) -> void:
	snapshot = p_snapshot
	_target_yaw_rad = deg_to_rad(float(snapshot.get("camera_yaw_deg", 0.0)))
	_sync_dynamic_entities()


func cleanup() -> void:
	super.cleanup()
	for child in static_grid_root.get_children():
		child.queue_free()
	for child in dynamic_root.get_children():
		child.queue_free()
	_box_meshes.clear()
	_barrier_meshes.clear()
	_player_mesh = null
	level_data = {}
	snapshot = {}


func _process(delta: float) -> void:
	if is_instance_valid(camera_pivot):
		camera_pivot.rotation.y = lerp_angle(camera_pivot.rotation.y, _target_yaw_rad, clampf(delta * 10.0, 0.0, 1.0))


func _init_shared_materials() -> void:
	if _mat_wall != null:
		return
	_mat_wall = _make_mat(Color("#262A38"))
	_mat_floor = _make_mat(Color("#12141C"))
	_mat_goal = _make_mat(Color("#00E5FF"))
	_mat_trigger = _make_mat(Color("#FF2E54"))
	_mat_barrier_solid = _make_mat(Color("#FFB020"))
	_mat_barrier_phase = _make_mat(Color(0.0, 0.898, 1.0, 0.30), true)
	_mat_player = _make_mat(Color.WHITE)
	_mat_box = _make_mat(Color("#E8EAF0"))
	_mat_box_goal = _make_mat(Color("#00E5FF"))


func _make_mat(col: Color, transparent: bool = false) -> StandardMaterial3D:
	var mat := StandardMaterial3D.new()
	mat.albedo_color = col
	mat.roughness = 0.75
	if transparent:
		mat.transparency = BaseMaterial3D.TRANSPARENCY_ALPHA
	return mat


func _build_static_board() -> void:
	for child in static_grid_root.get_children():
		child.queue_free()
	_barrier_meshes.clear()

	var layers: Array = level_data.get("layers", [])
	if layers.is_empty():
		return

	var w: float = float(level_data.get("width", 1))
	var h: float = float(level_data.get("height", 1))
	var offset := Vector3((w - 1.0) * 0.5, 0.0, (h - 1.0) * 0.5)

	var floor_mesh := BoxMesh.new()
	floor_mesh.size = Vector3(0.94, 0.16, 0.94)
	var wall_mesh := BoxMesh.new()
	wall_mesh.size = Vector3(0.92, 0.90, 0.92)
	var marker_mesh := CylinderMesh.new()
	marker_mesh.top_radius = 0.34
	marker_mesh.bottom_radius = 0.34
	marker_mesh.height = 0.08

	for z in range(layers.size()):
		var grid: Array = layers[z]
		for y in range(grid.size()):
			for x in range(grid[y].size()):
				var ch := str(grid[y][x])
				var base_pos := Vector3(x, float(z) * 1.2, y) - offset

				var tile := MeshInstance3D.new()
				tile.mesh = floor_mesh
				tile.material_override = _mat_floor
				tile.position = base_pos + Vector3(0, -0.08, 0)
				static_grid_root.add_child(tile)

				if ch == "#":
					var wall := MeshInstance3D.new()
					wall.mesh = wall_mesh
					wall.material_override = _mat_wall
					wall.position = base_pos + Vector3(0, 0.45, 0)
					static_grid_root.add_child(wall)
				elif ch == "G":
					var goal := MeshInstance3D.new()
					goal.mesh = marker_mesh
					goal.material_override = _mat_goal
					goal.position = base_pos + Vector3(0, 0.05, 0)
					static_grid_root.add_child(goal)
				elif ch == "T":
					var trig := MeshInstance3D.new()
					trig.mesh = marker_mesh
					trig.material_override = _mat_trigger
					trig.position = base_pos + Vector3(0, 0.05, 0)
					static_grid_root.add_child(trig)
				elif ch == "W":
					var barrier := MeshInstance3D.new()
					barrier.mesh = wall_mesh
					barrier.material_override = _mat_barrier_solid
					barrier.position = base_pos + Vector3(0, 0.45, 0)
					static_grid_root.add_child(barrier)
					_barrier_meshes.append(barrier)


func _sync_dynamic_entities() -> void:
	if level_data.is_empty() or snapshot.is_empty():
		return

	var w: float = float(level_data.get("width", 1))
	var h: float = float(level_data.get("height", 1))
	var offset := Vector3((w - 1.0) * 0.5, 0.0, (h - 1.0) * 0.5)

	if _player_mesh == null:
		_player_mesh = MeshInstance3D.new()
		var cyl := CylinderMesh.new()
		cyl.top_radius = 0.34
		cyl.bottom_radius = 0.34
		cyl.height = 0.72
		cyl.radial_segments = 6
		_player_mesh.mesh = cyl
		_player_mesh.material_override = _mat_player
		dynamic_root.add_child(_player_mesh)

	var p: Vector3i = snapshot.get("player", Vector3i(1, 1, 0))
	_player_mesh.position = Vector3(p.x, float(p.z) * 1.2 + 0.38, p.y) - offset

	var boxes: Array = snapshot.get("boxes", [])
	while _box_meshes.size() < boxes.size():
		var bm := MeshInstance3D.new()
		var box_shape := BoxMesh.new()
		box_shape.size = Vector3(0.72, 0.72, 0.72)
		bm.mesh = box_shape
		dynamic_root.add_child(bm)
		_box_meshes.append(bm)

	var goals: Array = level_data.get("goals", [])
	for i in range(_box_meshes.size()):
		if i < boxes.size():
			var b: Vector3i = boxes[i]
			_box_meshes[i].visible = true
			_box_meshes[i].position = Vector3(b.x, float(b.z) * 1.2 + 0.38, b.y) - offset
			_box_meshes[i].material_override = _mat_box_goal if goals.has(b) else _mat_box
		else:
			_box_meshes[i].visible = false

	var collision_rules: Dictionary = snapshot.get("rules", {}).get("collision", {})
	var permeable := bool(collision_rules.get("phase_barriers", false))
	for bm in _barrier_meshes:
		bm.material_override = _mat_barrier_phase if permeable else _mat_barrier_solid
