package com.chinaex123.elementum_valence.data.tags;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.init.EVCommonTags;
import com.chinaex123.elementum_valence.init.EVItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, ElementumValence.MODID);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {

        // ==================== 模组本体 ====================
        tag(EVCommonTags.ItemTags.FERTILIZERS)
                .add(EVItems.NITROGEN_FERTILIZER.key())
                .add(EVItems.PHOSPHORUS_FERTILIZER.key())
                .add(EVItems.POTASSIUM_FERTILIZER.key())
                .add(EVItems.COMPOUND_FERTILIZER.key());
        tag(EVCommonTags.ItemTags.MOLDS)
                .add(EVItems.MOLD_INGOT.key())
                .add(EVItems.MOLD_NUGGET.key())
                .add(EVItems.MOLD_DUST.key())
                .add(EVItems.MOLD_PLATE.key())
                .add(EVItems.MOLD_WIRE.key())
                .add(EVItems.MOLD_ROD.key())
                .add(EVItems.MOLD_GEAR.key())
                .add(EVItems.MOLD_PCB.key())
                .add(EVItems.MOLD_ADVANCED_PCB.key())
                .add(EVItems.MOLD_UNPACKING.key())
                .add(EVItems.MOLD_PACKING_4.key())
                .add(EVItems.MOLD_PACKING_9.key());
        tag(EVCommonTags.ItemTags.PCBS)
                .add(EVItems.PCB_GREEN.key())
                .add(EVItems.PCB_BLUE.key())
                .add(EVItems.PCB_RED.key());
        tag(EVCommonTags.ItemTags.ADVANCED_PCBS)
                .add(EVItems.PCB_ADVANCED_GREEN.key())
                .add(EVItems.PCB_ADVANCED_BLUE.key())
                .add(EVItems.PCB_ADVANCED_RED.key());
        tag(EVCommonTags.ItemTags.MODULE)
                .add(EVItems.MODULE_OVERCLOCK.key())
                .add(EVItems.MODULE_OVERDRIVE.key())
                .add(EVItems.MODULE_EXPANSION.key())
                .add(EVItems.MODULE_DENSITY.key())
                .add(EVItems.MODULE_ENERGY_SAVER.key())
                .add(EVItems.MODULE_MUFFLER.key())
                .add(EVItems.MODULE_EJECTOR.key())
                .add(EVItems.MODULE_PULLER.key())
                .add(EVItems.MODULE_PARTITION.key())
                .add(EVItems.MODULE_GROW_LIGHT.key())
                .add(EVItems.MODULE_NUTRIENT.key())
                .add(EVItems.MODULE_TELEMETRY.key())
                .add(EVItems.MODULE_BLAST_GUARD.key())
                .add(EVItems.MODULE_FORCE_LOAD.key());
        tag(EVCommonTags.ItemTags.BATTERY)
                .add(EVItems.LITHIUM_ION_BATTERY.key())
                .add(EVItems.TRITIUM_BATTERY.key())
                .add(EVItems.RADIOISOTOPE_BATTERY.key())
                .add(EVItems.FLUORIDE_ION_BATTERY.key())
                .add(EVItems.QUANTUM_BATTERY.key())
                .add(EVItems.CREATIVE_BATTERY.key());

    }
}
