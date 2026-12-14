package com.chinaex123.elementum_valence.common.blockentity.pipe;

import com.chinaex123.elementum_valence.common.block.pipe.PipeFaceConfig;
import com.chinaex123.elementum_valence.common.block.pipe.AbstractPipeBlock;
import com.chinaex123.elementum_valence.common.block.pipe.EnergyPipeBlock;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.*;

/**
 * 能量管道方块实体。
 *
 * <p>相邻的能量管道会被视为同一个网络：容量为「管道数量 × 单管容量」，
 * 能量在网络成员之间共享存取，而不是每根管道各自为政。</p>
 */
public class EnergyPipeBlockEntity extends BlockEntity implements EnergyHandler , PipeFaceConfig {
    private int disconnectedMask;

    public static final int CAPACITY = 4000;
    private final int capacity;
    private static final int MAX_NETWORK_SIZE = 1024;

    private List<EnergyPipeBlockEntity> network;
    private long energy;
    private long networkScanTick = -1L;

    private final SnapshotJournal<Long> journal = new SnapshotJournal<>() {
        @Override
        protected Long createSnapshot() {
            return energy;
        }

        @Override
        protected void revertToSnapshot(Long snapshot) {
            energy = snapshot;
        }

        @Override
        protected void onRootCommit(Long originalState) {
            setChanged();
        }
    };

    public EnergyPipeBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.ENERGY_PIPE.get(), pos, state);
        this.capacity = state.getBlock() instanceof AbstractPipeBlock pipeBlock ? pipeBlock.getPipeCapacity() : CAPACITY;
    }

    public static void serverTick(EnergyPipeBlockEntity pipe, ServerLevel level) {
        BlockPos pos = pipe.getBlockPos();
        List<EnergyPipeBlockEntity> net = pipe.network();
        long capacity = pipe.networkCapacity(net);
        long total = 0L;
        for (EnergyPipeBlockEntity member : net) {
            total += member.energy;
        }

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            if (level.getBlockState(neighborPos).getBlock() instanceof EnergyPipeBlock) {
                continue;
            }
            if (!pipe.getBlockState().getValue(EnergyPipeBlock.EXTRACTS[direction.ordinal()])) {
                continue;
            }
            EnergyHandler handler = level.getCapability(Capabilities.Energy.BLOCK, neighborPos, direction.getOpposite());
            if (handler == null) {
                continue;
            }
            int amount = (int) Math.min(capacity, capacity - total);
            if (amount <= 0) {
                continue;
            }
            try (Transaction transaction = Transaction.openRoot()) {
                int extracted = handler.extract(amount, transaction);
                int inserted = pipe.insert(extracted, transaction);
                if (extracted == inserted) {
                    transaction.commit();
                    total += inserted;
                }
            }
        }

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            if (level.getBlockState(neighborPos).getBlock() instanceof EnergyPipeBlock) {
                continue;
            }
            EnergyHandler handler = level.getCapability(Capabilities.Energy.BLOCK, neighborPos, direction.getOpposite());
            if (handler == null) {
                continue;
            }
            if (pipe.getBlockState().getValue(EnergyPipeBlock.EXTRACTS[direction.ordinal()])) {
                continue;
            }
            int amount = (int) Math.min(capacity, total);
            if (amount <= 0) {
                continue;
            }
            try (Transaction transaction = Transaction.openRoot()) {
                int inserted = handler.insert(amount, transaction);
                int extracted = pipe.extract(inserted, transaction);
                if (inserted == extracted) {
                    transaction.commit();
                    total -= extracted;
                }
            }
        }
    }

    public List<EnergyPipeBlockEntity> network() {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return List.of(this);
        }
        long now = serverLevel.getGameTime();
        if (this.network != null && this.networkScanTick == now) {
            return this.network;
        }

        List<EnergyPipeBlockEntity> members = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        seen.add(this.worldPosition);
        queue.add(this.worldPosition);

        while (!queue.isEmpty() && members.size() < MAX_NETWORK_SIZE) {
            BlockPos current = queue.poll();
            if (!serverLevel.isLoaded(current)) {
                continue;
            }
            if (!(serverLevel.getBlockEntity(current) instanceof EnergyPipeBlockEntity member)) {
                continue;
            }
            members.add(member);
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = current.relative(direction);
                BlockState currentState = serverLevel.getBlockState(current);
                BlockState neighborState = serverLevel.getBlockState(neighbor);
                if (seen.add(neighbor)
                        && currentState.getValue(EnergyPipeBlock.CONNECTIONS[direction.ordinal()])
                        && neighborState.getBlock() instanceof EnergyPipeBlock
                        && neighborState.getValue(EnergyPipeBlock.CONNECTIONS[direction.getOpposite().ordinal()])) {
                    queue.add(neighbor);
                }
            }
        }

        if (members.isEmpty()) {
            members.add(this);
        }
        for (EnergyPipeBlockEntity member : members) {
            member.network = members;
            member.networkScanTick = now;
        }
        return members;
    }

    public long getNetworkCapacity() {
        return this.networkCapacity(this.network());
    }

    @Override
    public long getAmountAsLong() {
        long total = 0L;
        for (EnergyPipeBlockEntity member : this.network()) {
            total += member.energy;
        }
        return total;
    }

    @Override
    public long getCapacityAsLong() {
        return this.getNetworkCapacity();
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        if (amount <= 0) {
            return 0;
        }
        int remaining = amount;
        for (EnergyPipeBlockEntity member : this.network()) {
            if (remaining <= 0) {
                break;
            }
            long room = member.capacity - member.energy;
            if (room <= 0L) {
                continue;
            }
            int moved = (int) Math.min((long) remaining, room);
            member.journal.updateSnapshots(transaction);
            member.energy += moved;
            member.setChanged();
            remaining -= moved;
        }
        return amount - remaining;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        if (amount <= 0) {
            return 0;
        }
        int remaining = amount;
        for (EnergyPipeBlockEntity member : this.network()) {
            if (remaining <= 0) {
                break;
            }
            int moved = (int) Math.min((long) remaining, member.energy);
            if (moved > 0) {
                member.journal.updateSnapshots(transaction);
                member.energy -= moved;
                member.setChanged();
                remaining -= moved;
            }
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
        output.putLong("Energy", this.energy);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.disconnectedMask = input.getIntOr("Disconnected", 0);
        this.energy = input.getLongOr("Energy", 0L);
    }

    private long networkCapacity(List<? extends EnergyPipeBlockEntity> net) {
        long sum = 0L;
        for (EnergyPipeBlockEntity member : net) {
            sum += member.capacity;
        }
        return sum;
    }
}
