package com.itmecasey.kittedout.neoforge.dev;

import com.itmecasey.barelycore.api.event.BarelyCoreEvents;
import com.itmecasey.kittedout.ModInfo;
import com.itmecasey.kittedout.api.KittedOutApi;
import com.itmecasey.kittedout.neoforge.KittedOutContent;
import com.itmecasey.kittedout.neoforge.RelicBenchBlock;
import com.itmecasey.kittedout.neoforge.RelicKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Headless self test verifying registration, slot tags, Relic Bench block, and Kitted Out API. */
public final class SelfTest {
    private static int failures;

    private SelfTest() {
    }

    public static void install() {
        BarelyCoreEvents.serverStarted(SelfTest::run);
    }

    private static void check(String name, boolean ok) {
        if (!ok) {
            failures++;
        }
        System.out.println("SELFTEST " + (ok ? "PASS " : "FAIL ") + name);
    }

    private static void run(MinecraftServer server) {
        failures = 0;
        try {
            ServerLevel level = server.overworld();
            check("server started with " + ModInfo.ID + " loaded", level != null);

            // 1. All 14 relics, bench, and guide book registered
            check("relic_bench registered", KittedOutContent.RELIC_BENCH.get() != null);
            check("guide_book registered", KittedOutContent.GUIDE_BOOK.get() != null);
            check("14 relics registered", KittedOutContent.RELICS.size() == 14);
            for (RelicKind kind : RelicKind.values()) {
                Item item = KittedOutContent.getRelic(kind);
                TagKey<Item> tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("kitted", "slots/" + kind.slot()));
                boolean inTag = new ItemStack(item).is(tag);
                check(kind.id() + " in kitted:slots/" + kind.slot(), inTag);
            }

            // 2. KittedOutApi upgrade & recharge lookups
            check("api upgrade magnet_ring T1->T2", KittedOutApi.findUpgrade("kittedout:magnet_ring", 1, "minecraft:amethyst_shard").isPresent());
            check("api recharge undying_charm", KittedOutApi.findRecharge("kittedout:undying_charm", "minecraft:totem_of_undying").isPresent());
            check("api recharge boost_pack", KittedOutApi.findRecharge("kittedout:boost_pack", "minecraft:blaze_powder").isPresent());

            // 3. Relic Bench block placement & ACTIVE property toggle
            BlockPos pos = new BlockPos(0, 120, 0);
            BlockState placed = KittedOutContent.RELIC_BENCH.get().defaultBlockState();
            level.setBlock(pos, placed, 3);
            check("relic_bench placed", level.getBlockState(pos).is(KittedOutContent.RELIC_BENCH.get()));
            level.setBlock(pos, placed.setValue(RelicBenchBlock.ACTIVE, true), 3);
            check("relic_bench active=true", level.getBlockState(pos).getValue(RelicBenchBlock.ACTIVE));
        } catch (Throwable t) {
            t.printStackTrace();
            check("self test threw " + t, false);
        }
        System.out.println("SELFTEST DONE failures=" + failures);
        server.halt(false);
    }
}
