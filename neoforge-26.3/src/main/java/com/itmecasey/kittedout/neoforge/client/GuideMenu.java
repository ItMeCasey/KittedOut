package com.itmecasey.kittedout.neoforge.client;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Client-only menu backing the Guide Book's locked recipe display slots. */
public class GuideMenu extends AbstractContainerMenu {
    private final SimpleContainer grid = new SimpleContainer(10);
    private boolean showingRecipe;

    public GuideMenu() {
        super(null, -1);
        int gx = GuideScreen.BODY_X + 26;
        int gy = GuideScreen.RECIPE_Y;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                addSlot(new LockedSlot(grid, r * 3 + c, gx + c * 18, gy + r * 18));
            }
        }
        addSlot(new LockedSlot(grid, 9, gx + 88, gy + 18));
    }

    public void showRecipe(ItemStack[] cells, ItemStack result) {
        showingRecipe = true;
        for (int i = 0; i < 9; i++) {
            grid.setItem(i, (cells != null && i < cells.length && cells[i] != null) ? cells[i] : ItemStack.EMPTY);
        }
        grid.setItem(9, result != null ? result : ItemStack.EMPTY);
    }

    public void clearRecipe() {
        showingRecipe = false;
        for (int i = 0; i < 10; i++) {
            grid.setItem(i, ItemStack.EMPTY);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    private final class LockedSlot extends Slot {
        LockedSlot(SimpleContainer container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean isActive() {
            return showingRecipe;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }
    }
}
