package com.itmecasey.kittedout.v26.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Tiny per-MC-version bridge for screen access on 26.2 and 26.3. */
final class ScreensBridge {
    private ScreensBridge() {
    }

    static Screen current(Minecraft mc) {
        return mc.gui.screen();
    }

    static void open(Minecraft mc, Screen screen) {
        mc.gui.setScreen(screen);
    }
}
