package com.itmecasey.kittedout.neoforge;

import com.itmecasey.barelycore.api.registration.BarelyCoreRegistrations;
import com.itmecasey.kittedout.ModInfo;
import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;

/** Data components persisted on Kitted Out relic stacks. */
public final class KittedOutComponents {
    public static final Supplier<DataComponentType<Boolean>> ENABLED = BarelyCoreRegistrations.register(
            ModInfo.ID,
            Registries.DATA_COMPONENT_TYPE,
            "enabled",
            id -> DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .build()
    );

    public static final Supplier<DataComponentType<Integer>> TIER = BarelyCoreRegistrations.register(
            ModInfo.ID,
            Registries.DATA_COMPONENT_TYPE,
            "tier",
            id -> DataComponentType.<Integer>builder()
                    .persistent(Codec.intRange(1, 3))
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build()
    );

    public static final Supplier<DataComponentType<Integer>> CHARGES = BarelyCoreRegistrations.register(
            ModInfo.ID,
            Registries.DATA_COMPONENT_TYPE,
            "charges",
            id -> DataComponentType.<Integer>builder()
                    .persistent(Codec.intRange(0, 64))
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build()
    );

    public static final Supplier<DataComponentType<Long>> COOLDOWN_UNTIL = BarelyCoreRegistrations.register(
            ModInfo.ID,
            Registries.DATA_COMPONENT_TYPE,
            "cooldown_until",
            id -> DataComponentType.<Long>builder()
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG)
                    .build()
    );

    public static final Supplier<DataComponentType<Integer>> ENERGY = BarelyCoreRegistrations.register(
            ModInfo.ID,
            Registries.DATA_COMPONENT_TYPE,
            "energy",
            id -> DataComponentType.<Integer>builder()
                    .persistent(Codec.intRange(0, 1_000_000))
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build()
    );

    private KittedOutComponents() {
    }

    public static void init() {
        // triggers static registration
    }
}
