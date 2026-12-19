package com.itmecasey.kittedout.neoforge.client;

import com.itmecasey.barelycore.api.client.BarelyCoreClient;
import com.itmecasey.barelycore.api.network.BarelyCorePayloads;
import com.itmecasey.kittedout.ModInfo;
import com.itmecasey.kittedout.neoforge.GuideBookItem;
import com.itmecasey.kittedout.neoforge.KittedOutContent;
import com.itmecasey.kittedout.neoforge.KittedOutPayloads;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/** Client-only wiring for screens, guide book opener, gear settings keybind, and Boost Pack jump thrust. */
public final class KittedOutClient {
    private static final KeyMapping.Category KEY_CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath(ModInfo.ID, "main"));
    private static final KeyMapping GEAR_SETTINGS_KEY = new KeyMapping(
            "key.kittedout.gear_settings",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_K,
            KEY_CATEGORY);

    private KittedOutClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(RegisterKeyMappingsEvent.class, event -> {
            event.registerCategory(KEY_CATEGORY);
            event.register(GEAR_SETTINGS_KEY);
        });
        BarelyCoreClient.screen(KittedOutContent.RELIC_BENCH_MENU, RelicBenchScreen::new);
        GuideBookItem.opener = () -> Minecraft.getInstance().gui.setScreen(new GuideScreen());
        BarelyCoreClient.tick(mc -> {
            while (GEAR_SETTINGS_KEY.consumeClick()) {
                if (mc.player != null && mc.gui.screen() == null) {
                    mc.gui.setScreen(new GearSettingsScreen());
                }
            }
            if (mc.player != null && mc.gui.screen() == null && !mc.player.onGround()
                    && mc.options.keyJump.isDown() && !mc.player.getAbilities().flying) {
                BarelyCorePayloads.sendToServer(new KittedOutPayloads.BoostThrust());
            }
        });
    }
}
