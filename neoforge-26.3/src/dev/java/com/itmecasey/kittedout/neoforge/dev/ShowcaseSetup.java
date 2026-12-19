package com.itmecasey.kittedout.neoforge.dev;

import com.itmecasey.barelycore.api.event.BarelyCoreEvents;
import com.itmecasey.kittedout.neoforge.KittedOutContent;
import com.itmecasey.kittedout.neoforge.RelicBenchBlock;
import com.itmecasey.kittedout.neoforge.RelicBenchBlockEntity;
import com.itmecasey.kittedout.neoforge.RelicKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Dev-only showcase builder (-PdevTools).
 * - With KITTEDOUT_BUILD_SHOWCASE=1 on runServer: builds the full plaza in saves/KittedOutShowcase and halts.
 * - With -Dkittedout.showcase=true on runClient: positions the player facing the plaza with starter items.
 */
public final class ShowcaseSetup {
    private static final int BASE_X = 0;
    private static final int BASE_Y = -60;
    private static final int BASE_Z = 0;

    private ShowcaseSetup() {
    }

    public static void install() {
        if (System.getenv("KITTEDOUT_BUILD_SHOWCASE") != null) {
            BarelyCoreEvents.serverStarted(ShowcaseSetup::buildAndSave);
        }
        if (Boolean.getBoolean("kittedout.showcase")) {
            BarelyCoreEvents.playerJoin(ShowcaseSetup::onPlayerJoin);
        }
    }

    private static void buildAndSave(MinecraftServer server) {
        ServerLevel level = server.overworld();
        buildPlaza(level);

        var stack = server.createCommandSourceStack().withSuppressedOutput();
        server.getCommands().performPrefixedCommand(stack, "setworldspawn 0 -59 4");
        server.getCommands().performPrefixedCommand(stack, "time set day");
        server.getCommands().performPrefixedCommand(stack, "weather clear");

        System.out.println("SHOWCASE BUILT at (" + BASE_X + "," + BASE_Y + "," + BASE_Z + ")");
        server.saveAllChunks(false, true, true);
        server.halt(false);
    }

    private static void onPlayerJoin(ServerPlayer player) {
        player.setGameMode(GameType.CREATIVE);
        player.teleportTo(BASE_X + 0.5, BASE_Y + 1.0, BASE_Z + 4.5);
        player.setYRot(180.0F);
        player.setXRot(8.0F);
        giveIfEmpty(player, 0, new ItemStack(KittedOutContent.GUIDE_BOOK.get()));
        giveIfEmpty(player, 1, new ItemStack(KittedOutContent.getRelic(RelicKind.MAGNET_RING)));
        giveIfEmpty(player, 2, new ItemStack(KittedOutContent.getRelic(RelicKind.SKYBOUND_RING)));
        giveIfEmpty(player, 3, new ItemStack(KittedOutContent.getRelic(RelicKind.BOOST_PACK)));
        giveIfEmpty(player, 4, new ItemStack(KittedOutContent.RELIC_BENCH_ITEM.get()));
    }

