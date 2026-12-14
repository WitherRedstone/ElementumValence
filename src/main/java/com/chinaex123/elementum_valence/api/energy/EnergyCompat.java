package com.chinaex123.elementum_valence.api.energy;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.jetbrains.annotations.Nullable;

public interface EnergyCompat {

    @Nullable
    EnergyHandler getHandler(ItemStack stack);
}
