"""Hand-drawn brush-pen "IO" mark: I = wireless clip-on mic, O = portable speaker.
Writes SVGs (ink on paper, paper on ink, transparent, app icon) to <outdir>.
"""
import math, random, sys, os

random.seed(7)
OUT = sys.argv[1] if len(sys.argv) > 1 else "hand"
os.makedirs(OUT, exist_ok=True)


def wobble(n_terms=3, amp=1.6, periodic=False):
    terms = [((random.randint(2, 4) if periodic else random.uniform(0.5, 1.5)), random.uniform(0, 2 * math.pi), amp / (k + 1)) for k in range(n_terms)]
    return lambda t: sum(a * math.sin(2 * math.pi * f * t + p) for f, p, a in terms)


def brush(pts, w, taper=0.18, press=0.06, close_gap=False):
    """Turn a centre-line into a filled brush stroke with tapered ends."""
    n = len(pts)
    pw = wobble(2, press)
    left, right = [], []
    for i, (x, y) in enumerate(pts):
        t = i / (n - 1)
        x0, y0 = pts[max(i - 1, 0)]
        x1, y1 = pts[min(i + 1, n - 1)]
        dx, dy = x1 - x0, y1 - y0
        L = math.hypot(dx, dy) or 1
        nx, ny = -dy / L, dx / L
        e = min(t, 1 - t) / taper if taper else 1
        k = (math.sin(min(e, 1) * math.pi / 2)) ** 0.8          # taper in/out
        half = w / 2 * k * (1 + pw(t))
        half = max(half, 0.35)
        left.append((x + nx * half, y + ny * half))
        right.append((x - nx * half, y - ny * half))
    poly = left + right[::-1]
    return "M" + " L".join(f"{x:.2f},{y:.2f}" for x, y in poly) + " Z"


def circle_pts(cx, cy, r, start=-100, sweep=375, amp=1.6, steps=260):
    wb = wobble(2, amp, periodic=True)
    pts = []
    for i in range(steps + 1):
        t = i / steps
        a = math.radians(start + sweep * t)
        rr = r + wb((start + sweep * t) / 360.0) + (t * 1.2 if sweep > 360 else 0)  # tiny spiral on overlap
        pts.append((cx + rr * math.cos(a), cy + rr * math.sin(a)))
    return pts


def rrect_pts(x, y, w, h, r, start_frac=0.06, overshoot=0.07, amp=1.2, steps=420):
    """Rounded rectangle perimeter as a single pen line, starting top-left-ish, overlapping at the end."""
    segs = []
    # walk clockwise from top edge
    def arc(cx, cy, a0, a1, n=24):
        return [(cx + r * math.cos(math.radians(a0 + (a1 - a0) * i / n)),
                 cy + r * math.sin(math.radians(a0 + (a1 - a0) * i / n))) for i in range(n + 1)]
    def line(p, q, n=40):
        return [(p[0] + (q[0] - p[0]) * i / n, p[1] + (q[1] - p[1]) * i / n) for i in range(n + 1)]
    segs += line((x + r, y), (x + w - r, y))
    segs += arc(x + w - r, y + r, -90, 0)
    segs += line((x + w, y + r), (x + w, y + h - r), 80)
    segs += arc(x + w - r, y + h - r, 0, 90)
    segs += line((x + w - r, y + h), (x + r, y + h))
    segs += arc(x + r, y + h - r, 90, 180)
    segs += line((x, y + h - r), (x, y + r), 80)
    segs += arc(x + r, y + r, 180, 270)
    n = len(segs)
    s0 = int(start_frac * n)
    path = segs[s0:] + segs[1:s0 + int(overshoot * n)]
    wb = wobble(2, amp, periodic=True)
    out = []
    m = len(path)
    cx, cy = x + w / 2, y + h / 2
    for i, (px, py) in enumerate(path):
        t = i / (m - 1)
        dx, dy = px - cx, py - cy
        L = math.hypot(dx, dy) or 1
        d = wb(t)
        out.append((px + dx / L * d, py + dy / L * d))
    return out


def stroke_line(p, q, w, amp=0.25, steps=40, taper=0.45):
    wb = wobble(1, amp)
    dx, dy = q[0] - p[0], q[1] - p[1]
    L = math.hypot(dx, dy)
    nx, ny = -dy / L, dx / L
    pts = []
    for i in range(steps + 1):
        t = i / steps
        o = wb(t)
        pts.append((p[0] + dx * t + nx * o, p[1] + dy * t + ny * o))
    return brush(pts, w, taper=taper)


def closed_brush(pts, w, press=0.07):
    """Seamless closed stroke: periodic pressure, no taper, no visible join."""
    if math.dist(pts[0], pts[-1]) < 1e-6:
        pts = pts[:-1]
    n = len(pts)
    pw = wobble(2, press, periodic=True)
    L_, R_ = [], []
    for i, (x, y) in enumerate(pts):
        x0, y0 = pts[i - 1]
        x1, y1 = pts[(i + 1) % n]
        dx, dy = x1 - x0, y1 - y0
        L = math.hypot(dx, dy) or 1
        nx, ny = -dy / L, dx / L
        half = w / 2 * (1 + pw(i / n))
        L_.append((x + nx * half, y + ny * half))
        R_.append((x - nx * half, y - ny * half))
    f = lambda P: "M" + " L".join(f"{x:.2f},{y:.2f}" for x, y in P) + " Z"
    return f(L_) + " " + f(R_[::-1])   # even-odd ring


