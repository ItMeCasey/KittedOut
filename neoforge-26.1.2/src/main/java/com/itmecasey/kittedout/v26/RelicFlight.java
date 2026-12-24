package com.itmecasey.kittedout.v26;

import com.itmecasey.kittedout.ModInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
// core-bypass: Barely Core has no flight API; NeoForge gives flight through its own attribute
import net.neoforged.neoforge.common.NeoForgeMod;

/** How this loader lets a player fly: NeoForge replaces the ability field with an attribute, so mods do not undo each other. */
public final class RelicFlight {
    private static final Identifier ID = Identifier.fromNamespaceAndPath(ModInfo.ID, "ring_flight");

    private RelicFlight() {
    }

    public static boolean canFly(ServerPlayer player) {
        return player.mayFly();
    }

    public static void grant(ServerPlayer player) {
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight != null) {
            flight.addOrUpdateTransientModifier(new AttributeModifier(ID, 1.0, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    /** Takes back what {@link #grant} gave, in creative and spectator too: the modifier would outlast the game mode. */
    public static void revoke(ServerPlayer player) {
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight != null) {
            flight.removeModifier(ID);
        }
    }
}
