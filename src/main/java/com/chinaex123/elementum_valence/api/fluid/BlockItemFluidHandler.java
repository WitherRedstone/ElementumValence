package com.chinaex123.elementum_valence.api.fluid;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.function.LongSupplier;

public class BlockItemFluidHandler implements ResourceHandler<FluidResource> {

    private final ItemAccess access;
    private final BlockEntityType<?> type;
    private final LongSupplier capacity;
    private final Item validItem;

    public BlockItemFluidHandler(ItemAccess access, BlockEntityType<?> type, LongSupplier capacity) {
        this.access = access;
        this.type = type;
        this.capacity = capacity;
        this.validItem = access.getResource().getItem();
    }

    private CompoundTag readTag() {
        TypedEntityData<BlockEntityType<?>> data = this.access.getResource().get(DataComponents.BLOCK_ENTITY_DATA);
        return data == null ? new CompoundTag() : data.getUnsafe().copy();
    }

    private FluidResource fluid() {
        if (!this.access.getResource().is(this.validItem)) {
            return FluidResource.EMPTY;
        }
        CompoundTag tag = readTag();
        int amount = tag.getIntOr("FluidAmount", 0);
        String id = tag.getStringOr("FluidId", "");
        if (amount <= 0 || id.isEmpty()) {
            return FluidResource.EMPTY;
        }
        Identifier fluidId = Identifier.tryParse(id);
        if (fluidId == null) {
            return FluidResource.EMPTY;
        }
        Fluid fluid = BuiltInRegistries.FLUID.getValue(fluidId);
        return fluid == null ? FluidResource.EMPTY : FluidResource.of(fluid);
    }

    private boolean writeFluid(FluidResource resource, long amount, TransactionContext transaction) {
        ItemResource res = this.access.getResource();
        if (!res.is(this.validItem)) {
            return false;
        }
        int count = this.access.getAmount();
        if (count <= 0) {
            return false;
        }
        CompoundTag tag = this.readTag();
        tag.remove("FluidOutput");
        if (resource.isEmpty() || amount <= 0) {
            tag.remove("FluidId");
            tag.remove("FluidAmount");
        } else {
            tag.putString("FluidId", BuiltInRegistries.FLUID.getKey(resource.getFluid()).toString());
            tag.putInt("FluidAmount", (int) Math.min(amount, Integer.MAX_VALUE));
        }
        ItemResource updated = res.with(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(this.type, tag));
        return this.access.exchange(updated, count, transaction) > 0;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        return index == 0 ? this.fluid() : FluidResource.EMPTY;
    }

    @Override
    public long getAmountAsLong(int index) {
        if (index != 0) {
            return 0L;
        }
        return Math.max(0L, this.readTag().getIntOr("FluidAmount", 0));
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return index == 0 ? this.capacity.getAsLong() : 0L;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return index == 0 && !resource.isEmpty();
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (index != 0 || resource.isEmpty() || amount <= 0) {
            return 0;
        }
        FluidResource current = this.fluid();
        if (!current.isEmpty() && !current.equals(resource)) {
            return 0;
        }
        long stored = current.isEmpty() ? 0L : this.getAmountAsLong(0);
        long moved = Math.min(amount, this.capacity.getAsLong() - stored);
        if (moved <= 0) {
            return 0;
        }
        return this.writeFluid(resource, stored + moved, transaction) ? (int) moved : 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (index != 0 || resource.isEmpty() || amount <= 0) {
            return 0;
        }
        FluidResource current = this.fluid();
        if (current.isEmpty() || !current.equals(resource)) {
            return 0;
        }
        long stored = this.getAmountAsLong(0);
        int moved = (int) Math.min(amount, stored);
        if (moved <= 0) {
            return 0;
        }
        long remaining = stored - moved;
        return this.writeFluid(remaining > 0 ? current : FluidResource.EMPTY, remaining, transaction) ? moved : 0;
    }
}
