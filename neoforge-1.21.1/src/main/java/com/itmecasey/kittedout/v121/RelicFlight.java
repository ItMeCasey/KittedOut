package com.itmecasey.kittedout.v121;

import com.itmecasey.kittedout.ModInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
// core-bypass: Barely Core has no flight API; NeoForge gives flight through its own attribute
import net.neoforged.neoforge.common.NeoForgeMod;

/** How this loader lets a player fly: NeoForge replaces the ability field with an attribute, so mods do not undo each other. */
final class RelicFlight {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(ModInfo.ID, "ring_flight");

    private RelicFlight() {
    }

    static boolean canFly(ServerPlayer player) {
        return player.mayFly();
    }

    static void grant(ServerPlayer player) {
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight != null) {
            flight.addOrUpdateTransientModifier(new AttributeModifier(ID, 1.0, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    /** Takes back what {@link #grant} gave, in creative and spectator too: the modifier would outlast the game mode. */
    static void revoke(ServerPlayer player) {
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight != null) {
            flight.removeModifier(ID);
        }
    }
}
