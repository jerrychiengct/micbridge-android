"""Writes how-it-works.svg (dark, CSS variables) following the baoyu-diagram skill's rules.
Theme values come from glass-dark.json / glass-light.json next to this file.
Then: bun <baoyu-diagram>/scripts/theme-switch.ts how-it-works.svg --theme=glass-light --output=how-it-works.light.svg
      bun <baoyu-diagram>/scripts/main.ts how-it-works.svg --theme glass-dark
      bun <baoyu-diagram>/scripts/main.ts how-it-works.svg --theme glass-light -o how-it-works.light@2x.png
(copy the two theme files into the skill's themes/ folder first)."""
import json, os
HERE = os.path.dirname(os.path.abspath(__file__))
theme = json.load(open(os.path.join(HERE, 'glass-dark.json')))
root = "\n".join(f"    {k}: {v};" for k, v in theme.items() if k.startswith('--'))
W, H = 1000, 490
boxes = []
def box(x, y, w, h, kind, name, subs, rx=10):
    boxes.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{rx}" fill="var(--mask)"/>')
    boxes.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{rx}" fill="var(--color-{kind}-fill)" stroke="var(--color-{kind}-stroke)" stroke-width="1.2"/>')
    cx = x + w / 2; ty = y + (h - (14 + 13 * len(subs))) / 2 + 12
    boxes.append(f'<text x="{cx}" y="{ty:.1f}" class="name" text-anchor="middle">{name}</text>')
    for i, s in enumerate(subs):
        boxes.append(f'<text x="{cx}" y="{ty + 16 + i * 12.5:.1f}" class="sub" text-anchor="middle">{s}</text>')
mics = [("Phone mic", ["built-in"]), ("USB / wired mic", ["incl. wireless", "USB receivers"]), ("Headset mic", ["wired"])]
spk = [("Bluetooth speaker", ["media audio", "any brand"]), ("Wired / USB audio", ["less delay"]), ("Phone speaker", ["low volume only"])]
cols_y = [128, 204, 280]; bw, bh = 150, 60; lx, rx_ = 30, 820
px0, py, pw, ph, gap = 243, 160, 90, 78, 18
stages = [("Capture", ["format check", "5 ms blocks"]), ("Voice care", ["noise floor", "de-ess · level"]), ("Your sound", ["17 presets", "EQ · effects"]), ("Limiter", ["clip guard"]), ("Output", ["adaptive", "buffering"])]
px = [px0 + i * (pw + gap) for i in range(5)]; pcy = py + ph / 2
arrows = []
for i in range(3):
    cy = cols_y[i] + bh / 2
    arrows.append((f"M{lx + bw},{cy} C{lx + bw + 30},{cy} {px0 - 34},{pcy} {px0 - 4},{pcy}", "live", "arrow-live"))
for i in range(4):
    arrows.append((f"M{px[i] + pw},{pcy} L{px[i + 1] - 3},{pcy}", "live", "arrow-live"))
ox = px[4] + pw
for i in range(3):
    cy = cols_y[i] + bh / 2
    arrows.append((f"M{ox},{pcy} C{ox + 34},{pcy} {rx_ - 30},{cy} {rx_ - 4},{cy}", "live", "arrow-live"))
cx0, cy0, cw, chh = 243, 292, 522, 84
arrows.append((f"M{cx0 + cw / 2},{cy0} L{cx0 + cw / 2},{py + ph + 4}", "ctrl", "arrow"))
parts = ['<rect width="100%" height="100%" fill="var(--bg)"/><rect width="100%" height="100%" fill="url(#grid)"/>',
         '<rect x="222" y="98" width="564" height="324" rx="18" fill="var(--color-accent-fill)" stroke="var(--color-accent-stroke)" stroke-width="1" stroke-dasharray="6,4"/>',
         '<text x="238" y="120" class="region">ON YOUR ANDROID PHONE · MICBRIDGE</text>']
parts += [f'<path d="{d}" class="{c}" marker-end="url(#{m})"/>' for d, c, m in arrows]
for i, (n, s) in enumerate(mics): box(lx, cols_y[i], bw, bh, "primary", n, s)
for i, (n, s) in enumerate(stages): box(px[i], py, pw, ph, "secondary", n, s)
for i, (n, s) in enumerate(spk): box(rx_, cols_y[i], bw, bh, "primary", n, s)
box(cx0, cy0, cw, chh, "neutral", "Session control", ["Starts muted. Android verifies the route before Unmute.", "Keeps running with the screen locked; notification Mute / Stop."])
parts += boxes
ly = 456
parts += [f'<text x="{lx}" y="116" class="col">MICROPHONE</text>', f'<text x="{rx_}" y="116" class="col">SPEAKER</text>',
          f'<text x="{cx0 + cw / 2 + 8}" y="{(cy0 + py + ph) / 2 + 4}" class="tiny">mute / stop</text>',
          '<text x="504" y="404" class="sub" text-anchor="middle">Processed on the phone. No recordings, cloud upload, ads or analytics.</text>',
          '<text x="30" y="46" class="title">How MicBridge works</text>',
          '<text x="30" y="66" class="sub">Your microphone in, your speaker out. Every step runs on the phone.</text>',
          f'<path d="M30,{ly} L70,{ly}" class="live"/><text x="80" y="{ly + 3}" class="sub">live voice path</text>',
          f'<path d="M200,{ly} L240,{ly}" class="ctrl"/><text x="250" y="{ly + 3}" class="sub">control</text>',
          f'<text x="970" y="{ly + 3}" class="sub" text-anchor="end">Bluetooth adds its own delay; wired or USB is usually faster.</text>']
svg = f'''<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}">
<style>
  :root {{
{root}
  }}
  text {{ font-family: 'JetBrains Mono', 'SF Mono', 'Cascadia Code', 'Noto Sans Mono', 'DejaVu Sans Mono', monospace; }}
  .title {{ font-size: 18px; font-weight: 700; fill: var(--text); }}
  .name {{ font-size: 12px; font-weight: 600; fill: var(--text); }}
  .sub {{ font-size: 9.5px; fill: var(--text-muted); }}
  .tiny {{ font-size: 8px; fill: var(--text-muted); }}
  .col, .region {{ font-size: 9px; font-weight: 600; letter-spacing: 1.5px; fill: var(--text-muted); }}
  .live {{ fill: none; stroke: var(--color-alert-stroke); stroke-width: 1.6; }}
  .ctrl {{ fill: none; stroke: var(--arrow); stroke-width: 1.2; stroke-dasharray: 4,3; }}
</style>
<defs>
  <pattern id="grid" width="40" height="40" patternUnits="userSpaceOnUse"><path d="M 40 0 L 0 0 0 40" fill="none" stroke="var(--bg-grid)" stroke-width="0.5"/></pattern>
  <marker id="arrow" markerWidth="10" markerHeight="7" refX="9" refY="3.5" orient="auto"><polygon points="0 0, 10 3.5, 0 7" fill="var(--arrow)"/></marker>
  <marker id="arrow-live" markerWidth="10" markerHeight="7" refX="9" refY="3.5" orient="auto"><polygon points="0 0, 10 3.5, 0 7" fill="var(--color-alert-stroke)"/></marker>
</defs>
{chr(10).join(parts)}
</svg>
'''
open(os.path.join(HERE, 'how-it-works.svg'), 'w').write(svg)
