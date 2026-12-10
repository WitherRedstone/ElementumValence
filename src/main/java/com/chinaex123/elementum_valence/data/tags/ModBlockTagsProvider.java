package com.chinaex123.elementum_valence.data.tags;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.init.EVBlocks;
import com.chinaex123.elementum_valence.init.EVCommonTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, String modId) {
        super(output, lookupProvider, modId);
    }

    private static ResourceKey<Block> blockKey(Block block) {
        return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {

        tag(EVCommonTags.BlockTags.SUPPORTS_CROPS)
                .add(EVBlocks.BLACK_SOIL_FARMLAND.key())
                .add(EVBlocks.SHAJIANG_BLACK_SOIL_FARMLAND.key())
                .add(EVBlocks.MARSH_SOIL_FARMLAND.key())
                .add(EVBlocks.HUMUS_SOIL_FARMLAND.key())
                .add(EVBlocks.IRRIGATION_SILTED_SOIL_FARMLAND.key())
                .add(EVBlocks.LOU_SOIL_FARMLAND.key())
                .add(EVBlocks.FERTILIZED_FARMLAND.key());

        // ==================== 原版 ====================
        /* 泥土 */
        tag(BlockTags.DIRT)
                .add(blockKey(EVBlocks.BLACK_SOIL.get()))
                .add(blockKey(EVBlocks.SHAJIANG_BLACK_SOIL.get()))
                .add(blockKey(EVBlocks.MARSH_SOIL.get()))
                .add(blockKey(EVBlocks.HUMUS_SOIL.get()))
                .add(blockKey(EVBlocks.IRRIGATION_SILTED_SOIL.get()))
                .add(blockKey(EVBlocks.LOU_SOIL.get()));
        /* 需要铲子挖掘 */
        tag(BlockTags.MINEABLE_WITH_HOE)
                .add(EVBlocks.BLACK_SOIL.key())
                .add(EVBlocks.SHAJIANG_BLACK_SOIL.key())
                .add(EVBlocks.MARSH_SOIL.key())
                .add(EVBlocks.HUMUS_SOIL.key())
                .add(EVBlocks.IRRIGATION_SILTED_SOIL.key())
                .add(EVBlocks.LOU_SOIL.key());
        /* 需要木质挖掘 */
        tag(Tags.Blocks.NEEDS_WOOD_TOOL)
                .add(EVBlocks.BLACK_SOIL.key())
                .add(EVBlocks.SHAJIANG_BLACK_SOIL.key())
                .add(EVBlocks.MARSH_SOIL.key())
                .add(EVBlocks.HUMUS_SOIL.key())
                .add(EVBlocks.IRRIGATION_SILTED_SOIL.key())
                .add(EVBlocks.LOU_SOIL.key());

        /* 需要镐子挖掘 */
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                // ==================== 发电机 ====================
                .add(EVBlocks.HYDRO_GENERATOR.key())
                .add(EVBlocks.SOLID_FUEL_GENERATOR.key())
                .add(EVBlocks.DYE_GENERATOR.key())
                .add(EVBlocks.STEAM_GENERATOR.key())
                .add(EVBlocks.SOLAR_GENERATOR.key())
                .add(EVBlocks.STARLIGHT_GENERATOR.key())
                .add(EVBlocks.WIND_GENERATOR.key())
                .add(EVBlocks.GAS_GENERATOR.key())
                .add(EVBlocks.LIQUID_FUEL_GENERATOR.key())
                .add(EVBlocks.THERMOELECTRIC_GENERATOR.key())
                .add(EVBlocks.PIEZOELECTRIC_GENERATOR.key())
                .add(EVBlocks.LIGHTNING_GENERATOR.key())
                .add(EVBlocks.BIOMASS_GENERATOR.key())
                .add(EVBlocks.VIBRATION_GENERATOR.key())
                // ==================== 单机器 ====================
                .add(EVBlocks.MATERIAL_ALLOY_FORGE.key())
                .add(EVBlocks.MATERIAL_PRESS.key())
                .add(EVBlocks.MATERIAL_FREEZER.key())
                .add(EVBlocks.MATERIAL_MIXER.key())
                .add(EVBlocks.MATERIAL_EXTRACTOR.key())
                .add(EVBlocks.MATERIAL_DECOMPOSER.key())
                .add(EVBlocks.MATERIAL_DISSOLVER.key())
                .add(EVBlocks.MATERIAL_FILTER.key())
                .add(EVBlocks.MATERIAL_SCREENER.key())
                .add(EVBlocks.MATERIAL_ELECTROLYZER.key())
                .add(EVBlocks.MATERIAL_INFUSER.key())
                .add(EVBlocks.MATERIAL_HEATER.key())
                .add(EVBlocks.MOLECULAR_FISSION_FURNACE.key())
                .add(EVBlocks.MELTING_FURNACE.key())
                .add(EVBlocks.ENTROPY_CHAMBER.key())
                .add(EVBlocks.GAS_INFUSER.key())
                .add(EVBlocks.FLUID_MIXER.key())
                .add(EVBlocks.AIR_COMPRESSOR.key())
                .add(EVBlocks.FLUID_HEATER.key())
                .add(EVBlocks.PHOTOSYNTH_POD.key())
                .add(EVBlocks.FLUID_TANK.key())
                .add(EVBlocks.CREATIVE_FLUID_TANK.key())
                .add(EVBlocks.GAS_TANK.key())
                .add(EVBlocks.CREATIVE_GAS_TANK.key())
                .add(EVBlocks.ENERGY_CELL.key())
                .add(EVBlocks.CREATIVE_ENERGY_CELL.key())
                .add(EVBlocks.OXYHYDROGEN_SYNTHESIZER.key())
                // ==================== 多方块机器 ====================
                .add(EVBlocks.FLUID_FRACTIONATION_TOWER.key())
                .add(EVBlocks.PETROLEUM_FRACTIONATION_TOWER.key())
                .add(EVBlocks.RECTIFICATION_TOWER.key())
                .add(EVBlocks.DISSOLUTION_FURNACE.key())
                .add(EVBlocks.IRRADIATION_TOWER.key())
                .add(EVBlocks.COOLING_TOWER.key())
                .add(EVBlocks.ROTARY_FURNACE.key())
                .add(EVBlocks.CRACKING_TOWER.key())
                .add(EVBlocks.RADON_PRODUCER.key())
                .add(EVBlocks.PARTICLE_ACCELERATOR.key())
                .add(EVBlocks.PROTON_ACCELERATOR.key())
                .add(EVBlocks.NEUTRON_CAPTURE_TOWER.key())
                .add(EVBlocks.NEUTRON_IRRADIATION_TOWER.key())
                .add(EVBlocks.ISOTOPE_SEPARATION_TOWER.key())
                .add(EVBlocks.TARGET_VACUUM_FURNACE.key())
                .add(EVBlocks.GAS_FRACTIONATION_TOWER.key())
                .add(EVBlocks.HIGH_PRESSURE_REACTOR.key())
                .add(EVBlocks.CENTRIFUGE_MACHINE.key())
                .add(EVBlocks.FLUID_SILO.key())
                .add(EVBlocks.GAS_SILO.key())
                .add(EVBlocks.ENERGY_BANK.key())
                // ==================== 多方块发电机 ====================
                .add(EVBlocks.FISSION_GENERATOR.key())
                .add(EVBlocks.FUSION_GENERATOR.key())
                .add(EVBlocks.DECAY_GENERATOR.key())
                .add(EVBlocks.SUPERCRITICAL_GENERATOR.key())
                .add(EVBlocks.MOLTEN_SALT_POWER_STATION.key())
                // ==================== 多方块机器组合外壳 ====================
                .add(EVBlocks.COMPOSITE_LEAD_GLASS.key())
                .add(EVBlocks.ITEM_PORT.key())
                .add(EVBlocks.FLUID_PORT.key())
                .add(EVBlocks.GAS_PORT.key())
                .add(EVBlocks.ENERGY_PORT.key())
                .add(EVBlocks.MACHINE_CORE.key())
                .add(EVBlocks.TUNGSTEN_ALLOY_CASING.key())
                .add(EVBlocks.REINFORCED_ITEM_PORT.key())
                .add(EVBlocks.REINFORCED_FLUID_PORT.key())
                .add(EVBlocks.REINFORCED_GAS_PORT.key())
                .add(EVBlocks.REINFORCED_ENERGY_PORT.key());

        /* 需要铁质工具挖掘 */
        tag(BlockTags.NEEDS_IRON_TOOL)
                // ==================== 发电机 ====================
                .add(EVBlocks.HYDRO_GENERATOR.key())
                .add(EVBlocks.SOLID_FUEL_GENERATOR.key())
                .add(EVBlocks.DYE_GENERATOR.key())
                .add(EVBlocks.STEAM_GENERATOR.key())
                .add(EVBlocks.SOLAR_GENERATOR.key())
                .add(EVBlocks.STARLIGHT_GENERATOR.key())
                .add(EVBlocks.WIND_GENERATOR.key())
                .add(EVBlocks.GAS_GENERATOR.key())
                .add(EVBlocks.LIQUID_FUEL_GENERATOR.key())
                .add(EVBlocks.THERMOELECTRIC_GENERATOR.key())
                .add(EVBlocks.PIEZOELECTRIC_GENERATOR.key())
                .add(EVBlocks.LIGHTNING_GENERATOR.key())
                .add(EVBlocks.BIOMASS_GENERATOR.key())
                .add(EVBlocks.VIBRATION_GENERATOR.key())
                // ==================== 单机器 ====================
                .add(EVBlocks.MATERIAL_ALLOY_FORGE.key())
                .add(EVBlocks.MATERIAL_PRESS.key())
                .add(EVBlocks.MATERIAL_FREEZER.key())
                .add(EVBlocks.MATERIAL_MIXER.key())
                .add(EVBlocks.MATERIAL_EXTRACTOR.key())
                .add(EVBlocks.MATERIAL_DECOMPOSER.key())
                .add(EVBlocks.MATERIAL_DISSOLVER.key())
                .add(EVBlocks.MATERIAL_FILTER.key())
                .add(EVBlocks.MATERIAL_SCREENER.key())
                .add(EVBlocks.MATERIAL_ELECTROLYZER.key())
                .add(EVBlocks.MATERIAL_INFUSER.key())
                .add(EVBlocks.MATERIAL_HEATER.key())
                .add(EVBlocks.MOLECULAR_FISSION_FURNACE.key())
                .add(EVBlocks.MELTING_FURNACE.key())
                .add(EVBlocks.ENTROPY_CHAMBER.key())
                .add(EVBlocks.GAS_INFUSER.key())
                .add(EVBlocks.FLUID_MIXER.key())
                .add(EVBlocks.AIR_COMPRESSOR.key())
                .add(EVBlocks.FLUID_HEATER.key())
                .add(EVBlocks.PHOTOSYNTH_POD.key())
                .add(EVBlocks.FLUID_TANK.key())
                .add(EVBlocks.CREATIVE_FLUID_TANK.key())
                .add(EVBlocks.GAS_TANK.key())
                .add(EVBlocks.CREATIVE_GAS_TANK.key())
                .add(EVBlocks.ENERGY_CELL.key())
                .add(EVBlocks.CREATIVE_ENERGY_CELL.key())
                .add(EVBlocks.OXYHYDROGEN_SYNTHESIZER.key())
                // ==================== 多方块机器 ====================
                .add(EVBlocks.FLUID_FRACTIONATION_TOWER.key())
                .add(EVBlocks.PETROLEUM_FRACTIONATION_TOWER.key())
                .add(EVBlocks.RECTIFICATION_TOWER.key())
                .add(EVBlocks.DISSOLUTION_FURNACE.key())
                .add(EVBlocks.IRRADIATION_TOWER.key())
                .add(EVBlocks.COOLING_TOWER.key())
                .add(EVBlocks.ROTARY_FURNACE.key())
                .add(EVBlocks.CRACKING_TOWER.key())
                .add(EVBlocks.RADON_PRODUCER.key())
                .add(EVBlocks.PARTICLE_ACCELERATOR.key())
                .add(EVBlocks.PROTON_ACCELERATOR.key())
                .add(EVBlocks.NEUTRON_CAPTURE_TOWER.key())
                .add(EVBlocks.NEUTRON_IRRADIATION_TOWER.key())
                .add(EVBlocks.ISOTOPE_SEPARATION_TOWER.key())
                .add(EVBlocks.TARGET_VACUUM_FURNACE.key())
                .add(EVBlocks.GAS_FRACTIONATION_TOWER.key())
                .add(EVBlocks.HIGH_PRESSURE_REACTOR.key())
                .add(EVBlocks.CENTRIFUGE_MACHINE.key())
                .add(EVBlocks.FLUID_SILO.key())
                .add(EVBlocks.GAS_SILO.key())
                .add(EVBlocks.ENERGY_BANK.key())
                // ==================== 多方块发电机 ====================
                .add(EVBlocks.FISSION_GENERATOR.key())
                .add(EVBlocks.FUSION_GENERATOR.key())
                .add(EVBlocks.DECAY_GENERATOR.key())
                .add(EVBlocks.SUPERCRITICAL_GENERATOR.key())
                .add(EVBlocks.MOLTEN_SALT_POWER_STATION.key())
                // ==================== 多方块机器组合外壳 ====================
                .add(EVBlocks.COMPOSITE_LEAD_GLASS.key())
                .add(EVBlocks.ITEM_PORT.key())
                .add(EVBlocks.FLUID_PORT.key())
                .add(EVBlocks.GAS_PORT.key())
                .add(EVBlocks.ENERGY_PORT.key())
                .add(EVBlocks.MACHINE_CORE.key())
                .add(EVBlocks.TUNGSTEN_ALLOY_CASING.key())
                .add(EVBlocks.REINFORCED_ITEM_PORT.key())
                .add(EVBlocks.REINFORCED_FLUID_PORT.key())
                .add(EVBlocks.REINFORCED_GAS_PORT.key())
                .add(EVBlocks.REINFORCED_ENERGY_PORT.key());
        /* 需要铁质工具挖掘 */
        tag(BlockTags.NEEDS_IRON_TOOL)
                // ==================== 单机器 ====================
                .add(EVBlocks.MATERIAL_ALLOY_FORGE.key())
                .add(EVBlocks.MATERIAL_PRESS.key())
                .add(EVBlocks.MATERIAL_FREEZER.key())
                .add(EVBlocks.MATERIAL_MIXER.key())
                .add(EVBlocks.MATERIAL_EXTRACTOR.key())
                .add(EVBlocks.MATERIAL_DECOMPOSER.key())
                .add(EVBlocks.MATERIAL_DISSOLVER.key())
                .add(EVBlocks.MATERIAL_FILTER.key())
                .add(EVBlocks.MATERIAL_SCREENER.key())
                .add(EVBlocks.MATERIAL_ELECTROLYZER.key())
                .add(EVBlocks.MATERIAL_INFUSER.key())
                .add(EVBlocks.MATERIAL_HEATER.key())
                .add(EVBlocks.MOLECULAR_FISSION_FURNACE.key())
                .add(EVBlocks.MELTING_FURNACE.key())
                .add(EVBlocks.ENTROPY_CHAMBER.key())
                .add(EVBlocks.GAS_INFUSER.key())
                .add(EVBlocks.FLUID_MIXER.key())
                .add(EVBlocks.AIR_COMPRESSOR.key())
                .add(EVBlocks.FLUID_HEATER.key())
                .add(EVBlocks.PHOTOSYNTH_POD.key())
                .add(EVBlocks.FLUID_TANK.key())
                .add(EVBlocks.CREATIVE_FLUID_TANK.key())
                .add(EVBlocks.GAS_TANK.key())
                .add(EVBlocks.CREATIVE_GAS_TANK.key())
                .add(EVBlocks.ENERGY_CELL.key())
                .add(EVBlocks.CREATIVE_ENERGY_CELL.key())
                .add(EVBlocks.OXYHYDROGEN_SYNTHESIZER.key())
                // ==================== 多方块机器 ====================
                .add(EVBlocks.FLUID_FRACTIONATION_TOWER.key())
                .add(EVBlocks.PETROLEUM_FRACTIONATION_TOWER.key())
                .add(EVBlocks.RECTIFICATION_TOWER.key())
                .add(EVBlocks.DISSOLUTION_FURNACE.key())
                .add(EVBlocks.IRRADIATION_TOWER.key())
                .add(EVBlocks.COOLING_TOWER.key())
                .add(EVBlocks.ROTARY_FURNACE.key())
                .add(EVBlocks.CRACKING_TOWER.key())
                .add(EVBlocks.RADON_PRODUCER.key())
                .add(EVBlocks.PARTICLE_ACCELERATOR.key())
                .add(EVBlocks.PROTON_ACCELERATOR.key())
                .add(EVBlocks.NEUTRON_CAPTURE_TOWER.key())
                .add(EVBlocks.NEUTRON_IRRADIATION_TOWER.key())
                .add(EVBlocks.ISOTOPE_SEPARATION_TOWER.key())
                .add(EVBlocks.TARGET_VACUUM_FURNACE.key())
                .add(EVBlocks.GAS_FRACTIONATION_TOWER.key())
                .add(EVBlocks.HIGH_PRESSURE_REACTOR.key())
                .add(EVBlocks.CENTRIFUGE_MACHINE.key())
                .add(EVBlocks.FLUID_SILO.key())
                .add(EVBlocks.GAS_SILO.key())
                .add(EVBlocks.ENERGY_BANK.key())
                // ==================== 多方块发电机 ====================
                .add(EVBlocks.FISSION_GENERATOR.key())
                .add(EVBlocks.FUSION_GENERATOR.key())
                .add(EVBlocks.DECAY_GENERATOR.key())
                .add(EVBlocks.SUPERCRITICAL_GENERATOR.key())
                .add(EVBlocks.MOLTEN_SALT_POWER_STATION.key())
                // ==================== 多方块机器组合外壳 ====================
                .add(EVBlocks.COMPOSITE_LEAD_GLASS.key())
                .add(EVBlocks.ITEM_PORT.key())
                .add(EVBlocks.FLUID_PORT.key())
                .add(EVBlocks.GAS_PORT.key())
                .add(EVBlocks.ENERGY_PORT.key())
                .add(EVBlocks.MACHINE_CORE.key())
                .add(EVBlocks.TUNGSTEN_ALLOY_CASING.key())
                .add(EVBlocks.REINFORCED_ITEM_PORT.key())
                .add(EVBlocks.REINFORCED_FLUID_PORT.key())
                .add(EVBlocks.REINFORCED_GAS_PORT.key())
                .add(EVBlocks.REINFORCED_ENERGY_PORT.key());

    }
}
