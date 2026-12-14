package com.chinaex123.elementum_valence.api.energy;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

public final class ItemEnergyHelper {

    @Nullable
    public static EnergyHandler getHandler(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        EnergyHandler nativeHandler = EnergyBlockItems.getHandler(stack);
        if (nativeHandler != null) {
            return nativeHandler;
        }
        EnergyHandler handler = ItemAccess.forStack(stack).getCapability(Capabilities.Energy.ITEM);
        return handler != null ? handler : EnergyCompats.find(stack);
    }

    public static boolean isEnergyItem(ItemStack stack) {
        return getHandler(stack) != null;
    }

    public static long getStored(ItemStack stack) {
        EnergyHandler handler = getHandler(stack);
        return handler == null ? 0L : handler.getAmountAsLong();
    }

    public static long getCapacity(ItemStack stack) {
        EnergyHandler handler = getHandler(stack);
        return handler == null ? 0L : handler.getCapacityAsLong();
    }

    public static int receive(ItemStack stack, int amount) {
        return transfer(stack, amount, true);
    }

    public static int extract(ItemStack stack, int amount) {
        return transfer(stack, amount, false);
    }

    private static int transfer(ItemStack stack, int amount, boolean insert) {
        if (amount <= 0) {
            return 0;
        }
        EnergyHandler handler = getHandler(stack);
        if (handler == null) {
            return 0;
        }
        int moved;
        try (Transaction transaction = Transaction.openRoot()) {
            moved = insert ? handler.insert(amount, transaction) : handler.extract(amount, transaction);
            if (moved > 0) {
                transaction.commit();
            }
        }
        return moved;
    }
}