def ring(cx, cy, r, w, amp, steps=360):
    return closed_brush(circle_pts(cx, cy, r, start=0, sweep=360, amp=amp, steps=steps), w)


def dot(x, y, r):
    rr = r * random.uniform(0.85, 1.12)
    return f'<ellipse cx="{x + random.uniform(-0.6, 0.6):.2f}" cy="{y + random.uniform(-0.6, 0.6):.2f}" rx="{rr:.2f}" ry="{rr * random.uniform(0.85, 1.05):.2f}"/>'


# ---------------- layout (1024 canvas) ----------------
S = 1024
I_W, I_H = 136, 430
GAP = 74
O_R = I_H / 2
total = I_W + GAP + 2 * O_R
x0 = (S - total) / 2
cy = S / 2 + 6
Iy = cy - I_H / 2
Ix = x0
Ocx = x0 + I_W + GAP + O_R

paths, dots = [], []

# ===== I : wireless clip-on mic =====
paths.append(closed_brush(rrect_pts(Ix, Iy, I_W, I_H, 44, start_frac=0.0, overshoot=0.0, amp=1.0), 22))
# clip lip on top
paths.append(stroke_line((Ix + 38, Iy - 20), (Ix + I_W - 38, Iy - 20), 12))
# mic port ring + mesh dots
pcx, pcy, pr = Ix + I_W / 2, Iy + 92, 40
paths.append(ring(pcx, pcy, pr, 10, 0.5, 180))
sp = 15
for ix in range(-3, 4):
    for iz in range(-3, 4):
        x = ix * sp + (sp / 2 if iz % 2 else 0)
        z = iz * sp * 0.87
        if math.hypot(x, z) < pr - 14:
            dots.append(dot(pcx + x, pcy + z, 3.6))
# status light dash
paths.append(stroke_line((pcx - 20, Iy + 190), (pcx + 20, Iy + 190), 9))
# side button tick
paths.append(stroke_line((Ix + I_W + 14, Iy + 150), (Ix + I_W + 14, Iy + 214), 9))
# base contact line
paths.append(stroke_line((Ix + 40, Iy + I_H - 48), (Ix + I_W - 40, Iy + I_H - 48), 7))

# ===== O : portable speaker =====
paths.append(ring(Ocx, cy, O_R, 24, 1.6, 480))
inner = 122
paths.append(ring(Ocx, cy, inner, 11, 0.9, 360))
# cone hint: partial inner arc
paths.append(brush(circle_pts(Ocx, cy, 86, start=200, sweep=120, amp=0.6, steps=80), 6, taper=0.35))
# dust cap
paths.append(ring(Ocx, cy, 38, 9, 0.3, 160))
paths.append(brush(circle_pts(Ocx, cy, 20, start=200, sweep=80, amp=0.2, steps=40), 5, taper=0.4))  # glint
# grille dots on the ring
mid = (O_R + inner) / 2
for rr, n, off in [(mid - 15, 30, 0.0), (mid + 15, 34, 0.5)]:
    for i in range(n):
        a = 2 * math.pi * (i + off) / n
        dots.append(dot(Ocx + rr * math.cos(a), cy + rr * math.sin(a), 4.2))
# carry loop top-right
la = math.radians(-45)
lx, ly = Ocx + (O_R + 26) * math.cos(la), cy + (O_R + 26) * math.sin(la)
paths.append(brush(circle_pts(lx, ly, 24, start=150, sweep=300, amp=0.5, steps=100), 10, taper=0.15))


def svg(ink, paper=None, rounded_bg=False, pad_scale=1.0):
    body = "\n".join(f'<path d="{d}"/>' for d in paths) + "\n" + "\n".join(dots)
    bg = ""
    if paper and rounded_bg:
        bg = f'<rect width="{S}" height="{S}" rx="228" fill="{paper}"/>'
    elif paper:
        bg = f'<rect width="{S}" height="{S}" fill="{paper}"/>'
    tf = ""
    if pad_scale != 1.0:
        tf = f' transform="translate({S/2},{S/2}) scale({pad_scale}) translate({-S/2},{-S/2})"'
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {S} {S}" width="{S}" height="{S}">'
            f'{bg}<g fill="{ink}" fill-rule="evenodd"{tf}>{body}</g></svg>')


files = {
    "io-handdrawn-black.svg": svg("#111111", "#FAFAF7"),
    "io-handdrawn-white.svg": svg("#F5F5F2", "#0E0E0E"),
    "io-handdrawn-transparent.svg": svg("#111111"),
    "io-handdrawn-app-icon.svg": svg("#F5F5F2", "#0E0E0E", rounded_bg=True, pad_scale=0.82),
}
for name, data in files.items():
    with open(os.path.join(OUT, name), "w") as f:
        f.write(data)
    print("wrote", name)
