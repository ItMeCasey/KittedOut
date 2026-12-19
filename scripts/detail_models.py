"""Procedural Relic Bench block model + beveled 4-px-per-unit atlas for Kitted Out.

Follows the Arc/minecraft-model-style pipeline adapted to a vanilla+ adventure palette
(deepslate plinth, dark oak benchtop, brass brackets, velvet tray, amethyst crystal).

Run from repo root:
    python scripts/detail_models.py
"""
import json
import math
import random
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
ASSET_DIR = ROOT / "common" / "src" / "main" / "resources" / "assets" / "kittedout"
BLOCK_TEX_DIR = ASSET_DIR / "textures" / "block"
BLOCK_MODEL_DIR = ASSET_DIR / "models" / "block"
BLOCKSTATE_DIR = ASSET_DIR / "blockstates"
ITEM_MODEL_DIR = ASSET_DIR / "models" / "item"
ITEM_DEF_DIR = ASSET_DIR / "items"
PREVIEW_PATH = Path(
    r"C:\Users\casey\.gemini\antigravity\brain\b0bb6439-8770-4c2e-bf25-cb4362f0772c\scratch\kittedout-art\relic_bench_preview.png"
)

PPU = 4
FACES = {"north": (0, 1), "south": (0, 1), "east": (2, 1), "west": (2, 1), "up": (0, 2), "down": (0, 2)}

# base RGB, grain, edge style ("bevel", "soft", or None), rivets
MATERIALS = {
    "deepslate":    ((68, 70, 78), 7, "bevel", False),
    "stone_trim":   ((104, 108, 118), 6, "bevel", False),
    "dark_stone":   ((44, 46, 54), 5, "bevel", False),
    "black":        ((24, 24, 32), 2, "soft", False),
    "oak":          ((108, 72, 42), 6, "bevel", False),
    "oak_dark":     ((78, 50, 28), 5, "bevel", False),
    "handle":       ((92, 60, 34), 4, "soft", False),
    "brass":        ((204, 152, 54), 7, "bevel", False),
    "gold":         ((232, 188, 66), 6, "bevel", False),
    "iron":         ((162, 168, 178), 6, "bevel", False),
    "velvet":       ((96, 30, 56), 5, "soft", False),
    "velvet_trim":  ((54, 28, 74), 4, "soft", False),
    "amethyst":     ((198, 116, 255), 9, "soft", False),
    "amethyst_top": ((236, 188, 255), 6, "soft", False),
    "amethyst_off": ((118, 78, 148), 5, "soft", False),
    "glass":        ((186, 232, 248), 0, None, False),
}


def box(start, end, material="deepslate", glows=False, rotate=None):
    return {"from": start, "to": end, "material": material, "glows": glows, "rotate": rotate}


def shade(color, amount):
    return tuple(max(0, min(255, int(c + amount))) for c in color[:3])


