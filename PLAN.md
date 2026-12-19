# Kitted Out

Fourteen adventure relics across every Kitted slot, a Relic Bench for upgrades, and an open API for other mods.

- Mod id: `kittedout`
- First target: NeoForge 26.3, on Barely Core. Other loaders and versions are ported after the first release, when asked.
- License: MIT

## What it does
Flagship Vanilla+ adventure accessories, relics, and mobility mod built on **Kitted** (`kitted-api`). It fills every one of Kitted's 7 default accessory slots (`ring`, `neck`, `back`, `belt`, `wrist`, `charm`, `cape`) with two distinct, high-impact relics (14 total), adds a **Relic Bench** workstation block for upgrading, recharging, repairing, and toggling relics, ships a **Kitted Out Guide** book following the Barely Core book standard, and exposes an open data-driven registry plus lightweight `kittedout-api` Java and ModJS hooks so other mods and pack makers can add their own relics, upgrade paths, and loot pools cleanly.

## Content
### 14 Core Relics (2 per Kitted slot)
- **`kitted:ring`**
  - **Magnet Ring**: Pulls nearby dropped items and XP orbs within a configurable radius (default 7 blocks). Toggleable; sneaking temporarily pauses pickup.
  - **Skybound Ring**: Endgame tier (Nether Star + Elytra) granting creative flight. Configurable XP/fuel drain (default `0` — free creative flight once earned).
- **`kitted:neck`**
  - **Tidecaller Amulet**: Water breathing, faster swim speed, and clearer underwater visibility.
  - **Emberward Pendant**: Fire and lava protection with configurable resistance/absorption behavior.
- **`kitted:back`**
  - **Glider Wing**: Mid-game controlled gliding with smooth descent and gentle lift.
  - **Boost Pack**: Thruster flight/burst pack powered by hybrid Forge Energy (FE) **or** vanilla Blaze Powder/Coal recharge.
- **`kitted:belt`**
  - **Stride Belt**: Full-block step-assist and sprint speed boost. Sneaking temporarily pauses step-assist.
  - **Miner's Belt**: Mining speed bonus and extra block interaction reach.
- **`kitted:wrist`**
  - **Brawler's Bracer**: Attack speed and knockback resistance.
  - **Climbing Claws**: Vertical wall climbing and reduced fall damage.
- **`kitted:charm`**
  - **Undying Charm**: Triggers a Totem of Undying save directly from the charm slot. 3 charges, configurable cooldown, rechargeable with Totem of Undying or Mending, never destroyed at 0 charges.
  - **Void Anchor Charm**: Teleports the player out of the Void back to their last safe ground position or spawn. 3 charges, configurable cooldown, rechargeable with Ender Pearls or Mending, never destroyed at 0 charges.
- **`kitted:cape`**
  - **Featherfall Cloak**: Negates fall damage and provides slow descent while sneaking.
  - **Phantom Cloak**: Repels Phantoms and reduces hostile mob detection range while sneaking.

### Workstation Block
- **Relic Bench** (`kittedout:relic_bench`): Craftable workstation block with a Barely Core screen (`CoreContainerScreen`) to:
  - Upgrade relic tiers (Tier I → Tier II → Tier III via data-driven upgrade recipes).
  - Recharge and repair charms and the Boost Pack (accepts FE or vanilla fuels/repair items).
  - Inspect and toggle equipped relics on/off without hunting keybinds.
  - Optional SMWTI / Jade block info integration showing bench state/contents.

### Guide Book
- **Kitted Out Guide** (`kittedout:guide_book`): Follows the Barely Core book standard (`CoreContainerScreen` 336×228, sidebar chapters, text/picture/recipe pages with locked `GuideMenu` slots supporting BEI/JEI/REI/EMI recipe and use lookups, client-only screen, no Patchouli dependency). Shapeless recipe: Vanilla Book + Amethyst Shard (or Relic Dust).

### Open Extensibility (`kittedout-api` + Datapacks + ModJS)
- Data-driven JSON definitions for relic upgrade paths, repair/recharge fuels, and structure loot injections.
- Lightweight `kittedout-api` Maven artifact (`com.itmecasey:kittedout-api`) allowing other mods to register custom relics, upgrade recipes, and bench behaviors.
- ModJS scripting hooks so modpacks can add, tweak, or gate relics, upgrades, and recharge recipes.

