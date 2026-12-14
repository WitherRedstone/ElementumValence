package com.chinaex123.elementum_valence.common.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class LouSoilFarmlandBlock extends VariantFarmlandBlock {

    public static final float HARVEST_BONUS_PER_HARVEST = 0.05F;
    public static final float MAX_HARVEST_MULTIPLIER = 4.0F;

    public LouSoilFarmlandBlock(Block baseBlock, BlockBehaviour.Properties properties) {
        super(baseBlock, NO_HARVEST_LIMIT, 1.0F, 2.0F, false, false, () -> baseBlock, properties);
    }

    @Override
    public float getHarvestMultiplier(int harvestCount) {
        return Math.min(1.0F + HARVEST_BONUS_PER_HARVEST * Math.max(0, harvestCount), MAX_HARVEST_MULTIPLIER);
    }
}