def patch(material, width, height, rng):
    base, grain, edge, rivets = MATERIALS[material]
    image = Image.new("RGBA", (width, height))
    px = image.load()
    for y in range(height):
        for x in range(width):
            px[x, y] = shade(base, rng.randint(-grain, grain)) + (255,)
    d = ImageDraw.Draw(image)

    if material == "glass":
        d.rectangle([0, 0, width - 1, height - 1], fill=base + (110,), outline=(220, 246, 255, 220))
        if width >= 4 and height >= 4:
            d.line([1, height - 2, width - 2, 1], fill=(255, 255, 255, 190))
        return image

    # Plank seams & subtle wood grain for dark oak tabletop
    if material in ("oak", "oak_dark"):
        for y in range(height):
            row_shift = ((y * 7) % 11) - 5
            if y > 0 and y % 8 == 0:
                for x in range(width):
                    px[x, y] = shade(base, -26) + (255,)
            else:
                for x in range(width):
                    streak = ((x + y * 3) % 13 == 0)
                    delta = row_shift + (-8 if streak else 0) + rng.randint(-grain, grain)
                    px[x, y] = shade(base, delta) + (255,)

    # Faceted stone mottling on deepslate
    if material == "deepslate" and width >= 8 and height >= 8:
        for _ in range(max(2, (width * height) // 90)):
            rx = rng.randint(1, width - 3)
            ry = rng.randint(1, height - 3)
            rw = rng.randint(2, min(5, width - rx))
            rh = rng.randint(1, min(3, height - ry))
            d.rectangle([rx, ry, rx + rw - 1, ry + rh - 1], fill=shade(base, rng.choice((-10, 9))) + (255,))

    # Inner bright facet for glowing amethyst crystal
    if material in ("amethyst", "amethyst_top") and min(width, height) >= 3:
        inset = max(1, min(width, height) // 4)
        d.rectangle([inset, inset, width - 1 - inset, height - 1 - inset], fill=shade(base, 44) + (255,))

    if edge and width > 2 and height > 2:
        strength = 1.0 if edge == "bevel" else 0.5
        d.line([1, 1, width - 2, 1], fill=shade(base, 36 * strength) + (255,))
        d.line([1, 1, 1, height - 2], fill=shade(base, 24 * strength) + (255,))
        d.line([1, height - 2, width - 2, height - 2], fill=shade(base, -26 * strength) + (255,))
        d.line([width - 2, 1, width - 2, height - 2], fill=shade(base, -18 * strength) + (255,))
        d.rectangle([0, 0, width - 1, height - 1], outline=shade(base, -44 * strength) + (255,))

    if rivets and width >= 12 and height >= 12:
        for rx in (3, width - 5):
            for ry in (3, height - 5):
                d.rectangle([rx, ry, rx + 1, ry + 1], fill=shade(base, -34) + (255,))
                d.point((rx, ry), fill=shade(base, 54) + (255,))
    return image


def face_size(element, face):
    a, b = FACES[face]
    return tuple(max(1, int(math.ceil((element["to"][i] - element["from"][i]) * PPU - 1e-6))) for i in (a, b))


def relic_bench(active=False):
    """Detailed adventure Relic Bench: stepped deepslate plinth, carved pillars with brass bands,
    dark oak overhanging top with brass L-brackets, velvet cushion, caged amethyst crystal,
    magnifying glass and jeweler's hammer.
    """
    e = []
    crystal_mat = "amethyst" if active else "amethyst_off"
    crystal_tip = "amethyst_top" if active else "amethyst_off"

    # 1. Three-layer stepped deepslate plinth (0.0 -> 2.0)
    e.append(box([1.2, 0.0, 1.2], [14.8, 0.5, 14.8], "black"))
    e.append(box([0.8, 0.5, 0.8], [15.2, 1.5, 15.2], "deepslate"))
    e.append(box([1.5, 1.5, 1.5], [14.5, 2.0, 14.5], "dark_stone"))

    # 2. Core recessed stone body (2.0 -> 10.0)
    e.append(box([2.0, 2.0, 2.0], [14.0, 10.0, 14.0], "deepslate"))

    # 3. Four carved corner stone pillars + foot caps + brass bands (strictly zero coplanar faces!)
    corners = [(1.0, 1.0), (13.0, 1.0), (1.0, 13.0), (13.0, 13.0)]
    for cx, cz in corners:
        # Wide stone foot slightly taller/offset from plinth planes (y 0.02..2.06)
        e.append(box([cx - 0.3, 0.02, cz - 0.3], [cx + 2.3, 2.06, cz + 2.3], "stone_trim"))
        # Lower pillar shaft (y 2.06..5.2)
        e.append(box([cx, 2.06, cz], [cx + 2.0, 5.2, cz + 2.0], "stone_trim"))
        # Brass collar band (5.2..6.6) slightly proud
        e.append(box([cx - 0.15, 5.2, cz - 0.15], [cx + 2.15, 6.6, cz + 2.15], "brass"))
        # Upper pillar shaft (6.6..9.96)
        e.append(box([cx, 6.6, cz], [cx + 2.0, 9.96, cz + 2.0], "stone_trim"))

    # 4. Framed carved side panels & brass studs on all 4 faces (no blank faces)
    for sign, is_z in ((-1, True), (1, True), (-1, False), (1, False)):
        if is_z:
            z0 = 1.65 if sign == -1 else 14.0
            z1 = 2.0 if sign == -1 else 14.35
            bz0 = 1.45 if sign == -1 else 14.35
            bz1 = 1.65 if sign == -1 else 14.55
            # Framed stone inset rails (x 3.2..12.8)
            e.append(box([3.2, 2.2, z0], [12.8, 3.0, z1], "stone_trim"))
            e.append(box([3.2, 9.0, z0], [12.8, 9.8, z1], "stone_trim"))
            e.append(box([3.2, 3.0, z0], [4.0, 9.0, z1], "stone_trim"))
            e.append(box([12.0, 3.0, z0], [12.8, 9.0, z1], "stone_trim"))
            # Center relief diamond/plaque
            e.append(box([6.6, 4.6, z0], [9.4, 7.4, z1], "dark_stone"))
            e.append(box([7.3, 5.3, bz0], [8.7, 6.7, bz1], "brass"))
            # Side brass rivets along horizontal band height
            e.append(box([4.2, 5.5, bz0], [5.0, 6.3, bz1], "gold"))
            e.append(box([11.0, 5.5, bz0], [11.8, 6.3, bz1], "gold"))
        else:
            x0 = 1.65 if sign == -1 else 14.0
            x1 = 2.0 if sign == -1 else 14.35
            bx0 = 1.45 if sign == -1 else 14.35
            bx1 = 1.65 if sign == -1 else 14.55
            e.append(box([x0, 2.2, 3.2], [x1, 3.0, 12.8], "stone_trim"))
            e.append(box([x0, 9.0, 3.2], [x1, 9.8, 12.8], "stone_trim"))
            e.append(box([x0, 3.0, 3.2], [x1, 9.0, 4.0], "stone_trim"))
            e.append(box([x0, 3.0, 12.0], [x1, 9.0, 12.8], "stone_trim"))
            e.append(box([x0, 4.6, 6.6], [x1, 7.4, 9.4], "dark_stone"))
            e.append(box([bx0, 5.3, 7.3], [bx1, 6.7, 8.7], "brass"))
            e.append(box([bx0, 5.5, 4.2], [bx1, 6.3, 5.0], "gold"))
            e.append(box([bx0, 5.5, 11.0], [bx1, 6.3, 11.8], "gold"))

    # 5. Overhanging dark oak tabletop (10.0 -> 12.0)
    e.append(box([0.6, 10.0, 0.6], [15.4, 10.6, 15.4], "oak_dark"))
    e.append(box([0.2, 10.6, 0.2], [15.8, 12.0, 15.8], "oak"))

    # Brass corner L-brackets wrapping top corners (non-overlapping with tabletop)
    for sx, dx in ((0.0, 1.8), (16.0, -1.8)):
        for sz, dz in ((0.0, 1.8), (16.0, -1.8)):
            x0, x1 = sorted((sx, sx + dx))
            z0, z1 = sorted((sz, sz + dz))
            e.append(box([x0, 10.55, z0], [x1, 12.05, z1], "brass"))
            gx0 = x0 + 0.55
            gz0 = z0 + 0.55
            e.append(box([gx0, 12.05, gz0], [gx0 + 0.7, 12.25, gz0 + 0.7], "gold"))

    # 6. Velvet relic display cushion (centered on tabletop, y 12.0..13.0)
    e.append(box([4.5, 12.0, 4.5], [11.5, 12.45, 11.5], "velvet_trim"))
    e.append(box([4.85, 12.45, 4.85], [11.15, 13.0, 11.15], "velvet"))
    # Small gold cushion corner caps (offset 0.03 above velvet_trim y=12.45 so no coplanar overlap)
    for vx, vz in ((4.4, 4.4), (10.8, 4.4), (4.4, 10.8), (10.8, 10.8)):
        e.append(box([vx, 12.48, vz], [vx + 0.8, 13.08, vz + 0.8], "gold"))

    # 7. Ornate brass pedestal & caged amethyst focus crystal (13.0 -> 16.0)
    e.append(box([6.6, 13.0, 6.6], [9.4, 13.5, 9.4], "brass"))
    e.append(box([7.0, 13.5, 7.0], [9.0, 14.0, 9.0], "gold"))
    # Four corner prongs caging the crystal (y 13.52 so clear of pedestal top)
    for px, pz in ((6.55, 6.55), (8.95, 6.55), (6.55, 8.95), (8.95, 8.95)):
        e.append(box([px, 13.52, pz], [px + 0.5, 14.9, pz + 0.5], "gold"))
    # Amethyst crystal body (slightly raised above pedestal, glowing when active)
    cy0 = 14.05 if active else 14.02
    e.append(box([7.25, cy0, 7.25], [8.75, cy0 + 1.15, 8.75], crystal_mat, glows=active))
    e.append(box([7.55, cy0 + 1.15, 7.55], [8.45, cy0 + 1.75, 8.45], crystal_tip, glows=active))

    # 8. Front-left miniature magnifying glass on tabletop (resting at y=12.02 so clear of oak top)
    e.append(box([1.8, 12.02, 2.0], [3.6, 12.35, 3.8], "brass"))
    e.append(box([2.1, 12.35, 2.3], [3.3, 12.47, 3.5], "glass"))
    e.append(box([2.45, 12.02, 3.8], [2.95, 12.30, 5.2], "handle"))

    # 9. Front-right miniature jeweler's hammer on tabletop
    e.append(box([12.6, 12.02, 2.8], [13.2, 12.35, 5.4], "handle"))
    e.append(box([11.8, 12.02, 1.8], [14.0, 12.65, 2.8], "iron"))
    e.append(box([11.55, 12.08, 1.9], [11.8, 12.57, 2.7], "brass"))
    e.append(box([14.0, 12.08, 1.9], [14.25, 12.57, 2.7], "brass"))

    return e


def bake(models):
    keys = sorted(
        {(el["material"], *face_size(el, f)) for els in models.values() for el in els for f in FACES},
        key=lambda k: (-k[2], -k[1], k[0]),
    )
    size = 64
    while True:
        spots, x, y, row = {}, 0, 0, 0
        for key in keys:
            _, w, h = key
            if x + w > size:
                x, y, row = 0, y + row, 0
            spots[key] = (x, y)
            x, row = x + w, max(row, h)
        if y + row <= size and max(k[1] for k in keys) <= size:
            break
        size *= 2

    atlas = Image.new("RGBA", (size, size))
    for key, spot in spots.items():
        material, w, h = key
        atlas.paste(patch(material, w, h, random.Random(f"{material}{w}x{h}")), spot)

    unit = 16.0 / size
    result = {}
    for name, elements in models.items():
        out = []
        for el in elements:
            faces = {}
            for f in FACES:
                w, h = face_size(el, f)
                sx, sy = spots[(el["material"], w, h)]
                faces[f] = {"uv": [round(sx * unit, 4), round(sy * unit, 4), round((sx + w) * unit, 4), round((sy + h) * unit, 4)], "texture": "#atlas"}
            obj = {
                "from": [round(v, 3) for v in el["from"]],
                "to": [round(v, 3) for v in el["to"]],
                "faces": faces,
            }
            if el["glows"]:
                obj["light_emission"] = 15
            if el["rotate"]:
                obj["rotation"] = el["rotate"]
            out.append(obj)
        result[name] = out
    return atlas, result


def render_isometric_preview(elements_idle, elements_active, out_path):
    """Exact software Z-buffered isometric preview of Idle and Active Relic Bench."""
    def raster_model(canvas, elements, ox, oy, scale=18.5, label=""):
        W, H = canvas.size
        px = canvas.load()
        zbuf = {}

        # Isometric camera looking FROM (+x, +y, +z) toward (8, 8, 8):
        # Shows +y (up/top), +z (south/left), and +x (east/right) faces cleanly.
        def iso_and_depth(x, y, z):
            sx = ox + (x - z) * 0.8660254 * scale
            sy = oy + ((x + z) * 0.5 - y) * scale
            # Dot product toward camera (+1, +1, +1) (strictly positive depth closer to camera)
            depth = x + z + y * 1.15
            return sx, sy, depth

        def fill_face(pts, col, edge_col, res_alpha=255):
            proj = [iso_and_depth(*p) for p in pts]
            xs = [p[0] for p in proj]
            ys = [p[1] for p in proj]
            min_x, max_x = max(0, int(math.floor(min(xs)))), min(W - 1, int(math.ceil(max(xs))))
            min_y, max_y = max(0, int(math.floor(min(ys)))), min(H - 1, int(math.ceil(max(ys))))
            for ti, tri in enumerate(((proj[0], proj[1], proj[2]), (proj[0], proj[2], proj[3]))):
                (x0, y0, d0), (x1, y1, d1), (x2, y2, d2) = tri
                denom = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2)
                if abs(denom) < 1e-6:
                    continue
                for py in range(min_y, max_y + 1):
                    for px_i in range(min_x, max_x + 1):
                        w0 = ((y1 - y2) * (px_i - x2) + (x2 - x1) * (py - y2)) / denom
                        w1 = ((y2 - y0) * (px_i - x2) + (x0 - x2) * (py - y2)) / denom
                        w2 = 1.0 - w0 - w1
                        if w0 >= -1e-4 and w1 >= -1e-4 and w2 >= -1e-4:
                            d = w0 * d0 + w1 * d1 + w2 * d2
                            key = (px_i, py)
                            if res_alpha < 255:
                                if d > zbuf.get(key, -1e9):
                                    bg = px[px_i, py]
                                    a = res_alpha / 255.0
                                    px[px_i, py] = (
                                        int(col[0] * a + bg[0] * (1 - a)),
                                        int(col[1] * a + bg[1] * (1 - a)),
                                        int(col[2] * a + bg[2] * (1 - a)),
                                        255,
                                    )
                            elif d > zbuf.get(key, -1e9):
                                zbuf[key] = d
                                # Only outline outer quad edges, NOT the internal diagonal (0->2)
                                on_outer = (
                                    (ti == 0 and (w0 < 0.04 or w2 < 0.04))
                                    or (ti == 1 and (w0 < 0.04 or w1 < 0.04))
                                )
                                px[px_i, py] = edge_col if on_outer else col

        for el in elements:
            x0, y0, z0 = el["from"]
            x1, y1, z1 = el["to"]
            base = MATERIALS[el["material"]][0]
            glow = el["glows"]
            alpha = 150 if el["material"] == "glass" else 255
            visible = [
                ([(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)], 1.12),  # up (+y)
                ([(x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)], 0.90),  # south (+z)
                ([(x1, y0, z0), (x1, y0, z1), (x1, y1, z1), (x1, y1, z0)], 0.72),  # east (+x)
            ]
            for pts, mul in visible:
                if glow:
                    mul = min(1.30, mul + 0.24)
                col = tuple(max(0, min(255, int(c * mul))) for c in base) + (alpha,)
                ecol = tuple(max(0, min(255, int(c * mul * 0.66))) for c in base) + (alpha,)
                fill_face(pts, col, ecol, res_alpha=alpha)

        d = ImageDraw.Draw(canvas)
        if label:
            d.text((ox, int(oy + scale * 17.5)), label, fill=(225, 228, 240, 255), anchor="mm")

    W, H = 980, 560
    canvas = Image.new("RGBA", (W, H), (22, 21, 34, 255))
    d = ImageDraw.Draw(canvas)
    d.text((W // 2, 30), "Relic Bench - Z-Buffered Isometric Model Preview (PPU=4, 0 Z-Fight)", fill=(180, 246, 255, 255), anchor="mm")
    raster_model(canvas, elements_idle, 260, 200, scale=15.0, label="Idle (active=false)")
    raster_model(canvas, elements_active, 720, 200, scale=15.0, label="Active (active=true, glowing amethyst)")
    out_path.parent.mkdir(parents=True, exist_ok=True)
    canvas.save(out_path)


def main():
    BLOCK_TEX_DIR.mkdir(parents=True, exist_ok=True)
    BLOCK_MODEL_DIR.mkdir(parents=True, exist_ok=True)
    BLOCKSTATE_DIR.mkdir(parents=True, exist_ok=True)
    ITEM_MODEL_DIR.mkdir(parents=True, exist_ok=True)
    ITEM_DEF_DIR.mkdir(parents=True, exist_ok=True)

    raw_idle = relic_bench(False)
    raw_active = relic_bench(True)
    atlas, baked = bake({"relic_bench": raw_idle, "relic_bench_active": raw_active})
    atlas_path = BLOCK_TEX_DIR / "relic_bench_atlas.png"
    atlas.save(atlas_path)

    for name in ("relic_bench", "relic_bench_active"):
        model = {
            "parent": "minecraft:block/block",
            "textures": {
                "atlas": "kittedout:block/relic_bench_atlas",
                "particle": "kittedout:block/relic_bench_atlas",
            },
            "elements": baked[name],
        }
        (BLOCK_MODEL_DIR / f"{name}.json").write_text(json.dumps(model, indent=2) + "\n", encoding="utf-8")

    blockstate = {
        "variants": {
            "facing=north,active=false": {"model": "kittedout:block/relic_bench"},
            "facing=east,active=false":  {"model": "kittedout:block/relic_bench", "y": 90},
            "facing=south,active=false": {"model": "kittedout:block/relic_bench", "y": 180},
            "facing=west,active=false":  {"model": "kittedout:block/relic_bench", "y": 270},
            "facing=north,active=true":  {"model": "kittedout:block/relic_bench_active"},
            "facing=east,active=true":   {"model": "kittedout:block/relic_bench_active", "y": 90},
            "facing=south,active=true":  {"model": "kittedout:block/relic_bench_active", "y": 180},
            "facing=west,active=true":   {"model": "kittedout:block/relic_bench_active", "y": 270},
        }
    }
    (BLOCKSTATE_DIR / "relic_bench.json").write_text(json.dumps(blockstate, indent=2) + "\n", encoding="utf-8")

    (ITEM_MODEL_DIR / "relic_bench.json").write_text(
        json.dumps({"parent": "kittedout:block/relic_bench"}, indent=2) + "\n", encoding="utf-8"
    )
    (ITEM_DEF_DIR / "relic_bench.json").write_text(
        json.dumps({"model": {"type": "minecraft:model", "model": "kittedout:item/relic_bench"}}, indent=2) + "\n",
        encoding="utf-8",
    )

    render_isometric_preview(raw_idle, raw_active, PREVIEW_PATH)
    print(f"Relic Bench baked: {len(raw_idle)} boxes (idle), {len(raw_active)} boxes (active), atlas {atlas.size[0]}x{atlas.size[1]}")
    print(f"Preview: {PREVIEW_PATH}")


if __name__ == "__main__":
    main()
