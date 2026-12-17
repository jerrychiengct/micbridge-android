"""MicBridge glass IO mark: one geometry, every output.

The mark is two objects and nothing else: I, a clip-on mic capsule with one port and the
on-air light; O, a speaker ring with its driver. Drawn as polished glass on black.

Usage: python3 glass_io.py <repo_root>
Writes branding/glass/*.svg and the Android launcher vectors in app/src/main/res/drawable.
Render PNGs with render_png.js (Chromium) after running this.
"""
import os, sys

ROOT = sys.argv[1] if len(sys.argv) > 1 else "."
OUT = os.path.join(ROOT, "branding", "glass")
RES = os.path.join(ROOT, "app", "src", "main", "res", "drawable")

# Geometry in a 108-unit adaptive-icon canvas, mark centred on (54, 54).
# The Java GlassMark drawable uses the same numbers (keep them in step).
I_X, I_Y, I_W, I_H = 30.0, 38.0, 11.0, 32.0          # capsule
PORT = (35.5, 45.0, 2.3)                             # mic port (cut out)
LED = (35.5, 63.0, 1.35)                             # on-air light
O_C, O_R, O_RI = (62.5, 54.0), 16.0, 11.4            # speaker ring
DRIVER = 3.6                                          # speaker driver
SILVER = [("0", "#FFFFFF"), ("0.55", "#E4E4E8"), ("1", "#9C9CA4")]
LIVE = "#FF3B30"

def circle(cx, cy, r, ccw=False):
    s = 0 if ccw else 1
    return (f"M{cx - r:.3f},{cy:.3f} a{r:.3f},{r:.3f} 0 1,{s} {2 * r:.3f},0 "
            f"a{r:.3f},{r:.3f} 0 1,{s} {-2 * r:.3f},0 Z")

def capsule(x, y, w, h):
    r = w / 2
    return (f"M{x:.3f},{y + r:.3f} a{r:.3f},{r:.3f} 0 0,1 {w:.3f},0 L{x + w:.3f},{y + h - r:.3f} "
            f"a{r:.3f},{r:.3f} 0 0,1 {-w:.3f},0 Z")

def mark_path():
    """Even-odd: capsule minus port, ring, driver."""
    return " ".join([capsule(I_X, I_Y, I_W, I_H), circle(*PORT), circle(*O_C, O_R), circle(*O_C, O_RI),
                     circle(*O_C, DRIVER)])

def led_path():
    return circle(*LED)

# ---------------------------------------------------------------- SVG (brand master)
def svg_icon(size=1024, rounded=True):
    """App-store icon: black glass tile, rim light, silver glass mark, soft glow."""
    k = size / 108.0
    tile_r = 24 * k if rounded else 0
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="{size}" height="{size}" viewBox="0 0 108 108">
  <defs>
    <radialGradient id="tile" cx="0.32" cy="0.18" r="1.05">
      <stop offset="0" stop-color="#2C2C31"/><stop offset="0.45" stop-color="#0E0E10"/><stop offset="1" stop-color="#000000"/>
    </radialGradient>
    <linearGradient id="sheen" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0" stop-color="#FFFFFF" stop-opacity="0.10"/><stop offset="1" stop-color="#FFFFFF" stop-opacity="0"/>
    </linearGradient>
    <linearGradient id="rim" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0" stop-color="#FFFFFF" stop-opacity="0.34"/><stop offset="0.35" stop-color="#FFFFFF" stop-opacity="0.06"/>
      <stop offset="1" stop-color="#FFFFFF" stop-opacity="0.12"/>
    </linearGradient>
    <linearGradient id="silver" x1="0" y1="36" x2="0" y2="72" gradientUnits="userSpaceOnUse">
      {"".join(f'<stop offset="{o}" stop-color="{c}"/>' for o, c in SILVER)}
    </linearGradient>
    <filter id="glow" x="-50%" y="-50%" width="200%" height="200%"><feGaussianBlur stdDeviation="3.2"/></filter>
    <filter id="ledglow" x="-300%" y="-300%" width="700%" height="700%"><feGaussianBlur stdDeviation="1.1"/></filter>
    <clipPath id="clip"><rect width="108" height="108" rx="{tile_r / k:.3f}"/></clipPath>
  </defs>
  <g clip-path="url(#clip)">
    <rect width="108" height="108" fill="url(#tile)"/>
    <path d="M0,0 H108 V40 C80,50 28,50 0,40 Z" fill="url(#sheen)"/>
    <path d="{mark_path()}" fill-rule="evenodd" fill="#FFFFFF" opacity="0.16" filter="url(#glow)"/>
    <path d="{mark_path()}" fill-rule="evenodd" fill="url(#silver)"/>
    <circle cx="{LED[0]}" cy="{LED[1]}" r="{LED[2] * 1.8}" fill="{LIVE}" opacity="0.55" filter="url(#ledglow)"/>
    <path d="{led_path()}" fill="{LIVE}"/>
  </g>
  <rect x="0.4" y="0.4" width="107.2" height="107.2" rx="{tile_r / k - 0.4:.3f}" fill="none" stroke="url(#rim)" stroke-width="0.8"/>
