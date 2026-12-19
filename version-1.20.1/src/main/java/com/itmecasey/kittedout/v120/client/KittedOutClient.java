package com.itmecasey.kittedout.v120.client;

import com.itmecasey.barelycore.api.client.BarelyCoreClient;
import com.itmecasey.barelycore.api.network.BarelyCorePayloads;
import com.itmecasey.kittedout.v120.GuideBookItem;
import com.itmecasey.kittedout.v120.KittedOutContent;
import com.itmecasey.kittedout.v120.KittedOutPayloads;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Client-only wiring for screens, guide book opener, gear settings keybind, and Boost Pack jump thrust. */
public final class KittedOutClient {
    // core-bypass: KeyMapping instance registered via BarelyCoreClient.keyMapping
    private static final KeyMapping GEAR_SETTINGS_KEY = new KeyMapping(
            "key.kittedout.gear_settings",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_K,
            "key.category.kittedout.main");

    private KittedOutClient() {
    }

    public static void init() {
        BarelyCoreClient.screen(KittedOutContent.RELIC_BENCH_MENU, RelicBenchScreen::new);
        GuideBookItem.opener = () -> Minecraft.getInstance().setScreen(new GuideScreen());
        BarelyCoreClient.keyMapping(GEAR_SETTINGS_KEY, mc -> {
            if (mc.player != null && mc.screen == null) {
                mc.setScreen(new GearSettingsScreen());
            }
        });
        BarelyCoreClient.tick(mc -> {
            if (mc.player != null && mc.screen == null && !mc.player.onGround()
                    && mc.options.keyJump.isDown() && !mc.player.getAbilities().flying) {
                BarelyCorePayloads.sendToServer(new KittedOutPayloads.BoostThrust());
            }
        });
    }
}