## How it plays
- **Acquisition (Hybrid)**: Relics spawn in thematic vanilla structure loot chests (dungeons, mineshafts, shipwrecks, bastions, ancient cities, end cities) **and** have balanced craftable/upgradeable recipes progressing overworld → nether → end so both adventure worlds and skyblock packs can obtain every item.
- **Controls**:
  - Right-click a relic in hand to toggle active effects on/off.
  - Optional keybinds for Magnet, Boost Pack thrust, and Stealth.
  - Sneaking temporarily pauses Magnet Ring pickup and Stride Belt step-assist.
  - The Relic Bench also provides a visual interface to inspect, toggle, repair, recharge, and upgrade relics.
- **Numbers & Balance**: All radii, speed/reach bonuses, Skybound Ring flight drain (default 0), Boost Pack FE/fuel capacities and burn rates, charm charge counts (default 3) and cooldowns, and loot weights are configurable via `BarelyCoreConfigs` (never hand-rolled config files).
- **Edge Cases**:
  - Creative-flight tracking preserves and restores non-ring flight (Creative/Spectator mode and other flight mods) cleanly on unequip, logout, or death.
  - Death handling defers to Kitted's drop rules so gravestone mods (e.g., `BarelyGravestone`) capture worn relics properly.
  - 0-charge charms remain equipped and inert until recharged — never silently deleted.
  - Boost Pack reaching 0 power/fuel cleanly stops thrust without bogus fall-damage spikes.
  - All toggle states, charges, and bench operations are server-authoritative and synced through Barely Core payloads.

## First iteration
- Single module `neoforge-26.3` (Java 25, NeoForge `26.3.0.101`, Barely Core `2026.12.12`, Kitted `2026.12.2` / `kitted-api` resolved strictly from `https://itmecasey.com/maven`).
- All 14 relics functional across all 7 Kitted slots with data-driven upgrade/recharge recipes and vanilla structure loot injection.
- 3D worn Kitted models (`IAccessoryRenderer`) for visible slots (`back`, `cape`, `belt`, `neck`, `wrist`) plus crisp 16×16 vanilla+ pixel-art icons.
- Relic Bench block + Barely Core screen + SMWTI/Jade block info integration.
- Kitted Out Guide book (Barely Core book standard).
- `kittedout-api` source set + datapack registry + ModJS integration.
- Optional BEI, JEI, REI, and EMI recipe/loot viewer integration where available on NeoForge 26.3.
- Verification: unit tests, `scripts/check_core_usage.py --strict`, headless `runGameTestServer` self-test, and `runClient` smoke test on hidden desktop before handing off for playtest.

## Later
- Port to Forge and Fabric `26.3`, plus `26.2`, `26.1.2`, and `1.21.1` (and `26.4` once Kitted adds `26.4`; `1.20.1` only if requested).
- Additional v2 relics, Relic Bench rune/socket expansion, and optional Arc-series Kitted integrations.

## Dependencies
- **Required**:
  - `Barely Core` (`com.itmecasey:barelycore:26.3-neoforge-2026.12.12`)
  - `Kitted` (`com.itmecasey:kitted-api:26.3-neoforge-2026.12.2` + runtime `kitted` jar)
  - All internal dependencies resolved strictly from `https://itmecasey.com/maven` (no local libs).
- **Excluded**:
  - No `Arc Effects` (vanilla particles only to keep dependencies minimal).
- **Optional integrations**:
  - Recipe/item viewers: `BEI`, `JEI`, `REI`, `EMI`
  - Block info overlays: `SMWTI`, `Jade` (for Relic Bench)
  - Scripting: `ModJS`, `KubeJS`

