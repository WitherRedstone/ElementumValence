package com.chinaex123.elementum_valence.common.init;

import com.chinaex123.elementum_core.util.CustomRarity;
import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.block.FertilizerType;
import com.chinaex123.elementum_valence.common.item.FertilizerItem;
import com.chinaex123.elementum_valence.common.config.EVServerConfig;
import com.chinaex123.elementum_valence.common.item.BatteryItem;
import com.chinaex123.elementum_valence.common.item.EnergyCellItem;
import com.chinaex123.elementum_valence.common.item.PipeBlockItem;
import com.chinaex123.elementum_valence.common.item.VariantSoilItem;
import com.chinaex123.elementum_valence.common.item.WrenchItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface EVItems {
    DeferredRegister.Items ITEMS = DeferredRegister.createItems(ElementumValence.MODID);
    // ==================== 变种土 ====================
    /** 泥炭土 */
    DeferredItem<BlockItem> PEAT_SOIL = ITEMS.registerItem("peat_soil", props -> new BlockItem(EVBlocks.PEAT_SOIL.get(), props), Item.Properties::new);
    /** 黑土 */
    DeferredItem<BlockItem> BLACK_SOIL = ITEMS.registerItem("black_soil", props -> new VariantSoilItem(EVBlocks.BLACK_SOIL.get(), props), Item.Properties::new);
    /** 黑土耕地 */
    DeferredItem<BlockItem> BLACK_SOIL_FARMLAND = ITEMS.registerItem("black_soil_farmland", props -> new BlockItem(EVBlocks.BLACK_SOIL_FARMLAND.get(), props), Item.Properties::new);
    /** 砂姜黑土 */
    DeferredItem<BlockItem> SHAJIANG_BLACK_SOIL = ITEMS.registerItem("shajiang_black_soil", props -> new VariantSoilItem(EVBlocks.SHAJIANG_BLACK_SOIL.get(), props), Item.Properties::new);
    /** 砂姜黑土耕地 */
    DeferredItem<BlockItem> SHAJIANG_BLACK_SOIL_FARMLAND = ITEMS.registerItem("shajiang_black_soil_farmland", props -> new BlockItem(EVBlocks.SHAJIANG_BLACK_SOIL_FARMLAND.get(), props), Item.Properties::new);
    /** 沼泽土 */
    DeferredItem<BlockItem> MARSH_SOIL = ITEMS.registerItem("marsh_soil", props -> new VariantSoilItem(EVBlocks.MARSH_SOIL.get(), props), Item.Properties::new);
    /** 沼泽土耕地 */
    DeferredItem<BlockItem> MARSH_SOIL_FARMLAND = ITEMS.registerItem("marsh_soil_farmland", props -> new BlockItem(EVBlocks.MARSH_SOIL_FARMLAND.get(), props), Item.Properties::new);
    /** 腐殖土 */
    DeferredItem<BlockItem> HUMUS_SOIL = ITEMS.registerItem("humus_soil", props -> new VariantSoilItem(EVBlocks.HUMUS_SOIL.get(), props), Item.Properties::new);
    /** 腐殖土耕地 */
    DeferredItem<BlockItem> HUMUS_SOIL_FARMLAND = ITEMS.registerItem("humus_soil_farmland", props -> new BlockItem(EVBlocks.HUMUS_SOIL_FARMLAND.get(), props), Item.Properties::new);
    /** 灌淤土 */
    DeferredItem<BlockItem> IRRIGATION_SILTED_SOIL = ITEMS.registerItem("irrigation_silted_soil", props -> new VariantSoilItem(EVBlocks.IRRIGATION_SILTED_SOIL.get(), props), Item.Properties::new);
    /** 灌淤土耕地 */
    DeferredItem<BlockItem> IRRIGATION_SILTED_SOIL_FARMLAND = ITEMS.registerItem("irrigation_silted_soil_farmland", props -> new BlockItem(EVBlocks.IRRIGATION_SILTED_SOIL_FARMLAND.get(), props), Item.Properties::new);
    /** 塿土 */
    DeferredItem<BlockItem> LOU_SOIL = ITEMS.registerItem("lou_soil", props -> new VariantSoilItem(EVBlocks.LOU_SOIL.get(), props), Item.Properties::new);
    /** 塿土耕地 */
    DeferredItem<BlockItem> LOU_SOIL_FARMLAND = ITEMS.registerItem("lou_soil_farmland", props -> new BlockItem(EVBlocks.LOU_SOIL_FARMLAND.get(), props), Item.Properties::new);
    /** 施肥后的原版耕地 */
    DeferredItem<BlockItem> FERTILIZED_FARMLAND = ITEMS.registerItem("fertilized_farmland", props -> new BlockItem(EVBlocks.FERTILIZED_FARMLAND.get(), props), Item.Properties::new);

    // ==================== 机器 ====================
    /** 钢制外壳 */
    DeferredItem<BlockItem> STEEL_CASING = ITEMS.registerItem("steel_casing", props -> new BlockItem(EVBlocks.STEEL_CASING.get(), props), Item.Properties::new);
    /** 复合铅玻璃 */
    DeferredItem<BlockItem> COMPOSITE_LEAD_GLASS = ITEMS.registerItem("composite_lead_glass", props -> new BlockItem(EVBlocks.COMPOSITE_LEAD_GLASS.get(), props), Item.Properties::new);
    /** 物品接口 */
    DeferredItem<BlockItem> ITEM_PORT = ITEMS.registerItem("item_port", props -> new BlockItem(EVBlocks.ITEM_PORT.get(), props), Item.Properties::new);
    /** 流体接口 */
    DeferredItem<BlockItem> FLUID_PORT = ITEMS.registerItem("fluid_port", props -> new BlockItem(EVBlocks.FLUID_PORT.get(), props), Item.Properties::new);
    /** 气体接口 */
    DeferredItem<BlockItem> GAS_PORT = ITEMS.registerItem("gas_port", props -> new BlockItem(EVBlocks.GAS_PORT.get(), props), Item.Properties::new);
    /** 能量接口 */
    DeferredItem<BlockItem> ENERGY_PORT = ITEMS.registerItem("energy_port", props -> new BlockItem(EVBlocks.ENERGY_PORT.get(), props), Item.Properties::new);
    /** 机器核心 */
    DeferredItem<BlockItem> MACHINE_CORE = ITEMS.registerItem("machine_core", props -> new BlockItem(EVBlocks.MACHINE_CORE.get(), props), Item.Properties::new);
    /** 钨合金外壳 */
    DeferredItem<BlockItem> TUNGSTEN_ALLOY_CASING = ITEMS.registerItem("tungsten_alloy_casing", props -> new BlockItem(EVBlocks.TUNGSTEN_ALLOY_CASING.get(), props), Item.Properties::new);
    /** 强化物品接口 */
    DeferredItem<BlockItem> REINFORCED_ITEM_PORT = ITEMS.registerItem("reinforced_item_port", props -> new BlockItem(EVBlocks.REINFORCED_ITEM_PORT.get(), props), Item.Properties::new);
    /** 强化流体接口 */
    DeferredItem<BlockItem> REINFORCED_FLUID_PORT = ITEMS.registerItem("reinforced_fluid_port", props -> new BlockItem(EVBlocks.REINFORCED_FLUID_PORT.get(), props), Item.Properties::new);
    /** 强化气体接口 */
    DeferredItem<BlockItem> REINFORCED_GAS_PORT = ITEMS.registerItem("reinforced_gas_port", props -> new BlockItem(EVBlocks.REINFORCED_GAS_PORT.get(), props), Item.Properties::new);
    /** 强化能量接口 */
    DeferredItem<BlockItem> REINFORCED_ENERGY_PORT = ITEMS.registerItem("reinforced_energy_port", props -> new BlockItem(EVBlocks.REINFORCED_ENERGY_PORT.get(), props), Item.Properties::new);

    // ==================== 单机器发电机 ====================
    /** 水力发电机 */
    DeferredItem<BlockItem> HYDRO_GENERATOR = ITEMS.registerItem("hydro_generator", props -> new BlockItem(EVBlocks.HYDRO_GENERATOR.get(), props), Item.Properties::new);
    /** 火力发电机 */
    DeferredItem<BlockItem> SOLID_FUEL_GENERATOR = ITEMS.registerItem("solid_fuel_generator", props -> new BlockItem(EVBlocks.SOLID_FUEL_GENERATOR.get(), props), Item.Properties::new);
    /** 染料发电机 */
    DeferredItem<BlockItem> DYE_GENERATOR = ITEMS.registerItem("dye_generator", props -> new BlockItem(EVBlocks.DYE_GENERATOR.get(), props), Item.Properties::new);
    /** 蒸汽发电机 */
    DeferredItem<BlockItem> STEAM_GENERATOR = ITEMS.registerItem("steam_generator", props -> new BlockItem(EVBlocks.STEAM_GENERATOR.get(), props), Item.Properties::new);
    /** 太阳能发电机 */
    DeferredItem<BlockItem> SOLAR_PANEL = ITEMS.registerItem("solar_panel", props -> new BlockItem(EVBlocks.SOLAR_PANEL.get(), props), Item.Properties::new);
    /** 大型太阳能发电机 */
    DeferredItem<BlockItem> LARGE_SOLAR_PANEL = ITEMS.registerItem("large_solar_panel", props -> new BlockItem(EVBlocks.LARGE_SOLAR_PANEL.get(), props), Item.Properties::new);
    /** 星辉发电机 */
    DeferredItem<BlockItem> STARLIGHT_GENERATOR = ITEMS.registerItem("starlight_generator", props -> new BlockItem(EVBlocks.STARLIGHT_GENERATOR.get(), props), Item.Properties::new);
    /** 风力发电机 */
    DeferredItem<BlockItem> WIND_GENERATOR = ITEMS.registerItem("wind_generator", props -> new BlockItem(EVBlocks.WIND_GENERATOR.get(), props), Item.Properties::new);
    /** 燃气发电机 */
    DeferredItem<BlockItem> GAS_GENERATOR = ITEMS.registerItem("gas_generator", props -> new BlockItem(EVBlocks.GAS_GENERATOR.get(), props), Item.Properties::new);
    /** 燃油发电机 */
    DeferredItem<BlockItem> LIQUID_FUEL_GENERATOR = ITEMS.registerItem("liquid_fuel_generator", props -> new BlockItem(EVBlocks.LIQUID_FUEL_GENERATOR.get(), props), Item.Properties::new);
    /** 温差发电机 */
    DeferredItem<BlockItem> THERMOELECTRIC_GENERATOR = ITEMS.registerItem("thermoelectric_generator", props -> new BlockItem(EVBlocks.THERMOELECTRIC_GENERATOR.get(), props), Item.Properties::new);
    /** 压电发电机 */
    DeferredItem<BlockItem> PIEZOELECTRIC_GENERATOR = ITEMS.registerItem("piezoelectric_generator", props -> new BlockItem(EVBlocks.PIEZOELECTRIC_GENERATOR.get(), props), Item.Properties::new);
    /** 雷暴发电机 */
    DeferredItem<BlockItem> LIGHTNING_GENERATOR = ITEMS.registerItem("lightning_generator", props -> new BlockItem(EVBlocks.LIGHTNING_GENERATOR.get(), props), Item.Properties::new);
    /** 生物质发电机 */
    DeferredItem<BlockItem> BIOMASS_GENERATOR = ITEMS.registerItem("biomass_generator", props -> new BlockItem(EVBlocks.BIOMASS_GENERATOR.get(), props), Item.Properties::new);
    /** 振动发电机 */
    DeferredItem<BlockItem> VIBRATION_GENERATOR = ITEMS.registerItem("vibration_generator", props -> new BlockItem(EVBlocks.VIBRATION_GENERATOR.get(), props), Item.Properties::new);

    // ==================== 单机器 ====================
    /** 物质合金炉 */
    DeferredItem<BlockItem> MATERIAL_ALLOY_FORGE = ITEMS.registerItem("material_alloy_forge", props -> new BlockItem(EVBlocks.MATERIAL_ALLOY_FORGE.get(), props), Item.Properties::new);
    /** 物质压制机 */
    DeferredItem<BlockItem> MATERIAL_PRESS = ITEMS.registerItem("material_press", props -> new BlockItem(EVBlocks.MATERIAL_PRESS.get(), props), Item.Properties::new);
    /** 物质冷冻机 */
    DeferredItem<BlockItem> MATERIAL_FREEZER = ITEMS.registerItem("material_freezer", props -> new BlockItem(EVBlocks.MATERIAL_FREEZER.get(), props), Item.Properties::new);
    /** 物质混合机 */
    DeferredItem<BlockItem> MATERIAL_MIXER = ITEMS.registerItem("material_mixer", props -> new BlockItem(EVBlocks.MATERIAL_MIXER.get(), props), Item.Properties::new);
    /** 物质提取机 */
    DeferredItem<BlockItem> MATERIAL_EXTRACTOR = ITEMS.registerItem("material_extractor", props -> new BlockItem(EVBlocks.MATERIAL_EXTRACTOR.get(), props), Item.Properties::new);
    /** 物质分解机 */
    DeferredItem<BlockItem> MATERIAL_DECOMPOSER = ITEMS.registerItem("material_decomposer", props -> new BlockItem(EVBlocks.MATERIAL_DECOMPOSER.get(), props), Item.Properties::new);
    /** 物质溶解机 */
    DeferredItem<BlockItem> MATERIAL_DISSOLVER = ITEMS.registerItem("material_dissolver", props -> new BlockItem(EVBlocks.MATERIAL_DISSOLVER.get(), props), Item.Properties::new);
    /** 物质过滤机 */
    DeferredItem<BlockItem> MATERIAL_FILTER = ITEMS.registerItem("material_filter", props -> new BlockItem(EVBlocks.MATERIAL_FILTER.get(), props), Item.Properties::new);
    /** 物质筛分机 */
    DeferredItem<BlockItem> MATERIAL_SCREENER = ITEMS.registerItem("material_screener", props -> new BlockItem(EVBlocks.MATERIAL_SCREENER.get(), props), Item.Properties::new);
    /** 物质电解机 */
    DeferredItem<BlockItem> MATERIAL_ELECTROLYZER = ITEMS.registerItem("material_electrolyzer", props -> new BlockItem(EVBlocks.MATERIAL_ELECTROLYZER.get(), props), Item.Properties::new);
    /** 物质灌注机 */
    DeferredItem<BlockItem> MATERIAL_INFUSER = ITEMS.registerItem("material_infuser", props -> new BlockItem(EVBlocks.MATERIAL_INFUSER.get(), props), Item.Properties::new);
    /** 物质加热机 */
    DeferredItem<BlockItem> MATERIAL_HEATER = ITEMS.registerItem("material_heater", props -> new BlockItem(EVBlocks.MATERIAL_HEATER.get(), props), Item.Properties::new);
    /** 分子裂变炉 */
    DeferredItem<BlockItem> MOLECULAR_FISSION_FURNACE = ITEMS.registerItem("molecular_fission_furnace", props -> new BlockItem(EVBlocks.MOLECULAR_FISSION_FURNACE.get(), props), Item.Properties::new);
    /** 熔融炉 */
    DeferredItem<BlockItem> MELTING_FURNACE = ITEMS.registerItem("melting_furnace", props -> new BlockItem(EVBlocks.MELTING_FURNACE.get(), props), Item.Properties::new);
    /** 熵变仓 */
    DeferredItem<BlockItem> ENTROPY_CHAMBER = ITEMS.registerItem("entropy_chamber", props -> new BlockItem(EVBlocks.ENTROPY_CHAMBER.get(), props), Item.Properties::new);
    /** 气体灌注机 */
    DeferredItem<BlockItem> GAS_INFUSER = ITEMS.registerItem("gas_infuser", props -> new BlockItem(EVBlocks.GAS_INFUSER.get(), props), Item.Properties::new);
    /** 流体混合机 */
    DeferredItem<BlockItem> FLUID_MIXER = ITEMS.registerItem("fluid_mixer", props -> new BlockItem(EVBlocks.FLUID_MIXER.get(), props), Item.Properties::new);
    /** 空气压缩机 */
    DeferredItem<BlockItem> AIR_COMPRESSOR = ITEMS.registerItem("air_compressor", props -> new BlockItem(EVBlocks.AIR_COMPRESSOR.get(), props), Item.Properties::new);
    /** 流体电解机 */
    DeferredItem<BlockItem> FLUID_HEATER = ITEMS.registerItem("fluid_heater", props -> new BlockItem(EVBlocks.FLUID_HEATER.get(), props), Item.Properties::new);
    /** 光合舱 */
    DeferredItem<BlockItem> PHOTOSYNTH_POD = ITEMS.registerItem("photosynth_pod", props -> new BlockItem(EVBlocks.PHOTOSYNTH_POD.get(), props), Item.Properties::new);
    /** 储液罐 */
    DeferredItem<BlockItem> FLUID_TANK = ITEMS.registerItem("fluid_tank", props -> new BlockItem(EVBlocks.FLUID_TANK.get(), props), Item.Properties::new);
    /** 创造储液罐 */
    DeferredItem<BlockItem> CREATIVE_FLUID_TANK = ITEMS.registerItem("creative_fluid_tank", props -> new BlockItem(EVBlocks.CREATIVE_FLUID_TANK.get(), props), Item.Properties::new);
    /** 储气罐 */
    DeferredItem<BlockItem> GAS_TANK = ITEMS.registerItem("gas_tank", props -> new BlockItem(EVBlocks.GAS_TANK.get(), props), Item.Properties::new);
    /** 创造储气罐 */
    DeferredItem<BlockItem> CREATIVE_GAS_TANK = ITEMS.registerItem("creative_gas_tank", props -> new BlockItem(EVBlocks.CREATIVE_GAS_TANK.get(), props), Item.Properties::new);
    /** 储能舱 */
    DeferredItem<BlockItem> ENERGY_CELL = ITEMS.registerItem("energy_cell", props -> new EnergyCellItem(EVBlocks.ENERGY_CELL.get(), props), Item.Properties::new);
    /** 创造储能舱 */
    DeferredItem<BlockItem> CREATIVE_ENERGY_CELL = ITEMS.registerItem("creative_energy_cell", props -> new EnergyCellItem(EVBlocks.CREATIVE_ENERGY_CELL.get(), props), Item.Properties::new);
    /** 氢氧合成器 */
    DeferredItem<BlockItem> OXYHYDROGEN_SYNTHESIZER = ITEMS.registerItem("oxyhydrogen_synthesizer", props -> new BlockItem(EVBlocks.OXYHYDROGEN_SYNTHESIZER.get(), props), Item.Properties::new);

    // ==================== 多方块机器 ====================
    /** 流体分馏塔 */
    DeferredItem<BlockItem> FLUID_FRACTIONATION_TOWER = ITEMS.registerItem("fluid_fractionation_tower", props -> new BlockItem(EVBlocks.FLUID_FRACTIONATION_TOWER.get(), props), Item.Properties::new);
    /** 石油分馏塔 */
    DeferredItem<BlockItem> PETROLEUM_FRACTIONATION_TOWER = ITEMS.registerItem("petroleum_fractionation_tower", props -> new BlockItem(EVBlocks.PETROLEUM_FRACTIONATION_TOWER.get(), props), Item.Properties::new);
    /** 精馏塔 */
    DeferredItem<BlockItem> RECTIFICATION_TOWER = ITEMS.registerItem("rectification_tower", props -> new BlockItem(EVBlocks.RECTIFICATION_TOWER.get(), props), Item.Properties::new);
    /** 溶解炉 */
    DeferredItem<BlockItem> DISSOLUTION_FURNACE = ITEMS.registerItem("dissolution_furnace", props -> new BlockItem(EVBlocks.DISSOLUTION_FURNACE.get(), props), Item.Properties::new);
    /** 辐照塔 */
    DeferredItem<BlockItem> IRRADIATION_TOWER = ITEMS.registerItem("irradiation_tower", props -> new BlockItem(EVBlocks.IRRADIATION_TOWER.get(), props), Item.Properties::new);
    /** 冷却塔 */
    DeferredItem<BlockItem> COOLING_TOWER = ITEMS.registerItem("cooling_tower", props -> new BlockItem(EVBlocks.COOLING_TOWER.get(), props), Item.Properties::new);
    /** 回转炉 */
    DeferredItem<BlockItem> ROTARY_FURNACE = ITEMS.registerItem("rotary_furnace", props -> new BlockItem(EVBlocks.ROTARY_FURNACE.get(), props), Item.Properties::new);
    /** 裂解塔 */
    DeferredItem<BlockItem> CRACKING_TOWER = ITEMS.registerItem("cracking_tower", props -> new BlockItem(EVBlocks.CRACKING_TOWER.get(), props), Item.Properties::new);
    /** 氡发生器 */
    DeferredItem<BlockItem> RADON_PRODUCER = ITEMS.registerItem("radon_producer", props -> new BlockItem(EVBlocks.RADON_PRODUCER.get(), props), Item.Properties::new);
    /** 粒子加速器 */
    DeferredItem<BlockItem> PARTICLE_ACCELERATOR = ITEMS.registerItem("particle_accelerator", props -> new BlockItem(EVBlocks.PARTICLE_ACCELERATOR.get(), props), Item.Properties::new);
    /** 质子加速器 */
    DeferredItem<BlockItem> PROTON_ACCELERATOR = ITEMS.registerItem("proton_accelerator", props -> new BlockItem(EVBlocks.PROTON_ACCELERATOR.get(), props), Item.Properties::new);
    /** 中子捕获塔 */
    DeferredItem<BlockItem> NEUTRON_CAPTURE_TOWER = ITEMS.registerItem("neutron_capture_tower", props -> new BlockItem(EVBlocks.NEUTRON_CAPTURE_TOWER.get(), props), Item.Properties::new);
    /** 中子辐照塔 */
    DeferredItem<BlockItem> NEUTRON_IRRADIATION_TOWER = ITEMS.registerItem("neutron_irradiation_tower", props -> new BlockItem(EVBlocks.NEUTRON_IRRADIATION_TOWER.get(), props), Item.Properties::new);
    /** 同位素分离塔 */
    DeferredItem<BlockItem> ISOTOPE_SEPARATION_TOWER = ITEMS.registerItem("isotope_separation_tower", props -> new BlockItem(EVBlocks.ISOTOPE_SEPARATION_TOWER.get(), props), Item.Properties::new);
    /** 靶材真空熔炼炉 */
    DeferredItem<BlockItem> TARGET_VACUUM_FURNACE = ITEMS.registerItem("target_vacuum_furnace", props -> new BlockItem(EVBlocks.TARGET_VACUUM_FURNACE.get(), props), Item.Properties::new);
    /** 气体分馏塔 */
    DeferredItem<BlockItem> GAS_FRACTIONATION_TOWER = ITEMS.registerItem("gas_fractionation_tower", props -> new BlockItem(EVBlocks.GAS_FRACTIONATION_TOWER.get(), props), Item.Properties::new);
    /** 高压反应釜 */
    DeferredItem<BlockItem> HIGH_PRESSURE_REACTOR = ITEMS.registerItem("high_pressure_reactor", props -> new BlockItem(EVBlocks.HIGH_PRESSURE_REACTOR.get(), props), Item.Properties::new);
    /** 离心机 */
    DeferredItem<BlockItem> CENTRIFUGE_MACHINE = ITEMS.registerItem("centrifuge_machine", props -> new BlockItem(EVBlocks.CENTRIFUGE_MACHINE.get(), props), Item.Properties::new);
    /** 储液塔 */
    DeferredItem<BlockItem> FLUID_SILO = ITEMS.registerItem("fluid_silo", props -> new BlockItem(EVBlocks.FLUID_SILO.get(), props), Item.Properties::new);
    /** 储气塔 */
    DeferredItem<BlockItem> GAS_SILO = ITEMS.registerItem("gas_silo", props -> new BlockItem(EVBlocks.GAS_SILO.get(), props), Item.Properties::new);
    /** 储能塔 */
    DeferredItem<BlockItem> ENERGY_BANK = ITEMS.registerItem("energy_bank", props -> new BlockItem(EVBlocks.ENERGY_BANK.get(), props), Item.Properties::new);

    // ==================== 多方块发电机 ====================
    /** 裂变发电机 */
    DeferredItem<BlockItem> FISSION_GENERATOR = ITEMS.registerItem("fission_generator", props -> new BlockItem(EVBlocks.FISSION_GENERATOR.get(), props), Item.Properties::new);
    /** 聚变发电机 */
    DeferredItem<BlockItem> FUSION_GENERATOR = ITEMS.registerItem("fusion_generator", props -> new BlockItem(EVBlocks.FUSION_GENERATOR.get(), props), Item.Properties::new);
    /** 衰变发电机 */
    DeferredItem<BlockItem> DECAY_GENERATOR = ITEMS.registerItem("decay_generator", props -> new BlockItem(EVBlocks.DECAY_GENERATOR.get(), props), Item.Properties::new);
    /** 超临界发电机 */
    DeferredItem<BlockItem> SUPERCRITICAL_GENERATOR = ITEMS.registerItem("supercritical_generator", props -> new BlockItem(EVBlocks.SUPERCRITICAL_GENERATOR.get(), props), Item.Properties::new);
    /** 熔盐塔发电站 */
    DeferredItem<BlockItem> MOLTEN_SALT_POWER_STATION = ITEMS.registerItem("molten_salt_power_station", props -> new BlockItem(EVBlocks.MOLTEN_SALT_POWER_STATION.get(), props), Item.Properties::new);

    // ==================== 化肥 ====================
    /** 氮肥 */
    DeferredItem<Item> NITROGEN_FERTILIZER = ITEMS.registerItem("nitrogen_fertilizer", props -> new FertilizerItem(FertilizerType.NITROGEN, props), () -> new Item.Properties().durability(8).rarity(Rarity.RARE));
    /** 磷肥 */
    DeferredItem<Item> PHOSPHORUS_FERTILIZER = ITEMS.registerItem("phosphorus_fertilizer", props -> new FertilizerItem(FertilizerType.PHOSPHORUS, props), () -> new Item.Properties().durability(8).rarity(Rarity.RARE));
    /** 钾肥 */
    DeferredItem<Item> POTASSIUM_FERTILIZER = ITEMS.registerItem("potassium_fertilizer", props -> new FertilizerItem(FertilizerType.POTASSIUM, props), () -> new Item.Properties().durability(8).rarity(Rarity.RARE));
    /** 复合肥 */
    DeferredItem<Item> COMPOUND_FERTILIZER = ITEMS.registerItem("compound_fertilizer", props -> new FertilizerItem(FertilizerType.COMPOUND, props), () -> new Item.Properties().durability(8).rarity(Rarity.RARE));

    // ==================== 模具 ====================
    /** 模具(锭) */
    DeferredItem<Item> MOLD_INGOT = ITEMS.registerItem("mold_ingot", Item::new, () -> new Item.Properties().durability(1).rarity(Rarity.RARE));
    /** 模具(粒) */
    DeferredItem<Item> MOLD_NUGGET = ITEMS.registerItem("mold_nugget", Item::new, () -> new Item.Properties().durability(1).rarity(Rarity.RARE));
    /** 模具(粉) */
    DeferredItem<Item> MOLD_DUST = ITEMS.registerItem("mold_dust", Item::new, () -> new Item.Properties().durability(1).rarity(Rarity.RARE));
    /** 模具(板) */
    DeferredItem<Item> MOLD_PLATE = ITEMS.registerItem("mold_plate", Item::new, () -> new Item.Properties().durability(1).rarity(Rarity.RARE));
    /** 模具(线) */
    DeferredItem<Item> MOLD_WIRE = ITEMS.registerItem("mold_wire", Item::new, () -> new Item.Properties().durability(1).rarity(Rarity.RARE));
    /** 模具(棍) */
    DeferredItem<Item> MOLD_ROD = ITEMS.registerItem("mold_rod", Item::new, () -> new Item.Properties().durability(1).rarity(Rarity.RARE));
    /** 模具(齿轮) */
    DeferredItem<Item> MOLD_GEAR = ITEMS.registerItem("mold_gear", Item::new, () -> new Item.Properties().durability(1).rarity(Rarity.RARE));
    /** 模具(空印刷电路板) */
    DeferredItem<Item> MOLD_PCB = ITEMS.registerItem("mold_pcb", Item::new, () -> new Item.Properties().durability(1).rarity(Rarity.RARE));
    /** 模具(空印刷高级电路板) */
    DeferredItem<Item> MOLD_ADVANCED_PCB = ITEMS.registerItem("mold_advanced_pcb", Item::new, () -> new Item.Properties().durability(1).rarity(Rarity.EPIC));
    /** 模具(解包) */
    DeferredItem<Item> MOLD_UNPACKING = ITEMS.registerItem("mold_unpacking", Item::new, () -> new Item.Properties().durability(1).rarity(Rarity.RARE));
    /** 模具(合成 2x2) */
    DeferredItem<Item> MOLD_PACKING_4 = ITEMS.registerItem("mold_packing_4", Item::new, () -> new Item.Properties().durability(1).rarity(Rarity.RARE));
    /** 模具(合成 3x3) */
    DeferredItem<Item> MOLD_PACKING_9 = ITEMS.registerItem("mold_packing_9", Item::new, () -> new Item.Properties().durability(1).rarity(Rarity.RARE));

    // ==================== 电子元件 ====================
    /** 中央处理器 */
    DeferredItem<Item> CPU = ITEMS.registerItem("cpu", Item::new, Item.Properties::new);
    /** 空印刷电路板 */
    DeferredItem<Item> BLANK_PCB = ITEMS.registerItem("blank_pcb", Item::new, Item.Properties::new);
    /** 绿色电路板 */
    DeferredItem<Item> PCB_GREEN = ITEMS.registerItem("pcb_green", Item::new, Item.Properties::new);
    /** 蓝色电路板 */
    DeferredItem<Item> PCB_BLUE = ITEMS.registerItem("pcb_blue", Item::new, Item.Properties::new);
    /** 红色电路板 */
    DeferredItem<Item> PCB_RED = ITEMS.registerItem("pcb_red", Item::new, Item.Properties::new);
    /** 空印刷高级电路板 */
    DeferredItem<Item> BLANK_ADVANCED_PCB = ITEMS.registerItem("blank_advanced_pcb", Item::new, Item.Properties::new);
    /** 高级绿色电路板 */
    DeferredItem<Item> PCB_ADVANCED_GREEN = ITEMS.registerItem("pcb_advanced_green", Item::new, Item.Properties::new);
    /** 高级蓝色电路板 */
    DeferredItem<Item> PCB_ADVANCED_BLUE = ITEMS.registerItem("pcb_advanced_blue", Item::new, Item.Properties::new);
    /** 高级红色电路板 */
    DeferredItem<Item> PCB_ADVANCED_RED = ITEMS.registerItem("pcb_advanced_red", Item::new, Item.Properties::new);

    // ==================== 升级模块 ====================
    /** 超频模块 I */
    DeferredItem<Item> MODULE_OVERCLOCK_1 = ITEMS.registerItem("module_overclock_1", Item::new, Item.Properties::new);
    /** 超频模块 II */
    DeferredItem<Item> MODULE_OVERCLOCK_2 = ITEMS.registerItem("module_overclock_2", Item::new, Item.Properties::new);
    /** 超频模块 III */
    DeferredItem<Item> MODULE_OVERCLOCK_3 = ITEMS.registerItem("module_overclock_3", Item::new, Item.Properties::new);
    /** 高密模块 */
    DeferredItem<Item> MODULE_DENSITY = ITEMS.registerItem("module_density", Item::new, Item.Properties::new);
    /** 扩容模块 */
    DeferredItem<Item> MODULE_EXPANSION = ITEMS.registerItem("module_expansion", Item::new, Item.Properties::new);
    /** 节能模块 */
    DeferredItem<Item> MODULE_ENERGY_SAVER = ITEMS.registerItem("module_energy_saver", Item::new, Item.Properties::new);
    /** 静音模块 */
    DeferredItem<Item> MODULE_MUFFLER = ITEMS.registerItem("module_muffler", Item::new, Item.Properties::new);
    /** 分格模块 */
    DeferredItem<Item> MODULE_PARTITION = ITEMS.registerItem("module_partition", Item::new, Item.Properties::new);
    /** 补光模块 */
    DeferredItem<Item> MODULE_GROW_LIGHT = ITEMS.registerItem("module_grow_light", Item::new, Item.Properties::new);
    /** 营养模块 */
    DeferredItem<Item> MODULE_NUTRIENT = ITEMS.registerItem("module_nutrient", Item::new, Item.Properties::new);
    /** 遥测模块 */
    DeferredItem<Item> MODULE_TELEMETRY = ITEMS.registerItem("module_telemetry", Item::new, Item.Properties::new);
    /** 防爆模块 */
    DeferredItem<Item> MODULE_BLAST_GUARD = ITEMS.registerItem("module_blast_guard", Item::new, Item.Properties::new);
    /** 强加载模块 */
    DeferredItem<Item> MODULE_FORCE_LOAD = ITEMS.registerItem("module_force_load", Item::new, Item.Properties::new);

    // ==================== 电池 ====================
    /** 电池框架 */
    DeferredItem<Item> BATTERY_FRAME = ITEMS.registerItem("battery_frame", Item::new, Item.Properties::new);
    /** 锂电池（可充电，最大 50000 FE） */
    DeferredItem<BatteryItem> LITHIUM_ION_BATTERY = ITEMS.registerItem("lithium_ion_battery", props -> new BatteryItem(props, EVServerConfig.batteryCapacity("lithium_ion_battery"), EVServerConfig.batteryRecharge("lithium_ion_battery")), Item.Properties::new);
    /** 氚电池（自充能，最大 500000 FE，每 tick 50 FE） */
    DeferredItem<BatteryItem> TRITIUM_BATTERY = ITEMS.registerItem("tritium_battery", props -> new BatteryItem(props, EVServerConfig.batteryCapacity("tritium_battery"), EVServerConfig.batteryRecharge("tritium_battery")), Item.Properties::new);
    /** 放射性同位素电池（自充能，最大 4000000 FE，每 tick 500 FE） */
    DeferredItem<BatteryItem> RADIOISOTOPE_BATTERY = ITEMS.registerItem("radioisotope_battery", props -> new BatteryItem(props, EVServerConfig.batteryCapacity("radioisotope_battery"), EVServerConfig.batteryRecharge("radioisotope_battery")), Item.Properties::new);
    /** 氟离子电池（自充能，最大 52000000 FE，每 tick 2400 FE） */
    DeferredItem<BatteryItem> FLUORIDE_ION_BATTERY = ITEMS.registerItem("fluoride_ion_battery", props -> new BatteryItem(props, EVServerConfig.batteryCapacity("fluoride_ion_battery"), EVServerConfig.batteryRecharge("fluoride_ion_battery")), Item.Properties::new);
    /** 量子电池（自充能，最大 240000000 FE，每 tick 6400 FE） */
    DeferredItem<BatteryItem> QUANTUM_BATTERY = ITEMS.registerItem("quantum_battery", props -> new BatteryItem(props, EVServerConfig.batteryCapacity("quantum_battery"), EVServerConfig.batteryRecharge("quantum_battery")), Item.Properties::new);
    /** 创造电池（无限电量） */
    DeferredItem<BatteryItem> CREATIVE_BATTERY = ITEMS.registerItem("creative_battery", BatteryItem::creative, Item.Properties::new);

    // ==================== 管道 ====================
    /** 能量管道（钢） */
    DeferredItem<BlockItem> STEEL_ENERGY_PIPE = ITEMS.registerItem("steel_energy_pipe", props -> new PipeBlockItem(EVBlocks.STEEL_ENERGY_PIPE.get(), props, Rarity.UNCOMMON), Item.Properties::new);
    /** 能量管道（不锈钢） */
    DeferredItem<BlockItem> STAINLESS_STEEL_ENERGY_PIPE = ITEMS.registerItem("stainless_steel_energy_pipe", props -> new PipeBlockItem(EVBlocks.STAINLESS_STEEL_ENERGY_PIPE.get(), props, Rarity.RARE), Item.Properties::new);
    /** 能量管道（钛合金） */
    DeferredItem<BlockItem> TITANIUM_GRADE_ENERGY_PIPE = ITEMS.registerItem("titanium_grade_energy_pipe", props -> new PipeBlockItem(EVBlocks.TITANIUM_GRADE_ENERGY_PIPE.get(), props, Rarity.EPIC), Item.Properties::new);
    /** 能量管道（钕） */
    DeferredItem<BlockItem> NEODYMIUM_ENERGY_PIPE = ITEMS.registerItem("neodymium_energy_pipe", props -> new PipeBlockItem(EVBlocks.NEODYMIUM_ENERGY_PIPE.get(), props, CustomRarity.ANCIENT.getValue()), Item.Properties::new);
    /** 物品管道（铜） */
    DeferredItem<BlockItem> STEEL_ITEM_PIPE = ITEMS.registerItem("steel_item_pipe", props -> new PipeBlockItem(EVBlocks.STEEL_ITEM_PIPE.get(), props, Rarity.UNCOMMON), Item.Properties::new);
    /** 物品管道（不锈钢） */
    DeferredItem<BlockItem> STAINLESS_STEEL_ITEM_PIPE = ITEMS.registerItem("stainless_steel_item_pipe", props -> new PipeBlockItem(EVBlocks.STAINLESS_STEEL_ITEM_PIPE.get(), props, Rarity.RARE), Item.Properties::new);
    /** 物品管道（钛合金） */
    DeferredItem<BlockItem> TITANIUM_GRADE_ITEM_PIPE = ITEMS.registerItem("titanium_grade_item_pipe", props -> new PipeBlockItem(EVBlocks.TITANIUM_GRADE_ITEM_PIPE.get(), props, Rarity.EPIC), Item.Properties::new);
    /** 物品管道（钕） */
    DeferredItem<BlockItem> NEODYMIUM_ITEM_PIPE = ITEMS.registerItem("neodymium_item_pipe", props -> new PipeBlockItem(EVBlocks.NEODYMIUM_ITEM_PIPE.get(), props, CustomRarity.ANCIENT.getValue()), Item.Properties::new);
    /** 流体管道（铜） */
    DeferredItem<BlockItem> STEEL_FLUID_PIPE = ITEMS.registerItem("steel_fluid_pipe", props -> new PipeBlockItem(EVBlocks.STEEL_FLUID_PIPE.get(), props, Rarity.UNCOMMON), Item.Properties::new);
    /** 流体管道（不锈钢） */
    DeferredItem<BlockItem> STAINLESS_STEEL_FLUID_PIPE = ITEMS.registerItem("stainless_steel_fluid_pipe", props -> new PipeBlockItem(EVBlocks.STAINLESS_STEEL_FLUID_PIPE.get(), props, Rarity.RARE), Item.Properties::new);
    /** 流体管道（钛合金） */
    DeferredItem<BlockItem> TITANIUM_GRADE_FLUID_PIPE = ITEMS.registerItem("titanium_grade_fluid_pipe", props -> new PipeBlockItem(EVBlocks.TITANIUM_GRADE_FLUID_PIPE.get(), props, Rarity.EPIC), Item.Properties::new);
    /** 流体管道（钕） */
    DeferredItem<BlockItem> NEODYMIUM_FLUID_PIPE = ITEMS.registerItem("neodymium_fluid_pipe", props -> new PipeBlockItem(EVBlocks.NEODYMIUM_FLUID_PIPE.get(), props, CustomRarity.ANCIENT.getValue()), Item.Properties::new);
    /** 气体管道（钢） */
    DeferredItem<BlockItem> STEEL_GAS_PIPE = ITEMS.registerItem("steel_gas_pipe", props -> new PipeBlockItem(EVBlocks.STEEL_GAS_PIPE.get(), props, Rarity.UNCOMMON), Item.Properties::new);
    /** 气体管道（不锈钢） */
    DeferredItem<BlockItem> STAINLESS_STEEL_GAS_PIPE = ITEMS.registerItem("stainless_steel_gas_pipe", props -> new PipeBlockItem(EVBlocks.STAINLESS_STEEL_GAS_PIPE.get(), props, Rarity.RARE), Item.Properties::new);
    /** 气体管道（钛合金） */
    DeferredItem<BlockItem> TITANIUM_GRADE_GAS_PIPE = ITEMS.registerItem("titanium_grade_gas_pipe", props -> new PipeBlockItem(EVBlocks.TITANIUM_GRADE_GAS_PIPE.get(), props, Rarity.EPIC), Item.Properties::new);
    /** 气体管道（钕） */
    DeferredItem<BlockItem> NEODYMIUM_GAS_PIPE = ITEMS.registerItem("neodymium_gas_pipe", props -> new PipeBlockItem(EVBlocks.NEODYMIUM_GAS_PIPE.get(), props, CustomRarity.ANCIENT.getValue()), Item.Properties::new);

    // ==================== 材料 ====================
    /** 湿泥炭 */
    DeferredItem<Item> WER_PEAT = ITEMS.registerItem("wet_peat", Item::new, Item.Properties::new);
    /** 干泥炭 */
    DeferredItem<Item> DRIED_PEAT = ITEMS.registerItem("dried_peat", Item::new, Item.Properties::new);
    /** 扳手 */
    DeferredItem<Item> WRENCH = ITEMS.registerItem("wrench", WrenchItem::new, () -> new Item.Properties().durability(1));

    static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }
}
