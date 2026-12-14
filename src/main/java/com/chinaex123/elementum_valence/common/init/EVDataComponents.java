package com.chinaex123.elementum_valence.common.init;

import com.chinaex123.elementum_valence.ElementumValence;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface EVDataComponents {
    DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, ElementumValence.MODID);

    /** 土壤收获次数组件 */
    DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SOIL_HARVEST_COUNT =
            DATA_COMPONENT_TYPES.register("soil_harvest_count",
                    () -> DataComponentType.<Integer>builder()
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.VAR_INT)
                            .build());

    /** 电池 FE 存储 */
    DeferredHolder<DataComponentType<?>, DataComponentType<Long>> ENERGY =
            DATA_COMPONENT_TYPES.register("energy",
                    () -> DataComponentType.<Long>builder()
                            .persistent(Codec.LONG)
                            .ignoreSwapAnimation()
                            .networkSynchronized(ByteBufCodecs.VAR_LONG)
                            .build());

    static void register(IEventBus eventBus) {
        DATA_COMPONENT_TYPES.register(eventBus);
    }
}
