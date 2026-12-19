package com.itmecasey.kittedout.neoforge;

import com.itmecasey.kittedout.ModInfo;
import com.itmecasey.kittedout.v26.KittedOutMod;
import com.itmecasey.kittedout.v26.client.KittedOutClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(ModInfo.ID)
public final class NeoForgeEntry {
    public NeoForgeEntry() {
        KittedOutMod.init();
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            KittedOutClient.init();
        }
    }
}
