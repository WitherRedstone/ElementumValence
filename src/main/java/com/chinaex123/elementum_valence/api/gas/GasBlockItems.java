package com.chinaex123.elementum_valence.api.gas;

import com.chinaex123.elementum_core.api.gas.IGasHandler;
import com.chinaex123.elementum_core.init.ECCapabilities;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.LongSupplier;

public final class GasBlockItems {

    private record Entry(BlockEntityType<?> type, LongSupplier capacity) {
    }

    private static final Map<Item, Entry> ENTRIES = new HashMap<>();

    public static void register(Item item, BlockEntityType<?> type, LongSupplier capacity) {
        ENTRIES.put(item, new Entry(type, capacity));
    }

    public static void register(RegisterCapabilitiesEvent event, Item item, BlockEntityType<?> type, LongSupplier capacity) {
        register(item, type, capacity);
        event.registerItem(ECCapabilities.GAS_ITEM,
                (stack, access) -> new BlockItemGasHandler(access, type, capacity), item);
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
    public static IGasHandler getHandler(ItemStack stack) {
        Entry entry = ENTRIES.get(stack.getItem());
        return entry == null ? null : new BlockItemGasHandler(ItemAccess.forStack(stack), entry.type(), entry.capacity());
    }
}
