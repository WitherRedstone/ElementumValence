package com.chinaex123.elementum_valence.blockentity.pipe;

import com.chinaex123.elementum_valence.block.pipe.FluidPipeBlock;
import com.chinaex123.elementum_valence.init.EVBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 流体管道方块实体。
 */
public class FluidPipeBlockEntity extends BlockEntity implements ResourceHandler<FluidResource> {
    public static final int CAPACITY = 4_000;
    public static final int TRANSFER_RATE = 512;

    private FluidStack fluid = FluidStack.EMPTY;

    public FluidPipeBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.FLUID_PIPE.get(), pos, state);
    }

    public static void serverTick(FluidPipeBlockEntity pipe, ServerLevel level) {
        BlockPos pos = pipe.getBlockPos();
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (neighborState.getBlock() instanceof FluidPipeBlock) {
                if (level.getBlockEntity(neighborPos) instanceof FluidPipeBlockEntity other) {
                    if (!pipe.fluid.isEmpty() && !other.fluid.isEmpty()
                            && pipe.fluid.getFluid() == other.fluid.getFluid()) {
                        int difference = pipe.fluid.getAmount() - other.fluid.getAmount();
                        if (difference > 1) {
                            int amount = Math.min(Math.min(difference / 2, TRANSFER_RATE), CAPACITY - other.fluid.getAmount());
                            if (amount > 0) {
                                pipe.fluid.shrink(amount);
                                other.fluid.grow(amount);
                                pipe.setChanged();
                                other.setChanged();
                            }
                        }
                    }
                }
                continue;
            }
            ResourceHandler<FluidResource> handler = level.getCapability(Capabilities.Fluid.BLOCK, neighborPos,
                    direction.getOpposite());
            if (handler == null) {
                continue;
            }
            boolean extractFace = pipe.getBlockState().getValue(FluidPipeBlock.EXTRACTS[direction.ordinal()]);
            if (extractFace) {
                int room = CAPACITY - pipe.fluid.getAmount();
                if (room <= 0) {
                    continue;
                }
                try (Transaction transaction = Transaction.openRoot()) {
                    for (int i = 0; i < handler.size(); i++) {
                        FluidResource resource = handler.getResource(i);
                        if (resource.isEmpty()) {
                            continue;
                        }
                        int amount = Math.min(TRANSFER_RATE, room);
                        int taken = handler.extract(i, resource, amount, transaction);
                        if (taken > 0) {
                            pipe.fluid = new FluidStack(resource.getFluid(), taken);
                            transaction.commit();
                            pipe.setChanged();
                        }
                        break;
                    }
                }
            } else if (!pipe.fluid.isEmpty()) {
                FluidResource resource = FluidResource.of(pipe.fluid);
                try (Transaction transaction = Transaction.openRoot()) {
                    int remaining = Math.min(TRANSFER_RATE, pipe.fluid.getAmount());
                    int insertedTotal = 0;
                    for (int i = 0; i < handler.size() && remaining > 0; i++) {
                        int inserted = handler.insert(i, resource, remaining, transaction);
                        if (inserted > 0) {
                            remaining -= inserted;
                            insertedTotal += inserted;
                        }
                    }
                    if (insertedTotal > 0) {
                        pipe.fluid.shrink(insertedTotal);
                        if (pipe.fluid.isEmpty()) {
                            pipe.fluid = FluidStack.EMPTY;
                        }
                        transaction.commit();
                        pipe.setChanged();
                    }
                }
            }
        }
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        return FluidResource.of(this.fluid);
    }

    @Override
    public long getAmountAsLong(int index) {
        return this.fluid.getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return CAPACITY;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return !resource.isEmpty();
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0) {
            return 0;
        }
        if (!this.fluid.isEmpty() && this.fluid.getFluid() != resource.getFluid()) {
            return 0;
        }
        int inserted = Math.min(amount, CAPACITY - this.fluid.getAmount());
        if (inserted <= 0) {
            return 0;
        }
        if (this.fluid.isEmpty()) {
            this.fluid = new FluidStack(resource.getFluid(), inserted);
        } else {
            this.fluid.grow(inserted);
        }
        this.setChanged();
        return inserted;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (this.fluid.isEmpty() || amount <= 0 || resource.isEmpty()
                || this.fluid.getFluid() != resource.getFluid()) {
            return 0;
        }
        int taken = Math.min(amount, this.fluid.getAmount());
        this.fluid.shrink(taken);
        this.setChanged();
        return taken;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!this.fluid.isEmpty()) {
            output.putInt("FluidId", BuiltInRegistries.FLUID.getId(this.fluid.getFluid()));
            output.putInt("FluidAmount", this.fluid.getAmount());
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        int fluidId = input.getIntOr("FluidId", -1);
        int amount = input.getIntOr("FluidAmount", 0);
        Fluid fluid = fluidId >= 0 ? BuiltInRegistries.FLUID.byId(fluidId) : null;
        this.fluid = fluid == null || amount <= 0 ? FluidStack.EMPTY : new FluidStack(fluid, amount);
    }
}
