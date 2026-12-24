package com.itmecasey.kittedout.v121;

import net.minecraft.server.level.ServerPlayer;

/** How this loader lets a player fly. */
final class RelicFlight {
    private RelicFlight() {
    }

    static boolean canFly(ServerPlayer player) {
        return player.getAbilities().mayfly;
    }

    static void grant(ServerPlayer player) {
        player.getAbilities().mayfly = true;
    }

    /** Takes back what {@link #grant} gave; creative and spectator players keep their own flight. */
    static void revoke(ServerPlayer player) {
        if (!player.isCreative() && !player.isSpectator()) {
            player.getAbilities().mayfly = false;
        }
    }
}