    private static void buildPlaza(ServerLevel level) {
        // 1. Clear airspace and lay polished deepslate + dark oak showcase floor (17 x 13)
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -4; dz <= 8; dz++) {
                BlockPos floor = new BlockPos(BASE_X + dx, BASE_Y, BASE_Z + dz);
                boolean border = Math.abs(dx) == 8 || dz == -4 || dz == 8;
                level.setBlock(floor, (border ? Blocks.POLISHED_DEEPSLATE : Blocks.DARK_OAK_PLANKS).defaultBlockState(), 3);
                for (int dy = 1; dy <= 7; dy++) {
                    level.setBlock(floor.above(dy), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        // 2. Display wall behind the benches (z = -3)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dy = 1; dy <= 4; dy++) {
                boolean rim = Math.abs(dx) == 6 || dy == 4;
                level.setBlock(
                        new BlockPos(BASE_X + dx, BASE_Y + dy, BASE_Z - 3),
                        (rim ? Blocks.CHISELED_DEEPSLATE : Blocks.POLISHED_DEEPSLATE).defaultBlockState(),
                        3
                );
            }
        }
        level.setBlock(new BlockPos(BASE_X - 6, BASE_Y + 4, BASE_Z - 2), Blocks.LANTERN.defaultBlockState(), 3);
        level.setBlock(new BlockPos(BASE_X + 6, BASE_Y + 4, BASE_Z - 2), Blocks.LANTERN.defaultBlockState(), 3);

        // 3. Hang 15 Item Frames (3 rows x 5 cols) displaying all 14 relics + Guide Book
        RelicKind[] kinds = RelicKind.values();
        ItemStack[] display = new ItemStack[15];
        for (int i = 0; i < kinds.length; i++) {
            display[i] = new ItemStack(KittedOutContent.getRelic(kinds[i]));
        }
        display[14] = new ItemStack(KittedOutContent.GUIDE_BOOK.get());
        for (int i = 0; i < display.length; i++) {
            int col = i % 5;
            int row = i / 5;
            BlockPos framePos = new BlockPos(BASE_X - 2 + col, BASE_Y + 3 - row, BASE_Z - 2);
            ItemFrame frame = new ItemFrame(level, framePos, Direction.SOUTH);
            frame.setItem(display[i]);
            level.addFreshEntity(frame);
        }

        // 4. Two Relic Benches side-by-side (left = idle, right = active with Skybound Ring)
        BlockPos idlePos = new BlockPos(BASE_X - 2, BASE_Y + 1, BASE_Z);
        BlockPos activePos = new BlockPos(BASE_X + 2, BASE_Y + 1, BASE_Z);
        BlockState benchState = KittedOutContent.RELIC_BENCH.get().defaultBlockState()
                .setValue(RelicBenchBlock.FACING, Direction.SOUTH);
        level.setBlock(idlePos, benchState.setValue(RelicBenchBlock.ACTIVE, false), 3);
        level.setBlock(activePos, benchState.setValue(RelicBenchBlock.ACTIVE, true), 3);
        if (level.getBlockEntity(activePos) instanceof RelicBenchBlockEntity be) {
            be.setItem(RelicBenchBlockEntity.SLOT_RELIC, new ItemStack(KittedOutContent.getRelic(RelicKind.SKYBOUND_RING)));
            be.setItem(RelicBenchBlockEntity.SLOT_REAGENT, new ItemStack(Items.AMETHYST_SHARD, 16));
        }

        // 5. Two stocked chests beside the benches
        BlockPos relicsChestPos = new BlockPos(BASE_X - 4, BASE_Y + 1, BASE_Z);
        BlockPos reagentsChestPos = new BlockPos(BASE_X + 4, BASE_Y + 1, BASE_Z);
        BlockState chestState = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
        level.setBlock(relicsChestPos, chestState, 3);
        level.setBlock(reagentsChestPos, chestState, 3);
        if (level.getBlockEntity(relicsChestPos) instanceof ChestBlockEntity c) {
            int slot = 0;
            for (RelicKind kind : kinds) {
                c.setItem(slot++, new ItemStack(KittedOutContent.getRelic(kind)));
            }
            c.setItem(slot++, new ItemStack(KittedOutContent.GUIDE_BOOK.get()));
            c.setItem(slot, new ItemStack(KittedOutContent.RELIC_BENCH_ITEM.get()));
        }
        if (level.getBlockEntity(reagentsChestPos) instanceof ChestBlockEntity c) {
            c.setItem(0, new ItemStack(Items.AMETHYST_SHARD, 64));
            c.setItem(1, new ItemStack(Items.NETHERITE_INGOT, 16));
            c.setItem(2, new ItemStack(Items.TOTEM_OF_UNDYING, 4));
            c.setItem(3, new ItemStack(Items.ENDER_PEARL, 16));
            c.setItem(4, new ItemStack(Items.BLAZE_POWDER, 32));
            c.setItem(5, new ItemStack(Items.COAL, 32));
            c.setItem(6, new ItemStack(Items.EXPERIENCE_BOTTLE, 64));
        }
    }

    private static void giveIfEmpty(ServerPlayer player, int slot, ItemStack stack) {
        if (player.getInventory().getItem(slot).isEmpty()) {
            player.getInventory().setItem(slot, stack);
        }
    }
}
