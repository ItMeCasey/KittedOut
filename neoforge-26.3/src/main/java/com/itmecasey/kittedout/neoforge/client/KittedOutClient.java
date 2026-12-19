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
import org.lwjgl.glfw.GLFW;

/** Client-only wiring for screens, guide book opener, and Boost Pack keybind. */
public final class KittedOutClient {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(ModInfo.ID, "controls"));
    private static final KeyMapping BOOST_KEY = new KeyMapping(
            "key.kittedout.boost", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_SPACE, CATEGORY);

    private KittedOutClient() {
    }

    public static void init() {
        BarelyCoreClient.screen(KittedOutContent.RELIC_BENCH_MENU, RelicBenchScreen::new);
        GuideBookItem.opener = () -> Minecraft.getInstance().setScreen(new GuideScreen());
        BarelyCoreClient.keyMapping(BOOST_KEY, mc -> {
        });
        BarelyCoreClient.tick(mc -> {
            if (mc.player != null && mc.screen == null && !mc.player.onGround()
                    && mc.options.keyJump.isDown() && !mc.player.getAbilities().flying) {
                BarelyCorePayloads.sendToServer(new KittedOutPayloads.BoostThrust());
            }
        });
    }
}
