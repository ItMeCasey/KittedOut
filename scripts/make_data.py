"""Generate Kitted slot tags, crafting recipes, block loot table, mineable tag, and en_us.json for Kitted Out.

Run from repo root:
    python scripts/make_data.py
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "common" / "src" / "main" / "resources"


def write_json(path: Path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def objects(value):
    """Minecraft 1.21.1 reads an ingredient only as an object."""
    if isinstance(value, dict):
        return {k: objects(v) for k, v in value.items()}
    if isinstance(value, list):
        return [objects(v) for v in value]
    return {"tag": value[1:]} if value.startswith("#") else {"item": value}


def write_recipe(recipe_id, data):
    write_json(RES / "data" / "kittedout" / "recipe" / f"{recipe_id}.json", data)
    old = {k: objects(v) if k in ("key", "ingredients") else v for k, v in data.items()}
    write_json(ROOT / "version-1.21.1" / "src" / "main" / "resources" / "data" / "kittedout" / "recipe" / f"{recipe_id}.json", old)


def shaped(recipe_id, pattern, key, result_id, count=1, category="equipment"):
    write_recipe(recipe_id, {
        "type": "minecraft:crafting_shaped",
        "category": category,
        "pattern": pattern,
        "key": key,
        "result": {"id": result_id, "count": count},
    })


def shapeless(recipe_id, ingredients, result_id, count=1, category="misc"):
    write_recipe(recipe_id, {
        "type": "minecraft:crafting_shapeless",
        "category": category,
        "ingredients": ingredients,
        "result": {"id": result_id, "count": count},
    })


def main():
    # 1. Kitted slot tags (2 relics per default Kitted slot)
    slot_tags = {
        "ring": ["kittedout:magnet_ring", "kittedout:skybound_ring"],
        "neck": ["kittedout:tidecaller_amulet", "kittedout:emberward_pendant"],
        "back": ["kittedout:glider_wing", "kittedout:boost_pack"],
        "belt": ["kittedout:stride_belt", "kittedout:miners_belt"],
        "wrist": ["kittedout:brawlers_bracer", "kittedout:climbing_claws"],
        "charm": ["kittedout:undying_charm", "kittedout:void_anchor_charm"],
        "cape": ["kittedout:featherfall_cloak", "kittedout:phantom_cloak"],
    }
    for slot, values in slot_tags.items():
        write_json(RES / "data" / "kitted" / "tags" / "item" / "slots" / f"{slot}.json", {
            "replace": False,
            "values": values,
        })

    # 2. Recipes (Relic Bench, Guide Book, all 14 relics)
    shaped("relic_bench", ["AGA", "DCD", "SSS"], {
        "A": "minecraft:amethyst_shard",
        "G": "minecraft:gold_ingot",
        "D": "minecraft:dark_oak_planks",
        "C": "minecraft:crying_obsidian",
        "S": "minecraft:polished_deepslate",
    }, "kittedout:relic_bench", category="misc")

    shapeless("guide_book", ["minecraft:book", "minecraft:amethyst_shard"], "kittedout:guide_book")

    shaped("magnet_ring", ["R L", "I I", " I "], {
        "R": "minecraft:redstone",
        "L": "minecraft:lapis_lazuli",
        "I": "minecraft:iron_ingot",
    }, "kittedout:magnet_ring")

    shaped("skybound_ring", ["FNF", "GEG", " G "], {
        "F": "minecraft:feather",
        "N": "minecraft:nether_star",
        "G": "minecraft:gold_ingot",
        "E": "minecraft:elytra",
    }, "kittedout:skybound_ring")

    shaped("tidecaller_amulet", [" G ", "GHG", " P "], {
        "G": "minecraft:gold_ingot",
        "H": "minecraft:heart_of_the_sea",
        "P": "minecraft:prismarine_shard",
    }, "kittedout:tidecaller_amulet")

    shaped("emberward_pendant", [" C ", "OBO", " C "], {
        "C": "minecraft:copper_ingot",
        "O": "minecraft:obsidian",
        "B": "minecraft:blaze_powder",
    }, "kittedout:emberward_pendant")

    shaped("glider_wing", ["SPS", "PLP", "S S"], {
        "S": "minecraft:stick",
        "P": "minecraft:phantom_membrane",
        "L": "minecraft:leather",
    }, "kittedout:glider_wing")

    shaped("boost_pack", ["ICI", "IBI", "R R"], {
        "I": "minecraft:iron_ingot",
        "C": "minecraft:copper_block",
        "B": "minecraft:blaze_rod",
        "R": "minecraft:redstone_block",
    }, "kittedout:boost_pack")

    shaped("stride_belt", ["LLL", "LGL", "LLL"], {
        "L": "minecraft:leather",
        "G": "minecraft:gold_ingot",
    }, "kittedout:stride_belt")

    shaped("miners_belt", ["LCL", "LPL", "LCL"], {
        "L": "minecraft:leather",
        "C": "minecraft:copper_ingot",
        "P": "minecraft:iron_pickaxe",
    }, "kittedout:miners_belt")

    shaped("brawlers_bracer", ["CGC", "CEC", " I "], {
        "C": "minecraft:copper_ingot",
        "G": "minecraft:gold_ingot",
        "E": "minecraft:emerald",
        "I": "minecraft:iron_ingot",
    }, "kittedout:brawlers_bracer")

    shaped("climbing_claws", ["I I", "ILI", "LLL"], {
        "I": "minecraft:iron_ingot",
        "L": "minecraft:leather",
    }, "kittedout:climbing_claws")

    shaped("undying_charm", [" G ", "ETE", " G "], {
        "G": "minecraft:gold_ingot",
        "E": "minecraft:emerald",
        "T": "minecraft:totem_of_undying",
    }, "kittedout:undying_charm")

    shaped("void_anchor_charm", [" O ", "CEC", " O "], {
        "O": "minecraft:obsidian",
        "C": "minecraft:crying_obsidian",
        "E": "minecraft:ender_pearl",
    }, "kittedout:void_anchor_charm")

    shaped("featherfall_cloak", ["WSW", "FWF", "F F"], {
        "W": "minecraft:white_wool",
        "S": "minecraft:iron_nugget",
        "F": "minecraft:feather",
    }, "kittedout:featherfall_cloak")

    shaped("phantom_cloak", ["PSP", "MPM", "P P"], {
        "P": "minecraft:phantom_membrane",
        "S": "minecraft:cyan_dye",
        "M": "minecraft:black_wool",
    }, "kittedout:phantom_cloak")

    # 3. Relic Bench loot table & pickaxe tag
    write_json(RES / "data" / "kittedout" / "loot_table" / "blocks" / "relic_bench.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "entries": [{"type": "minecraft:item", "name": "kittedout:relic_bench"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
    })
    write_json(RES / "data" / "minecraft" / "tags" / "block" / "mineable" / "pickaxe.json", {
        "replace": False,
        "values": ["kittedout:relic_bench"],
    })

    # 4. Complete en_us.json
    lang = {
        "itemGroup.kittedout": "Kitted Out",
        "block.kittedout.relic_bench": "Relic Bench",
        "tag.item.kitted.slots.back": "Back Slot",
        "tag.item.kitted.slots.belt": "Belt Slot",
        "tag.item.kitted.slots.cape": "Cape Slot",
        "tag.item.kitted.slots.charm": "Charm Slot",
        "tag.item.kitted.slots.neck": "Neck Slot",
        "tag.item.kitted.slots.ring": "Ring Slot",
        "tag.item.kitted.slots.wrist": "Wrist Slot",
        "item.kittedout.guide_book": "Kitted Out Guide",
        "item.kittedout.magnet_ring": "Magnet Ring",
        "item.kittedout.skybound_ring": "Skybound Ring",
        "item.kittedout.tidecaller_amulet": "Tidecaller Amulet",
        "item.kittedout.emberward_pendant": "Emberward Pendant",
        "item.kittedout.glider_wing": "Glider Wing",
        "item.kittedout.boost_pack": "Boost Pack",
        "item.kittedout.stride_belt": "Stride Belt",
        "item.kittedout.miners_belt": "Miner's Belt",
        "item.kittedout.brawlers_bracer": "Brawler's Bracer",
        "item.kittedout.climbing_claws": "Climbing Claws",
        "item.kittedout.undying_charm": "Undying Charm",
        "item.kittedout.void_anchor_charm": "Void Anchor Charm",
        "item.kittedout.featherfall_cloak": "Featherfall Cloak",
        "item.kittedout.phantom_cloak": "Phantom Cloak",

        "key.kittedout.boost": "Boost Pack Thrust",

        "gui.kittedout.bench.relic": "Relic",
        "gui.kittedout.bench.reagent": "Reagent",
        "gui.kittedout.bench.apply": "Apply",
        "gui.kittedout.bench.toggle": "Toggle",

        "msg.kittedout.relic_enabled": "%s enabled",
        "msg.kittedout.relic_disabled": "%s disabled",
        "msg.kittedout.undying_saved": "Undying Charm saved you! (%s charges left)",
        "msg.kittedout.void_saved": "Void Anchor returned you! (%s charges left)",
        "msg.kittedout.bench_no_relic": "Place a relic in the left slot.",
        "msg.kittedout.bench_no_reagent": "Place an upgrade reagent or fuel in the right slot.",
        "msg.kittedout.bench_need_more": "Not enough reagent items.",
        "msg.kittedout.bench_need_xp": "Not enough experience levels.",
        "msg.kittedout.bench_upgraded": "Relic upgraded!",
        "msg.kittedout.bench_recharged": "Relic recharged!",
        "msg.kittedout.bench_full": "Relic is already full.",
        "msg.kittedout.bench_no_match": "No upgrade or recharge matches those items.",

        "tooltip.kittedout.slot": "Slot: %s",
        "tooltip.kittedout.tier": "Tier %s (%s)",
        "tooltip.kittedout.charges": "Charges: %s / %s",
        "tooltip.kittedout.energy": "Energy: %s / %s FE",
        "tooltip.kittedout.toggle_hint": "Right-click in hand to toggle",
        "tooltip.kittedout.magnet_ring": "Pulls nearby items and XP. Sneak to pause.",
        "tooltip.kittedout.skybound_ring": "Grants creative flight while worn.",
        "tooltip.kittedout.tidecaller_amulet": "Water breathing and faster swimming.",
        "tooltip.kittedout.emberward_pendant": "Extinguishes fire and grants Fire Resistance.",
        "tooltip.kittedout.glider_wing": "Controlled gliding while falling. Sneak to drop.",
        "tooltip.kittedout.boost_pack": "Hold Jump in air to thrust. Fuel or FE powered.",
        "tooltip.kittedout.stride_belt": "Step-assist and sprint speed. Sneak pauses step.",
        "tooltip.kittedout.miners_belt": "Faster mining speed and extra reach.",
        "tooltip.kittedout.brawlers_bracer": "Higher attack speed and knockback resistance.",
        "tooltip.kittedout.climbing_claws": "Climb vertical walls and soften falls.",
        "tooltip.kittedout.undying_charm": "Saves you from death (3 charges, rechargeable).",
        "tooltip.kittedout.void_anchor_charm": "Rescues you from the Void (3 charges, rechargeable).",
        "tooltip.kittedout.featherfall_cloak": "Negates fall damage. Sneak to float down.",
        "tooltip.kittedout.phantom_cloak": "Repels Phantoms. Sneak for stealth.",

        # Guide Book chapters & pages
        "book.kittedout.chapter.start": "Start",
        "book.kittedout.chapter.rings": "Rings",
        "book.kittedout.chapter.neck": "Neck",
        "book.kittedout.chapter.back": "Back",
        "book.kittedout.chapter.belt": "Belt",
        "book.kittedout.chapter.wrist": "Wrist",
        "book.kittedout.chapter.charm": "Charm",
        "book.kittedout.chapter.cape": "Cape",
        "book.kittedout.chapter.bench": "Relic Bench",
        "book.kittedout.chapter.recipes": "Recipes",

        "book.kittedout.start_1.title": "Kitted Out",
        "book.kittedout.start_1": "Fourteen adventure relics across all seven Kitted accessory slots. Equip them inside Kitted's inventory popover.",
        "book.kittedout.start_2.title": "Controls",
        "book.kittedout.start_2": "Right-click any relic in hand to toggle it on or off. Sneak pauses Magnet Ring pickup and Stride Belt step-assist.",
        "book.kittedout.magnet_ring.title": "Magnet Ring",
        "book.kittedout.magnet_ring": "Pulls dropped items and XP orbs toward you. Base radius 7 blocks; +3 blocks per upgrade tier.",
        "book.kittedout.skybound_ring.title": "Skybound Ring",
        "book.kittedout.skybound_ring": "Endgame ring crafted with a Nether Star and Elytra. Grants creative flight while worn.",
        "book.kittedout.tidecaller_amulet.title": "Tidecaller Amulet",
        "book.kittedout.tidecaller_amulet": "Keeps your air full underwater and boosts swim speed while worn in the Neck slot.",
        "book.kittedout.emberward_pendant.title": "Emberward Pendant",
        "book.kittedout.emberward_pendant": "Extinguishes fire and maintains Fire Resistance while equipped.",
        "book.kittedout.glider_wing.title": "Glider Wing",
        "book.kittedout.glider_wing": "Smoothly slows your fall for controlled gliding. Hold Sneak to descend normally.",
        "book.kittedout.boost_pack.title": "Boost Pack",
        "book.kittedout.boost_pack": "Hold Jump in mid-air to thrust upward and forward. Recharge at the Relic Bench with Blaze Powder, Coal, or Redstone.",
        "book.kittedout.stride_belt.title": "Stride Belt",
        "book.kittedout.stride_belt": "Grants full-block step-assist and extra movement speed. Sneak pauses step-assist.",
        "book.kittedout.miners_belt.title": "Miner's Belt",
        "book.kittedout.miners_belt": "Increases mining speed and block interaction reach. Scales with relic tier.",
        "book.kittedout.brawlers_bracer.title": "Brawler's Bracer",
        "book.kittedout.brawlers_bracer": "Boosts attack speed and knockback resistance. Scales with relic tier.",
        "book.kittedout.climbing_claws.title": "Climbing Claws",
        "book.kittedout.climbing_claws": "Walk against any vertical wall to climb upward and increase safe fall distance.",
        "book.kittedout.undying_charm.title": "Undying Charm",
        "book.kittedout.undying_charm": "Saves you from lethal damage with 3 rechargeable charges and a cooldown. Never vanishes at 0 charges.",
        "book.kittedout.void_anchor_charm.title": "Void Anchor Charm",
        "book.kittedout.void_anchor_charm": "Teleports you back to your last safe ground position when falling into the Void. Recharge with Ender Pearls.",
        "book.kittedout.featherfall_cloak.title": "Featherfall Cloak",
        "book.kittedout.featherfall_cloak": "Negates fall damage entirely. Hold Sneak in mid-air for slow descent.",
        "book.kittedout.phantom_cloak.title": "Phantom Cloak",
        "book.kittedout.phantom_cloak": "Repels Phantoms and turns you invisible while sneaking.",
        "book.kittedout.bench_1.title": "Relic Bench",
        "book.kittedout.bench_1": "Place a relic on the left and a reagent or fuel on the right. Press Apply to upgrade or recharge, or Toggle to flip it on/off.",
        "book.kittedout.bench_2.title": "Upgrades & Fuels",
        "book.kittedout.bench_2": "Tier 1 to 2: 4 Amethyst Shards + 2 XP. Tier 2 to 3: 1 Netherite Ingot + 5 XP. Undying Charm: Totem/Emerald Block. Void Anchor: Ender Pearl/Eye. Boost Pack: Blaze Powder/Coal/Redstone.",
        "key.category.kittedout.main": "Kitted Out",
        "key.kittedout.gear_settings": "Kitted Gear Settings",
        "screen.kittedout.gear_settings": "Kitted Gear Settings",
        "screen.kittedout.gear_settings.empty": "No Kitted gear equipped.",
        "screen.kittedout.gear_settings.on": "ON",
        "screen.kittedout.gear_settings.off": "OFF",
        "screen.kittedout.gear_settings.tier": "%s | T%s",
        "screen.kittedout.gear_settings.charges": "%s | T%s | %s/%s",
        "screen.kittedout.gear_settings.energy": "%s | T%s | %s FE",
        "gui.kittedout.bench.status": "T%s | %s",
        "gui.kittedout.bench.charges": "%s/%s",
        "gui.kittedout.bench.energy": "%s FE",
        "gui.kittedout.bench.xp": "%s XP",
        "book.kittedout.prev": "Previous",
        "book.kittedout.next": "Next",
    }
    write_json(RES / "assets" / "kittedout" / "lang" / "en_us.json", lang)
    print(f"Generated 7 slot tags, 16 recipes, loot table, pickaxe tag, and {len(lang)} lang keys.")


if __name__ == "__main__":
    main()
