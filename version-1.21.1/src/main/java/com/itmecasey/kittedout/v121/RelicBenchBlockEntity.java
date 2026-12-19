package com.itmecasey.kittedout.v121;

import com.itmecasey.kittedout.RelicLogic;
import com.itmecasey.kittedout.api.KittedOutApi;
import com.itmecasey.kittedout.api.RelicRechargeDefinition;
import com.itmecasey.kittedout.api.RelicUpgradeDefinition;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/** Two-slot workstation block entity holding a relic and a reagent/fuel item. */
public class RelicBenchBlockEntity extends BlockEntity implements Container, MenuProvider {
    public static final int SLOT_RELIC = 0;
    public static final int SLOT_REAGENT = 1;

    private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);

    public RelicBenchBlockEntity(BlockPos pos, BlockState state) {
        super(KittedOutContent.RELIC_BENCH_BE.get(), pos, state);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, items, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        return items.get(0).isEmpty() && items.get(1).isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack res = ContainerHelper.removeItem(items, slot, amount);
        if (!res.isEmpty()) {
            syncActiveState();
            setChanged();
        }
        return res;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize(stack)) {
            stack.setCount(getMaxStackSize(stack));
        }
        syncActiveState();
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        syncActiveState();
    }

    public void syncActiveState() {
        if (level != null && !level.isClientSide) {
            boolean hasRelic = !items.get(SLOT_RELIC).isEmpty() && items.get(SLOT_RELIC).getItem() instanceof RelicItem;
            BlockState state = getBlockState();
            if (state.hasProperty(RelicBenchBlock.ACTIVE) && state.getValue(RelicBenchBlock.ACTIVE) != hasRelic) {
                level.setBlock(worldPosition, state.setValue(RelicBenchBlock.ACTIVE, hasRelic), 3);
            }
        }
    }

    /** Attempts to upgrade or recharge the relic inside this bench. Returns a status message key. */
    public String performApply(Player player) {
        ItemStack relicStack = items.get(SLOT_RELIC);
        ItemStack reagentStack = items.get(SLOT_REAGENT);
        if (!(relicStack.getItem() instanceof RelicItem relic)) {
            return "msg.kittedout.bench_no_relic";
        }
        if (reagentStack.isEmpty()) {
            return "msg.kittedout.bench_no_reagent";
        }
        String relicId = BuiltInRegistries.ITEM.getKey(relic).toString();
        String reagentId = BuiltInRegistries.ITEM.getKey(reagentStack.getItem()).toString();
        int tier = RelicItem.getTier(relicStack);

        // 1. Upgrade recipe check
        Optional<RelicUpgradeDefinition> up = KittedOutApi.findUpgrade(relicId, tier, reagentId);
        if (up.isPresent()) {
            RelicUpgradeDefinition def = up.get();
            if (reagentStack.getCount() < def.reagentCount()) {
                return "msg.kittedout.bench_need_more";
            }
            if (!player.isCreative() && player.experienceLevel < def.xpCost()) {
                return "msg.kittedout.bench_need_xp";
            }
            reagentStack.shrink(def.reagentCount());
            if (!player.isCreative() && def.xpCost() > 0) {
                player.giveExperienceLevels(-def.xpCost());
            }
            RelicItem.setTier(relicStack, def.toTier());
            playFeedback(true);
            setChanged();
            return "msg.kittedout.bench_upgraded";
        }

        // 2. Recharge / repair check
        Optional<RelicRechargeDefinition> rc = KittedOutApi.findRecharge(relicId, reagentId);
        if (rc.isPresent()) {
            RelicRechargeDefinition def = rc.get();
            if (def.isEnergy() && relic.kind().hasEnergy()) {
                int cur = RelicItem.getEnergy(relicStack);
                int cap = KittedOutConfig.boostCapacity();
                if (cur >= cap) {
                    return "msg.kittedout.bench_full";
                }
                RelicItem.setEnergy(relicStack, RelicLogic.clampEnergy(cur + def.amount(), cap));
                reagentStack.shrink(1);
                playFeedback(true);
                setChanged();
                return "msg.kittedout.bench_recharged";
            }
            if (!def.isEnergy() && relic.kind().hasCharges()) {
                int cur = RelicItem.getCharges(relicStack);
                int max = KittedOutConfig.charmMaxCharges();
                if (cur >= max) {
                    return "msg.kittedout.bench_full";
                }
                RelicItem.setCharges(relicStack, RelicLogic.rechargeCharges(cur, def.amount(), max));
                RelicItem.setCooldownUntil(relicStack, 0L);
                reagentStack.shrink(1);
                playFeedback(true);
                setChanged();
                return "msg.kittedout.bench_recharged";
            }
        }
        return "msg.kittedout.bench_no_match";
    }

    public void performToggle() {
        ItemStack relicStack = items.get(SLOT_RELIC);
        if (relicStack.getItem() instanceof RelicItem) {
            RelicItem.setEnabled(relicStack, !RelicItem.isEnabled(relicStack));
            playFeedback(false);
            setChanged();
        }
    }

    private void playFeedback(boolean chime) {
        if (level != null) {
            level.playSound(null, worldPosition,
                    chime ? SoundEvents.ANVIL_USE : SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.BLOCKS, 0.7F, chime ? 1.15F : 1.0F);
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.kittedout.relic_bench");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new RelicBenchMenu(containerId, inventory, this);
    }
}
