package com.chinaex123.elementum_valence.common.compat.jade.block;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.block.FertilizerCarrier;
import com.chinaex123.elementum_valence.common.block.VariantFarmlandBlock;
import com.chinaex123.elementum_valence.common.blockentity.SoilFarmlandBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public enum FarmlandDegradeDataProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final Identifier UID = ElementumValence.id("farmland_degrade");
    public static final String HARVEST_COUNT = "HarvestCount";
    public static final String MAX_HARVESTS = "MaxHarvests";
    public static final String FERTILIZER = "Fertilizer";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        BlockState state = accessor.getBlockState();
        if (accessor.getBlock() instanceof FertilizerCarrier carrier) {
            data.putString(FERTILIZER, carrier.getFertilizer(state).getSerializedName());
        }
        if (!(accessor.getBlock() instanceof VariantFarmlandBlock farmland)) {
            return;
        }
        if (!(accessor.getBlockEntity() instanceof SoilFarmlandBlockEntity soil)) {
            return;
        }
        data.putInt(HARVEST_COUNT, soil.getHarvestCount());
        data.putInt(MAX_HARVESTS, farmland.getMaxHarvests());
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
