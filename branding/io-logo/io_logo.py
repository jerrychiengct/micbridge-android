"""Premium black & white "IO" logo for MicBridge, built in Blender.
I = studio microphone, O = round portable speaker.
Usage: python io_logo.py <outdir> <variant: dark|light|transparent> <view: front|hero> [samples] [res]
"""
import bpy, bmesh, math, sys, os
from mathutils import Vector

outdir, variant, view = sys.argv[1], sys.argv[2], sys.argv[3]
samples = int(sys.argv[4]) if len(sys.argv) > 4 else 128
res = int(sys.argv[5]) if len(sys.argv) > 5 else 1600

bpy.ops.wm.read_factory_settings(use_empty=True)
scene = bpy.context.scene

# ---------- helpers ----------
def mat(name, base, rough, metal=0.0, coat=0.0, coat_rough=0.05):
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    p = m.node_tree.nodes["Principled BSDF"]
    p.inputs["Base Color"].default_value = (*base, 1)
    p.inputs["Roughness"].default_value = rough
    p.inputs["Metallic"].default_value = metal
    p.inputs["Coat Weight"].default_value = coat
    p.inputs["Coat Roughness"].default_value = coat_rough
    return m

def assign(ob, m):
    ob.data.materials.clear()
    ob.data.materials.append(m)

def smooth(ob, angle=35):
    bpy.context.view_layer.objects.active = ob
    for o in bpy.context.selected_objects:
        o.select_set(False)
    ob.select_set(True)
    bpy.ops.object.shade_auto_smooth(angle=math.radians(angle))

def boolean(target, cutter, op="DIFFERENCE"):
    mod = target.modifiers.new("bool", "BOOLEAN")
    mod.operation = op
    mod.object = cutter
    mod.solver = "EXACT"
    bpy.context.view_layer.objects.active = target
    bpy.ops.object.modifier_apply(modifier=mod.name)
    bpy.data.objects.remove(cutter, do_unlink=True)

def bevel(ob, w, seg=4, limit=30):
    mod = ob.modifiers.new("bev", "BEVEL")
    mod.width = w
    mod.segments = seg
    mod.limit_method = "ANGLE"
    mod.angle_limit = math.radians(limit)
    mod.harden_normals = False

def join(objs):
    for o in bpy.context.selected_objects:
        o.select_set(False)
    for o in objs:
        o.select_set(True)
    bpy.context.view_layer.objects.active = objs[0]
    bpy.ops.object.join()
    return objs[0]

def apply_rot(ob):
    for o in bpy.context.selected_objects:
        o.select_set(False)
    ob.select_set(True)
    bpy.context.view_layer.objects.active = ob
    bpy.ops.object.transform_apply(location=False, rotation=True, scale=True)

# ---------- palette ----------
if variant == "light":            # white ceramic logo on black
    body = mat("Body", (0.85, 0.85, 0.84), 0.28, coat=0.6)
    satin = mat("Satin", (0.70, 0.70, 0.70), 0.55)
    accent = mat("Accent", (0.06, 0.06, 0.06), 0.25, coat=1.0)
    bg_col = (0.006, 0.006, 0.006)
else:                             # piano-black logo on white
    body = mat("Body", (0.012, 0.012, 0.012), 0.16, coat=1.0, coat_rough=0.03)
    satin = mat("Satin", (0.02, 0.02, 0.02), 0.5)
    accent = mat("Accent", (0.92, 0.92, 0.92), 0.22, metal=1.0)
    bg_col = (0.92, 0.92, 0.92)

# ---------- layout ----------
H = 4.0              # cap height of both letters
I_W = 1.25           # mic transmitter width
GAP = 0.75
O_R = H / 2
total = I_W + GAP + 2 * O_R
I_X = -total / 2 + I_W / 2
O_X = total / 2 - O_R

# ===================== I : wireless clip-on mic transmitter =====================
BW, BD = I_W, 0.72          # body width / depth
hole = mat("Hole", (0.0, 0.0, 0.0), 0.9)
led = bpy.data.materials.new("LED")
led.use_nodes = True
lp = led.node_tree.nodes["Principled BSDF"]
lp.inputs["Base Color"].default_value = (1, 1, 1, 1)
lp.inputs["Emission Color"].default_value = (1, 1, 1, 1)
lp.inputs["Emission Strength"].default_value = 6.0

