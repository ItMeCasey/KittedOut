package com.itmecasey.kittedout.v120;

import com.itmecasey.barelycore.api.config.BarelyCoreConfigs;
import com.itmecasey.kittedout.ModInfo;
import java.util.function.Supplier;

/** Mod configuration managed through Barely Core's native config wrapper. */
public final class KittedOutConfig {
    public static Supplier<Integer> MAGNET_RADIUS;
    public static Supplier<Integer> SKYBOUND_FLIGHT_XP_COST;
    public static Supplier<Integer> BOOST_PACK_CAPACITY;
    public static Supplier<Integer> BOOST_PACK_FE_PER_TICK;
    public static Supplier<Integer> CHARM_MAX_CHARGES;
    public static Supplier<Integer> CHARM_COOLDOWN_TICKS;
    public static Supplier<Boolean> ENABLE_STRUCTURE_LOOT;

    private KittedOutConfig() {
    }

    public static void register() {
        var b = BarelyCoreConfigs.builder(ModInfo.ID, BarelyCoreConfigs.Side.SYNCED, "kittedout-common.toml");
        b.push("relics");
        MAGNET_RADIUS = b.comment("Base Magnet Ring pull radius in blocks (adds +3 per tier).")
                .define("magnetRadius", 7, 1, 24);
        SKYBOUND_FLIGHT_XP_COST = b.comment("XP points drained per second while flying with the Skybound Ring (0 = free flight).")
                .define("skyboundFlightXpCost", 0, 0, 100);
        BOOST_PACK_CAPACITY = b.comment("Maximum FE energy capacity of the Boost Pack.")
                .define("boostPackCapacity", 10000, 1000, 1000000);
        BOOST_PACK_FE_PER_TICK = b.comment("Energy consumed per tick while thrusting with the Boost Pack.")
                .define("boostPackFePerTick", 40, 1, 5000);
        CHARM_MAX_CHARGES = b.comment("Maximum charges held by Undying and Void Anchor charms.")
                .define("charmMaxCharges", 3, 1, 16);
        CHARM_COOLDOWN_TICKS = b.comment("Cooldown in ticks after a charm triggers to save the player (6000 = 5 minutes).")
                .define("charmCooldownTicks", 6000, 0, 72000);
        b.pop();
        b.push("loot");
        ENABLE_STRUCTURE_LOOT = b.comment("Inject Kitted Out relics into vanilla structure loot chests.")
                .define("enableStructureLoot", true);
        b.pop();
        b.register();
    }

    public static int magnetRadius() {
        return MAGNET_RADIUS != null ? MAGNET_RADIUS.get() : 7;
    }

    public static int skyboundXpCost() {
        return SKYBOUND_FLIGHT_XP_COST != null ? SKYBOUND_FLIGHT_XP_COST.get() : 0;
    }

    public static int boostCapacity() {
        return BOOST_PACK_CAPACITY != null ? BOOST_PACK_CAPACITY.get() : 10000;
    }

    public static int boostFePerTick() {
        return BOOST_PACK_FE_PER_TICK != null ? BOOST_PACK_FE_PER_TICK.get() : 40;
    }

    public static int charmMaxCharges() {
        return CHARM_MAX_CHARGES != null ? CHARM_MAX_CHARGES.get() : 3;
    }

    public static int charmCooldownTicks() {
        return CHARM_COOLDOWN_TICKS != null ? CHARM_COOLDOWN_TICKS.get() : 6000;
    }

    public static boolean structureLootEnabled() {
        return ENABLE_STRUCTURE_LOOT == null || ENABLE_STRUCTURE_LOOT.get();
    }
}
