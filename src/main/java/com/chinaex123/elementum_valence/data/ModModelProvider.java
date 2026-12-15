package com.chinaex123.elementum_valence.data;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.init.EVBlocks;
import com.chinaex123.elementum_valence.common.init.EVItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.Set;
import java.util.stream.Stream;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, ElementumValence.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        // ==================== 方块模型 ====================
        getKnownBlocks().forEach(holder -> batteryBlock(blockModels, holder.value()));
//        blockModels.createTrivialCube(EVBlocks.MACHINE_CORE.get());
//        blockModels.registerSimpleItemModel(EVBlocks.MACHINE_CORE.get(), ElementumValence.id("block/machine/machine_core"));
        Identifier machine_core = ElementumValence.id("block/machine/machine_core");
        blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(EVBlocks.MACHINE_CORE.get(), BlockModelGenerators.plainVariant(machine_core)));
        blockModels.registerSimpleItemModel(EVBlocks.MACHINE_CORE.get(), machine_core);

        // ==================== 鏉愭枡 ====================
        itemModels.generateFlatItem(EVItems.WER_PEAT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(EVItems.DRIED_PEAT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(EVItems.WRENCH.get(), ModelTemplates.FLAT_ITEM);
        // ==================== 鍖栬偉 ====================
        itemModels.generateFlatItem(EVItems.NITROGEN_FERTILIZER.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(EVItems.PHOSPHORUS_FERTILIZER.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(EVItems.POTASSIUM_FERTILIZER.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(EVItems.COMPOUND_FERTILIZER.get(), ModelTemplates.FLAT_ITEM);
        // ==================== 妯″叿 ====================
        moldItem(itemModels, EVItems.MOLD_INGOT.get(), ModelTemplates.FLAT_ITEM);
        moldItem(itemModels, EVItems.MOLD_NUGGET.get(), ModelTemplates.FLAT_ITEM);
        moldItem(itemModels, EVItems.MOLD_DUST.get(), ModelTemplates.FLAT_ITEM);
        moldItem(itemModels, EVItems.MOLD_PLATE.get(), ModelTemplates.FLAT_ITEM);
        moldItem(itemModels, EVItems.MOLD_WIRE.get(), ModelTemplates.FLAT_ITEM);
        moldItem(itemModels, EVItems.MOLD_ROD.get(), ModelTemplates.FLAT_ITEM);
        moldItem(itemModels, EVItems.MOLD_GEAR.get(), ModelTemplates.FLAT_ITEM);
        moldItem(itemModels, EVItems.MOLD_PCB.get(), ModelTemplates.FLAT_ITEM);
        moldItem(itemModels, EVItems.MOLD_ADVANCED_PCB.get(), ModelTemplates.FLAT_ITEM);
        moldItem(itemModels, EVItems.MOLD_UNPACKING.get(), ModelTemplates.FLAT_ITEM);
        moldItem(itemModels, EVItems.MOLD_PACKING_4.get(), ModelTemplates.FLAT_ITEM);
        moldItem(itemModels, EVItems.MOLD_PACKING_9.get(), ModelTemplates.FLAT_ITEM);
        // ==================== 电路与电子元件 ====================
        circuitItem(itemModels, EVItems.CPU.get(), ModelTemplates.FLAT_ITEM);
        circuitItem(itemModels, EVItems.BLANK_PCB.get(), ModelTemplates.FLAT_ITEM);
        circuitItem(itemModels, EVItems.PCB_GREEN.get(), ModelTemplates.FLAT_ITEM);
        circuitItem(itemModels, EVItems.PCB_BLUE.get(), ModelTemplates.FLAT_ITEM);
        circuitItem(itemModels, EVItems.PCB_RED.get(), ModelTemplates.FLAT_ITEM);
        circuitItem(itemModels, EVItems.BLANK_ADVANCED_PCB.get(), ModelTemplates.FLAT_ITEM);
        circuitItem(itemModels, EVItems.PCB_ADVANCED_GREEN.get(), ModelTemplates.FLAT_ITEM);
        circuitItem(itemModels, EVItems.PCB_ADVANCED_BLUE.get(), ModelTemplates.FLAT_ITEM);
        circuitItem(itemModels, EVItems.PCB_ADVANCED_RED.get(), ModelTemplates.FLAT_ITEM);
        // ==================== 鍗囩骇妯″潡 ====================
        moduleItem(itemModels, EVItems.MODULE_OVERCLOCK_1.get(), ModelTemplates.FLAT_ITEM);
        moduleItem(itemModels, EVItems.MODULE_OVERCLOCK_2.get(), ModelTemplates.FLAT_ITEM);
        moduleItem(itemModels, EVItems.MODULE_OVERCLOCK_3.get(), ModelTemplates.FLAT_ITEM);
        moduleItem(itemModels, EVItems.MODULE_EXPANSION.get(), ModelTemplates.FLAT_ITEM);
        moduleItem(itemModels, EVItems.MODULE_DENSITY.get(), ModelTemplates.FLAT_ITEM);
        moduleItem(itemModels, EVItems.MODULE_ENERGY_SAVER.get(), ModelTemplates.FLAT_ITEM);
        moduleItem(itemModels, EVItems.MODULE_MUFFLER.get(), ModelTemplates.FLAT_ITEM);
        moduleItem(itemModels, EVItems.MODULE_PARTITION.get(), ModelTemplates.FLAT_ITEM);
        moduleItem(itemModels, EVItems.MODULE_GROW_LIGHT.get(), ModelTemplates.FLAT_ITEM);
        moduleItem(itemModels, EVItems.MODULE_NUTRIENT.get(), ModelTemplates.FLAT_ITEM);
        moduleItem(itemModels, EVItems.MODULE_TELEMETRY.get(), ModelTemplates.FLAT_ITEM);
        moduleItem(itemModels, EVItems.MODULE_BLAST_GUARD.get(), ModelTemplates.FLAT_ITEM);
        moduleItem(itemModels, EVItems.MODULE_FORCE_LOAD.get(), ModelTemplates.FLAT_ITEM);
        // ==================== 电池 ====================
        batteryItem(itemModels, EVItems.BATTERY_FRAME.get(), ModelTemplates.FLAT_ITEM);
//        batteryItem(itemModels, EVItems.LITHIUM_ION_BATTERY.get(), ModelTemplates.FLAT_ITEM);
//        batteryItem(itemModels, EVItems.TRITIUM_BATTERY.get(), ModelTemplates.FLAT_ITEM);
//        batteryItem(itemModels, EVItems.RADIOISOTOPE_BATTERY.get(), ModelTemplates.FLAT_ITEM);
//        batteryItem(itemModels, EVItems.FLUORIDE_ION_BATTERY.get(), ModelTemplates.FLAT_ITEM);
//        batteryItem(itemModels, EVItems.QUANTUM_BATTERY.get(), ModelTemplates.FLAT_ITEM);
//        batteryItem(itemModels, EVItems.CREATIVE_BATTERY.get(), ModelTemplates.FLAT_ITEM);

    }

    private void moldItem(ItemModelGenerators itemModels, Item item, ModelTemplate template) {
        String itemName = BuiltInRegistries.ITEM.getKey(item).getPath();
        Identifier texture = Identifier.fromNamespaceAndPath(ElementumValence.MODID, "item/mold/" + itemName);
        itemModels.generateFlatItem(item, texture, template);
    }

    private void circuitItem(ItemModelGenerators itemModels, Item item, ModelTemplate template) {
        String itemName = BuiltInRegistries.ITEM.getKey(item).getPath();
        Identifier texture = Identifier.fromNamespaceAndPath(ElementumValence.MODID, "item/circuit/" + itemName);
        itemModels.generateFlatItem(item, texture, template);
    }

    private void moduleItem(ItemModelGenerators itemModels, Item item, ModelTemplate template) {
        String itemName = BuiltInRegistries.ITEM.getKey(item).getPath();
        Identifier texture = Identifier.fromNamespaceAndPath(ElementumValence.MODID, "item/module/" + itemName);
        itemModels.generateFlatItem(item, texture, template);
    }

    private void batteryItem(ItemModelGenerators itemModels, Item item, ModelTemplate template) {
        String itemName = BuiltInRegistries.ITEM.getKey(item).getPath();
        Identifier texture = Identifier.fromNamespaceAndPath(ElementumValence.MODID, "item/circuit/battery/" + itemName);
        itemModels.generateFlatItem(item, texture, template);
    }

    private void batteryBlock(BlockModelGenerators blockModels, Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        Material texture = new Material(Identifier.fromNamespaceAndPath(ElementumValence.MODID, "block/peat/" + name));
        blockModels.createTrivialBlock(block, ignored -> TexturedModel.createAllSame(texture));
    }

    private static final Set<Block> HAND_WRITTEN_BLOCKS = Set.of(
            EVBlocks.BLACK_SOIL.get(),
            EVBlocks.BLACK_SOIL_FARMLAND.get(),
            EVBlocks.SHAJIANG_BLACK_SOIL.get(),
            EVBlocks.SHAJIANG_BLACK_SOIL_FARMLAND.get(),
            EVBlocks.MARSH_SOIL.get(),
            EVBlocks.MARSH_SOIL_FARMLAND.get(),
            EVBlocks.HUMUS_SOIL.get(),
            EVBlocks.HUMUS_SOIL_FARMLAND.get(),
            EVBlocks.IRRIGATION_SILTED_SOIL.get(),
            EVBlocks.IRRIGATION_SILTED_SOIL_FARMLAND.get(),
            EVBlocks.LOU_SOIL.get(),
            EVBlocks.LOU_SOIL_FARMLAND.get(),
            EVBlocks.FERTILIZED_FARMLAND.get(),
            EVBlocks.MACHINE_CORE.get(),
            EVBlocks.MATERIAL_ALLOY_FORGE.get(),
            EVBlocks.FLUID_TANK.get(),
            EVBlocks.CREATIVE_FLUID_TANK.get(),
            EVBlocks.GAS_TANK.get(),
            EVBlocks.CREATIVE_GAS_TANK.get(),
            EVBlocks.ENERGY_CELL.get(),
            EVBlocks.CREATIVE_ENERGY_CELL.get(),
            EVBlocks.SOLAR_PANEL.get(),
            EVBlocks.LARGE_SOLAR_PANEL.get(),
            EVBlocks.STEEL_ENERGY_PIPE.get(),
            EVBlocks.STAINLESS_STEEL_ENERGY_PIPE.get(),
            EVBlocks.TITANIUM_GRADE_ENERGY_PIPE.get(),
            EVBlocks.NEODYMIUM_ENERGY_PIPE.get(),
            EVBlocks.STEEL_FLUID_PIPE.get(),
            EVBlocks.STAINLESS_STEEL_FLUID_PIPE.get(),
            EVBlocks.TITANIUM_GRADE_FLUID_PIPE.get(),
            EVBlocks.NEODYMIUM_FLUID_PIPE.get(),
            EVBlocks.STEEL_ITEM_PIPE.get(),
            EVBlocks.STAINLESS_STEEL_ITEM_PIPE.get(),
            EVBlocks.TITANIUM_GRADE_ITEM_PIPE.get(),
            EVBlocks.NEODYMIUM_ITEM_PIPE.get(),
            EVBlocks.STEEL_GAS_PIPE.get(),
            EVBlocks.STAINLESS_STEEL_GAS_PIPE.get(),
            EVBlocks.TITANIUM_GRADE_GAS_PIPE.get(),
            EVBlocks.NEODYMIUM_GAS_PIPE.get()
    );

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return super.getKnownBlocks().filter(holder -> !HAND_WRITTEN_BLOCKS.contains(holder.value()));
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.empty();
    }
}
