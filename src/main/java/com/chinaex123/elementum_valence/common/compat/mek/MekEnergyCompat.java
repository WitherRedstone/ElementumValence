package com.chinaex123.elementum_valence.common.compat.mek;

import com.chinaex123.elementum_valence.api.energy.BlockItemEnergyHandler;
import com.chinaex123.elementum_valence.api.energy.EnergyCompat;
import com.chinaex123.elementum_valence.api.energy.EnergyCompats;
import com.chinaex123.elementum_valence.common.blockentity.machine.EnergyCellBlockEntity;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import com.chinaex123.elementum_valence.common.init.EVItems;
import mekanism.api.Action;
import mekanism.api.energy.IStrictEnergyHandler;
import mekanism.common.integration.energy.EnergyCompatUtils;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

public final class MekEnergyCompat implements EnergyCompat {

    private static final long FE_PER_J = 2L;
    private static final long J_PER_FE = 5L;
    private static boolean registered;

    public static void init(RegisterCapabilitiesEvent event) {
        if (!registered) {
            registered = true;
            EnergyCompats.register(new MekEnergyCompat());
        }
        EnergyCompatUtils.registerItemCapabilities(event, EVItems.ENERGY_CELL.get(),
                (stack, context) -> new FeToStrictHandler(new BlockItemEnergyHandler(
                        stack, EVBlockEntities.ENERGY_CELL.get(), () -> (long) EnergyCellBlockEntity.defaultCapacity())));
        EnergyCompatUtils.registerItemCapabilities(event, EVItems.CREATIVE_ENERGY_CELL.get(),
                (stack, context) -> new FeToStrictHandler(new BlockItemEnergyHandler(
                        stack, EVBlockEntities.CREATIVE_ENERGY_CELL.get(), () -> (long) Integer.MAX_VALUE)));
    }

    @Override
    public @Nullable EnergyHandler getHandler(ItemStack stack) {
        IStrictEnergyHandler strict = EnergyCompatUtils.getStrictEnergyHandler(stack);
        return strict == null ? null : new StrictToFeHandler(strict);
    }

    private static long feToJoule(long fe) {
        return fe * J_PER_FE / FE_PER_J;
    }

    private static long jouleToFe(long joule) {
        return joule * FE_PER_J / J_PER_FE;
    }

    private record StrictToFeHandler(IStrictEnergyHandler strict) implements EnergyHandler {

        @Override
        public long getAmountAsLong() {
            return jouleToFe(Math.max(0L, this.strict.getEnergy(0)));
        }

        @Override
        public long getCapacityAsLong() {
            return jouleToFe(Math.max(0L, this.strict.getMaxEnergy(0)));
        }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            if (amount <= 0) {
                return 0;
            }
            long before = this.strict.getEnergy(0);
            this.strict.insertEnergy(0, feToJoule(amount), Action.EXECUTE);
            long gained = Math.max(0L, this.strict.getEnergy(0) - before);
            return (int) Math.clamp(amount, 0L, jouleToFe(gained));
        }

        @Override
        public int extract(int amount, TransactionContext transaction) {
            if (amount <= 0) {
                return 0;
            }
            long before = this.strict.getEnergy(0);
            this.strict.extractEnergy(0, feToJoule(amount), Action.EXECUTE);
            long lost = Math.max(0L, before - this.strict.getEnergy(0));
            return (int) Math.clamp(amount, 0L, jouleToFe(lost));
        }
    }

    private record FeToStrictHandler(EnergyHandler fe) implements IStrictEnergyHandler {

        @Override
        public int getEnergyContainerCount() {
            return 1;
        }

        @Override
        public long getEnergy(int index) {
            return index == 0 ? feToJoule(this.fe.getAmountAsLong()) : 0L;
        }

        @Override
        public void setEnergy(int index, long energy) {
        }

        @Override
        public long getMaxEnergy(int index) {
            return index == 0 ? feToJoule(this.fe.getCapacityAsLong()) : 0L;
        }

        @Override
        public long getNeededEnergy(int index) {
            return Math.max(0L, getMaxEnergy(index) - getEnergy(index));
        }

        @Override
        public long insertEnergy(int index, long amount, Action action) {
            if (index != 0 || amount <= 0) {
                return 0L;
            }
            long room = Math.max(0L, this.fe.getCapacityAsLong() - this.fe.getAmountAsLong());
            long feAmount = Math.min(jouleToFe(amount), room);
            if (feAmount <= 0) {
                return 0L;
            }
            if (action == Action.SIMULATE) {
                return feToJoule(feAmount);
            }
            try (Transaction transaction = Transaction.openRoot()) {
                int moved = this.fe.insert((int) Math.min(feAmount, Integer.MAX_VALUE), transaction);
                if (moved > 0) {
                    transaction.commit();
                }
                return feToJoule(moved);
            }
        }

        @Override
        public long extractEnergy(int index, long amount, Action action) {
            if (index != 0 || amount <= 0) {
                return 0L;
            }
            long available = Math.max(0L, this.fe.getAmountAsLong());
            long feAmount = Math.min(jouleToFe(amount), available);
            if (feAmount <= 0) {
                return 0L;
            }
            if (action == Action.SIMULATE) {
                return feToJoule(feAmount);
            }
            try (Transaction transaction = Transaction.openRoot()) {
                int moved = this.fe.extract((int) Math.min(feAmount, Integer.MAX_VALUE), transaction);
                if (moved > 0) {
                    transaction.commit();
                }
                return feToJoule(moved);
            }
        }
    }
}
