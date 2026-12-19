package com.itmecasey.kittedout.neoforge;

import com.itmecasey.kittedout.ModInfo;

/** Metadata enum describing all 14 Kitted Out relics. */
public enum RelicKind {
    MAGNET_RING("magnet_ring", "ring", false, false),
    SKYBOUND_RING("skybound_ring", "ring", false, false),
    TIDECALLER_AMULET("tidecaller_amulet", "neck", false, false),
    EMBERWARD_PENDANT("emberward_pendant", "neck", false, false),
    GLIDER_WING("glider_wing", "back", false, false),
    BOOST_PACK("boost_pack", "back", false, true),
    STRIDE_BELT("stride_belt", "belt", false, false),
    MINERS_BELT("miners_belt", "belt", false, false),
    BRAWLERS_BRACER("brawlers_bracer", "wrist", false, false),
    CLIMBING_CLAWS("climbing_claws", "wrist", false, false),
    UNDYING_CHARM("undying_charm", "charm", true, false),
    VOID_ANCHOR_CHARM("void_anchor_charm", "charm", true, false),
    FEATHERFALL_CLOAK("featherfall_cloak", "cape", false, false),
    PHANTOM_CLOAK("phantom_cloak", "cape", false, false);

    private final String id;
    private final String slot;
    private final boolean hasCharges;
    private final boolean hasEnergy;

    RelicKind(String id, String slot, boolean hasCharges, boolean hasEnergy) {
        this.id = id;
        this.slot = slot;
        this.hasCharges = hasCharges;
        this.hasEnergy = hasEnergy;
    }

    public String id() {
        return id;
    }

    public String fullId() {
        return ModInfo.ID + ":" + id;
    }

    public String slot() {
        return slot;
    }

    public boolean hasCharges() {
        return hasCharges;
    }

    public boolean hasEnergy() {
        return hasEnergy;
    }
}
