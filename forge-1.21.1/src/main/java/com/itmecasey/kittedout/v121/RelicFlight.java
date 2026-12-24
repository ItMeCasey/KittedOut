package com.itmecasey.kittedout.v121;

import net.minecraft.server.level.ServerPlayer;

/** How this loader lets a player fly. */
final class RelicFlight {
    private RelicFlight() {
    }

    static boolean canFly(ServerPlayer player) {
        return player.getAbilities().mayfly;
    }

    static void allow(ServerPlayer player, boolean fly) {
        player.getAbilities().mayfly = fly;
    }
}
