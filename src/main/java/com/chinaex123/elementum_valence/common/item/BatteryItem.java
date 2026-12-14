package com.chinaex123.elementum_valence.common.item;

import com.chinaex123.elementum_valence.common.init.EVDataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

public class BatteryItem extends EnergyBarItem {

    private final long capacity;
    private final long rechargePerTick;
    private final boolean creative;

    public BatteryItem(Properties properties, long capacity, long rechargePerTick) {
        this(properties, capacity, rechargePerTick, false);
    }

    private BatteryItem(Properties properties, long capacity, long rechargePerTick, boolean creative) {
        super(properties);
        this.capacity = capacity;
        this.rechargePerTick = rechargePerTick;
        this.creative = creative;
    }

    public static BatteryItem creative(Properties properties) {
        return new BatteryItem(properties, Long.MAX_VALUE, 0L, true);
    }

    public EnergyHandler createEnergyHandler(ItemAccess access) {
        return new ItemBatteryEnergyHandler(access, this.capacity, this.creative);
    }

    public long getCapacity() {
        return this.capacity;
    }

    public long getRechargePerTick() {
        return this.rechargePerTick;
    }

    public boolean isCreative() {
        return this.creative;
    }

    public long getStored(ItemStack stack) {
        if (this.creative) {
            return this.capacity;
        }
        return Math.clamp(stack.getOrDefault(EVDataComponents.ENERGY.get(), 0L), 0L, this.capacity);
    }

    public void setStored(ItemStack stack, long value) {
        if (this.creative) {
            return;
        }
        stack.set(EVDataComponents.ENERGY.get(), Math.clamp(value, 0L, this.capacity));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        recharge(stack);
    }

    public void recharge(ItemStack stack) {
        if (this.creative || this.rechargePerTick <= 0) {
            return;
        }
        long stored = getStored(stack);
        if (stored >= this.capacity) {
            return;
        }
        setStored(stack, Math.min(this.capacity, stored + this.rechargePerTick));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return this.capacity > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        if (this.capacity <= 0) {
            return 0;
        }
        long stored = getStored(stack);
        return (int) Math.round(13.0D * stored / this.capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x3DFF4A;
    }
}
