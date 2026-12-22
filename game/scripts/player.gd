extends CharacterBody3D

const SPEED := 7.0
const JUMP_VELOCITY := 5.2
const MOUSE_SENSITIVITY := 0.0025
const REACH := 6.0

var gravity: float = ProjectSettings.get_setting("physics/3d/default_gravity")
var camera: Camera3D
var pitch := 0.0
var world: Node3D
var selected_block := 0

func _ready() -> void:
	Input.mouse_mode = Input.MOUSE_MODE_CAPTURED
	var collision := CollisionShape3D.new()
	var capsule := CapsuleShape3D.new()
	capsule.radius = 0.36
	capsule.height = 1.8
	collision.shape = capsule
	collision.position.y = 0.9
	add_child(collision)
	camera = Camera3D.new()
	camera.position.y = 1.62
	camera.current = true
	add_child(camera)

func _unhandled_input(event: InputEvent) -> void:
	if event is InputEventMouseMotion and Input.mouse_mode == Input.MOUSE_MODE_CAPTURED:
		rotate_y(-event.relative.x * MOUSE_SENSITIVITY)
		pitch = clamp(pitch - event.relative.y * MOUSE_SENSITIVITY, -1.50, 1.50)
		camera.rotation.x = pitch
	elif event is InputEventKey and event.pressed and event.keycode == KEY_ESCAPE:
		Input.mouse_mode = Input.MOUSE_MODE_VISIBLE if Input.mouse_mode == Input.MOUSE_MODE_CAPTURED else Input.MOUSE_MODE_CAPTURED
	elif event is InputEventMouseButton and event.pressed and Input.mouse_mode == Input.MOUSE_MODE_CAPTURED:
		if event.button_index == MOUSE_BUTTON_LEFT:
			mine_block()
		elif event.button_index == MOUSE_BUTTON_RIGHT:
			place_block()

func _physics_process(delta: float) -> void:
	if not is_on_floor():
		velocity.y -= gravity * delta
	if Input.is_key_pressed(KEY_SPACE) and is_on_floor():
		velocity.y = JUMP_VELOCITY
	var input_dir := Vector2(
		float(Input.is_key_pressed(KEY_D)) - float(Input.is_key_pressed(KEY_A)),
		float(Input.is_key_pressed(KEY_S)) - float(Input.is_key_pressed(KEY_W))
	)
	var direction := (transform.basis * Vector3(input_dir.x, 0, input_dir.y)).normalized()
	if direction:
		velocity.x = direction.x * SPEED
		velocity.z = direction.z * SPEED
	else:
		velocity.x = move_toward(velocity.x, 0, SPEED)
		velocity.z = move_toward(velocity.z, 0, SPEED)
	move_and_slide()

func get_target() -> Dictionary:
	var from := camera.global_position
	var to := from + -camera.global_transform.basis.z * REACH
	var query := PhysicsRayQueryParameters3D.create(from, to)
	query.exclude = [self]
	return get_world_3d().direct_space_state.intersect_ray(query)

func mine_block() -> void:
	var hit := get_target()
	if hit and hit.collider is StaticBody3D and hit.collider.has_meta("voxel"):
		world.call("remove_block", hit.collider)

func place_block() -> void:
	var hit := get_target()
	if not hit or not (hit.collider is StaticBody3D) or not hit.collider.has_meta("voxel"):
		return
	var normal: Vector3 = hit.normal.round()
	var position := (hit.collider as Node3D).global_position + normal
	if global_position.distance_to(position) < 1.2:
		return
	world.call("add_block", Vector3i(roundi(position.x), roundi(position.y), roundi(position.z)), selected_block)
