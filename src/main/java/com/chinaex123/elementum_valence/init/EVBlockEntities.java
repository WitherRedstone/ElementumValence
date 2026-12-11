package com.chinaex123.elementum_valence.init;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.blockentity.SoilFarmlandBlockEntity;
import com.chinaex123.elementum_valence.blockentity.machine.MaterialAlloyForgeBlockEntity;
import com.chinaex123.elementum_valence.blockentity.pipe.EnergyPipeBlockEntity;
import com.chinaex123.elementum_valence.blockentity.pipe.FluidPipeBlockEntity;
import com.chinaex123.elementum_valence.blockentity.pipe.GasPipeBlockEntity;
import com.chinaex123.elementum_valence.blockentity.pipe.ItemPipeBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface EVBlockEntities {
    DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ElementumValence.MODID);

    DeferredHolder<BlockEntityType<?>, BlockEntityType<SoilFarmlandBlockEntity>> SOIL_FARMLAND =
            BLOCK_ENTITY_TYPES.register("soil_farmland",
                    () -> new BlockEntityType<>(SoilFarmlandBlockEntity::new,
                            EVBlocks.BLACK_SOIL_FARMLAND.get(), EVBlocks.BLACK_SOIL.get(),
                            EVBlocks.SHAJIANG_BLACK_SOIL_FARMLAND.get(), EVBlocks.SHAJIANG_BLACK_SOIL.get(),
                            EVBlocks.MARSH_SOIL_FARMLAND.get(), EVBlocks.MARSH_SOIL.get(),
                            EVBlocks.HUMUS_SOIL_FARMLAND.get(), EVBlocks.HUMUS_SOIL.get(),
                            EVBlocks.IRRIGATION_SILTED_SOIL_FARMLAND.get(), EVBlocks.IRRIGATION_SILTED_SOIL.get(),
                            EVBlocks.LOU_SOIL_FARMLAND.get(), EVBlocks.LOU_SOIL.get()));

    /** 物质合金炉方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<MaterialAlloyForgeBlockEntity>> MATERIAL_ALLOY_FORGE = BLOCK_ENTITY_TYPES.register("material_alloy_forge",
            () -> new BlockEntityType<>(MaterialAlloyForgeBlockEntity::new, EVBlocks.MATERIAL_ALLOY_FORGE.get()));

    /** 能量管道方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyPipeBlockEntity>> ENERGY_PIPE = BLOCK_ENTITY_TYPES.register("energy_pipe",
            () -> new BlockEntityType<>(EnergyPipeBlockEntity::new, EVBlocks.ENERGY_PIPE.get()));
    DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidPipeBlockEntity>> FLUID_PIPE = BLOCK_ENTITY_TYPES.register("fluid_pipe",
            () -> new BlockEntityType<>(FluidPipeBlockEntity::new, EVBlocks.FLUID_PIPE.get()));
    DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemPipeBlockEntity>> ITEM_PIPE = BLOCK_ENTITY_TYPES.register("item_pipe",
            () -> new BlockEntityType<>(ItemPipeBlockEntity::new, EVBlocks.ITEM_PIPE.get()));
    DeferredHolder<BlockEntityType<?>, BlockEntityType<GasPipeBlockEntity>> GAS_PIPE = BLOCK_ENTITY_TYPES.register("gas_pipe",
            () -> new BlockEntityType<>(GasPipeBlockEntity::new, EVBlocks.GAS_PIPE.get()));

    static void register(IEventBus eventBus) {
        BLOCK_ENTITY_TYPES.register(eventBus);
    }
}
