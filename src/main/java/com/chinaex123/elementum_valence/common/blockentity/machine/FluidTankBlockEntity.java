package com.chinaex123.elementum_valence.common.blockentity.machine;

import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.api.machine.MachineSpec;
import com.chinaex123.elementum_valence.common.config.EVServerConfig;
import com.chinaex123.elementum_valence.client.menu.FluidTankMenu;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import com.chinaex123.elementum_valence.common.util.machine.IOMode;
import com.chinaex123.elementum_valence.common.util.machine.IOType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

public class FluidTankBlockEntity extends AbstractMachineBlockEntity {

    public static int defaultCapacity() {
        return EVServerConfig.FLUID_TANK_CAPACITY.get();
    }
    private static final int TRANSFER_PER_TICK = 1000;

    protected final FluidStacksResourceHandler tank;
    protected final int capacity;

    public FluidTankBlockEntity(BlockPos pos, BlockState state) {
        this(EVBlockEntities.FLUID_TANK.get(), pos, state, defaultCapacity());
    }

    protected FluidTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacity) {
        super(type, pos, state, new MachineSpec(0, capacity, 0, 1, 1, 6, false, false));
        this.capacity = capacity;
        this.tank = new FluidStacksResourceHandler(1, capacity) {
            @Override
            protected void onContentsChanged(int index, FluidStack stack) {
                FluidTankBlockEntity.this.syncMirror(stack);
                FluidTankBlockEntity.this.setChanged();
            }
        };
        for (Direction direction : Direction.values()) {
            this.setIOMode(direction, IOType.FLUID, IOMode.BOTH);
        }
    }

    protected boolean isCreative() {
        return false;
    }

    private void syncMirror(FluidStack stack) {
        this.fluidOutput = stack == null || stack.isEmpty() ? FluidStack.EMPTY : stack.copy();
    }

    @Override
    protected void processRecipe(ServerLevel level, BlockPos pos) {
        this.topUpCreativeTank();
        this.fluidOutput = this.getFluidForRender();
        this.transferInput();
        this.topUpCreativeTank();
    }

    private void topUpCreativeTank() {
        if (!this.isCreative()) {
            return;
        }
        FluidResource resource = this.tank.getResource(0);
        if (resource.isEmpty()) {
            return;
        }
        long capacity = this.tank.getCapacityAsLong(0, resource);
        if (capacity > 0 && this.tank.getAmountAsLong(0) < capacity) {
            this.tank.set(0, resource, (int) Math.min(capacity, Integer.MAX_VALUE));
        }
    }

    @Override
    public FluidStack getFluidOutput() {
        return this.getFluidForRender();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        this.fluidOutput = this.getFluidForRender();
        super.saveAdditional(output);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
        }
    }

    public FluidStack getFluidForRender() {
        FluidResource resource = this.tank.getResource(0);
        long amount = this.tank.getAmountAsLong(0);
        if (resource.isEmpty() || amount <= 0) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(resource.getFluid(), (int) Math.min(amount, Integer.MAX_VALUE));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.tank.set(0, FluidResource.of(this.fluidOutput), this.fluidOutput.getAmount());
    }

    @Override
    public @Nullable ResourceHandler<FluidResource> fluidHandler(@Nullable Direction side) {
        if (side == null) {
            return this.tank;
        }
        IOMode mode = this.getIOMode(side, IOType.FLUID);
        if (mode == IOMode.NONE) {
            return null;
        }
        return new TankHandler(this.tank, mode);
    }

    private void transferInput() {
        ItemStack input = this.getInput(0);
        if (input.isEmpty()) {
            return;
        }
        ItemAccess access = ItemAccess.forStack(input).oneByOne();
        ResourceHandler<FluidResource> handler = access.getCapability(Capabilities.Fluid.ITEM);
        if (handler == null || handler.size() <= 0) {
            return;
        }
        int moved = this.drainItemContainer(handler);
        if (moved <= 0) {
            moved = this.fillItemContainer(handler);
        }
        if (moved <= 0) {
            return;
        }
        ItemStack updated = access.getResource().toStack(access.getAmount());
        this.inventory.setItem(0, updated);
        if (this.canPlaceResult(updated)) {
            this.inventory.setItem(0, ItemStack.EMPTY);
            this.pushResult(updated);
        }
        this.setChanged();
    }

    public int drainItemContainer(ResourceHandler<FluidResource> handler) {
        if (handler == null || handler.size() <= 0) {
            return 0;
        }
        FluidResource resource = handler.getResource(0);
        if (resource.isEmpty()) {
            return 0;
        }
        if (!this.canAcceptFluid(new FluidStack(resource.getFluid(), 1))) {
            return 0;
        }
        long room = (long) this.capacity - this.tank.getAmountAsLong(0);
        if (room <= 0) {
            return 0;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int moved = handler.extract(0, resource, (int) Math.min(room, TRANSFER_PER_TICK), transaction);
            if (moved <= 0) {
                return 0;
            }
            int inserted = this.tank.insert(0, resource, moved, transaction);
            if (inserted < moved) {
                return 0;
            }
            transaction.commit();
            this.setChanged();
            return moved;
        }
    }

    public int fillItemContainer(ResourceHandler<FluidResource> handler) {
        if (handler == null || handler.size() <= 0 || this.tank.getAmountAsLong(0) <= 0) {
            return 0;
        }
        FluidResource resource = this.tank.getResource(0);
        if (resource.isEmpty()) {
            return 0;
        }
        long room = handler.getCapacityAsLong(0, resource) - handler.getAmountAsLong(0);
        if (room <= 0) {
            return 0;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int moved = this.tank.extract(0, resource, (int) Math.min(room, TRANSFER_PER_TICK), transaction);
            if (moved <= 0) {
                return 0;
            }
            int inserted = handler.insert(0, resource, moved, transaction);
            if (inserted < moved) {
                return 0;
            }
            transaction.commit();
            this.setChanged();
            return moved;
        }
    }

    public String getFluidId() {
        return this.tank.getAmountAsLong(0) <= 0 ? ""
                : BuiltInRegistries.FLUID.getKey(this.tank.getResource(0).getFluid()).toString();
    }

    @Override
    public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("block.elementum_valence.fluid_tank");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FluidTankMenu(containerId, playerInventory,
                this.inventory, this.upgradeInventory, this.data);
    }

    private record TankHandler(FluidStacksResourceHandler tank, IOMode mode) implements ResourceHandler<FluidResource> {

        @Override
        public int size() {
            return this.tank.size();
        }

        @Override
        public FluidResource getResource(int index) {
            return this.tank.getResource(index);
        }

        @Override
        public long getAmountAsLong(int index) {
            return this.tank.getAmountAsLong(index);
        }

        @Override
        public long getCapacityAsLong(int index, FluidResource resource) {
            return this.tank.getCapacityAsLong(index, resource);
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return this.tank.isValid(index, resource);
        }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
            if (this.mode != IOMode.INPUT && this.mode != IOMode.BOTH) {
                return 0;
            }
            return this.tank.insert(index, resource, amount, transaction);
        }

        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
            if (this.mode != IOMode.OUTPUT && this.mode != IOMode.BOTH) {
                return 0;
            }
            return this.tank.extract(index, resource, amount, transaction);
        }
    }
}
