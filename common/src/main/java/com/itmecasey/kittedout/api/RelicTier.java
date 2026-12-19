package com.itmecasey.kittedout.api;

/** Upgrade tiers supported by Kitted Out relics. */
public enum RelicTier {
    TIER_1(1, 1.0),
    TIER_2(2, 1.5),
    TIER_3(3, 2.0);

    private final int level;
    private final double multiplier;

    RelicTier(int level, double multiplier) {
        this.level = level;
        this.multiplier = multiplier;
    }

    public int level() {
        return level;
    }

    public double multiplier() {
        return multiplier;
    }

    public static int clamp(int tier) {
        return Math.max(TIER_1.level, Math.min(TIER_3.level, tier));
    }

    public static RelicTier fromLevel(int tier) {
        int clamped = clamp(tier);
        for (RelicTier value : values()) {
            if (value.level == clamped) {
                return value;
            }
        }
        return TIER_1;
    }
}
