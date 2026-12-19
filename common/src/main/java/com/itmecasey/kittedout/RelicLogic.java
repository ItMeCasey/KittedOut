package com.itmecasey.kittedout;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Pure Java gameplay math and state helpers, unit-tested without Minecraft. */
public final class RelicLogic {
    private static final Set<UUID> RING_FLIGHT_OWNERS = ConcurrentHashMap.newKeySet();

    private RelicLogic() {
    }

    /** Magnet pull radius scales smoothly with tier: +3 blocks per upgrade tier. */
    public static double magnetRadius(int baseRadius, int tier) {
        int safeBase = Math.max(1, baseRadius);
        int safeTier = Math.max(1, Math.min(3, tier));
        return safeBase + (safeTier - 1) * 3.0;
    }

    /** Clamps stored energy to [0, capacity]. */
    public static int clampEnergy(int energy, int capacity) {
        int cap = Math.max(1, capacity);
        return Math.max(0, Math.min(cap, energy));
    }

    /** Returns remaining energy after attempting to consume {@code cost}. */
    public static int consumeEnergy(int current, int cost) {
        return Math.max(0, current - Math.max(0, cost));
    }

    /** Returns true if a charm can trigger right now (at least 1 charge and cooldown expired). */
    public static boolean canCharmTrigger(int charges, long nowTick, long cooldownUntilTick) {
        return charges > 0 && nowTick >= cooldownUntilTick;
    }

    /** Returns clamped charges after adding {@code amount}. */
    public static int rechargeCharges(int current, int amount, int maxCharges) {
        int max = Math.max(1, maxCharges);
        return Math.max(0, Math.min(max, current + Math.max(0, amount)));
    }

    /** Tracks that Kitted Out granted creative flight to this player (so unequip never clobbers Creative/other mods). */
    public static boolean grantRingFlight(UUID playerId) {
        return RING_FLIGHT_OWNERS.add(playerId);
    }

    /** Returns true if Kitted Out previously granted creative flight and should revoke it now. */
    public static boolean revokeRingFlight(UUID playerId) {
        return RING_FLIGHT_OWNERS.remove(playerId);
    }

    public static boolean ownsRingFlight(UUID playerId) {
        return RING_FLIGHT_OWNERS.contains(playerId);
    }

    public static void clearFlightTracking() {
        RING_FLIGHT_OWNERS.clear();
    }
}
