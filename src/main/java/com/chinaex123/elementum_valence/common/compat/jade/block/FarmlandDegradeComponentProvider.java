package com.chinaex123.elementum_valence.common.compat.jade.block;

import com.chinaex123.elementum_valence.common.block.FertilizerCarrier;
import com.chinaex123.elementum_valence.common.block.FertilizerType;
import com.chinaex123.elementum_valence.common.block.VariantFarmlandBlock;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum FarmlandDegradeComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlock() instanceof FertilizerCarrier carrier)) {
            return;
        }
        BlockState state = accessor.getBlockState();
        FertilizerType fertilizer = carrier.getFertilizer(state);
        CompoundTag data = accessor.getServerData();
        int harvestCount = data.getIntOr(FarmlandDegradeDataProvider.HARVEST_COUNT, 0);
        float harvestMultiplier = carrier.getFertilizerHarvestMultiplier(state);
        float growthMultiplier = carrier.getFertilizerGrowthMultiplier(state);
        if (accessor.getBlock() instanceof VariantFarmlandBlock farmland) {
            harvestMultiplier *= farmland.getHarvestMultiplier(harvestCount);
            growthMultiplier *= farmland.getGrowthSpeedMultiplier();
        }
        int harvestBonus = Math.round((harvestMultiplier - 1.0F) * 100.0F);
        int growthBonus = Math.round((growthMultiplier - 1.0F) * 100.0F);
        tooltip.add(Component.translatable("jade.elementum_valence.harvest_bonus", harvestBonus));
        tooltip.add(Component.translatable("jade.elementum_valence.growth_speed", growthBonus));
        if (accessor.getBlock() instanceof VariantFarmlandBlock farmland && farmland.hasHarvestLimit()) {
            int maxHarvests = farmland.getMaxHarvests();
            int remaining = Math.max(0, maxHarvests - Math.max(0, harvestCount));
            tooltip.add(Component.translatable("jade.elementum_valence.farmland_harvests", remaining, maxHarvests));
        }
        if (fertilizer != FertilizerType.NONE) {
            tooltip.add(Component.translatable("jade.elementum_valence.fertilizer",
                    Component.translatable("fertilizer.elementum_valence." + fertilizer.getSerializedName())));
        }
    }

    @Override
    public Identifier getUid() {
        return FarmlandDegradeDataProvider.UID;
    }
}
