package com.chinaex123.elementum_valence.common.block;

import com.chinaex123.elementum_valence.common.blockentity.SoilFarmlandBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

public class VariantFarmlandBlock extends FarmlandBlock implements EntityBlock, FertilizerCarrier {
    public static final EnumProperty<FertilizerType> FERTILIZER = EnumProperty.create("fertilizer", FertilizerType.class);

    public static final int DEFAULT_MAX_HARVESTS = 1000;
    public static final float DEFAULT_HARVEST_MULTIPLIER = 2.0F;
    public static final int NO_HARVEST_LIMIT = -1;

    private final int maxHarvests;
    private final float harvestMultiplier;
    private final float growthSpeedMultiplier;
    private final boolean preventTrample;
    private final boolean growsWithoutLight;
    private final Supplier<? extends Block> degradeTarget;

    public VariantFarmlandBlock(Block baseBlock, int maxHarvests, float harvestMultiplier, float growthSpeedMultiplier,
                                boolean preventTrample, boolean growsWithoutLight, Supplier<? extends Block> degradeTarget,
                                BlockBehaviour.Properties properties) {
        super(baseBlock, properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(MOISTURE, 0).setValue(FERTILIZER, FertilizerType.NONE));
        this.maxHarvests = maxHarvests;
        this.harvestMultiplier = Math.max(0.0F, harvestMultiplier);
        this.growthSpeedMultiplier = Math.max(1.0F, growthSpeedMultiplier);
        this.preventTrample = preventTrample;
        this.growsWithoutLight = growsWithoutLight;
        this.degradeTarget = degradeTarget;
    }

    public int getMaxHarvests() {
        return this.maxHarvests;
    }

    public boolean hasHarvestLimit() {
        return this.maxHarvests > 0;
    }

    public float getHarvestMultiplier() {
        return this.harvestMultiplier;
    }

    public float getHarvestMultiplier(int harvestCount) {
        return this.harvestMultiplier;
    }

    public float getGrowthSpeedMultiplier() {
        return this.growthSpeedMultiplier;
    }

    public boolean preventsTrample() {
        return this.preventTrample;
    }

    public boolean growsWithoutLight() {
        return this.growsWithoutLight;
    }

    public Supplier<? extends Block> getDegradeTarget() {
        return this.degradeTarget;
    }

    public int getRemainingHarvests(int harvestCount) {
        if (!this.hasHarvestLimit()) {
            return 0;
        }
        return Math.max(0, this.maxHarvests - Math.max(0, harvestCount));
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

    public float getHarvestMultiplier(int harvestCount, BlockState state) {
        return this.getHarvestMultiplier(harvestCount) * this.getFertilizer(state).getHarvestMultiplier();
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SoilFarmlandBlockEntity(pos, state);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (this.preventTrample || this.getFertilizer(state).preventsTrample()) {
            return;
        }
        super.fallOn(level, state, pos, entity, fallDistance);
    }
}
