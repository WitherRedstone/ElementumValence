package com.chinaex123.elementum_valence.common.block.machine;

import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.common.blockentity.machine.LargeSolarPanelBlockEntity;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import com.chinaex123.elementum_valence.common.init.EVBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class LargeSolarPanelBlock extends SolarPanelBlock {

    private static final VoxelShape SHAPE = Shapes.block();

    public LargeSolarPanelBlock(Properties properties) {
        super(properties);
    }

    private static boolean hasSpace(LevelReader level, BlockPos pos, Direction facing) {
        BlockPos sideA = pos.relative(facing.getClockWise());
        BlockPos sideB = pos.relative(facing.getCounterClockWise());
        return isFree(level, sideA) && isFree(level, sideB);
    }

    private static boolean isFree(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(EVBlocks.LARGE_SOLAR_PANEL_EXTENSION.get()) || state.isAir() || state.canBeReplaced();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        if (!hasSpace(context.getLevel(), context.getClickedPos(), facing)) {
            return null;
        }
        return this.defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return hasSpace(level, pos, state.getValue(FACING));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) {
            Direction facing = state.getValue(FACING);
            BlockState extension = EVBlocks.LARGE_SOLAR_PANEL_EXTENSION.get().defaultBlockState();
            level.setBlock(pos.relative(facing.getClockWise()), extension, 3);
            level.setBlock(pos.relative(facing.getCounterClockWise()), extension, 3);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        Direction facing = state.getValue(FACING);
        BlockPos sideA = pos.relative(facing.getClockWise());
        BlockPos sideB = pos.relative(facing.getCounterClockWise());
        if (level.getBlockState(sideA).is(EVBlocks.LARGE_SOLAR_PANEL_EXTENSION.get())) {
            level.removeBlock(sideA, false);
        }
        if (level.getBlockState(sideB).is(EVBlocks.LARGE_SOLAR_PANEL_EXTENSION.get())) {
            level.removeBlock(sideB, false);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LargeSolarPanelBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide()
                ? null
                : createTickerHelper(type, EVBlockEntities.LARGE_SOLAR_PANEL.get(), AbstractMachineBlockEntity::serverTick);
    }
}
