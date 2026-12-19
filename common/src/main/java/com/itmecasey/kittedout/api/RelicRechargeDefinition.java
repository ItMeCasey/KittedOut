package com.itmecasey.kittedout.api;

/**
 * Data-driven or plugin-registered recharge/repair definition for the Relic Bench.
 *
 * @param relicId  full item id of the relic (or {@code *} to apply to any matching rechargeable relic)
 * @param fuelItem full item id of the fuel/repair item consumed
 * @param amount   charges restored (when {@code isEnergy=false}) or FE restored (when {@code isEnergy=true})
 * @param isEnergy true for Boost Pack energy, false for charm charges
 */
public record RelicRechargeDefinition(
        String relicId,
        String fuelItem,
        int amount,
        boolean isEnergy
) {
    public RelicRechargeDefinition {
        amount = Math.max(1, amount);
    }
}
