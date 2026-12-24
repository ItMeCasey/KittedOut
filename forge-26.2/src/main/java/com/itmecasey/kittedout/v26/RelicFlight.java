package com.itmecasey.kittedout.v26;

import net.minecraft.server.level.ServerPlayer;

/** How this loader lets a player fly. */
public final class RelicFlight {
    private RelicFlight() {
    }

    public static boolean canFly(ServerPlayer player) {
        return player.getAbilities().mayfly;
    }

    public static void grant(ServerPlayer player) {
        player.getAbilities().mayfly = true;
    }

    /** Takes back what {@link #grant} gave; creative and spectator players keep their own flight. */
    public static void revoke(ServerPlayer player) {
        if (!player.isCreative() && !player.isSpectator()) {
            player.getAbilities().mayfly = false;
        }
    }
}
