package com.chinaex123.elementum_valence.common.compat.jade.block;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.blockentity.machine.FluidTankBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public enum FluidTankDataProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final Identifier UID = ElementumValence.id("fluid_tank");
    public static final String FLUID_AMOUNT = "FluidAmount";
    public static final String FLUID_CAPACITY = "FluidCapacity";
    public static final String CREATIVE = "Creative";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof FluidTankBlockEntity tank)) {
            return;
        }
        data.putInt(FLUID_CAPACITY, GasPipeComponentProvider.toInt(tank.getFluidCapacity()));
        data.putInt(FLUID_AMOUNT, tank.getFluidOutput().getAmount());
        data.putBoolean(CREATIVE, tank.getFluidCapacity() >= Integer.MAX_VALUE);
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
