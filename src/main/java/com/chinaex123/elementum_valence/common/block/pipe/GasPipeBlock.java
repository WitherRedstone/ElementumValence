package com.chinaex123.elementum_valence.common.block.pipe;

import com.chinaex123.elementum_core.init.ECCapabilities;
import com.chinaex123.elementum_valence.common.blockentity.pipe.GasPipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.IntSupplier;
import org.jetbrains.annotations.Nullable;

/**
 * 气体管道方块。
 */
public class GasPipeBlock extends AbstractPipeBlock {

    public GasPipeBlock(Properties properties, IntSupplier capacity, IntSupplier transferRate) {
        super(properties, capacity, transferRate);
    }

    @Override
    protected boolean canConnectTo(BlockGetter level, BlockPos pos, Direction direction) {
        BlockPos neighbor = pos.relative(direction);
        if (level.getBlockState(neighbor).getBlock() instanceof GasPipeBlock) {
            return true;
        }
        if (level instanceof Level realLevel) {
            return realLevel.getCapability(ECCapabilities.GAS, neighbor, direction.getOpposite()) != null;
        }
        return false;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GasPipeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof GasPipeBlockEntity pipe && tickLevel instanceof ServerLevel serverLevel) {
                GasPipeBlockEntity.serverTick(pipe, serverLevel);
            }
        };
    }
}
