package com.chinaex123.elementum_valence.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public class FertilizedFarmlandBlock extends FarmlandBlock implements FertilizerCarrier {
    public static final EnumProperty<FertilizerType> FERTILIZER = EnumProperty.create("fertilizer", FertilizerType.class);

    public FertilizedFarmlandBlock(BlockBehaviour.Properties properties) {
        super(Blocks.DIRT, properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(MOISTURE, 0).setValue(FERTILIZER, FertilizerType.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FERTILIZER);
    }

    @Override
    public FertilizerType getFertilizer(BlockState state) {
        return state.getValue(FERTILIZER);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (this.getFertilizer(state).preventsTrample()) {
            return;
        }
        super.fallOn(level, state, pos, entity, fallDistance);
    }
}
