package com.itmecasey.kittedout.api;

/**
 * Data-driven or plugin-registered upgrade definition for the Relic Bench.
 *
 * @param relicId     full item id of the relic (e.g. {@code kittedout:magnet_ring})
 * @param fromTier    current tier required (1 or 2)
 * @param toTier      resulting tier (2 or 3)
 * @param reagentItem full item id required in the reagent slot
 * @param reagentCount number of reagent items consumed
 * @param xpCost      player experience levels required (0 for free)
 */
public record RelicUpgradeDefinition(
        String relicId,
        int fromTier,
        int toTier,
        String reagentItem,
        int reagentCount,
        int xpCost
) {
    public RelicUpgradeDefinition {
        fromTier = RelicTier.clamp(fromTier);
        toTier = RelicTier.clamp(toTier);
        reagentCount = Math.max(1, reagentCount);
        xpCost = Math.max(0, xpCost);
    }
}
