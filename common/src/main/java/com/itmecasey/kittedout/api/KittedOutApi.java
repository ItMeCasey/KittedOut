package com.itmecasey.kittedout.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe registry for Kitted Out upgrade and recharge recipes.
 * Populated with built-in defaults, {@link IRelicPlugin} service providers, and datapack overrides.
 */
public final class KittedOutApi {
    private static final List<RelicUpgradeDefinition> UPGRADES = new CopyOnWriteArrayList<>();
    private static final List<RelicRechargeDefinition> RECHARGES = new CopyOnWriteArrayList<>();
    private static boolean pluginsLoaded;

    private KittedOutApi() {
    }

    public static synchronized void clearAll() {
        UPGRADES.clear();
        RECHARGES.clear();
        pluginsLoaded = false;
    }

    public static void registerUpgrade(RelicUpgradeDefinition def) {
        if (def != null) {
            UPGRADES.add(def);
        }
    }

    public static void registerRecharge(RelicRechargeDefinition def) {
        if (def != null) {
            RECHARGES.add(def);
        }
    }

    public static List<RelicUpgradeDefinition> upgrades() {
        return Collections.unmodifiableList(UPGRADES);
    }

    public static List<RelicRechargeDefinition> recharges() {
        return Collections.unmodifiableList(RECHARGES);
    }

    public static Optional<RelicUpgradeDefinition> findUpgrade(String relicId, int currentTier, String reagentId) {
        for (RelicUpgradeDefinition def : UPGRADES) {
            if (def.relicId().equals(relicId) && def.fromTier() == currentTier && def.reagentItem().equals(reagentId)) {
                return Optional.of(def);
            }
        }
        return Optional.empty();
    }

    public static Optional<RelicUpgradeDefinition> nextUpgrade(String relicId, int currentTier) {
        for (RelicUpgradeDefinition def : UPGRADES) {
            if (def.relicId().equals(relicId) && def.fromTier() == currentTier) {
                return Optional.of(def);
            }
        }
        return Optional.empty();
    }

    public static Optional<RelicRechargeDefinition> findRecharge(String relicId, String fuelId) {
        for (RelicRechargeDefinition def : RECHARGES) {
            if ((def.relicId().equals(relicId) || def.relicId().equals("*")) && def.fuelItem().equals(fuelId)) {
                return Optional.of(def);
            }
        }
        return Optional.empty();
    }

    /** Loads all {@link IRelicPlugin} implementations once. */
    public static synchronized void loadPlugins() {
        if (pluginsLoaded) {
            return;
        }
        pluginsLoaded = true;
        for (IRelicPlugin plugin : ServiceLoader.load(IRelicPlugin.class)) {
            try {
                plugin.registerUpgrades(KittedOutApi::registerUpgrade);
                plugin.registerRecharges(KittedOutApi::registerRecharge);
            } catch (Throwable t) {
                System.err.println("Kitted Out failed to load plugin " + plugin.pluginId() + ": " + t);
            }
        }
    }

    /** Registers the built-in default Relic Bench upgrade and recharge definitions. */
    public static void registerDefaults() {
        List<String> allRelics = List.of(
                "kittedout:magnet_ring",
                "kittedout:skybound_ring",
                "kittedout:tidecaller_amulet",
                "kittedout:emberward_pendant",
                "kittedout:glider_wing",
                "kittedout:boost_pack",
                "kittedout:stride_belt",
                "kittedout:miners_belt",
                "kittedout:brawlers_bracer",
                "kittedout:climbing_claws",
                "kittedout:undying_charm",
                "kittedout:void_anchor_charm",
                "kittedout:featherfall_cloak",
                "kittedout:phantom_cloak"
        );
        List<RelicUpgradeDefinition> defaults = new ArrayList<>();
        for (String id : allRelics) {
            defaults.add(new RelicUpgradeDefinition(id, 1, 2, "minecraft:amethyst_shard", 4, 2));
            defaults.add(new RelicUpgradeDefinition(id, 2, 3, "minecraft:netherite_ingot", 1, 5));
        }
        for (RelicUpgradeDefinition def : defaults) {
            if (findUpgrade(def.relicId(), def.fromTier(), def.reagentItem()).isEmpty()) {
                registerUpgrade(def);
            }
        }

        // Charm repairs & Boost Pack fuels
        registerRechargeIfAbsent(new RelicRechargeDefinition("kittedout:undying_charm", "minecraft:totem_of_undying", 3, false));
        registerRechargeIfAbsent(new RelicRechargeDefinition("kittedout:undying_charm", "minecraft:emerald_block", 1, false));
        registerRechargeIfAbsent(new RelicRechargeDefinition("kittedout:void_anchor_charm", "minecraft:ender_pearl", 1, false));
        registerRechargeIfAbsent(new RelicRechargeDefinition("kittedout:void_anchor_charm", "minecraft:ender_eye", 2, false));
        registerRechargeIfAbsent(new RelicRechargeDefinition("kittedout:boost_pack", "minecraft:blaze_powder", 2500, true));
        registerRechargeIfAbsent(new RelicRechargeDefinition("kittedout:boost_pack", "minecraft:coal", 1000, true));
        registerRechargeIfAbsent(new RelicRechargeDefinition("kittedout:boost_pack", "minecraft:charcoal", 1000, true));
        registerRechargeIfAbsent(new RelicRechargeDefinition("kittedout:boost_pack", "minecraft:redstone", 1250, true));
    }

    private static void registerRechargeIfAbsent(RelicRechargeDefinition def) {
        if (findRecharge(def.relicId(), def.fuelItem()).isEmpty()) {
            registerRecharge(def);
        }
    }
}
