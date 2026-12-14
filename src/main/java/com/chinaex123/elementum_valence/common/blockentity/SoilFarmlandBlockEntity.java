package com.chinaex123.elementum_valence.common.blockentity;

import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class SoilFarmlandBlockEntity extends BlockEntity {
    private static final String HARVEST_COUNT_KEY = "HarvestCount";

    private int harvestCount;

    public SoilFarmlandBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.SOIL_FARMLAND.get(), pos, state);
    }

    public int getHarvestCount() {
        return this.harvestCount;
    }

    public void setHarvestCount(int harvestCount) {
        this.harvestCount = Math.max(0, harvestCount);
    }

    public int addHarvest() {
        this.harvestCount = Math.max(0, this.harvestCount) + 1;
        this.setChanged();
        return this.harvestCount;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.harvestCount = Math.max(0, input.getIntOr(HARVEST_COUNT_KEY, 0));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt(HARVEST_COUNT_KEY, this.harvestCount);
    }
}
