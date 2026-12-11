package com.chinaex123.elementum_valence.blockentity.pipe;

import com.chinaex123.elementum_valence.block.pipe.EnergyPipeBlock;
import com.chinaex123.elementum_valence.init.EVBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 能量管道方块实体。
 */
public class EnergyPipeBlockEntity extends BlockEntity implements EnergyHandler {
    public static final int CAPACITY = 4_000;
    public static final int TRANSFER_RATE = 256;

    private long energy;

    public EnergyPipeBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.ENERGY_PIPE.get(), pos, state);
    }

    public static void serverTick(EnergyPipeBlockEntity pipe, ServerLevel level) {
        BlockPos pos = pipe.getBlockPos();
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (neighborState.getBlock() instanceof EnergyPipeBlock) {
                if (level.getBlockEntity(neighborPos) instanceof EnergyPipeBlockEntity other) {
                    long difference = pipe.energy - other.energy;
                    if (difference > 1) {
                        long room = CAPACITY - other.energy;
                        int amount = (int) Math.min(Math.min(difference / 2, TRANSFER_RATE), room);
                        if (amount > 0) {
                            try (Transaction transaction = Transaction.openRoot()) {
                                int extracted = pipe.extract(amount, transaction);
                                int inserted = other.insert(extracted, transaction);
                                if (extracted == inserted) {
                                    transaction.commit();
                                }
                            }
                        }
                    }
                }
                continue;
            }
            EnergyHandler handler = level.getCapability(Capabilities.Energy.BLOCK, neighborPos, direction.getOpposite());
            if (handler == null) {
                continue;
            }
            if (pipe.getBlockState().getValue(EnergyPipeBlock.EXTRACTS[direction.ordinal()])) {
                // 抽取面：从相邻方块抽取 FE 存进管道
                int amount = (int) Math.min(TRANSFER_RATE, CAPACITY - pipe.energy);
                try (Transaction transaction = Transaction.openRoot()) {
                    int extracted = handler.extract(amount, transaction);
                    int inserted = pipe.insert(extracted, transaction);
                    if (extracted == inserted) {
                        transaction.commit();
                    }
                }
            } else {
                // 非抽取面：把管道内的 FE 推送到相邻方块（机器等）
                int amount = (int) Math.min(TRANSFER_RATE, pipe.energy);
                try (Transaction transaction = Transaction.openRoot()) {
                    int inserted = handler.insert(amount, transaction);
                    int extracted = pipe.extract(inserted, transaction);
                    if (inserted == extracted) {
                        transaction.commit();
                    }
                }
            }
        }
    }

    @Override
    public long getAmountAsLong() {
        return this.energy;
    }

    @Override
    public long getCapacityAsLong() {
        return CAPACITY;
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        int accepted = (int) Math.min(amount, CAPACITY - this.energy);
        if (accepted > 0) {
            this.energy += accepted;
            this.setChanged();
        }
        return accepted;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        int taken = (int) Math.min(amount, this.energy);
        if (taken > 0) {
            this.energy -= taken;
            this.setChanged();
        }
        return taken;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("Energy", this.energy);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.energy = input.getLongOr("Energy", 0L);
    }
}
