package com.chinaex123.elementum_valence.common.init;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.blockentity.SoilFarmlandBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.CreativeFluidTankBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.FluidTankBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.GasTankBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.CreativeGasTankBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.EnergyCellBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.CreativeEnergyCellBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.LargeSolarPanelBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.SolarPanelBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.MaterialAlloyForgeBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.pipe.EnergyPipeBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.pipe.FluidPipeBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.pipe.GasPipeBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.pipe.ItemPipeBlockEntity;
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

    /** 储液罐方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidTankBlockEntity>> FLUID_TANK = BLOCK_ENTITY_TYPES.register("fluid_tank",
            () -> new BlockEntityType<>(FluidTankBlockEntity::new, EVBlocks.FLUID_TANK.get()));
    /** 创造储液罐方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<CreativeFluidTankBlockEntity>> CREATIVE_FLUID_TANK = BLOCK_ENTITY_TYPES.register("creative_fluid_tank",
            () -> new BlockEntityType<>(CreativeFluidTankBlockEntity::new, EVBlocks.CREATIVE_FLUID_TANK.get()));

    /** 储气罐方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<GasTankBlockEntity>> GAS_TANK = BLOCK_ENTITY_TYPES.register("gas_tank",
            () -> new BlockEntityType<>(GasTankBlockEntity::new, EVBlocks.GAS_TANK.get()));
    /** 创造储气罐方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<CreativeGasTankBlockEntity>> CREATIVE_GAS_TANK = BLOCK_ENTITY_TYPES.register("creative_gas_tank",
            () -> new BlockEntityType<>(CreativeGasTankBlockEntity::new, EVBlocks.CREATIVE_GAS_TANK.get()));

    /** 储能舱方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyCellBlockEntity>> ENERGY_CELL = BLOCK_ENTITY_TYPES.register("energy_cell",
            () -> new BlockEntityType<>(EnergyCellBlockEntity::new, EVBlocks.ENERGY_CELL.get()));
    /** 创造储能舱方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<CreativeEnergyCellBlockEntity>> CREATIVE_ENERGY_CELL = BLOCK_ENTITY_TYPES.register("creative_energy_cell",
            () -> new BlockEntityType<>(CreativeEnergyCellBlockEntity::new, EVBlocks.CREATIVE_ENERGY_CELL.get()));
    /** 太阳能电池板方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarPanelBlockEntity>> SOLAR_PANEL = BLOCK_ENTITY_TYPES.register("solar_panel",
            () -> new BlockEntityType<>(SolarPanelBlockEntity::new, EVBlocks.SOLAR_PANEL.get()));
    /** 大型太阳能电池板方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<LargeSolarPanelBlockEntity>> LARGE_SOLAR_PANEL = BLOCK_ENTITY_TYPES.register("large_solar_panel",
            () -> new BlockEntityType<>(LargeSolarPanelBlockEntity::new, EVBlocks.LARGE_SOLAR_PANEL.get()));

    /** 能量管道方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyPipeBlockEntity>> ENERGY_PIPE = BLOCK_ENTITY_TYPES.register("energy_pipe",
            () -> new BlockEntityType<>(EnergyPipeBlockEntity::new, EVBlocks.STEEL_ENERGY_PIPE.get(), EVBlocks.STAINLESS_STEEL_ENERGY_PIPE.get(), EVBlocks.TITANIUM_GRADE_ENERGY_PIPE.get(), EVBlocks.NEODYMIUM_ENERGY_PIPE.get()));
    /** 物品管道方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemPipeBlockEntity>> ITEM_PIPE = BLOCK_ENTITY_TYPES.register("item_pipe",
            () -> new BlockEntityType<>(ItemPipeBlockEntity::new, EVBlocks.STEEL_ITEM_PIPE.get(), EVBlocks.STAINLESS_STEEL_ITEM_PIPE.get(), EVBlocks.TITANIUM_GRADE_ITEM_PIPE.get(), EVBlocks.NEODYMIUM_ITEM_PIPE.get()));
    /** 流体管道方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidPipeBlockEntity>> FLUID_PIPE = BLOCK_ENTITY_TYPES.register("fluid_pipe",
            () -> new BlockEntityType<>(FluidPipeBlockEntity::new, EVBlocks.STEEL_FLUID_PIPE.get(), EVBlocks.STAINLESS_STEEL_FLUID_PIPE.get(), EVBlocks.TITANIUM_GRADE_FLUID_PIPE.get(), EVBlocks.NEODYMIUM_FLUID_PIPE.get()));
    /** 气体管道方块实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<GasPipeBlockEntity>> GAS_PIPE = BLOCK_ENTITY_TYPES.register("gas_pipe",
            () -> new BlockEntityType<>(GasPipeBlockEntity::new, EVBlocks.STEEL_GAS_PIPE.get(), EVBlocks.STAINLESS_STEEL_GAS_PIPE.get(), EVBlocks.TITANIUM_GRADE_GAS_PIPE.get(), EVBlocks.NEODYMIUM_GAS_PIPE.get()));

    static void register(IEventBus eventBus) {
        BLOCK_ENTITY_TYPES.register(eventBus);
    }
}
