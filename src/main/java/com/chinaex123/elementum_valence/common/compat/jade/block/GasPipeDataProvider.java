package com.chinaex123.elementum_valence.common.compat.jade.block;

import com.chinaex123.elementum_core.api.gas.GasStack;
import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.blockentity.pipe.GasPipeBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public enum GasPipeDataProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final Identifier UID = ElementumValence.id("gas_pipe");
    public static final String GAS_KEY = "GasKey";
    public static final String GAS_AMOUNT = "GasAmount";
    public static final String GAS_CAPACITY = "GasCapacity";
    public static final String GAS_TINT = "GasTint";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof GasPipeBlockEntity pipe)) {
            return;
        }
        data.putInt(GAS_CAPACITY, GasPipeComponentProvider.toInt(pipe.getTankCapacity(0)));
        GasStack gas = pipe.getGas();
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
