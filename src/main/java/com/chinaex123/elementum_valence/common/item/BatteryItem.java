package com.chinaex123.elementum_valence.common.item;

import com.chinaex123.elementum_valence.common.config.EVServerConfig;
import com.chinaex123.elementum_valence.common.init.EVDataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

public class BatteryItem extends EnergyBarItem {

    private final String configId;
    private final long capacityFallback;
    private final long rechargeFallback;
    private final boolean creative;

    public BatteryItem(Properties properties, String configId, long capacityFallback, long rechargeFallback) {
        this(properties, configId, capacityFallback, rechargeFallback, false);
    }

    private BatteryItem(Properties properties, String configId, long capacityFallback, long rechargeFallback, boolean creative) {
        super(properties.stacksTo(1));
        this.configId = configId;
        this.capacityFallback = capacityFallback;
        this.rechargeFallback = rechargeFallback;
        this.creative = creative;
    }

    public static BatteryItem creative(Properties properties) {
        return new BatteryItem(properties, null, Long.MAX_VALUE, 0L, true);
    }

    public EnergyHandler createEnergyHandler(ItemAccess access) {
        return new ItemBatteryEnergyHandler(access, this, this.creative);
    }

    public long getCapacity() {
        if (this.creative) {
            return Long.MAX_VALUE;
        }
        if (this.configId != null) {
            try {
                return EVServerConfig.batteryCapacity(this.configId);
            } catch (IllegalStateException notLoadedYet) {
                return this.capacityFallback;
            }
        }
        return this.capacityFallback;
    }

    public long getRechargePerTick() {
        if (this.creative) {
            return 0L;
        }
        if (this.configId != null) {
            try {
                return EVServerConfig.batteryRecharge(this.configId);
            } catch (IllegalStateException notLoadedYet) {
                return this.rechargeFallback;
            }
        }
        return this.rechargeFallback;
    }

    public boolean isCreative() {
        return this.creative;
    }

    public ItemStack createFullStack() {
        ItemStack stack = new ItemStack(this);
        if (!this.creative) {
            setStored(stack, getCapacity());
        }
        return stack;
    }

    public long getStored(ItemStack stack) {
        if (this.creative) {
            return getCapacity();
        }
        return Math.clamp(stack.getOrDefault(EVDataComponents.ENERGY.get(), 0L), 0L, getCapacity());
    }

    public void setStored(ItemStack stack, long value) {
        if (this.creative) {
            return;
        }
        stack.set(EVDataComponents.ENERGY.get(), Math.clamp(value, 0L, getCapacity()));
    }

    public boolean isFull(ItemStack stack) {
        long capacity = getCapacity();
        if (this.creative || capacity <= 0) {
            return true;
        }
        return getStored(stack) >= capacity;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        if (!slotChanged && ItemStack.matchesIgnoringComponents(oldStack, newStack,
                type -> type == EVDataComponents.ENERGY.get())) {
            return false;
        }
        return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        if (entity instanceof Player player && player.hasInfiniteMaterials()) {
            return;
        }
        recharge(stack);
    }

    public void recharge(ItemStack stack) {
        long perTick = getRechargePerTick();
        if (this.creative || perTick <= 0) {
            return;
        }
        long capacity = getCapacity();
        long stored = getStored(stack);
        if (stored >= capacity) {
            return;
        }
        setStored(stack, Math.min(capacity, stored + perTick));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getCapacity() > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        long capacity = getCapacity();
        if (capacity <= 0) {
            return 0;
        }
        return (int) Math.round(13.0D * getStored(stack) / capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x3DFF4A;
    }
}
