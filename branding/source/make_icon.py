"""Generate Kitted Out's 32x32 pixel-art mod icon (Icon Option 1: winged gold/cyan ring with amethyst core)
and export crisp nearest-neighbor sizes for CurseForge, wiki, and NeoForge iconFile.

Run from repo root:
    python branding/source/make_icon.py
"""
import math
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ICON_DIR = ROOT / "branding" / "icon"
MOD_ICON_OUT = ROOT / "common" / "src" / "main" / "resources" / "kittedout_icon.png"

# ItMeCasey palette + Icon Option 1 colors
OUTER   = (15, 14, 26, 255)      # #0f0e1a
BG      = (24, 22, 38, 255)      # #181626
BG_GLOW = (38, 34, 62, 255)      # subtle halo behind gem
CY_HI   = (180, 246, 255, 255)   # #b4f6ff
CY      = (46, 196, 214, 255)    # #2ec4d6
CY_LO   = (27, 127, 149, 255)    # #1b7f95

GOLD_OUT = (112, 66, 20, 255)
GOLD_LO  = (188, 124, 30, 255)
GOLD     = (236, 192, 62, 255)
GOLD_HI  = (253, 248, 160, 255)

WING_OUT = (62, 92, 118, 255)
WING_LO  = (132, 186, 214, 255)
WING     = (198, 236, 250, 255)
WING_HI  = (246, 254, 255, 255)

GEM_OUT  = (74, 30, 112, 255)
GEM_LO   = (142, 62, 198, 255)
GEM      = (204, 118, 248, 255)
GEM_HI   = (250, 214, 255, 255)


def draw_icon() -> Image.Image:
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    px = img.load()

    # 1. Stepped-rounded square tile (radius 5) with cyan bevel frame
    for y in range(32):
        for x in range(32):
            dx = max(0, 4 - x, x - 27)
            dy = max(0, 4 - y, y - 27)
            dist = math.hypot(dx, dy)
            if dist > 4.6:
                continue
            if dist > 3.6 or x in (0, 31) or y in (0, 31):
                px[x, y] = OUTER
            elif x in (1, 2) or y in (1, 2):
                px[x, y] = CY_HI if (x == 1 or y == 1) and x + y < 32 else CY
            elif x in (29, 30) or y in (29, 30):
                px[x, y] = CY_LO if (x == 30 or y == 30) else CY
            else:
                d_gem = math.hypot(x - 15.5, y - 10.5)
                px[x, y] = BG_GLOW if d_gem < 6.0 else BG

    # 2. Symmetrical 3-feather swept wings behind the ring
    wing_pts = [
        # (offset_from_center, y, color)
        (5, 13, WING_OUT), (6, 12, WING_OUT), (7, 11, WING_OUT), (8, 10, WING_OUT), (9, 9, WING_OUT), (10, 9, WING_OUT),
        (11, 10, WING_OUT), (11, 11, WING_OUT), (10, 12, WING_OUT), (11, 13, WING_OUT), (10, 14, WING_OUT),
        (10, 15, WING_OUT), (9, 16, WING_OUT), (8, 17, WING_OUT), (7, 17, WING_OUT), (6, 17, WING_OUT),
        # Feathers fill
        (6, 13, WING), (7, 12, WING_HI), (8, 11, WING_HI), (9, 10, WING_HI), (10, 10, WING_HI),
        (7, 13, WING), (8, 12, WING), (9, 11, WING_HI), (10, 11, WING),
        (6, 14, WING_LO), (7, 14, WING), (8, 13, WING), (9, 12, WING),
        (6, 15, WING_LO), (7, 15, WING_LO), (8, 14, WING), (9, 13, WING), (10, 13, WING),
        (6, 16, WING_LO), (7, 16, WING_LO), (8, 15, WING_LO), (9, 14, WING_LO),
        (8, 16, WING_LO),
    ]
    for dx, y, col in wing_pts:
        px[15 - dx, y] = col
        px[16 + dx, y] = col

    # 3. Round gold ring band centered at (15.5, 19.0)
    cx, cy = 15.5, 19.0
    for y in range(11, 28):
        for x in range(7, 25):
            r = math.hypot(x - cx, y - cy)
            if 4.2 <= r <= 7.2:
                if r >= 6.4 or r <= 4.7:
                    px[x, y] = GOLD_OUT
                elif abs(r - 5.55) < 0.42 and (x + y) % 3 == 0:
                    px[x, y] = CY
                elif (x - cx) + (y - cy) < -1.5:
                    px[x, y] = GOLD_HI if r < 5.7 else GOLD
                elif (x - cx) + (y - cy) > 2.0:
                    px[x, y] = GOLD_LO
                else:
                    px[x, y] = GOLD

    # 4. Gold crown bezel holding the amethyst gem
    for y in range(11, 14):
        for x in range(13, 19):
            px[x, y] = GOLD_OUT if (y == 13 or x in (13, 18)) else GOLD_HI

    # 5. Faceted glowing amethyst gem centered at top of ring (15.5, 9.0)
    gem = [
        "....vv....",
        "...vPPv...",
        "..vPPPPv..",
        ".vPPpppv..",
        ".vPpppjjv.",
        "..vpjjjv..",
        "...vjjv...",
        "....vv....",
    ]
    gmap = {"v": GEM_OUT, "j": GEM_LO, "p": GEM, "P": GEM_HI}
    for gy, row in enumerate(gem):
        for gx, ch in enumerate(row):
            if ch != ".":
                px[11 + gx, 5 + gy] = gmap[ch]

    # Tiny cyan/violet sparkles beside the gem
    for sx, sy, c in ((21, 7, GEM_HI), (20, 7, GEM), (22, 7, GEM), (21, 6, GEM), (21, 8, GEM)):
        px[sx, sy] = c

    return img


def write_svg(img: Image.Image, out_path: Path) -> None:
    lines = [
        '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 32 32" width="1024" height="1024" shape-rendering="crispEdges">'
    ]
    px = img.load()
    for y in range(32):
        x = 0
        while x < 32:
            r, g, b, a = px[x, y]
            if a == 0:
                x += 1
                continue
            run = 1
            while x + run < 32 and px[x + run, y] == (r, g, b, a):
                run += 1
            fill = f"#{r:02x}{g:02x}{b:02x}"
            lines.append(f'<rect x="{x}" y="{y}" width="{run}" height="1" fill="{fill}"/>')
            x += run
    lines.append("</svg>\n")
    out_path.write_text("\n".join(lines), encoding="utf-8")


def main():
    ICON_DIR.mkdir(parents=True, exist_ok=True)
    MOD_ICON_OUT.parent.mkdir(parents=True, exist_ok=True)
    base = draw_icon()
    for sz in (32, 128, 256, 512, 1024):
        base.resize((sz, sz), Image.Resampling.NEAREST).save(ICON_DIR / f"icon_{sz}.png")
    write_svg(base, ICON_DIR / "icon.svg")
    base.resize((128, 128), Image.Resampling.NEAREST).save(MOD_ICON_OUT)
    print(f"Generated icon_32..1024.png and icon.svg in {ICON_DIR}")
    print(f"Generated mod iconFile -> {MOD_ICON_OUT}")


if __name__ == "__main__":
    main()
