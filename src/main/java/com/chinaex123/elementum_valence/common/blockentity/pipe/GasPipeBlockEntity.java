package com.chinaex123.elementum_valence.common.blockentity.pipe;

import com.chinaex123.elementum_core.api.gas.Gas;
import com.chinaex123.elementum_core.api.gas.GasStack;
import com.chinaex123.elementum_core.api.gas.IGasHandler;
import com.chinaex123.elementum_core.api.gas.IGasProvider;
import com.chinaex123.elementum_core.api.radiation.ECRadiationManager;
import com.chinaex123.elementum_core.init.ECCapabilities;
import com.chinaex123.elementum_core.init.ECGas;
import com.chinaex123.elementum_valence.common.block.pipe.PipeFaceConfig;
import com.chinaex123.elementum_valence.common.block.pipe.AbstractPipeBlock;
import com.chinaex123.elementum_valence.common.block.pipe.GasPipeBlock;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * 气体管道方块实体。
 * <p>
 * 相邻的气体管道视作同一网络：总容量为「管道数量 × 单管容量」，
 * 气体在网络成员间共享存取。
 */
public class GasPipeBlockEntity extends BlockEntity implements IGasHandler , PipeFaceConfig {
    private int disconnectedMask;

    public static final int CAPACITY = 4000;
    private final int capacity;
    private static final int MAX_NETWORK_SIZE = 1024;

    private GasStack gas = GasStack.EMPTY;
    private List<GasPipeBlockEntity> network;
    private long networkScanTick = -1L;

