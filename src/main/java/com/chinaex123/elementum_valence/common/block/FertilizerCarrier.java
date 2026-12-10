package com.chinaex123.elementum_valence.common.block;

import net.minecraft.world.level.block.state.BlockState;

public interface FertilizerCarrier {
    FertilizerType getFertilizer(BlockState state);

    default float getFertilizerGrowthMultiplier(BlockState state) {
        return this.getFertilizer(state).getGrowthMultiplier();
    }

    default float getFertilizerHarvestMultiplier(BlockState state) {
        return this.getFertilizer(state).getHarvestMultiplier();
    }

    default boolean fertilizerPreventsTrample(BlockState state) {
        return this.getFertilizer(state).preventsTrample();
    }
}
