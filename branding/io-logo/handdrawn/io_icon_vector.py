"""Build Android adaptive-icon vectors from the hand-drawn IO generator.
Icon mode: bolder strokes and fewer, larger dots so the mark survives launcher size.
Usage: python3 io_icon_vector.py <generator.py> <res_dir>
"""
import math, os, re, sys

src = open(sys.argv[1]).read()
res = sys.argv[2]
src = src[:src.index("def svg(")]

# --- icon tuning (text edits on the generator, so the drawing stays the same drawing) ---
edits = [
    ("I_W, I_H, 44, start_frac=0.0, overshoot=0.0, amp=1.0), 22)", "I_W, I_H, 48, start_frac=0.0, overshoot=0.0, amp=1.0), 34)"),
    ("(Ix + 38, Iy - 20), (Ix + I_W - 38, Iy - 20), 12)", "(Ix + 34, Iy - 26), (Ix + I_W - 34, Iy - 26), 20)"),
    ("paths.append(ring(pcx, pcy, pr, 10, 0.5, 180))", "paths.append(ring(pcx, pcy, pr, 17, 0.5, 120))"),
    ("(pcx - 20, Iy + 190), (pcx + 20, Iy + 190), 9)", "(pcx - 24, Iy + 196), (pcx + 24, Iy + 196), 16)"),
    ("(Ix + I_W + 14, Iy + 150), (Ix + I_W + 14, Iy + 214), 9)", "(Ix + I_W + 22, Iy + 150), (Ix + I_W + 22, Iy + 214), 15)"),
    ("(Ix + 40, Iy + I_H - 48), (Ix + I_W - 40, Iy + I_H - 48), 7)", "(Ix + 40, Iy + I_H - 56), (Ix + I_W - 40, Iy + I_H - 56), 13)"),
    ("paths.append(ring(Ocx, cy, O_R, 24, 1.6, 480))", "paths.append(ring(Ocx, cy, O_R, 36, 1.6, 240))"),
    ("paths.append(ring(Ocx, cy, inner, 11, 0.9, 360))", "paths.append(ring(Ocx, cy, inner, 18, 0.9, 180))"),
    ("amp=0.6, steps=80), 6, taper=0.35)", "amp=0.6, steps=50), 11, taper=0.35)"),
    ("paths.append(ring(Ocx, cy, 38, 9, 0.3, 160))", "paths.append(ring(Ocx, cy, 40, 15, 0.3, 90))"),
    ("amp=0.2, steps=40), 5, taper=0.4)", "amp=0.2, steps=30), 9, taper=0.4)"),
    ("[(mid - 15, 30, 0.0), (mid + 15, 34, 0.5)]", "[(mid, 20, 0.0)]"),
    ("cy + rr * math.sin(a), 4.2))", "cy + rr * math.sin(a), 9.5))"),
    ("amp=0.5, steps=100), 10, taper=0.15)", "amp=0.5, steps=60), 16, taper=0.15)"),
    ("            dots.append(dot(pcx + x, pcy + z, 3.6))", "            dots.append(dot(pcx + x, pcy + z, 5.2))"),
    ("sp = 15\n", "sp = 17\n"),
    ("if math.hypot(x, z) < pr - 14:", "if math.hypot(x, z) < pr - 20:"),
]
for a, b in edits:
    if a not in src:
        raise SystemExit("edit anchor missing: " + a)
    src = src.replace(a, b)

g = {"__name__": "icon"}
import tempfile; sys.argv = ["x", tempfile.mkdtemp()]
exec(compile(src, "gen", "exec"), g)
paths, dots = g["paths"], g["dots"]

# ellipse -> path
dot_paths = []
for d in dots:
    cx, cy, rx, ry = (float(v) for v in re.findall(r'(?:cx|cy|rx|ry)="([-\d.]+)"', d))
    dot_paths.append(f"M{cx - rx:.2f},{cy:.2f} a{rx:.2f},{ry:.2f} 0 1,0 {2 * rx:.2f},0 a{rx:.2f},{ry:.2f} 0 1,0 {-2 * rx:.2f},0 Z")

# bounds of the drawing
xs, ys = [], []
for p in paths:
    for x, y in re.findall(r"(-?[\d.]+),(-?[\d.]+)", p):
        xs.append(float(x)); ys.append(float(y))
minx, maxx, miny, maxy = min(xs), max(xs), min(ys), max(ys)
w, h = maxx - minx, maxy - miny
cx, cy = (minx + maxx) / 2, (miny + maxy) / 2
# fit inside the 66dp safe circle of the 108dp adaptive canvas (radius 33), small margin
scale = 31.0 / math.hypot(w / 2, h / 2)
tx, ty = 54 - cx * scale, 54 - cy * scale

def vector(color):
    body = "\n".join(f'        <path android:fillColor="{color}" android:fillType="evenOdd" android:pathData="{d}" />'
                     for d in paths + dot_paths)
    return ('<?xml version="1.0" encoding="utf-8"?>\n'
            '<!-- Generated from branding/io-logo/handdrawn/io_handdrawn.py by io_icon_vector.py -->\n'
            '<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="108dp" android:height="108dp" '
            'android:viewportWidth="108" android:viewportHeight="108">\n'
            f'    <group android:translateX="{tx:.4f}" android:translateY="{ty:.4f}" android:scaleX="{scale:.6f}" android:scaleY="{scale:.6f}">\n'
            f"{body}\n    </group>\n</vector>\n")

os.makedirs(os.path.join(res, "drawable"), exist_ok=True)
open(os.path.join(res, "drawable", "ic_launcher_foreground.xml"), "w").write(vector("#FFF5F5F2"))
open(os.path.join(res, "drawable", "ic_launcher_monochrome.xml"), "w").write(vector("#FFFFFFFF"))
print(f"bounds {w:.0f}x{h:.0f} scale {scale:.4f} -> mark {w*scale:.1f}x{h*scale:.1f}dp")
