package com.chinaex123.elementum_valence.common.block.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class LargeSolarPanelExtensionBlock extends Block {

    public LargeSolarPanelExtensionBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    private static BlockPos findCenter(BlockGetter level, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = pos.relative(direction);
            if (level.getBlockState(neighbor).getBlock() instanceof LargeSolarPanelBlock) {
                return neighbor;
            }
        }
        return null;
    }

    private static BlockHitResult withHitResultForCenter(BlockHitResult hit, BlockPos centerPos) {
        Vec3 location = Vec3.atCenterOf(centerPos).relative(hit.getDirection(), 0.5);
        if (hit.getType() == HitResult.Type.MISS) {
            return BlockHitResult.miss(location, hit.getDirection(), centerPos);
        }
        return new BlockHitResult(location, hit.getDirection(), centerPos, hit.isInside());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockPos centerPos = findCenter(level, pos);
        if (centerPos == null) {
            return InteractionResult.PASS;
        }
        BlockState centerState = level.getBlockState(centerPos);
        return centerState.useWithoutItem(level, player, withHitResultForCenter(hit, centerPos));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                         Player player, InteractionHand hand, BlockHitResult hit) {
        BlockPos centerPos = findCenter(level, pos);
        if (centerPos == null) {
            return InteractionResult.PASS;
        }
        BlockState centerState = level.getBlockState(centerPos);
        return centerState.useItemOn(stack, level, player, hand, withHitResultForCenter(hit, centerPos));
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state,
                              @Nullable BlockEntity blockEntity, ItemStack tool) {
        BlockPos centerPos = findCenter(level, pos);
        if (centerPos != null) {
            BlockState centerState = level.getBlockState(centerPos);
            if (centerState.getBlock() instanceof LargeSolarPanelBlock) {
                BlockEntity centerBe = level.getBlockEntity(centerPos);
                centerState.getBlock().playerDestroy(level, player, centerPos, centerState, centerBe, tool);
                level.removeBlock(centerPos, false);
                return;
            }
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level,
                                     ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState,
                                     RandomSource random) {
        boolean hasCenter = false;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(pos.relative(d)).getBlock() instanceof LargeSolarPanelBlock) {
                hasCenter = true;
                break;
            }
        }
        if (!hasCenter) {
            if (level instanceof ServerLevel lvl) {
                lvl.removeBlock(pos, false);
            }
            return state;
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }
}
