package com.itmecasey.kittedout.v120;

import com.itmecasey.kitted.api.AccessoryModifier;
import com.itmecasey.kitted.api.IAccessoryItem;
import com.itmecasey.kitted.api.SlotContext;
import com.itmecasey.kittedout.RelicLogic;
import com.itmecasey.kittedout.api.RelicTier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Shared implementation for all 14 Kitted Out relics on MC 1.20.1 (NBT-backed). */
public class RelicItem extends Item implements IAccessoryItem {
    public record SafePos(ResourceKey<Level> dimension, BlockPos pos) {
    }

    private static final String TAG_ENABLED = "kittedout_enabled";
    private static final String TAG_TIER = "kittedout_tier";
    private static final String TAG_CHARGES = "kittedout_charges";
    private static final String TAG_COOLDOWN = "kittedout_cooldown";
    private static final String TAG_ENERGY = "kittedout_energy";

    private static final Map<UUID, SafePos> LAST_SAFE_POS = new ConcurrentHashMap<>();
    private final RelicKind kind;

    public RelicItem(RelicKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public RelicKind kind() {
        return kind;
    }

    public static boolean isEnabled(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(TAG_ENABLED);
    }

    public static void setEnabled(ItemStack stack, boolean enabled) {
        stack.getOrCreateTag().putBoolean(TAG_ENABLED, enabled);
    }

    public static int getTier(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return RelicTier.clamp(tag != null && tag.contains(TAG_TIER) ? tag.getInt(TAG_TIER) : 1);
    }

    public static void setTier(ItemStack stack, int tier) {
        stack.getOrCreateTag().putInt(TAG_TIER, RelicTier.clamp(tier));
    }

    public static int getCharges(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(TAG_CHARGES) ? tag.getInt(TAG_CHARGES) : KittedOutConfig.charmMaxCharges();
    }

    public static void setCharges(ItemStack stack, int charges) {
        stack.getOrCreateTag().putInt(TAG_CHARGES, Math.max(0, Math.min(KittedOutConfig.charmMaxCharges(), charges)));
    }

    public static long getCooldownUntil(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getLong(TAG_COOLDOWN) : 0L;
    }

    public static void setCooldownUntil(ItemStack stack, long gameTick) {
        stack.getOrCreateTag().putLong(TAG_COOLDOWN, Math.max(0L, gameTick));
    }

    public static int getEnergy(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        int raw = tag != null && tag.contains(TAG_ENERGY) ? tag.getInt(TAG_ENERGY) : KittedOutConfig.boostCapacity() / 2;
        return RelicLogic.clampEnergy(raw, KittedOutConfig.boostCapacity());
    }

    public static void setEnergy(ItemStack stack, int energy) {
        stack.getOrCreateTag().putInt(TAG_ENERGY, RelicLogic.clampEnergy(energy, KittedOutConfig.boostCapacity()));
    }

    public static void clearPlayerState(UUID uuid) {
        LAST_SAFE_POS.remove(uuid);
        RelicLogic.revokeRingFlight(uuid);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isEnabled(stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            boolean next = !isEnabled(stack);
            setEnabled(stack, next);
            player.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.5F, next ? 1.25F : 0.75F);
            player.displayClientMessage(Component.translatable(
                    next ? "msg.kittedout.relic_enabled" : "msg.kittedout.relic_disabled",
                    stack.getHoverName()
            ), true);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void onEquip(ItemStack stack, SlotContext context) {
        if (kind == RelicKind.SKYBOUND_RING && context.wearer() instanceof ServerPlayer player && isEnabled(stack)) {
            grantFlight(player);
        }
    }

    @Override
    public void onUnequip(ItemStack stack, SlotContext context) {
        if (kind == RelicKind.SKYBOUND_RING && context.wearer() instanceof ServerPlayer player) {
            revokeFlight(player);
        }
    }

    @Override
    public List<AccessoryModifier> getAttributeModifiers(ItemStack stack, SlotContext context) {
        if (!isEnabled(stack)) {
            return List.of();
        }
        int tier = getTier(stack);
        double mult = RelicTier.fromLevel(tier).multiplier();
        List<AccessoryModifier> mods = new ArrayList<>();
        switch (kind) {
            case STRIDE_BELT -> mods.add(new AccessoryModifier(
                    Attributes.MOVEMENT_SPEED, "speed", 0.08 * mult, AttributeModifier.Operation.MULTIPLY_BASE));
            case BRAWLERS_BRACER -> {
                mods.add(new AccessoryModifier(
                        Attributes.ATTACK_SPEED, "attack_speed", 0.12 * mult, AttributeModifier.Operation.MULTIPLY_BASE));
                mods.add(new AccessoryModifier(
                        Attributes.KNOCKBACK_RESISTANCE, "kb_resist", 0.15 * tier, AttributeModifier.Operation.ADDITION));
            }
            default -> {
            }
        }
        return mods;
    }

    @Override
    public void accessoryTick(ItemStack stack, SlotContext context) {
        if (!(context.wearer() instanceof ServerPlayer player)) {
            return;
        }
        if (!isEnabled(stack)) {
            if (kind == RelicKind.SKYBOUND_RING) {
                revokeFlight(player);
            }
            return;
        }
        ServerLevel level = player.serverLevel();
        int tier = getTier(stack);
        long now = level.getGameTime();

        switch (kind) {
            case MAGNET_RING -> {
                if (!player.isShiftKeyDown()) {
                    double r = RelicLogic.magnetRadius(KittedOutConfig.magnetRadius(), tier);
                    AABB box = player.getBoundingBox().inflate(r);
                    for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
                        if (!item.isRemoved() && !item.hasPickUpDelay()) {
                            pullToward(item, player, 0.28 + 0.06 * tier);
                        }
                    }
                    for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, box)) {
                        if (!orb.isRemoved()) {
                            pullToward(orb, player, 0.30 + 0.06 * tier);
                        }
                    }
                }
            }
            case SKYBOUND_RING -> {
                int cost = KittedOutConfig.skyboundXpCost();
                if (player.getAbilities().flying && !player.isCreative() && !player.isSpectator() && cost > 0 && now % 20 == 0) {
                    if (player.totalExperience >= cost) {
                        player.giveExperiencePoints(-cost);
                    } else {
                        revokeFlight(player);
                        return;
                    }
                }
                grantFlight(player);
            }
            case TIDECALLER_AMULET -> {
                if (player.isUnderWater() || player.isInWater()) {
                    player.setAirSupply(player.getMaxAirSupply());
                    if (now % 40 == 0) {
                        player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 80, 0, true, false, false));
                        player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 80, Math.min(2, tier - 1), true, false, false));
                    }
                }
            }
            case EMBERWARD_PENDANT -> {
                if (player.isOnFire()) {
                    player.clearFire();
                }
                if (now % 40 == 0) {
                    player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, 0, true, false, false));
                }
            }
            case MINERS_BELT -> {
                if (now % 40 == 0) {
                    player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 80, Math.min(2, tier - 1), true, false, false));
                }
            }
            case GLIDER_WING -> {
                Vec3 v = player.getDeltaMovement();
                if (!player.onGround() && !player.isInWater() && v.y < -0.14 && !player.isShiftKeyDown()) {
                    double cap = -0.14 + (tier - 1) * 0.025;
                    player.setDeltaMovement(v.x * 1.01, Math.max(v.y, cap), v.z * 1.01);
                    player.fallDistance = 0.0F;
                    player.connection.send(new ClientboundSetEntityMotionPacket(player));
                }
            }
            case BOOST_PACK -> {
                if (getEnergy(stack) > 0 && !player.onGround() && player.getDeltaMovement().y < -0.6) {
                    player.fallDistance = Math.min(player.fallDistance, 3.0F);
                }
            }
            case CLIMBING_CLAWS -> {
                if (player.horizontalCollision && !player.onGround() && !player.isShiftKeyDown()) {
                    Vec3 v = player.getDeltaMovement();
                    if (v.y < 0.2) {
                        player.setDeltaMovement(v.x, 0.22 + (tier - 1) * 0.04, v.z);
                        player.fallDistance = 0.0F;
                        player.connection.send(new ClientboundSetEntityMotionPacket(player));
                    }
                }
            }
            case VOID_ANCHOR_CHARM -> {
                if (player.onGround() && player.getY() > level.getMinBuildHeight() + 2) {
                    LAST_SAFE_POS.put(player.getUUID(), new SafePos(level.dimension(), player.blockPosition()));
                }
                if (player.getY() < level.getMinBuildHeight() - 8) {
                    tryTriggerVoidAnchor(player, stack, level, now);
                }
            }
            case FEATHERFALL_CLOAK -> {
                player.fallDistance = 0.0F;
                if (!player.onGround() && player.isShiftKeyDown() && player.getDeltaMovement().y < -0.12) {
                    Vec3 v = player.getDeltaMovement();
                    player.setDeltaMovement(v.x, -0.12, v.z);
                    player.connection.send(new ClientboundSetEntityMotionPacket(player));
                }
            }
            case PHANTOM_CLOAK -> {
                if (now % 20 == 0) {
                    double r = 10.0 + (tier - 1) * 4.0;
                    for (Phantom phantom : level.getEntitiesOfClass(Phantom.class, player.getBoundingBox().inflate(r))) {
                        if (phantom.getTarget() == player) {
                            phantom.setTarget(null);
                            Vec3 away = phantom.position().subtract(player.position()).normalize().scale(0.6);
                            phantom.push(away.x, 0.2, away.z);
                        }
                    }
                }
                if (player.isShiftKeyDown() && now % 30 == 0) {
                    player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 45, 0, true, false, false));
                }
            }
            default -> {
            }
        }
    }

    private static void pullToward(Entity entity, Player player, double strength) {
        Vec3 target = player.position().add(0, 0.75, 0);
        Vec3 delta = target.subtract(entity.position());
        double distSq = delta.lengthSqr();
        if (distSq > 0.04) {
            entity.setDeltaMovement(entity.getDeltaMovement().add(delta.normalize().scale(Math.min(strength, Math.sqrt(distSq)))));
        }
    }

    private static void grantFlight(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        if (!player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            RelicLogic.grantRingFlight(player.getUUID());
            player.onUpdateAbilities();
        }
    }

    private static void revokeFlight(ServerPlayer player) {
        if (RelicLogic.revokeRingFlight(player.getUUID()) && !player.isCreative() && !player.isSpectator()) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
    }

    private static void tryTriggerVoidAnchor(ServerPlayer player, ItemStack stack, ServerLevel level, long now) {
        int charges = getCharges(stack);
        long cdUntil = getCooldownUntil(stack);
        if (!RelicLogic.canCharmTrigger(charges, now, cdUntil)) {
            return;
        }
        SafePos safe = LAST_SAFE_POS.get(player.getUUID());
        BlockPos dest = (safe != null && safe.dimension().equals(level.dimension()))
                ? safe.pos()
                : level.getSharedSpawnPos();
        player.teleportTo(dest.getX() + 0.5, dest.getY() + 0.2, dest.getZ() + 0.5);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0.0F;
        setCharges(stack, charges - 1);
        setCooldownUntil(stack, now + KittedOutConfig.charmCooldownTicks());
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.displayClientMessage(Component.translatable("msg.kittedout.void_saved", charges - 1), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        boolean enabled = isEnabled(stack);
        int tier = getTier(stack);
        tooltip.add(Component.translatable("tooltip.kittedout.slot", Component.translatable("kitted.slot.kitted." + kind.slot()))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.kittedout.tier", tier,
                Component.translatable(enabled ? "screen.kittedout.gear_settings.on" : "screen.kittedout.gear_settings.off"))
                .withStyle(enabled ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
        if (kind.hasCharges()) {
            tooltip.add(Component.translatable("tooltip.kittedout.charges", getCharges(stack), KittedOutConfig.charmMaxCharges())
                    .withStyle(ChatFormatting.GOLD));
        }
        if (kind.hasEnergy()) {
            tooltip.add(Component.translatable("tooltip.kittedout.energy", getEnergy(stack), KittedOutConfig.boostCapacity())
                    .withStyle(ChatFormatting.YELLOW));
        }
        tooltip.add(Component.translatable("tooltip.kittedout." + kind.id()).withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable("tooltip.kittedout.toggle_hint").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
