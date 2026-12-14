package com.chinaex123.elementum_valence.common.compat.jade.block;

import com.chinaex123.elementum_valence.ElementumValence;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum FluidTankComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(FluidTankDataProvider.FLUID_CAPACITY)) {
            return;
        }
        int capacity = data.getIntOr(FluidTankDataProvider.FLUID_CAPACITY, 0);
        if (data.getBooleanOr(FluidTankDataProvider.CREATIVE, false) || capacity >= Integer.MAX_VALUE) {
            tooltip.add(Component.translatable("tooltip.elementum_valence.unlimited").withStyle(ChatFormatting.WHITE));
        }
    }

    @Override
    public Identifier getUid() {
        return ElementumValence.id("fluid_tank");
    }
}
