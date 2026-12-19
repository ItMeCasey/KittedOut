package com.itmecasey.kittedout.forge;

import com.itmecasey.kittedout.ModInfo;
import com.itmecasey.kittedout.v120.KittedOutMod;
import com.itmecasey.kittedout.v120.client.KittedOutClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(ModInfo.ID)
public final class ForgeEntry {
    public ForgeEntry() {
        KittedOutMod.init();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            KittedOutClient.init();
        }
    }
}