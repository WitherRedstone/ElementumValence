package com.chinaex123.elementum_valence.api.gas;

import com.chinaex123.elementum_core.api.gas.Gas;
import com.chinaex123.elementum_core.api.gas.GasStack;
import com.chinaex123.elementum_core.api.gas.IGasHandler;
import com.chinaex123.elementum_core.api.gas.IGasProvider;
import com.chinaex123.elementum_core.init.ECGas;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.function.LongSupplier;

public class BlockItemGasHandler implements IGasHandler {

    private final ItemAccess access;
    private final BlockEntityType<?> type;
    private final LongSupplier capacity;
    private final Item validItem;

    public BlockItemGasHandler(ItemAccess access, BlockEntityType<?> type, LongSupplier capacity) {
        this.access = access;
        this.type = type;
        this.capacity = capacity;
        this.validItem = access.getResource().getItem();
    }

    private CompoundTag readTag() {
        TypedEntityData<BlockEntityType<?>> data = this.access.getResource().get(DataComponents.BLOCK_ENTITY_DATA);
        return data == null ? new CompoundTag() : data.getUnsafe().copy();
    }

    private GasStack readGas() {
        if (!this.access.getResource().is(this.validItem)) {
            return GasStack.EMPTY;
        }
        CompoundTag tag = readTag();
        int amount = tag.getIntOr("GasAmount", 0);
        String id = tag.getStringOr("GasId", "");
        if (amount <= 0 || id.isEmpty()) {
            return GasStack.EMPTY;
        }
        Identifier gasId = Identifier.tryParse(id);
        if (gasId == null) {
            return GasStack.EMPTY;
        }
        Gas gas = gasById(gasId);
        return gas == null ? GasStack.EMPTY : new GasStack(gas, amount);
    }

    private boolean writeGas(GasStack gas) {
        ItemResource res = this.access.getResource();
        if (!res.is(this.validItem)) {
            return false;
        }
        int count = this.access.getAmount();
        if (count <= 0) {
            return false;
        }
        CompoundTag tag = this.readTag();
        if (gas.isEmpty()) {
            tag.remove("GasId");
            tag.remove("GasAmount");
            tag.remove("GasName");
        } else {
            Identifier id = idOf(gas.gas());
            if (id == null) {
                return false;
            }
            tag.putString("GasId", id.toString());
            tag.putString("GasName", gas.gas().getTranslationKey());
            tag.putInt("GasAmount", gas.amount());
        }
        ItemResource updated = res.with(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(this.type, tag));
        return this.access.exchange(updated, count, null) > 0;
    }

    private static Gas gasById(Identifier id) {
        for (DeferredHolder<Gas, ? extends Gas> holder : ECGas.GASES.getEntries()) {
            if (holder.getId().equals(id)) {
                return holder.get();
            }
        }
        return null;
    }

    private static @org.jetbrains.annotations.Nullable Identifier idOf(Gas gas) {
        for (DeferredHolder<Gas, ? extends Gas> holder : ECGas.GASES.getEntries()) {
            if (holder.get() == gas) {
                return holder.getId();
            }
        }
        return null;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public GasStack getGasInTank(int tank) {
        return tank == 0 ? this.readGas() : GasStack.EMPTY;
    }

    @Override
    public long getTankCapacity(int tank) {
        return tank == 0 ? this.capacity.getAsLong() : 0L;
    }

    @Override
    public boolean isGasValid(int tank, GasStack stack) {
        if (tank != 0 || stack.isEmpty()) {
            return false;
        }
        GasStack current = this.readGas();
        return current.isEmpty() || current.is(stack);
    }

    @Override
    public int insertGas(GasStack stack, IGasProvider.Action action) {
        if (!this.isGasValid(0, stack)) {
            return 0;
        }
        GasStack current = this.readGas();
        long stored = current.isEmpty() ? 0L : current.amount();
        long room = this.capacity.getAsLong() - stored;
        if (room <= 0) {
            return 0;
        }
        int accepted = (int) Math.min(stack.amount(), room);
        if (accepted <= 0) {
            return 0;
        }
        if (action == IGasProvider.Action.EXECUTE) {
            return this.writeGas(new GasStack(stack.gas(), (int) (stored + accepted))) ? accepted : 0;
        }
        return accepted;
    }

    @Override
    public GasStack extractGas(long amount, IGasProvider.Action action) {
        GasStack current = this.readGas();
        if (current.isEmpty() || amount <= 0) {
            return GasStack.EMPTY;
        }
        return this.extractGas(new GasStack(current.gas(), (int) Math.min(amount, current.amount())), action);
    }

    @Override
    public GasStack extractGas(GasStack stack, IGasProvider.Action action) {
        if (stack.isEmpty()) {
            return GasStack.EMPTY;
        }
        GasStack current = this.readGas();
        if (current.isEmpty() || !current.is(stack)) {
            return GasStack.EMPTY;
        }
        int taken = Math.min(stack.amount(), current.amount());
        if (taken <= 0) {
            return GasStack.EMPTY;
        }
        if (action == IGasProvider.Action.EXECUTE) {
            int remaining = current.amount() - taken;
            if (!this.writeGas(remaining > 0 ? new GasStack(current.gas(), remaining) : GasStack.EMPTY)) {
                return GasStack.EMPTY;
            }
        }
        return new GasStack(current.gas(), taken);
    }
}
