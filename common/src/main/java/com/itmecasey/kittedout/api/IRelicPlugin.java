package com.itmecasey.kittedout.api;

import java.util.function.Consumer;

/**
 * Optional extension point discovered via {@link java.util.ServiceLoader}.
 * List implementations in {@code META-INF/services/com.itmecasey.kittedout.api.IRelicPlugin}.
 */
public interface IRelicPlugin {
    /** Plugin namespace / mod id for logging. */
    String pluginId();

    /** Register custom Relic Bench upgrade definitions. */
    default void registerUpgrades(Consumer<RelicUpgradeDefinition> sink) {
    }

    /** Register custom Relic Bench recharge / repair fuel definitions. */
    default void registerRecharges(Consumer<RelicRechargeDefinition> sink) {
    }
}