## Look
- **Icons**: 16×16 crisp vanilla+ adventure pixel-art icons using gold, copper, amethyst, emerald, leather, and obsidian accents.
- **3D Worn Models**: Registered via Kitted's `IAccessoryRenderer` for the 5 visible slots (`back`, `cape`, `belt`, `neck`, `wrist`).
- **Relic Bench**: Detailed adventure workbench (carved deepslate/stone base, dark oak table, brass corner inlays, amethyst focus crystal, velvet display tray) following `minecraft-model-style` principles adapted to a vanilla+ adventure palette.
- **Guide Book**: Vanilla Minecraft leather book adapted with brass clasps, cyan/amethyst ribbon bookmark, and embossed ring/star emblem.
- **Mod Branding**: ItMeCasey dark-slate (`#0f0e1a`–`#1a1830`) + cyan (`#2ec4d6`) stepped-rounded 32×32 icon and pixel-font banners.
- **Concept Art**: Generated via Nano Banana in a parallel artwork conversation under `scratch/kittedout-art/` prior to pixel-cleaning final Minecraft assets.

## Questions asked
- Q: Should the GitHub repository for this new Kitted accessories mod be public or private? A: Public — open source MIT repo on ItMeCasey.
- Q: Barely Core has 26.4, while Kitted currently targets up to 26.3. How should we handle 26.4? A: Start on NeoForge 26.3 (matches Kitted today; add 26.4 when Kitted gets 26.4).
- Q: Besides Barely Core and Kitted (both required), should this mod use Arc Effects? A: No Arc Effects — keep dependencies minimal (Barely Core + Kitted only).
- Q: Should the mod include a themed vanilla-style guide book covering relics, slots, and loot sources? A: Use our Barely Core book standard.
- Q: What should we name the mod? A: Kitted Out (id: `kittedout`).
- Q: How big should the first-iteration relic roster be across Kitted's 7 slots? A: 14 core relics (2 per Kitted slot: ring, neck, back, belt, wrist, charm, cape).
- Q: How should players obtain these accessories? A: Hybrid — structure chest loot plus craftable/upgradeable recipes (works in both adventure and skyblock packs).
- Q: How do you want other mods and pack makers to be able to add to this mod? A: Kitted API + data-driven relic/upgrade/loot registry + lightweight Java/ModJS hooks so other mods can add relics & upgrades cleanly.
- Q: How does the proposed 14-relic roster (with Glider Wing + Boost Pack in back) look? A: Keep this 14-relic lineup with Glider Wing + Boost Pack (fuel/FE thrusters) in the back slot.
- Q: How should the Skybound Ring (creative flight) be balanced? A: Endgame craft/loot (Nether Star + Elytra), free creative flight once earned; configurable XP/fuel cost (default 0).
- Q: How should players toggle active relic effects? A: Right-click in hand to toggle on/off + optional keybinds (Magnet, Boost, Stealth) + sneak pauses Magnet/Step — no extra screen beyond Kitted's popover & Guide Book (and the Relic Bench).
- Q: What visual style and 3D worn-model scope do you want for Kitted Out? A: 16×16 vanilla+ pixel-art icons + 3D worn Kitted models on visible slots (back, cape, belt, neck, wrist) — use Nano Banana for concept sheets & icon/branding references, then pixel-clean for Minecraft.
- Q: How should relic upgrades work in the first iteration? A: Dedicated Relic Bench block (adds a custom workstation block + Barely Core screen for upgrading & toggling relics).
- Q: What happens when Undying Charm or Void Anchor Charm triggers to save the player? A: Cooldown + rechargeable durability (3 charges; repairs with Totem / Ender Pearl or Mending; never silently lost on trigger).
- Q: How should the Boost Pack (back slot thruster) be powered? A: Hybrid — accepts FE from any charger OR recharges with Blaze Powder/Coal in crafting — works standalone and in tech packs.
- Q: How do you want the Nano Banana artwork session launched? A: Start a new parallel Antigravity conversation right now with the full Kitted Out art brief (Nano Banana concept sheets + 3 mod icon options).

## Compatibility (required for the first release)

- [x] BEI, JEI, REI, EMI (whatever this Minecraft version and loader has) — verified in-game with BEI 2026.12.2 on NeoForge 26.3; single static OFF entry per relic so viewers stay clean.
- [x] SMWTI or Jade — verified in-game with SMWTI 2026.11.7 on NeoForge 26.3 (Relic Bench block info works out of the box).
- [x] ModJS global, then the KubeJS bridge and datapack JSON — Kitted slot tags are standard datapack JSON (`data/kitted/tags/item/slots/*.json`), upgrade/recharge paths use the open `IRelicPlugin` Java API (`ServiceLoader`), and no bespoke ModJS/KubeJS globals are required for v1.
