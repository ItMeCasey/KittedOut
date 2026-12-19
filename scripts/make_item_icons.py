"""Build Kitted Out's vanilla-derived Guide Book icon, ensure 26.3 item JSONs, verify 16x16 RGBA icons,
and render an authentic Minecraft inventory-slot contact sheet.

The 14 relic icons in textures/item/ are generated via PixelLab (create_image_pixen, 16x16 transparent)
and are never overwritten by this script.

Run from repo root:
    python scripts/make_item_icons.py [--regen-book]
"""
import argparse
import json
import random
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
ASSET_DIR = ROOT / "common" / "src" / "main" / "resources" / "assets" / "kittedout"
TEX_DIR = ASSET_DIR / "textures" / "item"
MODEL_DIR = ASSET_DIR / "models" / "item"
ITEM_DEF_DIR = ASSET_DIR / "items"
ART_DIR = Path(
    r"C:\Users\casey\.gemini\antigravity\brain\b0bb6439-8770-4c2e-bf25-cb4362f0772c\scratch\kittedout-art"
)
VANILLA_BOOK_SRC = ART_DIR / "vanilla_book.png"
CONTACT_SHEET_PATH = ART_DIR / "minecraft_icons_contact_sheet.png"

# Order matches the 7 Kitted slots (2 each) + Guide Book
ITEMS = [
    ("magnet_ring", "Magnet Ring", "ring"),
    ("skybound_ring", "Skybound Ring", "ring"),
    ("tidecaller_amulet", "Tidecaller Amulet", "neck"),
    ("emberward_pendant", "Emberward Pendant", "neck"),
    ("glider_wing", "Glider Wing", "back"),
    ("boost_pack", "Boost Pack", "back"),
    ("stride_belt", "Stride Belt", "belt"),
    ("miners_belt", "Miner's Belt", "belt"),
    ("brawlers_bracer", "Brawler's Bracer", "wrist"),
    ("climbing_claws", "Climbing Claws", "wrist"),
    ("undying_charm", "Undying Charm", "charm"),
    ("void_anchor_charm", "Void Anchor Charm", "charm"),
    ("featherfall_cloak", "Featherfall Cloak", "cape"),
    ("phantom_cloak", "Phantom Cloak", "cape"),
    ("guide_book", "Kitted Out Guide", "guide"),
]

# Recolor ONLY the 6 brown leather cover shades of vanilla book.png into royal indigo / slate.
# The 4 neutral page pixels remain completely untouched.
BOOK_RECOLOR = {
    (101, 75, 23, 255): (68, 78, 128, 255),   # cover main light
    (84, 62, 19, 255):  (54, 62, 108, 255),   # cover mid
    (82, 46, 16, 255):  (46, 48, 88, 255),    # cover bevel / spine
    (68, 37, 10, 255):  (36, 36, 70, 255),    # cover dark
    (49, 33, 4, 255):   (26, 24, 52, 255),    # outline dark
    (22, 16, 5, 255):   (16, 14, 34, 255),    # deepest outline
}


def build_guide_book(src_path: Path, out_path: Path):
    if not src_path.exists():
        raise FileNotFoundError(f"Missing vanilla book source: {src_path}")
    vb = Image.open(src_path).convert("RGBA")
    out = Image.new("RGBA", vb.size, (0, 0, 0, 0))
    px = out.load()
    for y in range(vb.height):
        for x in range(vb.width):
            c = vb.getpixel((x, y))
            px[x, y] = BOOK_RECOLOR.get(c, c)

    # Subtle vanilla-style gold corner clasps (on the leather corners)
    gold_hi = (242, 212, 92, 255)
    gold_lo = (196, 140, 36, 255)
    px[9, 2] = gold_hi      # top corner clasp
    px[10, 3] = gold_lo
    px[13, 6] = gold_lo     # right corner clasp

    # Minimal 2px cyan + amethyst relic emblem inside the front cover face
    amethyst = (212, 134, 255, 255)
    cyan = (112, 232, 244, 255)
    px[8, 5] = gold_hi
    px[7, 6] = gold_lo
    px[9, 6] = gold_lo
    px[8, 7] = gold_lo
    px[8, 6] = amethyst
    px[7, 5] = cyan

    out.save(out_path)
    print(f"Built guide_book.png from vanilla book.png -> {out_path}")


def write_item_jsons(item_id: str):
    item_def = {
        "model": {
            "type": "minecraft:model",
            "model": f"kittedout:item/{item_id}",
        }
    }
    (ITEM_DEF_DIR / f"{item_id}.json").write_text(json.dumps(item_def, indent=2) + "\n", encoding="utf-8")
    item_model = {
        "parent": "minecraft:item/generated",
        "textures": {
            "layer0": f"kittedout:item/{item_id}",
        },
    }
    (MODEL_DIR / f"{item_id}.json").write_text(json.dumps(item_model, indent=2) + "\n", encoding="utf-8")


