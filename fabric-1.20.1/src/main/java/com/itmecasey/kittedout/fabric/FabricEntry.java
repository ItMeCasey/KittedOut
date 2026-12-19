package com.itmecasey.kittedout.fabric;

import com.itmecasey.kittedout.v120.KittedOutMod;
import net.fabricmc.api.ModInitializer;

public final class FabricEntry implements ModInitializer {
    @Override
    public void onInitialize() {
        KittedOutMod.init();
    }
}