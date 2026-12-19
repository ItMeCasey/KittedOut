package com.itmecasey.kittedout.neoforge;

import com.itmecasey.barelycore.api.event.BarelyCoreEvents;
import com.itmecasey.kitted.api.AccessoryHelper;
import com.itmecasey.kittedout.ModInfo;
import com.itmecasey.kittedout.RelicLogic;
import com.itmecasey.kittedout.api.KittedOutApi;
import com.itmecasey.kittedout.neoforge.client.KittedOutClient;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(ModInfo.ID)
public final class NeoForgeEntry {
    private static final Identifier CHARM_SLOT = Identifier.fromNamespaceAndPath("kitted", "charm");
    private static final Identifier CAPE_SLOT = Identifier.fromNamespaceAndPath("kitted", "cape");

    public NeoForgeEntry(IEventBus modBus) {
        KittedOutConfig.register();
        KittedOutContent.init();
        KittedOutPayloads.register();
        KittedOutApi.registerDefaults();
        KittedOutApi.loadPlugins();

        // Featherfall Cloak: negate fall damage when equipped and enabled
        BarelyCoreEvents.fallDamage((entity, distance, multiplier) -> {
            if (entity instanceof ServerPlayer player) {
                for (ItemStack stack : AccessoryHelper.getEquipped(player, CAPE_SLOT)) {
                    if (stack.getItem() instanceof RelicItem r && r.kind() == RelicKind.FEATHERFALL_CLOAK && RelicItem.isEnabled(stack)) {
                        return true;
                    }
                }
            }
            return false;
        });

        // Undying Charm: save player on lethal damage with rechargeable charges + cooldown
        BarelyCoreEvents.livingDeath((entity, source) -> {
            if (entity instanceof ServerPlayer player) {
                ServerLevel level = player.level();
                long now = level.getGameTime();
                for (ItemStack stack : AccessoryHelper.getEquipped(player, CHARM_SLOT)) {
                    if (stack.getItem() instanceof RelicItem r && r.kind() == RelicKind.UNDYING_CHARM && RelicItem.isEnabled(stack)) {
                        int charges = RelicItem.getCharges(stack);
                        if (RelicLogic.canCharmTrigger(charges, now, RelicItem.getCooldownUntil(stack))) {
                            player.setHealth(4.0F);
                            player.removeAllEffects();
                            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
                            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
                            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
                            RelicItem.setCharges(stack, charges - 1);
                            RelicItem.setCooldownUntil(stack, now + KittedOutConfig.charmCooldownTicks());
                            level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
                            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.4, 0.6, 0.4, 0.2);
                            player.sendOverlayMessage(Component.translatable("msg.kittedout.undying_saved", charges - 1));
                            return;
                        }
                    }
                }
            }
        });

        BarelyCoreEvents.playerLeave(player -> RelicItem.clearPlayerState(player.getUUID()));

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            KittedOutClient.init(modBus);
        }

        if (System.getenv("MOD_SELFTEST") != null) {
            try {
                Class.forName("com.itmecasey.kittedout.neoforge.dev.SelfTest").getMethod("install").invoke(null);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("MOD_SELFTEST is set but the self test is not in this build (run with -PdevTools)", e);
            }
        }
        if (Boolean.getBoolean("kittedout.showcase") || System.getenv("KITTEDOUT_BUILD_SHOWCASE") != null) {
            try {
                Class.forName("com.itmecasey.kittedout.neoforge.dev.ShowcaseSetup").getMethod("install").invoke(null);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("kittedout.showcase is set but ShowcaseSetup is not in this build (run with -PdevTools)", e);
            }
        }
    }
}
