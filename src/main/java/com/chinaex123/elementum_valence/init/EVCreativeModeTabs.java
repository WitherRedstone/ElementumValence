package com.chinaex123.elementum_valence.init;

import com.chinaex123.elementum_valence.ElementumValence;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class EVCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ElementumValence.MODID);

    public static final Supplier<CreativeModeTab> ELEMENTUM_VALENCE_TAB =
            CREATIVE_MODE_TAB.register("elementum_valence", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(EVItems.NITROGEN_FERTILIZER.get()))
                    .title(Component.translatable("itemGroup."+ ElementumValence.MODID))
                    .displayItems((parameters, output) -> addItems(output))
                    .build());

    private static void addItems(CreativeModeTab.Output output) {
        // ==================== 机器 ====================
        output.accept(EVItems.STEEL_CASING.get());
        output.accept(EVItems.COMPOSITE_LEAD_GLASS.get());
        output.accept(EVItems.ITEM_PORT.get());
        output.accept(EVItems.FLUID_PORT.get());
        output.accept(EVItems.GAS_PORT.get());
        output.accept(EVItems.ENERGY_PORT.get());
        output.accept(EVItems.MACHINE_CORE.get());
        output.accept(EVItems.TUNGSTEN_ALLOY_CASING.get());
        output.accept(EVItems.REINFORCED_ITEM_PORT.get());
        output.accept(EVItems.REINFORCED_FLUID_PORT.get());
        output.accept(EVItems.REINFORCED_GAS_PORT.get());
        output.accept(EVItems.REINFORCED_ENERGY_PORT.get());
        // ==================== 变种土 ====================
        output.accept(EVItems.PEAT_SOIL.get());
        output.accept(EVItems.BLACK_SOIL.get());
        output.accept(EVItems.BLACK_SOIL_FARMLAND.get());
        output.accept(EVItems.SHAJIANG_BLACK_SOIL.get());
        output.accept(EVItems.SHAJIANG_BLACK_SOIL_FARMLAND.get());
        output.accept(EVItems.MARSH_SOIL.get());
        output.accept(EVItems.MARSH_SOIL_FARMLAND.get());
        output.accept(EVItems.HUMUS_SOIL.get());
        output.accept(EVItems.HUMUS_SOIL_FARMLAND.get());
        output.accept(EVItems.IRRIGATION_SILTED_SOIL.get());
        output.accept(EVItems.IRRIGATION_SILTED_SOIL_FARMLAND.get());
        output.accept(EVItems.LOU_SOIL.get());
        output.accept(EVItems.LOU_SOIL_FARMLAND.get());
        output.accept(EVItems.FERTILIZED_FARMLAND.get());
        // ==================== 发电机 ====================
        output.accept(EVItems.HYDRO_GENERATOR.get());
        output.accept(EVItems.SOLID_FUEL_GENERATOR.get());
        output.accept(EVItems.DYE_GENERATOR.get());
        output.accept(EVItems.STEAM_GENERATOR.get());
        output.accept(EVItems.SOLAR_GENERATOR.get());
        output.accept(EVItems.STARLIGHT_GENERATOR.get());
        output.accept(EVItems.WIND_GENERATOR.get());
        output.accept(EVItems.GAS_GENERATOR.get());
        output.accept(EVItems.LIQUID_FUEL_GENERATOR.get());
        output.accept(EVItems.THERMOELECTRIC_GENERATOR.get());
        output.accept(EVItems.PIEZOELECTRIC_GENERATOR.get());
        output.accept(EVItems.LIGHTNING_GENERATOR.get());
        output.accept(EVItems.BIOMASS_GENERATOR.get());
        output.accept(EVItems.VIBRATION_GENERATOR.get());
        // ==================== 物质处理机器 ====================
        output.accept(EVItems.MATERIAL_ALLOY_FORGE.get());
        output.accept(EVItems.MATERIAL_PRESS.get());
        output.accept(EVItems.MATERIAL_FREEZER.get());
        output.accept(EVItems.MATERIAL_MIXER.get());
        output.accept(EVItems.MATERIAL_EXTRACTOR.get());
        output.accept(EVItems.MATERIAL_DECOMPOSER.get());
        output.accept(EVItems.MATERIAL_DISSOLVER.get());
        output.accept(EVItems.MATERIAL_FILTER.get());
        output.accept(EVItems.MATERIAL_SCREENER.get());
        output.accept(EVItems.MATERIAL_ELECTROLYZER.get());
        output.accept(EVItems.MATERIAL_INFUSER.get());
        output.accept(EVItems.MATERIAL_HEATER.get());
        output.accept(EVItems.MOLECULAR_FISSION_FURNACE.get());
        output.accept(EVItems.MELTING_FURNACE.get());
        output.accept(EVItems.ENTROPY_CHAMBER.get());
        output.accept(EVItems.GAS_INFUSER.get());
        output.accept(EVItems.FLUID_MIXER.get());
        output.accept(EVItems.AIR_COMPRESSOR.get());
        output.accept(EVItems.FLUID_HEATER.get());
        output.accept(EVItems.PHOTOSYNTH_POD.get());
        output.accept(EVItems.FLUID_TANK.get());
        output.accept(EVItems.CREATIVE_FLUID_TANK.get());
        output.accept(EVItems.GAS_TANK.get());
        output.accept(EVItems.CREATIVE_GAS_TANK.get());
        output.accept(EVItems.ENERGY_CELL.get());
        output.accept(EVItems.CREATIVE_ENERGY_CELL.get());
        output.accept(EVItems.OXYHYDROGEN_SYNTHESIZER.get());
        // ==================== 多方块机器 ====================
        output.accept(EVItems.FLUID_FRACTIONATION_TOWER.get());
        output.accept(EVItems.PETROLEUM_FRACTIONATION_TOWER.get());
        output.accept(EVItems.RECTIFICATION_TOWER.get());
        output.accept(EVItems.DISSOLUTION_FURNACE.get());
        output.accept(EVItems.IRRADIATION_TOWER.get());
        output.accept(EVItems.COOLING_TOWER.get());
        output.accept(EVItems.ROTARY_FURNACE.get());
        output.accept(EVItems.CRACKING_TOWER.get());
        output.accept(EVItems.RADON_PRODUCER.get());
        output.accept(EVItems.PARTICLE_ACCELERATOR.get());
        output.accept(EVItems.PROTON_ACCELERATOR.get());
        output.accept(EVItems.NEUTRON_CAPTURE_TOWER.get());
        output.accept(EVItems.NEUTRON_IRRADIATION_TOWER.get());
        output.accept(EVItems.ISOTOPE_SEPARATION_TOWER.get());
        output.accept(EVItems.TARGET_VACUUM_FURNACE.get());
        output.accept(EVItems.GAS_FRACTIONATION_TOWER.get());
        output.accept(EVItems.HIGH_PRESSURE_REACTOR.get());
        output.accept(EVItems.CENTRIFUGE_MACHINE.get());
        output.accept(EVItems.FLUID_SILO.get());
        output.accept(EVItems.GAS_SILO.get());
        output.accept(EVItems.ENERGY_BANK.get());
        // ==================== 多方块发电机 ====================
        output.accept(EVItems.FISSION_GENERATOR.get());
        output.accept(EVItems.FUSION_GENERATOR.get());
        output.accept(EVItems.DECAY_GENERATOR.get());
        output.accept(EVItems.SUPERCRITICAL_GENERATOR.get());
        output.accept(EVItems.MOLTEN_SALT_POWER_STATION.get());
        // ==================== 管道 ====================
        output.accept(EVItems.STEEL_ENERGY_PIPE.get());
        output.accept(EVItems.STAINLESS_STEEL_ENERGY_PIPE.get());
        output.accept(EVItems.TITANIUM_GRADE_ENERGY_PIPE.get());
        output.accept(EVItems.NEODYMIUM_ENERGY_PIPE.get());
        output.accept(EVItems.STEEL_ITEM_PIPE.get());
        output.accept(EVItems.STAINLESS_STEEL_ITEM_PIPE.get());
        output.accept(EVItems.TITANIUM_GRADE_ITEM_PIPE.get());
        output.accept(EVItems.NEODYMIUM_ITEM_PIPE.get());
        output.accept(EVItems.STEEL_FLUID_PIPE.get());
        output.accept(EVItems.STAINLESS_STEEL_FLUID_PIPE.get());
        output.accept(EVItems.TITANIUM_GRADE_FLUID_PIPE.get());
        output.accept(EVItems.NEODYMIUM_FLUID_PIPE.get());
        output.accept(EVItems.STEEL_GAS_PIPE.get());
        output.accept(EVItems.STAINLESS_STEEL_GAS_PIPE.get());
        output.accept(EVItems.TITANIUM_GRADE_GAS_PIPE.get());
        output.accept(EVItems.NEODYMIUM_GAS_PIPE.get());


        // ==================== 材料 ====================
        output.accept(EVItems.WER_PEAT.get());
        output.accept(EVItems.DRIED_PEAT.get());
        output.accept(EVItems.WRENCH.get());
        // ==================== 化肥 ====================
        output.accept(EVItems.NITROGEN_FERTILIZER.get());
        output.accept(EVItems.PHOSPHORUS_FERTILIZER.get());
        output.accept(EVItems.POTASSIUM_FERTILIZER.get());
        output.accept(EVItems.COMPOUND_FERTILIZER.get());
        // ==================== 模具 ====================
        output.accept(EVItems.MOLD_INGOT.get());
        output.accept(EVItems.MOLD_NUGGET.get());
        output.accept(EVItems.MOLD_DUST.get());
        output.accept(EVItems.MOLD_PLATE.get());
        output.accept(EVItems.MOLD_WIRE.get());
        output.accept(EVItems.MOLD_ROD.get());
        output.accept(EVItems.MOLD_GEAR.get());
        output.accept(EVItems.MOLD_PCB.get());
        output.accept(EVItems.MOLD_ADVANCED_PCB.get());
        output.accept(EVItems.MOLD_UNPACKING.get());
        output.accept(EVItems.MOLD_PACKING_4.get());
        output.accept(EVItems.MOLD_PACKING_9.get());
        // ==================== 电子元件 ====================
        output.accept(EVItems.CPU.get());
        output.accept(EVItems.BLANK_PCB.get());
        output.accept(EVItems.PCB_GREEN.get());
        output.accept(EVItems.PCB_BLUE.get());
        output.accept(EVItems.PCB_RED.get());
        output.accept(EVItems.BLANK_ADVANCED_PCB.get());
        output.accept(EVItems.PCB_ADVANCED_GREEN.get());
        output.accept(EVItems.PCB_ADVANCED_BLUE.get());
        output.accept(EVItems.PCB_ADVANCED_RED.get());
        // ==================== 升级模块 ====================
        output.accept(EVItems.MODULE_OVERCLOCK_1.get());
        output.accept(EVItems.MODULE_OVERCLOCK_2.get());
        output.accept(EVItems.MODULE_OVERCLOCK_3.get());
        output.accept(EVItems.MODULE_EXPANSION.get());
        output.accept(EVItems.MODULE_DENSITY.get());
        output.accept(EVItems.MODULE_ENERGY_SAVER.get());
        output.accept(EVItems.MODULE_MUFFLER.get());
        output.accept(EVItems.MODULE_PARTITION.get());
        output.accept(EVItems.MODULE_GROW_LIGHT.get());
        output.accept(EVItems.MODULE_NUTRIENT.get());
        output.accept(EVItems.MODULE_TELEMETRY.get());
        output.accept(EVItems.MODULE_BLAST_GUARD.get());
        output.accept(EVItems.MODULE_FORCE_LOAD.get());
        // ==================== 电池 ====================
        output.accept(EVItems.BATTERY_FRAME.get());
        output.accept(EVItems.LITHIUM_ION_BATTERY.get());
        output.accept(EVItems.TRITIUM_BATTERY.get());
        output.accept(EVItems.RADIOISOTOPE_BATTERY.get());
        output.accept(EVItems.FLUORIDE_ION_BATTERY.get());
        output.accept(EVItems.QUANTUM_BATTERY.get());
        output.accept(EVItems.CREATIVE_BATTERY.get());

    }

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }
}
