package com.itmecasey.kittedout;

import com.itmecasey.kittedout.api.KittedOutApi;
import com.itmecasey.kittedout.api.RelicRechargeDefinition;
import com.itmecasey.kittedout.api.RelicTier;
import com.itmecasey.kittedout.api.RelicUpgradeDefinition;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RelicLogicTest {
    @Test
    void tierClampsToValidRange() {
        assertEquals(1, RelicTier.clamp(0));
        assertEquals(2, RelicTier.clamp(2));
        assertEquals(3, RelicTier.clamp(99));
        assertEquals(RelicTier.TIER_3, RelicTier.fromLevel(5));
    }

    @Test
    void magnetRadiusScalesWithTier() {
        assertEquals(7.0, RelicLogic.magnetRadius(7, 1));
        assertEquals(10.0, RelicLogic.magnetRadius(7, 2));
        assertEquals(13.0, RelicLogic.magnetRadius(7, 3));
    }

    @Test
    void energyAndChargeMathClampsSafely() {
        assertEquals(10000, RelicLogic.clampEnergy(99999, 10000));
        assertEquals(0, RelicLogic.clampEnergy(-5, 10000));
        assertEquals(60, RelicLogic.consumeEnergy(100, 40));
        assertEquals(0, RelicLogic.consumeEnergy(10, 40));
        assertEquals(3, RelicLogic.rechargeCharges(2, 5, 3));
        assertTrue(RelicLogic.canCharmTrigger(1, 200L, 200L));
        assertFalse(RelicLogic.canCharmTrigger(1, 199L, 200L));
        assertFalse(RelicLogic.canCharmTrigger(0, 999L, 0L));
    }

    @Test
    void flightOwnershipTrackingPreservesState() {
        RelicLogic.clearFlightTracking();
        UUID id = UUID.randomUUID();
        assertFalse(RelicLogic.ownsRingFlight(id));
        assertTrue(RelicLogic.grantRingFlight(id));
        assertFalse(RelicLogic.grantRingFlight(id));
        assertTrue(RelicLogic.ownsRingFlight(id));
        assertTrue(RelicLogic.revokeRingFlight(id));
        assertFalse(RelicLogic.revokeRingFlight(id));
    }

    @Test
    void apiRegistersAndFindsDefaults() {
        KittedOutApi.clearAll();
        KittedOutApi.registerDefaults();
        assertTrue(KittedOutApi.findUpgrade("kittedout:magnet_ring", 1, "minecraft:amethyst_shard").isPresent());
        assertTrue(KittedOutApi.findUpgrade("kittedout:magnet_ring", 2, "minecraft:netherite_ingot").isPresent());
        assertTrue(KittedOutApi.findRecharge("kittedout:undying_charm", "minecraft:totem_of_undying").isPresent());
        assertTrue(KittedOutApi.findRecharge("kittedout:void_anchor_charm", "minecraft:ender_pearl").isPresent());
        assertTrue(KittedOutApi.findRecharge("kittedout:boost_pack", "minecraft:blaze_powder").isPresent());

        // Custom plugin-style override lookup
        KittedOutApi.registerUpgrade(new RelicUpgradeDefinition("test:ring", 1, 2, "minecraft:diamond", 1, 0));
        KittedOutApi.registerRecharge(new RelicRechargeDefinition("test:charm", "minecraft:gold_ingot", 1, false));
        assertTrue(KittedOutApi.findUpgrade("test:ring", 1, "minecraft:diamond").isPresent());
        assertTrue(KittedOutApi.findRecharge("test:charm", "minecraft:gold_ingot").isPresent());
    }
}
