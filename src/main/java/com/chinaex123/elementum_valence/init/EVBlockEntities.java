package com.chinaex123.elementum_valence.init;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.blockentity.SoilFarmlandBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.MaterialAlloyForgeBlockEntity;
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

    static void register(IEventBus eventBus) {
        BLOCK_ENTITY_TYPES.register(eventBus);
    }
}