def write_active_sparkle(item_id: str, base_img: Image.Image):
    """Generate a 12-frame 16x192 twinkling 4-point star SPARKLE strip matching Barely Core's MaterialEffect.SPARKLE."""
    frames = 12
    strip = Image.new("RGBA", (16, 16 * frames), (0, 0, 0, 0))
    # Pick bright opaque pixels inside the sprite as sparkle anchor centers
    opaque = []
    for y in range(1, 15):
        for x in range(1, 15):
            r, g, b, a = base_img.getpixel((x, y))
            if a == 255:
                lum = 0.299 * r + 0.587 * g + 0.114 * b
                opaque.append((lum, x, y))
    opaque.sort(reverse=True)
    if not opaque:
        opaque = [(255.0, 8, 8)]

    rng = random.Random(f"kittedout_sparkle_{item_id}")
    # Choose 3 well-spaced anchor points favoring bright pixels
    pool = opaque[:max(6, len(opaque) // 3)]
    anchors = []
    for _ in range(40):
        if len(anchors) >= 3:
            break
        _, ax, ay = rng.choice(pool)
        if all(abs(ax - bx) + abs(ay - by) >= 3 for bx, by, _ in anchors):
            anchors.append((ax, ay, rng.randint(0, frames - 1)))
    if not anchors:
        _, ax, ay = opaque[0]
        anchors.append((ax, ay, 0))

    def blend(dst, rgb, alpha):
        dr, dg, db, da = dst
        if da == 0:
            return (rgb[0], rgb[1], rgb[2], int(255 * alpha))
        inv = 1.0 - alpha
        return (
            int(rgb[0] * alpha + dr * inv),
            int(rgb[1] * alpha + dg * inv),
            int(rgb[2] * alpha + db * inv),
            255,
        )

    core_rgb = (255, 255, 255)
    arm_rgb = (210, 248, 255)

    for f in range(frames):
        frame = base_img.copy()
        px = frame.load()
        for ax, ay, phase in anchors:
            step = (f - phase) % frames
            if step == 0:
                px[ax, ay] = blend(px[ax, ay], core_rgb, 0.55)
            elif step == 1:
                px[ax, ay] = blend(px[ax, ay], core_rgb, 0.95)
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = ax + dx, ay + dy
                    if 0 <= nx < 16 and 0 <= ny < 16:
                        px[nx, ny] = blend(px[nx, ny], arm_rgb, 0.45)
            elif step == 2:
                px[ax, ay] = blend(px[ax, ay], core_rgb, 1.0)
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = ax + dx, ay + dy
                    if 0 <= nx < 16 and 0 <= ny < 16:
                        px[nx, ny] = blend(px[nx, ny], arm_rgb, 0.72)
            elif step == 3:
                px[ax, ay] = blend(px[ax, ay], core_rgb, 0.65)
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = ax + dx, ay + dy
                    if 0 <= nx < 16 and 0 <= ny < 16:
                        px[nx, ny] = blend(px[nx, ny], arm_rgb, 0.30)
        strip.paste(frame, (0, f * 16))

    active_id = f"{item_id}_active"
    strip.save(TEX_DIR / f"{active_id}.png")
    (TEX_DIR / f"{active_id}.png.mcmeta").write_text(
        json.dumps({"animation": {"frametime": 3, "interpolate": True}}, indent=2) + "\n",
        encoding="utf-8",
    )
    write_item_jsons(active_id)


def draw_mc_slot(draw, x, y, size):
    """Draw a classic Minecraft GUI inventory slot frame."""
    draw.rectangle([x, y, x + size - 1, y + size - 1], fill=(139, 139, 139, 255))
    b = max(2, size // 28)
    draw.rectangle([x, y, x + size - b - 1, y + b - 1], fill=(55, 55, 55, 255))
    draw.rectangle([x, y, x + b - 1, y + size - b - 1], fill=(55, 55, 55, 255))
    draw.rectangle([x + b, y + size - b, x + size - 1, y + size - 1], fill=(255, 255, 255, 255))
    draw.rectangle([x + size - b, y + b, x + size - 1, y + size - 1], fill=(255, 255, 255, 255))
    draw.rectangle([x + size - b, y, x + size - 1, y + b - 1], fill=(139, 139, 139, 255))
    draw.rectangle([x, y + size - b, x + b - 1, y + size - 1], fill=(139, 139, 139, 255))


def load_font(size):
    for cand in (
        r"C:\Windows\Fonts\consolab.ttf",
        r"C:\Windows\Fonts\consola.ttf",
        r"C:\Windows\Fonts\arialbd.ttf",
        r"C:\Windows\Fonts\arial.ttf",
    ):
        if Path(cand).exists():
            return ImageFont.truetype(cand, size)
    return ImageFont.load_default()


def build_contact_sheet(rendered):
    cols = 5
    rows = 3
    slot_scale = 8
    sprite_px = 16 * slot_scale
    pad_in = 10
    slot_sz = sprite_px + pad_in * 2
    cell_w = slot_sz + 32
    cell_h = slot_sz + 46
    margin = 34
    header_h = 66
    hotbar_h = 164

    W = margin * 2 + cols * cell_w
    H = header_h + rows * cell_h + hotbar_h + margin

    canvas = Image.new("RGBA", (W, H), (198, 198, 198, 255))
    d = ImageDraw.Draw(canvas)

    d.rectangle([0, 0, W - 1, H - 1], outline=(0, 0, 0, 255), width=3)
    d.rectangle([3, 3, W - 4, 7], fill=(255, 255, 255, 255))
    d.rectangle([3, 3, 7, H - 4], fill=(255, 255, 255, 255))
    d.rectangle([3, H - 8, W - 4, H - 4], fill=(85, 85, 85, 255))
    d.rectangle([W - 8, 3, W - 4, H - 4], fill=(85, 85, 85, 255))

    f_title = load_font(25)
    f_sub = load_font(14)
    f_name = load_font(14)
    f_slot = load_font(12)

    d.text((margin, 16), "Kitted Out - PixelLab 16x16 Icons + Vanilla Guide Book", fill=(64, 64, 64, 255), font=f_title)
    d.text((margin, 46), "14 Relic Sprites via PixelLab Pixen (16x16 RGBA) | Guide Book recolored from vanilla book.png", fill=(96, 96, 96, 255), font=f_sub)

    for idx, (item_id, label, slot_cat, img) in enumerate(rendered):
        col = idx % cols
        row = idx // cols
        cx = margin + col * cell_w + (cell_w - slot_sz) // 2
        cy = header_h + row * cell_h
        draw_mc_slot(d, cx, cy, slot_sz)
        big = img.resize((sprite_px, sprite_px), Image.Resampling.NEAREST)
        canvas.alpha_composite(big, (cx + pad_in, cy + pad_in))
        d.text((cx + slot_sz // 2, cy + slot_sz + 14), label, fill=(44, 44, 44, 255), font=f_name, anchor="mm")
        tag = f"kitted:{slot_cat}" if slot_cat != "guide" else "vanilla book base"
        d.text((cx + slot_sz // 2, cy + slot_sz + 30), tag, fill=(96, 96, 96, 255), font=f_slot, anchor="mm")

    hy = header_h + rows * cell_h + 18
    d.text((margin, hy), "In-Game Scale Preview - 2x GUI Scale (32x32) & 1x Raw Pixels (16x16):", fill=(64, 64, 64, 255), font=f_sub)

    hb2_y = hy + 24
    s2 = 40
    for i, (_, _, _, img) in enumerate(rendered):
        sx = margin + i * (s2 + 2)
        draw_mc_slot(d, sx, hb2_y, s2)
        canvas.alpha_composite(img.resize((32, 32), Image.Resampling.NEAREST), (sx + 4, hb2_y + 4))

    hb1_y = hb2_y + s2 + 18
    d.text((margin, hb1_y - 2), "1x (16x16):", fill=(80, 80, 80, 255), font=f_slot)
    s1 = 22
    start_x1 = margin + 90
    for i, (_, _, _, img) in enumerate(rendered):
        sx = start_x1 + i * (s1 + 2)
        draw_mc_slot(d, sx, hb1_y - 6, s1)
        canvas.alpha_composite(img, (sx + 3, hb1_y - 3))

    CONTACT_SHEET_PATH.parent.mkdir(parents=True, exist_ok=True)
    canvas.save(CONTACT_SHEET_PATH)
    return CONTACT_SHEET_PATH


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--regen-book", action="store_true", help="Rebuild guide_book.png from vanilla book.png")
    args = ap.parse_args()

    TEX_DIR.mkdir(parents=True, exist_ok=True)
    MODEL_DIR.mkdir(parents=True, exist_ok=True)
    ITEM_DEF_DIR.mkdir(parents=True, exist_ok=True)

    if args.regen_book or not (TEX_DIR / "guide_book.png").exists():
        build_guide_book(VANILLA_BOOK_SRC, TEX_DIR / "guide_book.png")

    rendered = []
    for item_id, label, slot_cat in ITEMS:
        p = TEX_DIR / f"{item_id}.png"
        if not p.exists():
            raise FileNotFoundError(f"Missing icon texture: {p}")
        img = Image.open(p).convert("RGBA")
        assert img.size == (16, 16), f"{item_id}: expected 16x16, got {img.size}"
        alphas = {img.getpixel((x, y))[3] for y in range(16) for x in range(16)}
        assert alphas.issubset({0, 255}), f"{item_id}: non-binary alpha {alphas}"
        write_item_jsons(item_id)
        if slot_cat != "guide":
            write_active_sparkle(item_id, img)
        rendered.append((item_id, label, slot_cat, img))

    sheet = build_contact_sheet(rendered)
    print(f"Verified {len(rendered)} 16x16 RGBA icons + item JSONs in {TEX_DIR}")
    print(f"Contact sheet: {sheet}")


if __name__ == "__main__":
    main()
