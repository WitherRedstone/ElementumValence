package com.chinaex123.elementum_valence.common.compat.jade.block;

import com.chinaex123.elementum_core.api.gas.GasStack;
import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.blockentity.machine.GasTankBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public enum GasTankDataProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final Identifier UID = ElementumValence.id("gas_tank");
    public static final String GAS_KEY = "GasKey";
    public static final String GAS_AMOUNT = "GasAmount";
    public static final String GAS_CAPACITY = "GasCapacity";
    public static final String GAS_TINT = "GasTint";
    public static final String CREATIVE = "Creative";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof GasTankBlockEntity tank)) {
            return;
        }
        data.putInt(GAS_CAPACITY, GasPipeComponentProvider.toInt(tank.getGasCapacity()));
        data.putBoolean(CREATIVE, tank.getGasCapacity() >= Integer.MAX_VALUE);
        GasStack gas = tank.getGasOutput();
        if (gas.isEmpty()) {
            data.putInt(GAS_AMOUNT, 0);
            return;
        }
        data.putInt(GAS_AMOUNT, gas.amount());
        data.putString(GAS_KEY, gas.getTranslationKey());
        data.putInt(GAS_TINT, gas.gas().getTint());
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
