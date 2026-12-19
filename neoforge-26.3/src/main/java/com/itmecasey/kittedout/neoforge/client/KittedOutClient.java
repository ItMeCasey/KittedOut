package com.itmecasey.kittedout.neoforge.client;

import com.itmecasey.barelycore.api.client.BarelyCoreClient;
import com.itmecasey.barelycore.api.network.BarelyCorePayloads;
import com.itmecasey.kittedout.neoforge.GuideBookItem;
import com.itmecasey.kittedout.neoforge.KittedOutContent;
import com.itmecasey.kittedout.neoforge.KittedOutPayloads;
import net.minecraft.client.Minecraft;

/** Client-only wiring for screens, guide book opener, and Boost Pack jump thrust. */
public final class KittedOutClient {
    private KittedOutClient() {
    }

    public static void init() {
        BarelyCoreClient.screen(KittedOutContent.RELIC_BENCH_MENU, RelicBenchScreen::new);
        GuideBookItem.opener = () -> Minecraft.getInstance().gui.setScreen(new GuideScreen());
        BarelyCoreClient.tick(mc -> {
            if (mc.player != null && mc.gui.screen() == null && !mc.player.onGround()
                    && mc.options.keyJump.isDown() && !mc.player.getAbilities().flying) {
                BarelyCorePayloads.sendToServer(new KittedOutPayloads.BoostThrust());
            }
        });
    }
}
