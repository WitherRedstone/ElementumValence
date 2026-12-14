package com.chinaex123.elementum_valence.common.blockentity.pipe;

import com.chinaex123.elementum_valence.common.block.pipe.PipeFaceConfig;
import com.chinaex123.elementum_valence.common.block.pipe.AbstractPipeBlock;
import com.chinaex123.elementum_valence.common.block.pipe.FluidPipeBlock;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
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

import java.util.*;

/**
 * 流体管道方块实体。
 * <p>
 * 相邻的流体管道视作同一网络：总容量为「管道数量 × 单管容量」，
 * 流体在网络成员间共享存取。
 */
public class FluidPipeBlockEntity extends BlockEntity implements ResourceHandler<FluidResource> , PipeFaceConfig {
    private int disconnectedMask;

    public static final int CAPACITY = 4000;
    private final int capacity;
    private static final int MAX_NETWORK_SIZE = 1024;

    private FluidStack fluid = FluidStack.EMPTY;
    private List<FluidPipeBlockEntity> network;
    private long networkScanTick = -1L;

    public FluidPipeBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.FLUID_PIPE.get(), pos, state);
        this.capacity = state.getBlock() instanceof AbstractPipeBlock pipeBlock ? pipeBlock.getPipeCapacity() : CAPACITY;
    }

    public static void serverTick(FluidPipeBlockEntity pipe, ServerLevel level) {
        BlockPos pos = pipe.getBlockPos();
        List<FluidPipeBlockEntity> net = pipe.network();
        long capacity = pipe.networkCapacity(net);
        long total = 0L;
        for (FluidPipeBlockEntity member : net) {
            total += member.fluid.getAmount();
        }
        Fluid networkFluid = pipe.networkFluid(net);

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            if (level.getBlockState(neighborPos).getBlock() instanceof FluidPipeBlock) {
                continue;
            }
            if (!pipe.getBlockState().getValue(FluidPipeBlock.EXTRACTS[direction.ordinal()])) {
                continue;
            }
            ResourceHandler<FluidResource> handler = level.getCapability(Capabilities.Fluid.BLOCK, neighborPos,
                    direction.getOpposite());
            if (handler == null) {
                continue;
            }
            if (total >= capacity) {
                continue;
            }
            try (Transaction transaction = Transaction.openRoot()) {
                for (int i = 0; i < handler.size(); i++) {
                    FluidResource resource = handler.getResource(i);
                    if (resource.isEmpty()) {
                        continue;
                    }
                    if (networkFluid != null && resource.getFluid() != networkFluid) {
                        continue;
                    }
                    int amount = (int) Math.min(capacity, capacity - total);
                    if (amount <= 0) {
                        break;
                    }
                    int taken = handler.extract(i, resource, amount, transaction);
                    if (taken > 0) {
                        int inserted = pipe.insert(0, resource, taken, transaction);
                        if (inserted == taken) {
                            transaction.commit();
                            total += inserted;
                            networkFluid = resource.getFluid();
                        }
                    }
                    break;
                }
            }
        }

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            if (level.getBlockState(neighborPos).getBlock() instanceof FluidPipeBlock) {
                continue;
            }
            ResourceHandler<FluidResource> handler = level.getCapability(Capabilities.Fluid.BLOCK, neighborPos,
                    direction.getOpposite());
            if (handler == null) {
                continue;
            }
            boolean extractFace = pipe.getBlockState().getValue(FluidPipeBlock.EXTRACTS[direction.ordinal()]);
            if (extractFace) {
                continue;
            }
            if (networkFluid == null || total <= 0L) {
                continue;
            }
            FluidResource resource = FluidResource.of(new FluidStack(networkFluid, 1));
            try (Transaction transaction = Transaction.openRoot()) {
                int remaining = (int) Math.min(capacity, total);
                int insertedTotal = 0;
                for (int i = 0; i < handler.size() && remaining > 0; i++) {
                    int inserted = handler.insert(i, resource, remaining, transaction);
                    if (inserted > 0) {
                        remaining -= inserted;
                        insertedTotal += inserted;
                    }
                }
                if (insertedTotal > 0) {
                    int extracted = pipe.extract(0, resource, insertedTotal, transaction);
                    if (extracted == insertedTotal) {
                        transaction.commit();
                        total -= extracted;
                    }
                }
            }
        }
    }

    public List<FluidPipeBlockEntity> network() {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return List.of(this);
        }
        long now = serverLevel.getGameTime();
        if (this.network != null && this.networkScanTick == now) {
            return this.network;
        }

        List<FluidPipeBlockEntity> members = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        seen.add(this.worldPosition);
        queue.add(this.worldPosition);

        while (!queue.isEmpty() && members.size() < MAX_NETWORK_SIZE) {
            BlockPos current = queue.poll();
            if (!serverLevel.isLoaded(current)) {
                continue;
            }
            if (!(serverLevel.getBlockEntity(current) instanceof FluidPipeBlockEntity member)) {
                continue;
            }
            members.add(member);
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = current.relative(direction);
                BlockState currentState = serverLevel.getBlockState(current);
                BlockState neighborState = serverLevel.getBlockState(neighbor);
                if (seen.add(neighbor)
                        && currentState.getValue(FluidPipeBlock.CONNECTIONS[direction.ordinal()])
                        && neighborState.getBlock() instanceof FluidPipeBlock
                        && neighborState.getValue(FluidPipeBlock.CONNECTIONS[direction.getOpposite().ordinal()])) {
                    queue.add(neighbor);
                }
            }
        }

        if (members.isEmpty()) {
            members.add(this);
        }
        for (FluidPipeBlockEntity member : members) {
            member.network = members;
            member.networkScanTick = now;
        }
        return members;
    }

    private Fluid networkFluid(List<FluidPipeBlockEntity> members) {
        for (FluidPipeBlockEntity member : members) {
            if (!member.fluid.isEmpty()) {
                return member.fluid.getFluid();
            }
        }
        return null;
    }

    private long networkTotal() {
        long total = 0L;
        for (FluidPipeBlockEntity member : this.network()) {
            total += member.fluid.getAmount();
        }
        return total;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        Fluid fluidType = this.networkFluid(this.network());
        return fluidType == null ? FluidResource.of(FluidStack.EMPTY) : FluidResource.of(new FluidStack(fluidType, 1));
    }

    @Override
    public long getAmountAsLong(int index) {
        return this.networkTotal();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return this.networkCapacity(this.network());
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        if (resource.isEmpty()) {
            return false;
        }
        Fluid fluidType = this.networkFluid(this.network());
        return fluidType == null || fluidType == resource.getFluid();
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0) {
            return 0;
        }
        List<FluidPipeBlockEntity> net = this.network();
        Fluid fluidType = this.networkFluid(net);
        if (fluidType != null && fluidType != resource.getFluid()) {
            return 0;
        }
        long capacity = this.networkCapacity(net);
        long total = 0L;
        for (FluidPipeBlockEntity member : net) {
            total += member.fluid.getAmount();
        }
        int toInsert = (int) Math.min((long) amount, capacity - total);
        if (toInsert <= 0) {
            return 0;
        }
        int remaining = toInsert;
        for (FluidPipeBlockEntity member : net) {
            if (remaining <= 0) {
                break;
            }
            int memberRoom = member.capacity - member.fluid.getAmount();
            if (memberRoom <= 0) {
                continue;
            }
            int moved = Math.min(remaining, memberRoom);
            if (member.fluid.isEmpty()) {
                member.fluid = new FluidStack(resource.getFluid(), moved);
            } else {
                member.fluid.grow(moved);
            }
            member.setChanged();
            remaining -= moved;
        }
        return toInsert - remaining;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0) {
            return 0;
        }
        List<FluidPipeBlockEntity> net = this.network();
        Fluid fluidType = this.networkFluid(net);
        if (fluidType == null || fluidType != resource.getFluid()) {
            return 0;
        }
        int remaining = amount;
        for (FluidPipeBlockEntity member : net) {
            if (remaining <= 0) {
                break;
            }
            if (member.fluid.isEmpty() || member.fluid.getFluid() != fluidType) {
                continue;
            }
            int moved = Math.min(remaining, member.fluid.getAmount());
            if (moved <= 0) {
                continue;
            }
            member.fluid.shrink(moved);
            if (member.fluid.isEmpty()) {
                member.fluid = FluidStack.EMPTY;
            }
            member.setChanged();
            remaining -= moved;
        }
        return amount - remaining;
    }

    @Override
    public boolean isFaceDisconnected(net.minecraft.core.Direction direction) {
        return (this.disconnectedMask & (1 << direction.ordinal())) != 0;
    }

    @Override
    public void setFaceDisconnected(net.minecraft.core.Direction direction, boolean disconnected) {
        int bit = 1 << direction.ordinal();
        if (disconnected) {
            this.disconnectedMask |= bit;
        } else {
            this.disconnectedMask &= ~bit;
        }
        this.setChanged();
    }

    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Disconnected", this.disconnectedMask);
        if (!this.fluid.isEmpty()) {
            output.putInt("FluidId", BuiltInRegistries.FLUID.getId(this.fluid.getFluid()));
            output.putInt("FluidAmount", this.fluid.getAmount());
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.disconnectedMask = input.getIntOr("Disconnected", 0);
        int fluidId = input.getIntOr("FluidId", -1);
        int amount = input.getIntOr("FluidAmount", 0);
        Fluid fluid = fluidId >= 0 ? BuiltInRegistries.FLUID.byId(fluidId) : null;
        this.fluid = fluid == null || amount <= 0 ? FluidStack.EMPTY : new FluidStack(fluid, amount);
    }

    private long networkCapacity(List<? extends FluidPipeBlockEntity> net) {
        long sum = 0L;
        for (FluidPipeBlockEntity member : net) {
            sum += member.capacity;
        }
        return sum;
    }
}
