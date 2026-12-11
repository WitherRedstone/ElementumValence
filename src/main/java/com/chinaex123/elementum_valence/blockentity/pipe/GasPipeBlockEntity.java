package com.chinaex123.elementum_valence.blockentity.pipe;

import com.chinaex123.elementum_core.api.gas.Gas;
import com.chinaex123.elementum_core.api.gas.GasStack;
import com.chinaex123.elementum_core.api.gas.IGasHandler;
import com.chinaex123.elementum_core.api.gas.IGasProvider;
import com.chinaex123.elementum_core.api.radiation.ECRadiationManager;
import com.chinaex123.elementum_core.init.ECCapabilities;
import com.chinaex123.elementum_core.init.ECGas;
import com.chinaex123.elementum_valence.block.pipe.GasPipeBlock;
import com.chinaex123.elementum_valence.init.EVBlockEntities;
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

/**
 * 气体管道方块实体。
 */
public class GasPipeBlockEntity extends BlockEntity implements IGasHandler {
    public static final int CAPACITY = 4_000;
    public static final int TRANSFER_RATE = 256;

    private GasStack gas = GasStack.EMPTY;

    public GasPipeBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.GAS_PIPE.get(), pos, state);
    }

    public static void serverTick(GasPipeBlockEntity pipe, ServerLevel level) {
        BlockPos pos = pipe.getBlockPos();
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (neighborState.getBlock() instanceof GasPipeBlock) {
                if (level.getBlockEntity(neighborPos) instanceof GasPipeBlockEntity other) {
                    if (!pipe.gas.isEmpty() && !other.gas.isEmpty() && pipe.gas.is(other.gas)) {
                        int difference = pipe.gas.amount() - other.gas.amount();
                        if (difference > 1) {
                            int amount = Math.min(Math.min(difference / 2, TRANSFER_RATE), CAPACITY - other.gas.amount());
                            if (amount > 0) {
                                pipe.gas = pipe.gas.shrink(amount);
                                other.gas = other.gas.grow(amount);
                                pipe.setChanged();
                                other.setChanged();
                            }
                        }
                    }
                }
                continue;
            }
            IGasHandler handler = level.getCapability(ECCapabilities.GAS, neighborPos, direction.getOpposite());
            if (handler == null) {
                continue;
            }
            boolean extractFace = pipe.getBlockState().getValue(GasPipeBlock.EXTRACTS[direction.ordinal()]);
            if (extractFace) {
                int room = CAPACITY - pipe.gas.amount();
                if (room <= 0) {
                    continue;
                }
                GasStack taken;
                if (pipe.gas.isEmpty()) {
                    taken = handler.extractGas(Math.min(TRANSFER_RATE, room), IGasProvider.Action.EXECUTE);
                } else {
                    taken = handler.extractGas(pipe.gas, IGasProvider.Action.EXECUTE);
                }
                if (!taken.isEmpty()) {
                    pipe.gas = pipe.gas.isEmpty() ? taken : pipe.gas.grow(taken.amount());
                    pipe.setChanged();
                }
            } else if (!pipe.gas.isEmpty()) {
                int accepted = handler.insertGas(pipe.gas, IGasProvider.Action.EXECUTE);
                if (accepted > 0) {
                    pipe.gas = pipe.gas.shrink(accepted);
                    pipe.setChanged();
                }
            }
        }
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public GasStack getGasInTank(int tank) {
        return this.gas;
    }

    public GasStack getGas() {
        return this.gas;
    }

    @Override
    public long getTankCapacity(int tank) {
        return CAPACITY;
    }

    @Override
    public boolean isGasValid(int tank, GasStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return this.gas.isEmpty() || this.gas.is(stack);
    }

    @Override
    public int insertGas(GasStack stack, IGasProvider.Action action) {
        if (stack.isEmpty() || !this.isGasValid(0, stack)) {
            return 0;
        }
        int accepted = Math.min(stack.amount(), CAPACITY - this.gas.amount());
        if (accepted <= 0) {
            return 0;
        }
        if (action == IGasProvider.Action.EXECUTE) {
            if (this.gas.isEmpty()) {
                this.gas = new GasStack(stack.gas(), accepted);
            } else {
                this.gas = this.gas.grow(accepted);
            }
            this.setChanged();
        }
        return accepted;
    }

    @Override
    public GasStack extractGas(long amount, IGasProvider.Action action) {
        if (this.gas.isEmpty() || amount <= 0) {
            return GasStack.EMPTY;
        }
        return this.extractGas(new GasStack(this.gas.gas(), (int) Math.min(amount, Integer.MAX_VALUE)), action);
    }

    @Override
    public GasStack extractGas(GasStack stack, IGasProvider.Action action) {
        if (this.gas.isEmpty() || stack.isEmpty() || !this.gas.is(stack)) {
            return GasStack.EMPTY;
        }
        int taken = Math.min(stack.amount(), this.gas.amount());
        if (taken <= 0) {
            return GasStack.EMPTY;
        }
        GasStack result = new GasStack(this.gas.gas(), taken);
        if (action == IGasProvider.Action.EXECUTE) {
            this.gas = this.gas.shrink(taken);
            this.setChanged();
        }
        return result;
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
        // 方块被破坏时释放管道内的放射性气体
        if (this.level instanceof ServerLevel serverLevel && !this.gas.isEmpty()
                && !(this.level.getBlockState(this.worldPosition).getBlock()
                instanceof GasPipeBlock)) {ECRadiationManager.leakGas(serverLevel,
                this.worldPosition, this.gas, 20 * 60 * 5);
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
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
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
}