    public GasPipeBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.GAS_PIPE.get(), pos, state);
        this.capacity = state.getBlock() instanceof AbstractPipeBlock pipeBlock ? pipeBlock.getPipeCapacity() : CAPACITY;
    }

    public static void serverTick(GasPipeBlockEntity pipe, ServerLevel level) {
        BlockPos pos = pipe.getBlockPos();
        List<GasPipeBlockEntity> net = pipe.network();
        long capacity = pipe.networkCapacity(net);
        long total = 0L;
        for (GasPipeBlockEntity member : net) {
            total += member.gas.amount();
        }
        Gas networkGas = pipe.networkGasType(net);

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            if (level.getBlockState(neighborPos).getBlock() instanceof GasPipeBlock) {
                continue;
            }
            if (!pipe.getBlockState().getValue(GasPipeBlock.EXTRACTS[direction.ordinal()])) {
                continue;
            }
            IGasHandler handler = level.getCapability(ECCapabilities.GAS, neighborPos, direction.getOpposite());
            if (handler == null) {
                continue;
            }
            long room = capacity - total;
            if (room <= 0L) {
                continue;
            }
            int amount = (int) Math.min(capacity, room);
            GasStack taken = networkGas == null
                    ? handler.extractGas(amount, IGasProvider.Action.EXECUTE)
                    : handler.extractGas(new GasStack(networkGas, amount), IGasProvider.Action.EXECUTE);
            if (!taken.isEmpty()) {
                int inserted = pipe.insertGas(taken, IGasProvider.Action.EXECUTE);
                if (inserted > 0) {
                    total += inserted;
                    if (networkGas == null) {
                        networkGas = taken.gas();
                    }
                }
            }
        }

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            if (level.getBlockState(neighborPos).getBlock() instanceof GasPipeBlock) {
                continue;
            }
            IGasHandler handler = level.getCapability(ECCapabilities.GAS, neighborPos, direction.getOpposite());
            if (handler == null) {
                continue;
            }
            boolean extractFace = pipe.getBlockState().getValue(GasPipeBlock.EXTRACTS[direction.ordinal()]);
            if (extractFace) {
                continue;
            }
            if (networkGas == null || total <= 0L) {
                continue;
            }
            int amount = (int) Math.min(capacity, total);
            int accepted = handler.insertGas(new GasStack(networkGas, amount), IGasProvider.Action.EXECUTE);
            if (accepted > 0) {
                int extracted = pipe.extractGas(new GasStack(networkGas, accepted), IGasProvider.Action.EXECUTE).amount();
                total -= extracted;
            }
        }
    }

    public List<GasPipeBlockEntity> network() {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return List.of(this);
        }
        long now = serverLevel.getGameTime();
        if (this.network != null && this.networkScanTick == now) {
            return this.network;
        }

        List<GasPipeBlockEntity> members = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        seen.add(this.worldPosition);
        queue.add(this.worldPosition);

        while (!queue.isEmpty() && members.size() < MAX_NETWORK_SIZE) {
            BlockPos current = queue.poll();
            if (!serverLevel.isLoaded(current)) {
                continue;
            }
            if (!(serverLevel.getBlockEntity(current) instanceof GasPipeBlockEntity member)) {
                continue;
            }
            members.add(member);
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = current.relative(direction);
                BlockState currentState = serverLevel.getBlockState(current);
                BlockState neighborState = serverLevel.getBlockState(neighbor);
                if (seen.add(neighbor)
                        && currentState.getValue(GasPipeBlock.CONNECTIONS[direction.ordinal()])
                        && neighborState.getBlock() instanceof GasPipeBlock
                        && neighborState.getValue(GasPipeBlock.CONNECTIONS[direction.getOpposite().ordinal()])) {
                    queue.add(neighbor);
                }
            }
        }

        if (members.isEmpty()) {
            members.add(this);
        }
        for (GasPipeBlockEntity member : members) {
            member.network = members;
            member.networkScanTick = now;
        }
        return members;
    }

    @Nullable
    private Gas networkGasType(List<GasPipeBlockEntity> members) {
        for (GasPipeBlockEntity member : members) {
            if (!member.gas.isEmpty()) {
                return member.gas.gas();
            }
        }
        return null;
    }

    public GasStack networkGas() {
        List<GasPipeBlockEntity> net = this.network();
        Gas gasType = this.networkGasType(net);
        if (gasType == null) {
            return GasStack.EMPTY;
        }
        long total = 0L;
        for (GasPipeBlockEntity member : net) {
            total += member.gas.amount();
        }
        return new GasStack(gasType, (int) Math.min(total, Integer.MAX_VALUE));
    }

    private long networkTotal() {
        long total = 0L;
        for (GasPipeBlockEntity member : this.network()) {
            total += member.gas.amount();
        }
        return total;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public GasStack getGasInTank(int tank) {
        return this.networkGas();
    }

    public GasStack getGas() {
        return this.gas;
    }

    @Override
    public long getTankCapacity(int tank) {
        return this.networkCapacity(this.network());
    }

    @Override
    public boolean isGasValid(int tank, GasStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Gas gasType = this.networkGasType(this.network());
        return gasType == null || gasType == stack.gas();
    }

    @Override
    public int insertGas(GasStack stack, IGasProvider.Action action) {
        if (stack.isEmpty() || !this.isGasValid(0, stack)) {
            return 0;
        }
        List<GasPipeBlockEntity> net = this.network();
        long capacity = this.networkCapacity(net);
        long total = 0L;
        for (GasPipeBlockEntity member : net) {
            total += member.gas.amount();
        }
        int toInsert = (int) Math.min((long) stack.amount(), capacity - total);
        if (toInsert <= 0) {
            return 0;
        }
        if (action == IGasProvider.Action.SIMULATE) {
            return toInsert;
        }
        int remaining = toInsert;
        for (GasPipeBlockEntity member : net) {
            if (remaining <= 0) {
                break;
            }
            int memberRoom = member.capacity - member.gas.amount();
            if (memberRoom <= 0) {
                continue;
            }
            int moved = Math.min(remaining, memberRoom);
            if (member.gas.isEmpty()) {
                member.gas = new GasStack(stack.gas(), moved);
            } else {
                member.gas = member.gas.grow(moved);
            }
            member.setChanged();
            remaining -= moved;
        }
        return toInsert - remaining;
    }

    @Override
    public GasStack extractGas(long amount, IGasProvider.Action action) {
        if (amount <= 0L) {
            return GasStack.EMPTY;
        }
        Gas gasType = this.networkGasType(this.network());
        if (gasType == null) {
            return GasStack.EMPTY;
        }
        return this.extractGas(new GasStack(gasType, (int) Math.min(amount, Integer.MAX_VALUE)), action);
    }

    @Override
    public GasStack extractGas(GasStack stack, IGasProvider.Action action) {
        if (stack.isEmpty() || !this.isGasValid(0, stack)) {
            return GasStack.EMPTY;
        }
        List<GasPipeBlockEntity> net = this.network();
        Gas gasType = this.networkGasType(net);
        if (gasType == null || gasType != stack.gas()) {
            return GasStack.EMPTY;
        }
        int remaining = Math.min(stack.amount(), Integer.MAX_VALUE);
        int taken = 0;
        for (GasPipeBlockEntity member : net) {
            if (remaining <= 0) {
                break;
            }
            if (member.gas.isEmpty() || member.gas.gas() != gasType) {
                continue;
            }
            int moved = Math.min(remaining, member.gas.amount());
            if (moved <= 0) {
                continue;
            }
            if (action == IGasProvider.Action.EXECUTE) {
                member.gas = member.gas.shrink(moved);
                member.setChanged();
            }
            taken += moved;
            remaining -= moved;
        }
        return taken <= 0 ? GasStack.EMPTY : new GasStack(gasType, taken);
    }

    @Nullable
    private static Identifier gasId(Gas gas) {
        for (var holder : ECGas.GASES.getEntries()) {
            if (holder.get() == gas) {
                return holder.getId();
            }
        }
        return null;
    }

    @Override
    public void setRemoved() {
        if (this.level instanceof ServerLevel serverLevel && !this.gas.isEmpty()
                && !(this.level.getBlockState(this.worldPosition).getBlock()
                instanceof GasPipeBlock)) {
            ECRadiationManager.leakGas(serverLevel, this.worldPosition, this.gas, 20 * 60 * 5);
        }
        super.setRemoved();
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (!this.gas.isEmpty()) {
            Identifier id = gasId(this.gas.gas());
            if (id != null) {
                tag.putString("Gas", id.toString());
                tag.putInt("GasAmount", this.gas.amount());
            }
        }
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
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
        if (!this.gas.isEmpty()) {
            Identifier id = gasId(this.gas.gas());
            if (id != null) {
                output.store("Gas", Identifier.CODEC, id);
                output.putInt("GasAmount", this.gas.amount());
            }
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.disconnectedMask = input.getIntOr("Disconnected", 0);
        this.gas = GasStack.EMPTY;
        input.read("Gas", Identifier.CODEC).ifPresent(id -> {
            int amount = input.getIntOr("GasAmount", 0);
            if (amount <= 0) {
                return;
            }
            for (var holder : ECGas.GASES.getEntries()) {
                if (holder.getId().equals(id)) {
                    this.gas = new GasStack(holder.get(), amount);
                    break;
                }
            }
        });
    }

    private long networkCapacity(List<? extends GasPipeBlockEntity> net) {
        long sum = 0L;
        for (GasPipeBlockEntity member : net) {
            sum += member.capacity;
        }
        return sum;
    }
}
