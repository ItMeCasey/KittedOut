package com.itmecasey.kittedout.neoforge;

import com.itmecasey.barelycore.api.network.BarelyCorePayloads;
import com.itmecasey.kitted.api.AccessoryHelper;
import com.itmecasey.kittedout.ModInfo;
import com.itmecasey.kittedout.RelicLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
// core-bypass: payload type registered via BarelyCorePayloads
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Network payloads sent through Barely Core's cross-loader payload bus. */
public final class KittedOutPayloads {
    // core-bypass: payload record registered via BarelyCorePayloads
    public record BenchAction(BlockPos pos, int action) implements CustomPacketPayload {
        public static final int ACTION_APPLY = 0;
        public static final int ACTION_TOGGLE = 1;

        public static final Type<BenchAction> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ModInfo.ID, "bench_action"));
        public static final StreamCodec<FriendlyByteBuf, BenchAction> CODEC = StreamCodec.of(
                (buf, msg) -> {
                    buf.writeBlockPos(msg.pos);
                    buf.writeVarInt(msg.action);
                },
                buf -> new BenchAction(buf.readBlockPos(), buf.readVarInt())
        );

        @Override
        // core-bypass: CustomPacketPayload required by BarelyCorePayloads
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // core-bypass: payload record registered via BarelyCorePayloads
    public record BoostThrust() implements CustomPacketPayload {
        public static final Type<BoostThrust> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ModInfo.ID, "boost_thrust"));
        public static final StreamCodec<FriendlyByteBuf, BoostThrust> CODEC = StreamCodec.unit(new BoostThrust());

        @Override
        // core-bypass: CustomPacketPayload required by BarelyCorePayloads
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // core-bypass: payload record registered via BarelyCorePayloads
    public record GearToggle(Identifier slotId, int slotIndex) implements CustomPacketPayload {
        public static final Type<GearToggle> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ModInfo.ID, "gear_toggle"));
        public static final StreamCodec<FriendlyByteBuf, GearToggle> CODEC = StreamCodec.of(
                (buf, msg) -> {
                    buf.writeIdentifier(msg.slotId);
                    buf.writeVarInt(msg.slotIndex);
                },
                buf -> new GearToggle(buf.readIdentifier(), buf.readVarInt())
        );

        @Override
        // core-bypass: CustomPacketPayload required by BarelyCorePayloads
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private KittedOutPayloads() {
    }

    public static void register() {
        BarelyCorePayloads.protocolVersion(ModInfo.ID, "1");
        BarelyCorePayloads.playToServer(BenchAction.TYPE, BenchAction.CODEC, KittedOutPayloads::handleBenchAction);
        BarelyCorePayloads.playToServer(BoostThrust.TYPE, BoostThrust.CODEC, KittedOutPayloads::handleBoost);
        BarelyCorePayloads.playToServer(GearToggle.TYPE, GearToggle.CODEC, KittedOutPayloads::handleGearToggle);
    }

    private static void handleGearToggle(GearToggle msg, ServerPlayer player) {
        var equipped = AccessoryHelper.getEquipped(player, msg.slotId());
        if (msg.slotIndex() < 0 || msg.slotIndex() >= equipped.size()) {
            return;
        }
        ItemStack stack = equipped.get(msg.slotIndex());
        if (!(stack.getItem() instanceof RelicItem)) {
            return;
        }
        RelicItem.setEnabled(stack, !RelicItem.isEnabled(stack));
        player.level().playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.4F, 1.0F);
        player.inventoryMenu.broadcastChanges();
    }

    private static void handleBenchAction(BenchAction msg, ServerPlayer player) {
        if (player.distanceToSqr(msg.pos.getX() + 0.5, msg.pos.getY() + 0.5, msg.pos.getZ() + 0.5) > 64.0) {
            return;
        }
        if (player.level().getBlockEntity(msg.pos) instanceof RelicBenchBlockEntity be) {
            if (msg.action == BenchAction.ACTION_APPLY) {
                String key = be.performApply(player);
                player.sendOverlayMessage(Component.translatable(key));
            } else if (msg.action == BenchAction.ACTION_TOGGLE) {
                be.performToggle();
            }
        }
    }

    private static void handleBoost(BoostThrust msg, ServerPlayer player) {
        Identifier backSlot = Identifier.fromNamespaceAndPath("kitted", "back");
        for (ItemStack stack : AccessoryHelper.getEquipped(player, backSlot)) {
            if (stack.getItem() instanceof RelicItem r && r.kind() == RelicKind.BOOST_PACK && RelicItem.isEnabled(stack)) {
                int energy = RelicItem.getEnergy(stack);
                int cost = KittedOutConfig.boostFePerTick();
                if (energy < cost) {
                    return;
                }
                int tier = RelicItem.getTier(stack);
                RelicItem.setEnergy(stack, RelicLogic.consumeEnergy(energy, cost));
                Vec3 look = player.getLookAngle();
                Vec3 v = player.getDeltaMovement();
                double lift = Math.min(0.45 + 0.08 * (tier - 1), v.y + 0.14);
                player.setDeltaMovement(v.x + look.x * 0.035, lift, v.z + look.z * 0.035);
                player.fallDistance = 0.0;
                player.connection.send(new ClientboundSetEntityMotionPacket(player));
                ServerLevel sl = player.level();
                sl.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 0.4, player.getZ(), 2, 0.15, 0.05, 0.15, 0.02);
                if (sl.getGameTime() % 6 == 0) {
                    sl.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.18F, 1.4F);
                }
                return;
            }
        }
    }
}