# body: one tall rounded slab
bpy.ops.mesh.primitive_cube_add(size=1, location=(I_X, 0, 0))
mic = bpy.context.object
mic.name = "Mic_Body"
mic.scale = (BW, BD, H)
apply_rot(mic)
bevel(mic, 0.3, 12, limit=30)
bpy.context.view_layer.objects.active = mic
bpy.ops.object.modifier_apply(modifier="bev")

front = -BD / 2
port_z = H / 2 - 0.72
port_r = 0.4
# recess for the mic port
bpy.ops.mesh.primitive_cylinder_add(vertices=128, radius=port_r, depth=0.12,
                                    location=(I_X, front, port_z), rotation=(math.pi / 2, 0, 0))
boolean(mic, bpy.context.object)
assign(mic, body)
smooth(mic, 35)

# mesh disc + perforation grid
bpy.ops.mesh.primitive_cylinder_add(vertices=128, radius=port_r, depth=0.02,
                                    location=(I_X, front + 0.05, port_z), rotation=(math.pi / 2, 0, 0))
mesh_disc = bpy.context.object
mesh_disc.name = "Mic_Mesh"
assign(mesh_disc, satin)
holes = []
sp = 0.072
n = int(port_r / sp) + 1
for ix in range(-n, n + 1):
    for iz in range(-n, n + 1):
        x = ix * sp + (sp / 2 if iz % 2 else 0)
        zz = iz * sp * 0.866
        if math.hypot(x, zz) < port_r - 0.07:
            bpy.ops.mesh.primitive_cylinder_add(vertices=12, radius=0.022, depth=0.02,
                                                location=(I_X + x, front + 0.035, port_z + zz),
                                                rotation=(math.pi / 2, 0, 0))
            holes.append(bpy.context.object)
hg = join(holes)
hg.name = "Mic_Holes"
assign(hg, hole)

# polished bezel around the port
bpy.ops.mesh.primitive_torus_add(major_radius=port_r, minor_radius=0.035,
                                 major_segments=128, minor_segments=16,
                                 location=(I_X, front + 0.01, port_z), rotation=(math.pi / 2, 0, 0))
bez = bpy.context.object
bez.name = "Mic_Bezel"
assign(bez, accent)
smooth(bez, 80)

# status light (small pill)
bpy.ops.mesh.primitive_cube_add(size=1, location=(I_X, front + 0.005, port_z - 0.78))
pill = bpy.context.object
pill.scale = (0.26, 0.04, 0.06)
apply_rot(pill)
bevel(pill, 0.029, 6, limit=60)
pill.name = "Mic_LED"
assign(pill, led)

# side power button (right edge)
bpy.ops.mesh.primitive_cube_add(size=1, location=(I_X + BW / 2 - 0.01, 0, port_z - 0.9))
btn = bpy.context.object
btn.scale = (0.08, 0.26, 0.42)
apply_rot(btn)
bevel(btn, 0.035, 5, limit=60)
btn.name = "Mic_Button"
assign(btn, accent)

# fine accent seam near the base (lanyard / charging contact band)
bpy.ops.mesh.primitive_cube_add(size=1, location=(I_X, front + 0.004, -H / 2 + 0.55))
seam = bpy.context.object
seam.scale = (BW - 0.5, 0.02, 0.035)
apply_rot(seam)
bevel(seam, 0.015, 4, limit=60)
seam.name = "Mic_Seam"
assign(seam, accent)

# magnetic clip: lip over the top edge + plate down the back
bpy.ops.mesh.primitive_cube_add(size=1, location=(I_X, BD / 2 - 0.12, H / 2 + 0.03))
lip = bpy.context.object
lip.scale = (BW * 0.62, 0.42, 0.1)
apply_rot(lip)
bpy.ops.mesh.primitive_cube_add(size=1, location=(I_X, BD / 2 + 0.06, H / 2 - 1.0))
plate = bpy.context.object
plate.scale = (BW * 0.62, 0.1, 2.05)
apply_rot(plate)
clipo = join([lip, plate])
bevel(clipo, 0.045, 6, limit=60)
clipo.name = "Mic_Clip"
assign(clipo, accent)

