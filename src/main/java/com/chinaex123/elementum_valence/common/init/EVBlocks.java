package com.chinaex123.elementum_valence.common.init;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.block.FertilizedFarmlandBlock;
import com.chinaex123.elementum_valence.common.block.LouSoilFarmlandBlock;
import com.chinaex123.elementum_valence.common.block.VariantFarmlandBlock;
import com.chinaex123.elementum_valence.common.block.VariantSoilBlock;
import com.chinaex123.elementum_valence.common.block.machine.CreativeFluidTankBlock;
import com.chinaex123.elementum_valence.common.block.machine.FluidTankBlock;
import com.chinaex123.elementum_valence.common.block.machine.GasTankBlock;
import com.chinaex123.elementum_valence.common.block.machine.CreativeGasTankBlock;
import com.chinaex123.elementum_valence.common.block.machine.EnergyCellBlock;
import com.chinaex123.elementum_valence.common.block.machine.LargeSolarPanelBlock;
import com.chinaex123.elementum_valence.common.block.machine.LargeSolarPanelExtensionBlock;
import com.chinaex123.elementum_valence.common.block.machine.SolarPanelBlock;
import com.chinaex123.elementum_valence.common.block.machine.CreativeEnergyCellBlock;
import com.chinaex123.elementum_valence.common.block.machine.MaterialAlloyForgeBlock;
import com.chinaex123.elementum_valence.common.config.EVServerConfig;
import com.chinaex123.elementum_valence.common.block.pipe.EnergyPipeBlock;
import com.chinaex123.elementum_valence.common.block.pipe.FluidPipeBlock;
import com.chinaex123.elementum_valence.common.block.pipe.GasPipeBlock;
import com.chinaex123.elementum_valence.common.block.pipe.ItemPipeBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface EVBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ElementumValence.MODID);

    // ==================== 变种土 ====================
    /** 泥炭土 */
    DeferredBlock<Block> PEAT_SOIL = BLOCKS.registerBlock("peat_soil", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.DIRT).strength(1.5F, 6.0F).sound(SoundType.GRAVEL));
    /** 黑土 */
    DeferredBlock<Block> BLACK_SOIL = BLOCKS.registerBlock("black_soil", props -> new VariantSoilBlock(EVBlocks.BLACK_SOIL_FARMLAND, props),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(1.5F, 6.0F).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());
    /** 黑土耕地：产量 +100%，收获 1000 次后退化成黑土 */
    DeferredBlock<Block> BLACK_SOIL_FARMLAND = BLOCKS.registerBlock("black_soil_farmland", props -> new VariantFarmlandBlock(
            EVBlocks.BLACK_SOIL.get(), VariantFarmlandBlock.DEFAULT_MAX_HARVESTS, 2.0F, 1.0F, false, false, EVBlocks.BLACK_SOIL, props),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.6F).randomTicks().sound(SoundType.GRAVEL));
    /** 砂姜黑土 */
    DeferredBlock<Block> SHAJIANG_BLACK_SOIL = BLOCKS.registerBlock("shajiang_black_soil", props -> new VariantSoilBlock(EVBlocks.SHAJIANG_BLACK_SOIL_FARMLAND, props),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(1.5F, 6.0F).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());
    /** 砂姜黑土耕地：产量 +150%，免疫踩踏，抗普通爆炸，收获 5000 次后退化成黑土耕地 */
    DeferredBlock<Block> SHAJIANG_BLACK_SOIL_FARMLAND = BLOCKS.registerBlock("shajiang_black_soil_farmland", props -> new VariantFarmlandBlock(
            EVBlocks.SHAJIANG_BLACK_SOIL.get(), 5000, 2.5F, 1.0F, true, false, EVBlocks.BLACK_SOIL_FARMLAND, props),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.6F).randomTicks().sound(SoundType.GRAVEL).explosionResistance(100.0F));
    /** 沼泽土 */
    DeferredBlock<Block> MARSH_SOIL = BLOCKS.registerBlock("marsh_soil", props -> new VariantSoilBlock(EVBlocks.MARSH_SOIL_FARMLAND, props),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(1.5F, 6.0F).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());
    /** 沼泽土耕地：作物不需要亮度生长 */
    DeferredBlock<Block> MARSH_SOIL_FARMLAND = BLOCKS.registerBlock("marsh_soil_farmland", props -> new VariantFarmlandBlock(
            EVBlocks.MARSH_SOIL.get(), VariantFarmlandBlock.NO_HARVEST_LIMIT, 1.0F, 1.0F, false, true, EVBlocks.MARSH_SOIL, props),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.6F).randomTicks().sound(SoundType.GRAVEL));
    /** 腐殖土 */
    DeferredBlock<Block> HUMUS_SOIL = BLOCKS.registerBlock("humus_soil", props -> new VariantSoilBlock(EVBlocks.HUMUS_SOIL_FARMLAND, props),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(1.5F, 6.0F).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());
    /** 腐殖土耕地：产量 +150%，生长速度 +100% */
    DeferredBlock<Block> HUMUS_SOIL_FARMLAND = BLOCKS.registerBlock("humus_soil_farmland", props -> new VariantFarmlandBlock(
            EVBlocks.HUMUS_SOIL.get(), VariantFarmlandBlock.NO_HARVEST_LIMIT, 2.5F, 2.0F, false, false, EVBlocks.HUMUS_SOIL, props),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.6F).randomTicks().sound(SoundType.GRAVEL));
    /** 灌淤土 */
    DeferredBlock<Block> IRRIGATION_SILTED_SOIL = BLOCKS.registerBlock("irrigation_silted_soil", props -> new VariantSoilBlock(EVBlocks.IRRIGATION_SILTED_SOIL_FARMLAND, props),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(1.5F, 6.0F).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());
    /** 灌淤土耕地：产量 +50%，生长速度 +50% */
    DeferredBlock<Block> IRRIGATION_SILTED_SOIL_FARMLAND = BLOCKS.registerBlock("irrigation_silted_soil_farmland", props -> new VariantFarmlandBlock(
            EVBlocks.IRRIGATION_SILTED_SOIL.get(), VariantFarmlandBlock.NO_HARVEST_LIMIT, 1.5F, 1.5F, false, false, EVBlocks.IRRIGATION_SILTED_SOIL, props),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.6F).randomTicks().sound(SoundType.GRAVEL));
    /** 塿土 */
    DeferredBlock<Block> LOU_SOIL = BLOCKS.registerBlock("lou_soil", props -> new VariantSoilBlock(EVBlocks.LOU_SOIL_FARMLAND, props),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(1.5F, 6.0F).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());
    /** 塿土耕地：每次收获产量 +5%（最多 +300%），生长速度 +100%，不退化 */
    DeferredBlock<Block> LOU_SOIL_FARMLAND = BLOCKS.registerBlock("lou_soil_farmland", props -> new LouSoilFarmlandBlock(EVBlocks.LOU_SOIL.get(), props),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.6F).randomTicks().sound(SoundType.GRAVEL));
    /** 施肥后的原版耕地 */
    DeferredBlock<Block> FERTILIZED_FARMLAND = BLOCKS.registerBlock("fertilized_farmland", FertilizedFarmlandBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.6F).randomTicks().sound(SoundType.GRAVEL));

    // ==================== 发电机 ====================
    /** 水力发电机 */
    DeferredBlock<Block> HYDRO_GENERATOR = BLOCKS.registerBlock("hydro_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());
    /** 火力发电机 */
    DeferredBlock<Block> SOLID_FUEL_GENERATOR = BLOCKS.registerBlock("solid_fuel_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());
    /** 染料发电机 */
    DeferredBlock<Block> DYE_GENERATOR = BLOCKS.registerBlock("dye_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 蒸汽发电机 */
    DeferredBlock<Block> STEAM_GENERATOR = BLOCKS.registerBlock("steam_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 太阳能发电机 */
    DeferredBlock<Block> SOLAR_PANEL = BLOCKS.registerBlock("solar_panel", SolarPanelBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 大型太阳能发电机 */
    DeferredBlock<Block> LARGE_SOLAR_PANEL = BLOCKS.registerBlock("large_solar_panel", LargeSolarPanelBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 大型太阳能电池板两侧占位碰撞方块（无物品、无模型） */
    DeferredBlock<Block> LARGE_SOLAR_PANEL_EXTENSION = BLOCKS.registerBlock("large_solar_panel_extension", LargeSolarPanelExtensionBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL));
//    /** 星辉发电机 */
//    DeferredBlock<Block> STARLIGHT_GENERATOR = BLOCKS.registerBlock("starlight_generator", Block::new, () -> BlockBehaviour.Properties.of()
//            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
//    /** 风力发电机 */
//    DeferredBlock<Block> WIND_GENERATOR = BLOCKS.registerBlock("wind_generator", Block::new, () -> BlockBehaviour.Properties.of()
//            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 燃气发电机 */
    DeferredBlock<Block> GAS_GENERATOR = BLOCKS.registerBlock("gas_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 燃油发电机 */
    DeferredBlock<Block> LIQUID_FUEL_GENERATOR = BLOCKS.registerBlock("liquid_fuel_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 温差发电机 */
    DeferredBlock<Block> THERMOELECTRIC_GENERATOR = BLOCKS.registerBlock("thermoelectric_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 压电发电机 */
    DeferredBlock<Block> PIEZOELECTRIC_GENERATOR = BLOCKS.registerBlock("piezoelectric_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 雷暴发电机 */
    DeferredBlock<Block> LIGHTNING_GENERATOR = BLOCKS.registerBlock("lightning_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 生物质发电机 */
    DeferredBlock<Block> BIOMASS_GENERATOR = BLOCKS.registerBlock("biomass_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 振动发电机 */
    DeferredBlock<Block> VIBRATION_GENERATOR = BLOCKS.registerBlock("vibration_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());

    // ==================== 管道 ====================
    /** 能量管道（钢） */
    DeferredBlock<EnergyPipeBlock> STEEL_ENERGY_PIPE = BLOCKS.registerBlock("steel_energy_pipe",
            props -> new EnergyPipeBlock(props, () -> EVServerConfig.pipeCapacity("steel", "energy_pipe"), () -> EVServerConfig.pipeTransferRate("steel", "energy_pipe")), EVBlocks::pipeProperties);
    /** 能量管道（不锈钢） */
    DeferredBlock<EnergyPipeBlock> STAINLESS_STEEL_ENERGY_PIPE = BLOCKS.registerBlock("stainless_steel_energy_pipe",
            props -> new EnergyPipeBlock(props, () -> EVServerConfig.pipeCapacity("stainless_steel", "energy_pipe"), () -> EVServerConfig.pipeTransferRate("stainless_steel", "energy_pipe")), EVBlocks::pipeProperties);
    /** 能量管道（钛合金） */
    DeferredBlock<EnergyPipeBlock> TITANIUM_GRADE_ENERGY_PIPE = BLOCKS.registerBlock("titanium_grade_energy_pipe",
            props -> new EnergyPipeBlock(props, () -> EVServerConfig.pipeCapacity("titanium_grade", "energy_pipe"), () -> EVServerConfig.pipeTransferRate("titanium_grade", "energy_pipe")), EVBlocks::pipeProperties);
    /** 能量管道（钕） */
    DeferredBlock<EnergyPipeBlock> NEODYMIUM_ENERGY_PIPE = BLOCKS.registerBlock("neodymium_energy_pipe",
            props -> new EnergyPipeBlock(props, () -> EVServerConfig.pipeCapacity("neodymium", "energy_pipe"), () -> EVServerConfig.pipeTransferRate("neodymium", "energy_pipe")), EVBlocks::pipeProperties);
    /** 物品管道（铜） */
    DeferredBlock<ItemPipeBlock> STEEL_ITEM_PIPE = BLOCKS.registerBlock("steel_item_pipe",
            props -> new ItemPipeBlock(props, () -> EVServerConfig.pipeCapacity("steel", "item_pipe"), () -> EVServerConfig.pipeTransferRate("steel", "item_pipe")), EVBlocks::pipeProperties);
    /** 物品管道（不锈钢） */
    DeferredBlock<ItemPipeBlock> STAINLESS_STEEL_ITEM_PIPE = BLOCKS.registerBlock("stainless_steel_item_pipe",
            props -> new ItemPipeBlock(props, () -> EVServerConfig.pipeCapacity("stainless_steel", "item_pipe"), () -> EVServerConfig.pipeTransferRate("stainless_steel", "item_pipe")), EVBlocks::pipeProperties);
    /** 物品管道（钛合金） */
    DeferredBlock<ItemPipeBlock> TITANIUM_GRADE_ITEM_PIPE = BLOCKS.registerBlock("titanium_grade_item_pipe",
            props -> new ItemPipeBlock(props, () -> EVServerConfig.pipeCapacity("titanium_grade", "item_pipe"), () -> EVServerConfig.pipeTransferRate("titanium_grade", "item_pipe")), EVBlocks::pipeProperties);
    /** 物品管道（钕） */
    DeferredBlock<ItemPipeBlock> NEODYMIUM_ITEM_PIPE = BLOCKS.registerBlock("neodymium_item_pipe",
            props -> new ItemPipeBlock(props, () -> EVServerConfig.pipeCapacity("neodymium", "item_pipe"), () -> EVServerConfig.pipeTransferRate("neodymium", "item_pipe")), EVBlocks::pipeProperties);
    /** 流体管道（铜） */
    DeferredBlock<FluidPipeBlock> STEEL_FLUID_PIPE = BLOCKS.registerBlock("steel_fluid_pipe",
            props -> new FluidPipeBlock(props, () -> EVServerConfig.pipeCapacity("steel", "fluid_pipe"), () -> EVServerConfig.pipeTransferRate("steel", "fluid_pipe")), EVBlocks::pipeProperties);
    /** 流体管道（不锈钢） */
    DeferredBlock<FluidPipeBlock> STAINLESS_STEEL_FLUID_PIPE = BLOCKS.registerBlock("stainless_steel_fluid_pipe",
            props -> new FluidPipeBlock(props, () -> EVServerConfig.pipeCapacity("stainless_steel", "fluid_pipe"), () -> EVServerConfig.pipeTransferRate("stainless_steel", "fluid_pipe")), EVBlocks::pipeProperties);
    /** 流体管道（钛合金） */
    DeferredBlock<FluidPipeBlock> TITANIUM_GRADE_FLUID_PIPE = BLOCKS.registerBlock("titanium_grade_fluid_pipe",
            props -> new FluidPipeBlock(props, () -> EVServerConfig.pipeCapacity("titanium_grade", "fluid_pipe"), () -> EVServerConfig.pipeTransferRate("titanium_grade", "fluid_pipe")), EVBlocks::pipeProperties);
    /** 流体管道（钕） */
    DeferredBlock<FluidPipeBlock> NEODYMIUM_FLUID_PIPE = BLOCKS.registerBlock("neodymium_fluid_pipe",
            props -> new FluidPipeBlock(props, () -> EVServerConfig.pipeCapacity("neodymium", "fluid_pipe"), () -> EVServerConfig.pipeTransferRate("neodymium", "fluid_pipe")), EVBlocks::pipeProperties);
    /** 气体管道（钢） */
    DeferredBlock<GasPipeBlock> STEEL_GAS_PIPE = BLOCKS.registerBlock("steel_gas_pipe",
            props -> new GasPipeBlock(props, () -> EVServerConfig.pipeCapacity("steel", "gas_pipe"), () -> EVServerConfig.pipeTransferRate("steel", "gas_pipe")), EVBlocks::pipeProperties);
    /** 气体管道（不锈钢） */
    DeferredBlock<GasPipeBlock> STAINLESS_STEEL_GAS_PIPE = BLOCKS.registerBlock("stainless_steel_gas_pipe",
            props -> new GasPipeBlock(props, () -> EVServerConfig.pipeCapacity("stainless_steel", "gas_pipe"), () -> EVServerConfig.pipeTransferRate("stainless_steel", "gas_pipe")), EVBlocks::pipeProperties);
    /** 气体管道（钛合金） */
    DeferredBlock<GasPipeBlock> TITANIUM_GRADE_GAS_PIPE = BLOCKS.registerBlock("titanium_grade_gas_pipe",
            props -> new GasPipeBlock(props, () -> EVServerConfig.pipeCapacity("titanium_grade", "gas_pipe"), () -> EVServerConfig.pipeTransferRate("titanium_grade", "gas_pipe")), EVBlocks::pipeProperties);
    /** 气体管道（钕） */
    DeferredBlock<GasPipeBlock> NEODYMIUM_GAS_PIPE = BLOCKS.registerBlock("neodymium_gas_pipe",
            props -> new GasPipeBlock(props, () -> EVServerConfig.pipeCapacity("neodymium", "gas_pipe"), () -> EVServerConfig.pipeTransferRate("neodymium", "gas_pipe")), EVBlocks::pipeProperties);

    // ==================== 机器 ====================
    /** 物质合金炉 */
    DeferredBlock<MaterialAlloyForgeBlock> MATERIAL_ALLOY_FORGE = BLOCKS.registerBlock("material_alloy_forge", MaterialAlloyForgeBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 物质压制机 */
    DeferredBlock<Block> MATERIAL_PRESS = BLOCKS.registerBlock("material_press", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 物质冷冻机 */
    DeferredBlock<Block> MATERIAL_FREEZER = BLOCKS.registerBlock("material_freezer", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 物质混合机 */
    DeferredBlock<Block> MATERIAL_MIXER = BLOCKS.registerBlock("material_mixer", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 物质提取机 */
    DeferredBlock<Block> MATERIAL_EXTRACTOR = BLOCKS.registerBlock("material_extractor", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 物质分解机 */
    DeferredBlock<Block> MATERIAL_DECOMPOSER = BLOCKS.registerBlock("material_decomposer", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 物质溶解机 */
    DeferredBlock<Block> MATERIAL_DISSOLVER = BLOCKS.registerBlock("material_dissolver", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 物质过滤机 */
    DeferredBlock<Block> MATERIAL_FILTER = BLOCKS.registerBlock("material_filter", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 物质筛分机 */
    DeferredBlock<Block> MATERIAL_SCREENER = BLOCKS.registerBlock("material_screener", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 物质电解机 */
    DeferredBlock<Block> MATERIAL_ELECTROLYZER = BLOCKS.registerBlock("material_electrolyzer", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 物质灌注机 */
    DeferredBlock<Block> MATERIAL_INFUSER = BLOCKS.registerBlock("material_infuser", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 物质加热机 */
    DeferredBlock<Block> MATERIAL_HEATER = BLOCKS.registerBlock("material_heater", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 分子裂变炉 */
    DeferredBlock<Block> MOLECULAR_FISSION_FURNACE = BLOCKS.registerBlock("molecular_fission_furnace", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 熔融炉 */
    DeferredBlock<Block> MELTING_FURNACE = BLOCKS.registerBlock("melting_furnace", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 熵变仓 */
    DeferredBlock<Block> ENTROPY_CHAMBER = BLOCKS.registerBlock("entropy_chamber", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 气体灌注机 */
    DeferredBlock<Block> GAS_INFUSER = BLOCKS.registerBlock("gas_infuser", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 流体混合机 */
    DeferredBlock<Block> FLUID_MIXER = BLOCKS.registerBlock("fluid_mixer", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 空气压缩机 */
    DeferredBlock<Block> AIR_COMPRESSOR = BLOCKS.registerBlock("air_compressor", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 流体电解机 */
    DeferredBlock<Block> FLUID_HEATER = BLOCKS.registerBlock("fluid_heater", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 光合舱 */
    DeferredBlock<Block> PHOTOSYNTH_POD = BLOCKS.registerBlock("photosynth_pod", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 储液罐 */
    DeferredBlock<Block> FLUID_TANK = BLOCKS.registerBlock("fluid_tank", FluidTankBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 创造储液罐 */
    DeferredBlock<Block> CREATIVE_FLUID_TANK = BLOCKS.registerBlock("creative_fluid_tank", CreativeFluidTankBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 储气罐 */
    DeferredBlock<Block> GAS_TANK = BLOCKS.registerBlock("gas_tank", GasTankBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 创造储气罐 */
    DeferredBlock<Block> CREATIVE_GAS_TANK = BLOCKS.registerBlock("creative_gas_tank", CreativeGasTankBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 储能舱 */
    DeferredBlock<Block> ENERGY_CELL = BLOCKS.registerBlock("energy_cell", EnergyCellBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 创造储能舱 */
    DeferredBlock<Block> CREATIVE_ENERGY_CELL = BLOCKS.registerBlock("creative_energy_cell", CreativeEnergyCellBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 氢氧合成器 */
    DeferredBlock<Block> OXYHYDROGEN_SYNTHESIZER = BLOCKS.registerBlock("oxyhydrogen_synthesizer", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());

    // ==================== 化工塔 ====================
    /** 流体分馏塔 */
    DeferredBlock<Block> FLUID_FRACTIONATION_TOWER = BLOCKS.registerBlock("fluid_fractionation_tower", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 石油分馏塔 */
    DeferredBlock<Block> PETROLEUM_FRACTIONATION_TOWER = BLOCKS.registerBlock("petroleum_fractionation_tower", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 精馏塔 */
    DeferredBlock<Block> RECTIFICATION_TOWER = BLOCKS.registerBlock("rectification_tower", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 溶解炉 */
    DeferredBlock<Block> DISSOLUTION_FURNACE = BLOCKS.registerBlock("dissolution_furnace", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 辐照塔 */
    DeferredBlock<Block> IRRADIATION_TOWER = BLOCKS.registerBlock("irradiation_tower", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 冷却塔 */
    DeferredBlock<Block> COOLING_TOWER = BLOCKS.registerBlock("cooling_tower", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 回转炉 */
    DeferredBlock<Block> ROTARY_FURNACE = BLOCKS.registerBlock("rotary_furnace", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 裂解塔 */
    DeferredBlock<Block> CRACKING_TOWER = BLOCKS.registerBlock("cracking_tower", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 氡发生器 */
    DeferredBlock<Block> RADON_PRODUCER = BLOCKS.registerBlock("radon_producer", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 粒子加速器 */
    DeferredBlock<Block> PARTICLE_ACCELERATOR = BLOCKS.registerBlock("particle_accelerator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 质子加速器 */
    DeferredBlock<Block> PROTON_ACCELERATOR = BLOCKS.registerBlock("proton_accelerator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 中子捕获塔 */
    DeferredBlock<Block> NEUTRON_CAPTURE_TOWER = BLOCKS.registerBlock("neutron_capture_tower", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 中子辐照塔 */
    DeferredBlock<Block> NEUTRON_IRRADIATION_TOWER = BLOCKS.registerBlock("neutron_irradiation_tower", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 同位素分离塔 */
    DeferredBlock<Block> ISOTOPE_SEPARATION_TOWER = BLOCKS.registerBlock("isotope_separation_tower", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 靶材真空熔炼炉 */
    DeferredBlock<Block> TARGET_VACUUM_FURNACE = BLOCKS.registerBlock("target_vacuum_furnace", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 气体分馏塔 */
    DeferredBlock<Block> GAS_FRACTIONATION_TOWER = BLOCKS.registerBlock("gas_fractionation_tower", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 高压反应釜 */
    DeferredBlock<Block> HIGH_PRESSURE_REACTOR = BLOCKS.registerBlock("high_pressure_reactor", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 离心机 */
    DeferredBlock<Block> CENTRIFUGE_MACHINE = BLOCKS.registerBlock("centrifuge_machine", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 储液塔 */
    DeferredBlock<Block> FLUID_SILO = BLOCKS.registerBlock("fluid_silo", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 储气塔 */
    DeferredBlock<Block> GAS_SILO = BLOCKS.registerBlock("gas_silo", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 储能塔 */
    DeferredBlock<Block> ENERGY_BANK = BLOCKS.registerBlock("energy_bank", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());

    // ==================== 多方块发电机 ====================
    /** 裂变发电机 */
    DeferredBlock<Block> FISSION_GENERATOR = BLOCKS.registerBlock("fission_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 聚变发电机 */
    DeferredBlock<Block> FUSION_GENERATOR = BLOCKS.registerBlock("fusion_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 衰变发电机 */
    DeferredBlock<Block> DECAY_GENERATOR = BLOCKS.registerBlock("decay_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 超临界发电机 */
    DeferredBlock<Block> SUPERCRITICAL_GENERATOR = BLOCKS.registerBlock("supercritical_generator", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 熔盐塔发电站 */
    DeferredBlock<Block> MOLTEN_SALT_POWER_STATION = BLOCKS.registerBlock("molten_salt_power_station", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());

    // ==================== 机器外壳与接口 ====================
    /** 钢制外壳 */
    DeferredBlock<Block> STEEL_CASING = BLOCKS.registerBlock("steel_casing", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 复合铅玻璃 */
    DeferredBlock<Block> COMPOSITE_LEAD_GLASS = BLOCKS.registerBlock("composite_lead_glass", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(5.0F, 6.0F).sound(SoundType.GLASS).requiresCorrectToolForDrops());
    /** 物品接口 */
    DeferredBlock<Block> ITEM_PORT = BLOCKS.registerBlock("item_port", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 流体接口 */
    DeferredBlock<Block> FLUID_PORT = BLOCKS.registerBlock("fluid_port", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 气体接口 */
    DeferredBlock<Block> GAS_PORT = BLOCKS.registerBlock("gas_port", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 能量接口 */
    DeferredBlock<Block> ENERGY_PORT = BLOCKS.registerBlock("energy_port", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 机器核心 */
    DeferredBlock<Block> MACHINE_CORE = BLOCKS.registerBlock("machine_core", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(6.0F, 10.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 钨合金外壳 */
    DeferredBlock<Block> TUNGSTEN_ALLOY_CASING = BLOCKS.registerBlock("tungsten_alloy_casing", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(8.0F, 12.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 强化物品接口 */
    DeferredBlock<Block> REINFORCED_ITEM_PORT = BLOCKS.registerBlock("reinforced_item_port", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(6.0F, 9.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 强化流体接口 */
    DeferredBlock<Block> REINFORCED_FLUID_PORT = BLOCKS.registerBlock("reinforced_fluid_port", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(6.0F, 9.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 强化气体接口 */
    DeferredBlock<Block> REINFORCED_GAS_PORT = BLOCKS.registerBlock("reinforced_gas_port", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(6.0F, 9.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** 强化能量接口 */
    DeferredBlock<Block> REINFORCED_ENERGY_PORT = BLOCKS.registerBlock("reinforced_energy_port", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(6.0F, 9.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());

    private static BlockBehaviour.Properties pipeProperties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.2F, 6.0F).sound(SoundType.STONE).noOcclusion();
    }

    static void register(IEventBus eventBus){
        BLOCKS.register(eventBus);
    }
}