</svg>
'''

def svg_mark(color=None):
    """Mark alone on transparent: silver glass (dark backgrounds) or a flat colour."""
    fill = f'fill="{color}"' if color else 'fill="url(#silver)"'
    defs = "" if color else f'''<defs><linearGradient id="silver" x1="0" y1="36" x2="0" y2="72" gradientUnits="userSpaceOnUse">{"".join(f'<stop offset="{o}" stop-color="{c}"/>' for o, c in SILVER)}</linearGradient></defs>'''
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="560" height="340" viewBox="26 34 56 40">
  {defs}<path d="{mark_path()}" fill-rule="evenodd" {fill}/><path d="{led_path()}" fill="{LIVE}"/>
</svg>
'''

def svg_lockup(dark=True):
    bg, ink, sub = ("#000000", "#F5F5F7", "#8E8E93") if dark else ("#FFFFFF", "#0B0B0C", "#6E6E73")
    fill = "url(#silver)" if dark else ink
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="1600" height="500" viewBox="0 0 320 100">
  <defs>
    <radialGradient id="bg" cx="0.2" cy="0" r="1.2"><stop offset="0" stop-color="{"#1C1C20" if dark else "#FFFFFF"}"/><stop offset="1" stop-color="{bg}"/></radialGradient>
    <linearGradient id="silver" x1="0" y1="36" x2="0" y2="72" gradientUnits="userSpaceOnUse">{"".join(f'<stop offset="{o}" stop-color="{c}"/>' for o, c in SILVER)}</linearGradient>
  </defs>
  <rect width="320" height="100" fill="url(#bg)"/>
  <g transform="translate(-6,-4)"><path d="{mark_path()}" fill-rule="evenodd" fill="{fill}"/><path d="{led_path()}" fill="{LIVE}"/></g>
  <text x="96" y="58" font-family="Inter, 'Helvetica Neue', Arial, sans-serif" font-weight="500" font-size="30" letter-spacing="-0.6" fill="{ink}">MicBridge</text>
  <text x="97" y="74" font-family="Inter, 'Helvetica Neue', Arial, sans-serif" font-weight="400" font-size="8.6" letter-spacing="2.6" fill="{sub}">LIVE VOICE · ON YOUR PHONE</text>
</svg>
'''

# ---------------------------------------------------------------- Android vectors
HEAD = ('<?xml version="1.0" encoding="utf-8"?>\n<!-- Generated by branding/glass/glass_io.py. Edit the generator, not this file. -->\n'
        '<vector xmlns:android="http://schemas.android.com/apk/res/android" xmlns:aapt="http://schemas.android.com/aapt"\n'
        '    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">\n')

def stops(items):
    return "".join(f'\n                <item android:offset="{o}" android:color="{c.replace("#", "#FF")}"/>' for o, c in items)

def foreground():
    return HEAD + f'''    <path android:fillType="evenOdd" android:pathData="{mark_path()}">
        <aapt:attr name="android:fillColor">
            <gradient android:type="linear" android:startX="0" android:startY="36" android:endX="0" android:endY="72">{stops(SILVER)}
            </gradient>
        </aapt:attr>
    </path>
    <path android:fillColor="{LIVE.replace("#", "#FF")}" android:pathData="{led_path()}"/>
</vector>
'''

def background():
    return HEAD + '''    <path android:pathData="M0,0 H108 V108 H0 Z">
        <aapt:attr name="android:fillColor">
            <gradient android:type="radial" android:centerX="34" android:centerY="20" android:gradientRadius="112">
                <item android:offset="0" android:color="#FF2C2C31"/>
                <item android:offset="0.45" android:color="#FF0E0E10"/>
                <item android:offset="1" android:color="#FF000000"/>
            </gradient>
        </aapt:attr>
    </path>
    <path android:pathData="M0,0 H108 V40 C80,50 28,50 0,40 Z">
        <aapt:attr name="android:fillColor">
            <gradient android:type="linear" android:startX="0" android:startY="0" android:endX="0" android:endY="48">
                <item android:offset="0" android:color="#1AFFFFFF"/>
                <item android:offset="1" android:color="#00FFFFFF"/>
            </gradient>
        </aapt:attr>
    </path>
</vector>
'''

def monochrome():
    # Themed icons tint every pixel one colour, so the LED is cut out of the capsule instead.
    return HEAD + f'''    <path android:fillColor="#FFFFFFFF" android:fillType="evenOdd" android:pathData="{mark_path()} {led_path()}"/>
</vector>
'''

def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(text)

write(os.path.join(OUT, "micbridge-glass-icon.svg"), svg_icon())
write(os.path.join(OUT, "micbridge-glass-mark.svg"), svg_mark())
write(os.path.join(OUT, "micbridge-mark-black.svg"), svg_mark("#0B0B0C"))
write(os.path.join(OUT, "micbridge-mark-white.svg"), svg_mark("#FFFFFF"))
write(os.path.join(OUT, "micbridge-lockup-dark.svg"), svg_lockup(True))
write(os.path.join(OUT, "micbridge-lockup-light.svg"), svg_lockup(False))
write(os.path.join(RES, "ic_launcher_foreground.xml"), foreground())
write(os.path.join(RES, "ic_launcher_background.xml"), background())
write(os.path.join(RES, "ic_launcher_monochrome.xml"), monochrome())
print("wrote glass IO assets")
