package com.itmecasey.kittedout.neoforge;

import com.itmecasey.kitted.api.AccessoryRegistration;
import com.itmecasey.kitted.api.IAccessoryPlugin;
import com.itmecasey.kittedout.ModInfo;
import com.itmecasey.kittedout.neoforge.client.KittedOutRenderers;

/** ServiceLoader plugin registering Kitted Out's visible accessory renderers with Kitted. */
public final class KittedOutPlugin implements IAccessoryPlugin {
    public KittedOutPlugin() {
    }

    @Override
    public String pluginId() {
        return ModInfo.ID;
    }

    @Override
    public void register(AccessoryRegistration registration) {
        // Items implement IAccessoryItem directly; slot tags live in data/kitted/tags/item/slots/*.json
    }

    @Override
    public void registerClient() {
        KittedOutRenderers.registerAll();
    }
}
