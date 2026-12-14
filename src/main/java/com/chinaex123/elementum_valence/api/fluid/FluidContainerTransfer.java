package com.chinaex123.elementum_valence.api.fluid;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

import java.util.function.LongSupplier;
import java.util.function.Predicate;

public final class FluidContainerTransfer {

    public static int drainItemContainer(ResourceHandler<FluidResource> itemHandler,
                                         ResourceHandler<FluidResource> tank, int tankIndex,
                                         LongSupplier capacity, int limit,
                                         @Nullable Predicate<FluidStack> fluidFilter) {
        if (itemHandler == null || itemHandler.size() <= 0) {
            return 0;
        }
        FluidResource resource = itemHandler.getResource(0);
        if (resource.isEmpty()) {
            return 0;
        }
        if (fluidFilter != null && !fluidFilter.test(new FluidStack(resource.getFluid(), 1))) {
            return 0;
        }
        long room = capacity.getAsLong() - tank.getAmountAsLong(tankIndex);
        if (room <= 0) {
            return 0;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int moved = itemHandler.extract(0, resource, (int) Math.min(room, limit), transaction);
            if (moved <= 0) {
                return 0;
            }
            int inserted = tank.insert(tankIndex, resource, moved, transaction);
            if (inserted < moved) {
                return 0;
            }
            transaction.commit();
            return moved;
        }
    }

    public static int fillItemContainer(ResourceHandler<FluidResource> itemHandler,
                                        ResourceHandler<FluidResource> tank, int tankIndex,
                                        int limit) {
        if (itemHandler == null || itemHandler.size() <= 0 || tank.getAmountAsLong(tankIndex) <= 0) {
            return 0;
        }
        FluidResource resource = tank.getResource(tankIndex);
        if (resource.isEmpty()) {
            return 0;
        }
        long room = itemHandler.getCapacityAsLong(0, resource) - itemHandler.getAmountAsLong(0);
        if (room <= 0) {
            return 0;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int moved = tank.extract(tankIndex, resource, (int) Math.min(room, limit), transaction);
            if (moved <= 0) {
                return 0;
            }
            int inserted = itemHandler.insert(0, resource, moved, transaction);
            if (inserted < moved) {
                return 0;
            }
            transaction.commit();
            return moved;
        }
    }

    public static boolean processContainerSlot(Container container, int inputSlot, int outputSlot,
                                               ResourceHandler<FluidResource> tank, int tankIndex,
                                               LongSupplier capacity, int limit,
                                               @Nullable Predicate<FluidStack> fluidFilter,
                                               Runnable onChanged) {
        ItemStack input = container.getItem(inputSlot);
        if (input.isEmpty()) {
            return false;
        }
        ResourceHandler<ItemResource> inventoryHandler = VanillaContainerWrapper.of(container);
        ItemAccess access = ItemAccess.forHandlerIndexStrict(inventoryHandler, inputSlot).oneByOne();
        ResourceHandler<FluidResource> itemHandler = access.getCapability(Capabilities.Fluid.ITEM);
        if (itemHandler == null || itemHandler.size() <= 0) {
            return false;
        }
        int moved = drainItemContainer(itemHandler, tank, tankIndex, capacity, limit, fluidFilter);
        if (moved <= 0) {
            moved = fillItemContainer(itemHandler, tank, tankIndex, limit);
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
