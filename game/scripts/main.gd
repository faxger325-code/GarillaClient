extends Node3D

const PlayerScript = preload("res://scripts/player.gd")
const WORLD_RADIUS := 18
const MAX_HEIGHT := 5

var blocks: Dictionary = {}
var materials: Array[StandardMaterial3D] = []
var player: CharacterBody3D
var status_label: Label

func _ready() -> void:
	_setup_materials()
	_setup_lighting()
	_generate_world()
	_setup_player()
	_setup_hud()

func _setup_materials() -> void:
	for color in [Color("#6b4b91"), Color("#8d63b5"), Color("#454052"), Color("#4c7655")]:
		var material := StandardMaterial3D.new()
		material.albedo_color = color
		material.roughness = 0.92
		materials.append(material)

func _setup_lighting() -> void:
	var sun := DirectionalLight3D.new()
	sun.rotation_degrees = Vector3(-52, -32, 0)
	sun.light_energy = 1.25
	add_child(sun)
	var environment := WorldEnvironment.new()
	var env := Environment.new()
	env.background_mode = Environment.BG_SKY
	var sky := Sky.new()
	var sky_material := ProceduralSkyMaterial.new()
	sky_material.sky_top_color = Color("#24183a")
	sky_material.sky_horizon_color = Color("#8b6b9f")
	sky_material.ground_bottom_color = Color("#171020")
	sky_material.ground_horizon_color = Color("#6a536f")
	sky.sky_material = sky_material
	env.sky = sky
	env.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	env.ambient_light_color = Color("#a88abf")
	env.ambient_light_energy = 0.45
	env.tonemap_mode = Environment.TONE_MAPPER_FILMIC
	environment.environment = env
	add_child(environment)

func _generate_world() -> void:
	for x in range(-WORLD_RADIUS, WORLD_RADIUS):
		for z in range(-WORLD_RADIUS, WORLD_RADIUS):
			var height := 1 + int((sin(float(x) * 0.22) + cos(float(z) * 0.19) + 2.0) * 0.75)
			for y in range(height):
				var block_type := 3 if y == height - 1 else (2 if y == 0 else 0)
				add_block(Vector3i(x, y, z), block_type)

func add_block(grid_position: Vector3i, block_type: int = 0) -> void:
	if blocks.has(grid_position):
		return
	var body := StaticBody3D.new()
	body.position = Vector3(grid_position) + Vector3(0.5, 0.5, 0.5)
	body.set_meta("voxel", true)
	var mesh_instance := MeshInstance3D.new()
	var mesh := BoxMesh.new()
	mesh.size = Vector3.ONE
	mesh_instance.mesh = mesh
	mesh_instance.material_override = materials[clampi(block_type, 0, materials.size() - 1)]
	body.add_child(mesh_instance)
	var collision := CollisionShape3D.new()
	var shape := BoxShape3D.new()
	shape.size = Vector3.ONE
	collision.shape = shape
	body.add_child(collision)
	add_child(body)
	blocks[grid_position] = body

func remove_block(body: StaticBody3D) -> void:
	for grid_position in blocks:
		if blocks[grid_position] == body:
			blocks.erase(grid_position)
			body.queue_free()
			return

func _setup_player() -> void:
	player = CharacterBody3D.new()
	player.set_script(PlayerScript)
	player.position = Vector3(0.5, 7.0, 0.5)
	player.set("world", self)
	add_child(player)

func _setup_hud() -> void:
	var layer := CanvasLayer.new()
	add_child(layer)
	var crosshair := Label.new()
	crosshair.text = "+"
	crosshair.add_theme_font_size_override("font_size", 25)
	crosshair.add_theme_color_override("font_color", Color("#e6c8ff"))
	crosshair.set_anchors_and_offsets_preset(Control.PRESET_CENTER)
	crosshair.position = Vector2(-7, -17)
	layer.add_child(crosshair)
	var help := Label.new()
	help.text = "WASD  MOVE     SPACE  JUMP     LMB  BREAK     RMB  PLACE     ESC  MOUSE"
	help.add_theme_color_override("font_color", Color("#dbc8ec"))
	help.add_theme_font_size_override("font_size", 14)
	help.position = Vector2(22, 22)
	layer.add_child(help)
	status_label = Label.new()
	status_label.text = "GORILLA GAME  |  VOXEL TEST WORLD"
	status_label.add_theme_color_override("font_color", Color("#c084fc"))
	status_label.add_theme_font_size_override("font_size", 13)
	status_label.position = Vector2(22, 48)
	layer.add_child(status_label)
