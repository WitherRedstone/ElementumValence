package com.chinaex123.elementum_valence.data;

import com.chinaex123.elementum_valence.common.block.pipe.AbstractPipeBlock;
import com.chinaex123.elementum_valence.common.init.EVBlocks;
import com.chinaex123.elementum_valence.common.init.EVItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ModBlockLootProvider extends BlockLootSubProvider {

    private static final Set<Block> SPECIAL_DROPS = Set.of(
            EVBlocks.BLACK_SOIL_FARMLAND.get(),
            EVBlocks.SHAJIANG_BLACK_SOIL_FARMLAND.get(),
            EVBlocks.MARSH_SOIL_FARMLAND.get(),
            EVBlocks.HUMUS_SOIL_FARMLAND.get(),
            EVBlocks.IRRIGATION_SILTED_SOIL_FARMLAND.get(),
            EVBlocks.LOU_SOIL_FARMLAND.get(),
            EVBlocks.FERTILIZED_FARMLAND.get(),
            EVBlocks.PEAT_SOIL.get()
    );

    public ModBlockLootProvider(LootTableSubProvider.Context context) {
        super(Set.of(), FeatureFlags.DEFAULT_FLAGS, context);
    }

    @Override
    protected void generate() {
        add(EVBlocks.BLACK_SOIL_FARMLAND.get(), createSingleItemTable(EVBlocks.BLACK_SOIL.get()));
        add(EVBlocks.SHAJIANG_BLACK_SOIL_FARMLAND.get(), createSingleItemTable(EVBlocks.SHAJIANG_BLACK_SOIL.get()));
        add(EVBlocks.MARSH_SOIL_FARMLAND.get(), createSingleItemTable(EVBlocks.MARSH_SOIL.get()));
        add(EVBlocks.HUMUS_SOIL_FARMLAND.get(), createSingleItemTable(EVBlocks.HUMUS_SOIL.get()));
        add(EVBlocks.IRRIGATION_SILTED_SOIL_FARMLAND.get(), createSingleItemTable(EVBlocks.IRRIGATION_SILTED_SOIL.get()));
        add(EVBlocks.LOU_SOIL_FARMLAND.get(), createSingleItemTable(EVBlocks.LOU_SOIL.get()));
        add(EVBlocks.FERTILIZED_FARMLAND.get(), createSingleItemTable(Blocks.DIRT));
        add(EVBlocks.PEAT_SOIL.get(), createSingleItemTable(EVItems.WER_PEAT.get(), ContextIntProviders.between(1, 3)));
        add(EVBlocks.LARGE_SOLAR_PANEL_EXTENSION.get(), LootTable.lootTable());

        for (Block block : allBlocks()) {
            if (SPECIAL_DROPS.contains(block)) {
                continue;
            }
            if (block == EVBlocks.LARGE_SOLAR_PANEL_EXTENSION.get()) {
                continue;
            }
            if (block instanceof AbstractPipeBlock) {
                dropSelf(block);
            } else if (block instanceof EntityBlock) {
                add(block, machineDrop(block));
            } else {
                dropSelf(block);
            }
        }
    }

    private LootTable.Builder machineDrop(Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ContextIntProviders.exactly(1))
                .add(LootItem.lootTableItem(block).apply(
                        CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                .include(DataComponents.BLOCK_ENTITY_DATA))));
    }

    private List<Block> allBlocks() {
        List<Block> list = new ArrayList<>();
        for (var holder : EVBlocks.BLOCKS.getEntries()) {
            list.add(holder.get());
        }
        return list;
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return allBlocks();
    }
}
