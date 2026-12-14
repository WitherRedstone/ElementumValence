package com.chinaex123.elementum_valence.api.energy;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.function.LongSupplier;

public class BlockItemEnergyHandler implements EnergyHandler {

    public static final String ENERGY_KEY = "Energy";

    private final ItemStack stack;
    private final BlockEntityType<?> type;
    private final LongSupplier capacity;

    public BlockItemEnergyHandler(ItemStack stack, BlockEntityType<?> type, LongSupplier capacity) {
        this.stack = stack;
        this.type = type;
        this.capacity = capacity;
    }

    private CompoundTag readTag() {
        TypedEntityData<BlockEntityType<?>> data = this.stack.get(DataComponents.BLOCK_ENTITY_DATA);
        return data == null ? new CompoundTag() : data.getUnsafe();
    }

    private void writeStored(long stored) {
        CompoundTag tag = readTag().copy();
        tag.putLong(ENERGY_KEY, Math.clamp(stored, 0L, this.capacity.getAsLong()));
        this.stack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(this.type, tag));
    }

    @Override
    public long getAmountAsLong() {
        TypedEntityData<BlockEntityType<?>> data = this.stack.get(DataComponents.BLOCK_ENTITY_DATA);
        return data == null ? 0L : Math.max(0L, data.getUnsafe().getLongOr(ENERGY_KEY, 0L));
    }

    @Override
    public long getCapacityAsLong() {
        return this.capacity.getAsLong();
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        if (amount <= 0) {
            return 0;
        }
        long stored = getAmountAsLong();
        int moved = (int) Math.min(amount, this.capacity.getAsLong() - stored);
        if (moved <= 0) {
            return 0;
        }
        writeStored(stored + moved);
        return moved;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        if (amount <= 0) {
            return 0;
        }
        long stored = getAmountAsLong();
        int moved = (int) Math.min(amount, stored);
        if (moved <= 0) {
            return 0;
        }
        writeStored(stored - moved);
        return moved;
    }
}
