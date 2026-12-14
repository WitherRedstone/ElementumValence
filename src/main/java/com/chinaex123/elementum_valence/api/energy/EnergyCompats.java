package com.chinaex123.elementum_valence.api.energy;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class EnergyCompats {

    private static final List<EnergyCompat> COMPATS = new CopyOnWriteArrayList<>();

    public static void register(EnergyCompat compat) {
        if (compat != null) {
            COMPATS.add(compat);
        }
    }

    @Nullable
    public static EnergyHandler find(ItemStack stack) {
        for (EnergyCompat compat : COMPATS) {
            EnergyHandler handler = compat.getHandler(stack);
            if (handler != null) {
                return handler;
            }
        }
        return null;
    }
}