# ===================== O : portable speaker =====================
DEPTH = 0.8
inner_r = 1.32
bpy.ops.mesh.primitive_cylinder_add(vertices=192, radius=O_R, depth=DEPTH,
                                    location=(O_X, 0, 0), rotation=(math.pi / 2, 0, 0))
ring = bpy.context.object
ring.name = "Speaker_Ring"
bpy.ops.mesh.primitive_cylinder_add(vertices=192, radius=inner_r, depth=DEPTH * 3,
                                    location=(O_X, 0, 0), rotation=(math.pi / 2, 0, 0))
boolean(ring, bpy.context.object)
bevel(ring, 0.07, 5, limit=50)
bpy.context.view_layer.objects.active = ring
bpy.ops.object.modifier_apply(modifier="bev")

# perforated grille dots on the front face of the ring
dots = []
mid_r = (O_R + inner_r) / 2
for row, (rr, n, off) in enumerate([(mid_r - 0.17, 44, 0.0), (mid_r, 50, 0.5), (mid_r + 0.17, 56, 0.0)]):
    for i in range(n):
        a = 2 * math.pi * (i + off) / n
        bpy.ops.mesh.primitive_cylinder_add(vertices=24, radius=0.04, depth=0.04,
                                             rotation=(math.pi / 2, 0, 0),
                                             location=(O_X + rr * math.cos(a), -DEPTH / 2 + 0.015,
                                                       rr * math.sin(a)))
        dots.append(bpy.context.object)
grille = join(dots)
grille.name = "Speaker_Grille"
grille.scale = (1, 1, 1)
assign(grille, satin)
smooth(grille, 80)
assign(ring, body)
smooth(ring, 40)

# accent trim ring inside the opening
bpy.ops.mesh.primitive_torus_add(major_radius=inner_r, minor_radius=0.04,
                                 major_segments=192, minor_segments=16,
                                 location=(O_X, -DEPTH / 2 + 0.03, 0), rotation=(math.pi / 2, 0, 0))
trim = bpy.context.object
trim.name = "Speaker_Trim"
assign(trim, accent)
smooth(trim, 60)

# driver: back plate, surround, cone, dust cap
bpy.ops.mesh.primitive_cylinder_add(vertices=192, radius=inner_r + 0.05, depth=0.1,
                                    location=(O_X, DEPTH / 2 - 0.12, 0), rotation=(math.pi / 2, 0, 0))
back = bpy.context.object
assign(back, satin)

bpy.ops.mesh.primitive_torus_add(major_radius=1.1, minor_radius=0.13,
                                 major_segments=192, minor_segments=24,
                                 location=(O_X, -0.05, 0), rotation=(math.pi / 2, 0, 0))
surround = bpy.context.object
surround.name = "Speaker_Surround"
assign(surround, satin)
smooth(surround, 80)

bpy.ops.mesh.primitive_cone_add(vertices=192, radius1=1.02, radius2=0.42, depth=0.32,
                                end_fill_type="NOTHING",
                                location=(O_X, 0.12, 0), rotation=(-math.pi / 2, 0, 0))
cone = bpy.context.object
cone.name = "Speaker_Cone"
sol = cone.modifiers.new("sol", "SOLIDIFY")
sol.thickness = 0.02
assign(cone, satin)
smooth(cone, 80)

# concentric rings on the cone for a premium machined look
for rr in (0.62, 0.82):
    bpy.ops.mesh.primitive_torus_add(major_radius=rr, minor_radius=0.012,
                                     major_segments=192, minor_segments=8,
                                     location=(O_X, 0.12 - (rr - 0.42) / (1.02 - 0.42) * 0.32 + 0.16 - 0.005, 0),
                                     rotation=(math.pi / 2, 0, 0))
    assign(bpy.context.object, body)

bpy.ops.mesh.primitive_uv_sphere_add(segments=96, ring_count=48, radius=0.46,
                                     location=(O_X, -0.02, 0))
