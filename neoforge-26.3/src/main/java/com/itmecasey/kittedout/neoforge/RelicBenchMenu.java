package com.itmecasey.kittedout.neoforge;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Container menu for the Relic Bench (slot 0 = Relic, slot 1 = Reagent/Fuel). */
public class RelicBenchMenu extends AbstractContainerMenu {
    public static final int WIDTH = 176;
    public static final int HEIGHT = 166;

    private final Container container;
    private final BlockPos pos;

    public RelicBenchMenu(int containerId, Inventory playerInv, FriendlyByteBuf buf) {
        this(containerId, playerInv, new SimpleContainer(2), buf.readBlockPos());
    }

    public RelicBenchMenu(int containerId, Inventory playerInv, RelicBenchBlockEntity be) {
        this(containerId, playerInv, be, be.getBlockPos());
    }

    private RelicBenchMenu(int containerId, Inventory playerInv, Container container, BlockPos pos) {
        super(KittedOutContent.RELIC_BENCH_MENU.get(), containerId);
        this.container = container;
        this.pos = pos;

        // Relic slot
        addSlot(new Slot(container, RelicBenchBlockEntity.SLOT_RELIC, 44, 34) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof RelicItem;
            }
        });
        // Reagent / Fuel slot
        addSlot(new Slot(container, RelicBenchBlockEntity.SLOT_REAGENT, 116, 34));

        // Player inventory (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // Hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    public BlockPos pos() {
        return pos;
    }

    public ItemStack relicStack() {
        return container.getItem(RelicBenchBlockEntity.SLOT_RELIC);
    }

    public ItemStack reagentStack() {
        return container.getItem(RelicBenchBlockEntity.SLOT_REAGENT);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack current = slot.getItem();
            copy = current.copy();
            if (index < 2) {
                if (!moveItemStackTo(current, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(current, 0, 2, false)) {
                return ItemStack.EMPTY;
            }
            if (current.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return copy;
    }
}
