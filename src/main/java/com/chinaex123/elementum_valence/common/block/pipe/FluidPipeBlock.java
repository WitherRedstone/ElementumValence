package com.chinaex123.elementum_valence.common.block.pipe;

import com.chinaex123.elementum_valence.common.blockentity.pipe.FluidPipeBlockEntity;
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
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

/**
 * 流体管道方块。
 */
public class FluidPipeBlock extends AbstractPipeBlock {

    public FluidPipeBlock(Properties properties, IntSupplier capacity, IntSupplier transferRate) {
        super(properties, capacity, transferRate);
    }

    @Override
    protected boolean canConnectTo(BlockGetter level, BlockPos pos, Direction direction) {
        BlockPos neighbor = pos.relative(direction);
        if (level.getBlockState(neighbor).getBlock() instanceof FluidPipeBlock) {
            return true;
        }
        if (level instanceof Level realLevel) {
            return realLevel.getCapability(Capabilities.Fluid.BLOCK, neighbor, direction.getOpposite()) != null;
        }
        return false;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidPipeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof FluidPipeBlockEntity pipe && tickLevel instanceof ServerLevel serverLevel) {
                FluidPipeBlockEntity.serverTick(pipe, serverLevel);
            }
        };
    }
}