cap = bpy.context.object
cap.scale = (1, 0.45, 1)
cap.name = "Speaker_DustCap"
assign(cap, body)
smooth(cap, 80)

# strap loop on top-right: the "portable" cue
ang = math.radians(42)
lx, lz = O_X + (O_R + 0.08) * math.cos(ang), (O_R + 0.08) * math.sin(ang)
bpy.ops.mesh.primitive_torus_add(major_radius=0.3, minor_radius=0.075,
                                 major_segments=96, minor_segments=24,
                                 location=(lx, 0, lz), rotation=(0, 0, 0))
loop = bpy.context.object
loop.rotation_euler = (math.pi / 2, 0, 0)
loop.scale = (1, 1, 1)
# cut the half buried in the ring so it reads as a strap lug
bpy.ops.mesh.primitive_cylinder_add(vertices=192, radius=O_R - 0.02, depth=2,
                                    location=(O_X, 0, 0), rotation=(math.pi / 2, 0, 0))
boolean(loop, bpy.context.object)
loop.name = "Speaker_Strap"
assign(loop, accent)
smooth(loop, 80)

# ---------- backdrop / world ----------
if variant != "transparent":
    bpy.ops.mesh.primitive_plane_add(size=60, location=(0, 1.2, 0), rotation=(math.pi / 2, 0, 0))
    bd = bpy.context.object
    bd_m = mat("Backdrop", bg_col, 0.9)
    assign(bd, bd_m)

world = bpy.data.worlds.new("World")
scene.world = world
world.use_nodes = True
bgn = world.node_tree.nodes["Background"]
bgn.inputs["Color"].default_value = (1, 1, 1, 1) if variant != "light" else (0.25, 0.25, 0.25, 1)
bgn.inputs["Strength"].default_value = 0.35

def area(name, loc, size, power, target=(0, 0, 0), shape="RECTANGLE", sx=None):
    bpy.ops.object.light_add(type="AREA", location=loc)
    l = bpy.context.object
    l.name = name
    l.data.shape = shape
    l.data.size = size
    if sx:
        l.data.size_y = sx
    l.data.energy = power
    d = Vector(target) - Vector(loc)
    l.rotation_euler = d.to_track_quat("-Z", "Y").to_euler()
    return l

boost = 0.6 if variant == "light" else 1.0
area("Key", (-6, -9, 7), 7, 1500 * boost)                       # big soft key, top-left
area("Strip", (7, -6, 1), 1.0, 700 * boost, shape="RECTANGLE", sx=12)  # long strip: crisp highlight lines
area("Top", (0, -3, 10), 6, 500 * boost)
area("Fill", (0, -12, -4), 10, 200 * boost)

# ---------- camera ----------
bpy.ops.object.camera_add()
cam = bpy.context.object
scene.camera = cam
if view == "front":
    cam.data.type = "ORTHO"
    cam.data.ortho_scale = total + 3.4
    cam.location = (0, -20, 0.05)
    cam.rotation_euler = (math.pi / 2, 0, 0)
else:
    cam.data.lens = 120
    tgt = Vector((0.15, 0, 0))
    cam.location = (-7.5, -32, 5.5)
    cam.rotation_euler = (tgt - cam.location).to_track_quat("-Z", "Y").to_euler()

# ---------- render ----------
scene.render.engine = "CYCLES"
scene.cycles.device = "CPU"
scene.cycles.samples = samples
scene.cycles.use_denoising = True
scene.render.resolution_x = res
scene.render.resolution_y = int(res * (0.62 if view == "hero" else 0.62))
scene.render.film_transparent = variant == "transparent"
scene.view_settings.view_transform = "AgX"
scene.view_settings.look = "AgX - High Contrast"
scene.render.image_settings.file_format = "PNG"
scene.render.image_settings.color_mode = "RGBA" if variant == "transparent" else "RGB"

os.makedirs(outdir, exist_ok=True)
tag = f"io-logo-{variant}-{view}"
scene.render.filepath = os.path.join(outdir, tag + ".png")
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(outdir, tag + ".blend"))
bpy.ops.render.render(write_still=True)
print("WROTE", scene.render.filepath)
