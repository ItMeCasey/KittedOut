package com.itmecasey.kittedout.fabric;

import com.itmecasey.kittedout.v26.client.KittedOutClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KittedOutClient.init();
    }
}