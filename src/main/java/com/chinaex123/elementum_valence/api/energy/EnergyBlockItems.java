package com.chinaex123.elementum_valence.api.energy;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.LongSupplier;

public final class EnergyBlockItems {

    private record Entry(BlockEntityType<?> type, LongSupplier capacity) {
    }

    private static final Map<Item, Entry> ENTRIES = new HashMap<>();

    public static void register(Item item, BlockEntityType<?> type, LongSupplier capacity) {
        ENTRIES.put(item, new Entry(type, capacity));
    }

    public static Set<Item> registeredItems() {
        return Set.copyOf(ENTRIES.keySet());
    }

    @Nullable
    public static EnergyHandler getHandler(ItemStack stack) {
        Entry entry = ENTRIES.get(stack.getItem());
        return entry == null ? null : new BlockItemEnergyHandler(stack, entry.type(), entry.capacity());
    }
}
