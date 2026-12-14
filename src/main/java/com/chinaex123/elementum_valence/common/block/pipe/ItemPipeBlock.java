package com.chinaex123.elementum_valence.common.block.pipe;

import com.chinaex123.elementum_valence.common.blockentity.pipe.ItemPipeBlockEntity;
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
 * 物品管道方块。
 */
public class ItemPipeBlock extends AbstractPipeBlock {

    public ItemPipeBlock(Properties properties, IntSupplier capacity, IntSupplier transferRate) {
        super(properties, capacity, transferRate);
    }

    @Override
    protected boolean canConnectTo(BlockGetter level, BlockPos pos, Direction direction) {
        BlockPos neighbor = pos.relative(direction);
        if (level.getBlockState(neighbor).getBlock() instanceof ItemPipeBlock) {
            return true;
        }
        if (level instanceof Level realLevel) {
            return realLevel.getCapability(Capabilities.Item.BLOCK, neighbor, direction.getOpposite()) != null;
        }
        return false;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ItemPipeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof ItemPipeBlockEntity pipe && tickLevel instanceof ServerLevel serverLevel) {
                ItemPipeBlockEntity.serverTick(pipe, serverLevel);
            }
        };
    }
}
