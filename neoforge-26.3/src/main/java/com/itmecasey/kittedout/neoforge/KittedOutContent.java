package com.itmecasey.kittedout.neoforge;

import com.itmecasey.barelycore.api.menu.BarelyCoreMenu;
import com.itmecasey.barelycore.api.registration.BarelyCoreRegistrations;
import com.itmecasey.barelycore.api.registration.BarelyCoreTabs;
import com.itmecasey.kittedout.ModInfo;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Central registry for all Kitted Out blocks, items, menus, and creative tab. */
public final class KittedOutContent {
    public static final Supplier<Block> RELIC_BENCH = BarelyCoreRegistrations.register(
            ModInfo.ID,
            Registries.BLOCK,
            "relic_bench",
            id -> new RelicBenchBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(3.5F, 6.0F)
                    .sound(SoundType.DEEPSLATE)
                    .lightLevel(state -> state.getValue(RelicBenchBlock.ACTIVE) ? 10 : 0)
                    .noOcclusion())
    );

    public static final Supplier<Item> RELIC_BENCH_ITEM = BarelyCoreRegistrations.register(
            ModInfo.ID,
            Registries.ITEM,
            "relic_bench",
            id -> new BlockItem(RELIC_BENCH.get(), new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, id))
                    .useBlockDescriptionPrefix())
    );

    public static final Supplier<BlockEntityType<RelicBenchBlockEntity>> RELIC_BENCH_BE = BarelyCoreRegistrations.register(
            ModInfo.ID,
            Registries.BLOCK_ENTITY_TYPE,
            "relic_bench",
            id -> BarelyCoreRegistrations.blockEntityType(RelicBenchBlockEntity::new, RELIC_BENCH.get())
    );

    public static final BarelyCoreMenu<RelicBenchMenu, BlockPos> RELIC_BENCH_MENU = BarelyCoreMenu.register(
            ModInfo.ID,
            "relic_bench",
            BlockPos.STREAM_CODEC,
            RelicBenchMenu::new
    );

    public static final Supplier<Item> GUIDE_BOOK = BarelyCoreRegistrations.register(
            ModInfo.ID,
            Registries.ITEM,
            "guide_book",
            id -> new GuideBookItem(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, id))
                    .stacksTo(1))
    );

    public static final Map<RelicKind, Supplier<RelicItem>> RELICS = new EnumMap<>(RelicKind.class);

    static {
        for (RelicKind kind : RelicKind.values()) {
            RELICS.put(kind, BarelyCoreRegistrations.register(
                    ModInfo.ID,
                    Registries.ITEM,
                    kind.id(),
                    id -> new RelicItem(kind, new Item.Properties()
                            .setId(ResourceKey.create(Registries.ITEM, id))
                            .component(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(ModInfo.ID, kind.id() + "_active"))
                            .stacksTo(1))
            ));
        }
    }

    public static final Supplier<CreativeModeTab> TAB = BarelyCoreTabs.register(
            ModInfo.ID,
            "main",
            Component.translatable("itemGroup.kittedout"),
            () -> RELICS.get(RelicKind.SKYBOUND_RING).get(),
            output -> {
                output.accept(RELIC_BENCH_ITEM.get());
                output.accept(GUIDE_BOOK.get());
                for (RelicKind kind : RelicKind.values()) {
                    output.accept(new ItemStack(RELICS.get(kind).get()));
                }
            }
    );

    private KittedOutContent() {
    }

    public static void init() {
        KittedOutComponents.init();
    }

    public static RelicItem getRelic(RelicKind kind) {
        return RELICS.get(kind).get();
    }
}
