package com.chinaex123.elementum_valence.api.fluid;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.LongSupplier;

public final class FluidBlockItems {

    private record Entry(BlockEntityType<?> type, LongSupplier capacity) {
    }

    private static final Map<Item, Entry> ENTRIES = new HashMap<>();

    public static void register(Item item, BlockEntityType<?> type, LongSupplier capacity) {
        ENTRIES.put(item, new Entry(type, capacity));
    }

    public static void register(RegisterCapabilitiesEvent event, Item item, BlockEntityType<?> type, LongSupplier capacity) {
        register(item, type, capacity);
        event.registerItem(Capabilities.Fluid.ITEM,
                (stack, access) -> new BlockItemFluidHandler(access, type, capacity), item);
    }

    public static void register(RegisterCapabilitiesEvent event, BlockEntityType<?> type, LongSupplier capacity, Item... items) {
        for (Item item : items) {
            register(event, item, type, capacity);
        }
    }

    public static Set<Item> registeredItems() {
        return Set.copyOf(ENTRIES.keySet());
    }

    @Nullable
    public static ResourceHandler<FluidResource> getHandler(ItemStack stack) {
        Entry entry = ENTRIES.get(stack.getItem());
        return entry == null ? null : new BlockItemFluidHandler(ItemAccess.forStack(stack), entry.type(), entry.capacity());
    }
}
