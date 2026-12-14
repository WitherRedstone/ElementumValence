package com.chinaex123.elementum_valence.api.gas;

import com.chinaex123.elementum_core.api.gas.GasStack;
import com.chinaex123.elementum_core.api.gas.IGasHandler;
import com.chinaex123.elementum_core.api.gas.IGasProvider;
import com.chinaex123.elementum_core.init.ECCapabilities;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import org.jetbrains.annotations.Nullable;

public final class GasContainerTransfer {

    public static int drainItemContainer(IGasHandler itemHandler, IGasHandler tank, int limit,
                                         @Nullable java.util.function.Predicate<GasStack> gasFilter) {
        if (itemHandler == null || itemHandler.getTanks() <= 0 || tank == null || tank.getTanks() <= 0) {
            return 0;
        }
        GasStack inItem = itemHandler.getGasInTank(0);
        if (inItem.isEmpty()) {
            return 0;
        }
        if (gasFilter != null && !gasFilter.test(inItem)) {
            return 0;
        }
        int accepted = tank.insertGas(new GasStack(inItem.gas(), Math.min(inItem.amount(), limit)),
                IGasProvider.Action.SIMULATE);
        if (accepted <= 0) {
            return 0;
        }
        GasStack extracted = itemHandler.extractGas(new GasStack(inItem.gas(), accepted), IGasProvider.Action.EXECUTE);
        if (extracted.isEmpty()) {
            return 0;
        }
        GasStack inserted = new GasStack(extracted.gas(),
                tank.insertGas(extracted, IGasProvider.Action.EXECUTE));
        return inserted.amount();
    }

    public static int fillItemContainer(IGasHandler itemHandler, IGasHandler tank, int limit) {
        if (itemHandler == null || itemHandler.getTanks() <= 0 || tank == null || tank.getTanks() <= 0) {
            return 0;
        }
        GasStack inTank = tank.getGasInTank(0);
        if (inTank.isEmpty()) {
            return 0;
        }
        long room = itemHandler.getTankCapacity(0) - itemHandler.getGasInTank(0).amount();
        if (room <= 0) {
            return 0;
        }
        int accepted = itemHandler.insertGas(
                new GasStack(inTank.gas(), (int) Math.min(Math.min(room, limit), inTank.amount())),
                IGasProvider.Action.SIMULATE);
        if (accepted <= 0) {
            return 0;
        }
        GasStack extracted = tank.extractGas(new GasStack(inTank.gas(), accepted), IGasProvider.Action.EXECUTE);
        if (extracted.isEmpty()) {
            return 0;
        }
        return itemHandler.insertGas(extracted, IGasProvider.Action.EXECUTE);
    }

    public static boolean processContainerSlot(Container container, int inputSlot, int outputSlot,
                                               IGasHandler tank, int limit,
                                               @Nullable java.util.function.Predicate<GasStack> gasFilter,
                                               Runnable onChanged) {
        if (tank == null) {
            return false;
        }
        ItemStack input = container.getItem(inputSlot);
        if (input.isEmpty()) {
            return false;
        }
        ItemAccess access = ItemAccess.forHandlerIndexStrict(VanillaContainerWrapper.of(container), inputSlot).oneByOne();
        IGasHandler itemHandler = access.getCapability(ECCapabilities.GAS_ITEM);
        if (itemHandler == null || itemHandler.getTanks() <= 0) {
            return false;
        }
        int moved = drainItemContainer(itemHandler, tank, limit, gasFilter);
        if (moved <= 0) {
            moved = fillItemContainer(itemHandler, tank, limit);
        }
        if (moved <= 0) {
            return false;
        }
        ItemStack updated = container.getItem(inputSlot);
        if (!updated.isEmpty() && canPlaceInSlot(container, outputSlot, updated)) {
            container.setItem(inputSlot, ItemStack.EMPTY);
            pushToSlot(container, outputSlot, updated);
        }
        onChanged.run();
        return true;
    }

    private static boolean canPlaceInSlot(Container container, int slot, ItemStack result) {
        ItemStack existing = container.getItem(slot);
        if (existing.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(existing, result)
                && existing.getCount() + result.getCount() <= existing.getMaxStackSize();
    }

    private static void pushToSlot(Container container, int slot, ItemStack result) {
        ItemStack existing = container.getItem(slot);
        if (existing.isEmpty()) {
            container.setItem(slot, result.copy());
            return;
        }
        if (ItemStack.isSameItemSameComponents(existing, result)
                && existing.getCount() + result.getCount() <= existing.getMaxStackSize()) {
            existing.grow(result.getCount());
        }
    }
}
