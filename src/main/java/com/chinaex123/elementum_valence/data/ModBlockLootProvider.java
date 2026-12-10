package com.chinaex123.elementum_valence.data;

import com.chinaex123.elementum_valence.init.EVBlocks;
import com.chinaex123.elementum_valence.init.EVItems;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.List;
import java.util.Set;

public class ModBlockLootProvider extends BlockLootSubProvider {
    public ModBlockLootProvider(LootTableSubProvider.Context context) {
        super(Set.of(), FeatureFlags.DEFAULT_FLAGS, context);
    }

    @Override
    protected void generate() {
        dropSelf(EVBlocks.BLACK_SOIL.get());
        add(EVBlocks.BLACK_SOIL_FARMLAND.get(), createSingleItemTable(EVBlocks.BLACK_SOIL.get()));
        dropSelf(EVBlocks.SHAJIANG_BLACK_SOIL.get());
        add(EVBlocks.SHAJIANG_BLACK_SOIL_FARMLAND.get(), createSingleItemTable(EVBlocks.SHAJIANG_BLACK_SOIL.get()));
        dropSelf(EVBlocks.MARSH_SOIL.get());
        add(EVBlocks.MARSH_SOIL_FARMLAND.get(), createSingleItemTable(EVBlocks.MARSH_SOIL.get()));
        dropSelf(EVBlocks.HUMUS_SOIL.get());
        add(EVBlocks.HUMUS_SOIL_FARMLAND.get(), createSingleItemTable(EVBlocks.HUMUS_SOIL.get()));
        dropSelf(EVBlocks.IRRIGATION_SILTED_SOIL.get());
        add(EVBlocks.IRRIGATION_SILTED_SOIL_FARMLAND.get(), createSingleItemTable(EVBlocks.IRRIGATION_SILTED_SOIL.get()));
        dropSelf(EVBlocks.LOU_SOIL.get());
        add(EVBlocks.LOU_SOIL_FARMLAND.get(), createSingleItemTable(EVBlocks.LOU_SOIL.get()));
        add(EVBlocks.FERTILIZED_FARMLAND.get(), createSingleItemTable(Blocks.DIRT));
        add(EVBlocks.PEAT_SOIL.get(), createSingleItemTable(EVItems.WER_PEAT.get(), ContextIntProviders.between(1, 3)));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return List.of(
                EVBlocks.BLACK_SOIL.get(), EVBlocks.BLACK_SOIL_FARMLAND.get(),
                EVBlocks.SHAJIANG_BLACK_SOIL.get(), EVBlocks.SHAJIANG_BLACK_SOIL_FARMLAND.get(),
                EVBlocks.MARSH_SOIL.get(), EVBlocks.MARSH_SOIL_FARMLAND.get(),
                EVBlocks.HUMUS_SOIL.get(), EVBlocks.HUMUS_SOIL_FARMLAND.get(),
                EVBlocks.IRRIGATION_SILTED_SOIL.get(), EVBlocks.IRRIGATION_SILTED_SOIL_FARMLAND.get(),
                EVBlocks.LOU_SOIL.get(), EVBlocks.LOU_SOIL_FARMLAND.get(),
                EVBlocks.FERTILIZED_FARMLAND.get(),
                EVBlocks.PEAT_SOIL.get()
        );
    }
}
