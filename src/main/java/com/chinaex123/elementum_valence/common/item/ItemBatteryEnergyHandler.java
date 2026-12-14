package com.chinaex123.elementum_valence.common.item;

import com.chinaex123.elementum_valence.common.init.EVDataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class ItemBatteryEnergyHandler implements EnergyHandler {

    private static final DataComponentType<Long> ENERGY = EVDataComponents.ENERGY.get();

    private final ItemAccess access;
    private final Item validItem;
    private final long capacity;
    private final boolean creative;

    public ItemBatteryEnergyHandler(ItemAccess access, BatteryItem battery, boolean creative) {
        this.access = access;
        this.validItem = access.getResource().getItem();
        this.capacity = battery.getCapacity();
        this.creative = creative;
    }

    @Override
    public long getAmountAsLong() {
        if (this.creative) {
            return this.capacity;
        }
        ItemResource resource = this.access.getResource();
        if (!resource.is(this.validItem)) {
            return 0L;
        }
        return Math.clamp(resource.getOrDefault(ENERGY, 0L), 0L, this.capacity) * this.access.getAmount();
    }

    @Override
    public long getCapacityAsLong() {
        if (this.creative) {
            return this.capacity;
        }
        ItemResource resource = this.access.getResource();
        if (!resource.is(this.validItem)) {
            return 0L;
        }
        return this.capacity * this.access.getAmount();
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        if (amount <= 0) {
            return 0;
        }
        if (this.creative) {
            return amount;
        }
        int count = this.access.getAmount();
        if (count <= 0) {
            return 0;
        }
        ItemResource resource = this.access.getResource();
        if (!resource.is(this.validItem)) {
            return 0;
        }
        long stored = resource.getOrDefault(ENERGY, 0L);
        long perItem = Math.clamp(this.capacity - stored, 0L, amount / count);
        if (perItem <= 0) {
            return 0;
        }
        ItemResource updated = resource.with(ENERGY, stored + perItem);
        return (int) (perItem * this.access.exchange(updated, count, transaction));
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        if (amount <= 0) {
            return 0;
        }
        if (this.creative) {
            return amount;
        }
        int count = this.access.getAmount();
        if (count <= 0) {
            return 0;
        }
        ItemResource resource = this.access.getResource();
        if (!resource.is(this.validItem)) {
            return 0;
        }
        long stored = resource.getOrDefault(ENERGY, 0L);
        long perItem = Math.min(amount / count, stored);
        if (perItem <= 0) {
            return 0;
        }
        ItemResource updated = resource.with(ENERGY, stored - perItem);
        return (int) (perItem * this.access.exchange(updated, count, transaction));
    }
}
