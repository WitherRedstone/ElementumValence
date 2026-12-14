package com.chinaex123.elementum_valence.common.block.pipe;

import com.chinaex123.elementum_valence.common.init.EVItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 管道方块基类。
 * <p>
 * 连接状态、碰撞箱、抽取面切换（扳手潜行右键循环）。
 * 强制断开的配置保存在方块实体（{@link PipeFaceConfig}）里，不占用方块状态属性，
 * 避免每个方块的状态组合数量爆炸导致启动时分配上百万个 BlockState。
 */
public abstract class AbstractPipeBlock extends Block implements EntityBlock {
    public static final BooleanProperty[] CONNECTIONS = new BooleanProperty[6];
    public static final BooleanProperty[] EXTRACTS = new BooleanProperty[6];

    static {
        for (Direction direction : Direction.values()) {
            CONNECTIONS[direction.ordinal()] = BooleanProperty.create("connect_" + direction.getName());
            EXTRACTS[direction.ordinal()] = BooleanProperty.create("extract_" + direction.getName());
        }
    }

    protected static final VoxelShape CENTER = Block.box(5, 5, 5, 11, 11, 11);
    protected static final VoxelShape[] ARMS = new VoxelShape[]{
            Block.box(5, 0, 5, 11, 5, 11),
            Block.box(5, 11, 5, 11, 16, 11),
            Block.box(5, 5, 0, 11, 11, 5),
            Block.box(5, 5, 11, 11, 11, 16),
            Block.box(0, 5, 5, 5, 11, 11),
            Block.box(11, 5, 5, 16, 11, 11),
    };

    private final int pipeCapacity;
    private final int pipeTransferRate;

    public int getPipeCapacity() {
        return this.pipeCapacity;
    }

    public int getPipeTransferRate() {
        return this.pipeTransferRate;
    }

    protected AbstractPipeBlock(Properties properties, int pipeCapacity, int pipeTransferRate) {
        super(properties);
        this.pipeCapacity = pipeCapacity;
        this.pipeTransferRate = pipeTransferRate;
        BlockState state = this.stateDefinition.any();
        for (Direction direction : Direction.values()) {
            state = state.setValue(CONNECTIONS[direction.ordinal()], Boolean.FALSE);
            state = state.setValue(EXTRACTS[direction.ordinal()], Boolean.FALSE);
        }
        this.registerDefaultState(state);
    }

    protected abstract boolean canConnectTo(BlockGetter level, BlockPos pos, Direction direction);

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        for (Direction direction : Direction.values()) {
            builder.add(CONNECTIONS[direction.ordinal()], EXTRACTS[direction.ordinal()]);
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState();
        for (Direction direction : Direction.values()) {
            state = state.setValue(CONNECTIONS[direction.ordinal()],
                    this.connected(state, context.getLevel(), context.getClickedPos(), direction));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        return state.setValue(CONNECTIONS[direction.ordinal()], this.connected(state, level, pos, direction));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = CENTER;
        for (Direction direction : Direction.values()) {
            if (state.getValue(CONNECTIONS[direction.ordinal()])) {
                shape = Shapes.or(shape, ARMS[direction.ordinal()]);
            }
        }
        return shape;
    }

    protected boolean connected(BlockState state, LevelReader level, BlockPos pos, Direction direction) {
        if (this.isFaceDisconnected(level, pos, direction)) {
            return false;
        }
        return this.canConnectTo(level, pos, direction);
    }

    protected boolean isFaceDisconnected(BlockGetter level, BlockPos pos, Direction direction) {
        return level.getBlockEntity(pos) instanceof PipeFaceConfig config && config.isFaceDisconnected(direction);
    }

    protected Direction getSelection(BlockState state, BlockPos pos, Vec3 hit) {
        double localX = hit.x - (double) pos.getX();
        double localY = hit.y - (double) pos.getY();
        double localZ = hit.z - (double) pos.getZ();
        for (Direction direction : Direction.values()) {
            if (!state.getValue(CONNECTIONS[direction.ordinal()])) {
                continue;
            }
            for (var box : ARMS[direction.ordinal()].toAabbs()) {
                if (box.inflate(0.02D).contains(localX, localY, localZ)) {
                    return direction;
                }
            }
        }
        return null;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown() && stack.is(EVItems.WRENCH.get())) {
            return this.cycleFace(state, level, pos, hit);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown() && player.getMainHandItem().is(EVItems.WRENCH.get())) {
            return this.cycleFace(state, level, pos, hit);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    /**
     * 与 Pipez 一致的潜行右键循环：默认（自动连接）→ 抽取模式 → 不连接 → 默认。
     */
    protected InteractionResult cycleFace(BlockState state, Level level, BlockPos pos, BlockHitResult hit) {
        if (!level.isClientSide()) {
            Direction face = this.getSelection(state, pos, hit.getLocation());
            if (face == null) {
                face = hit.getDirection();
            }
            boolean extracting = state.getValue(EXTRACTS[face.ordinal()]);
            boolean disconnected = this.isFaceDisconnected(level, pos, face);
            if (level.getBlockEntity(pos) instanceof PipeFaceConfig config) {
                config.setFaceDisconnected(face, !disconnected && extracting);
            }
            BlockState updated;
            float pitch;
            if (disconnected) {
                updated = state.setValue(EXTRACTS[face.ordinal()], false);
                pitch = 1.0F;
            } else if (extracting) {
                updated = state.setValue(EXTRACTS[face.ordinal()], false);
                pitch = 1.3F;
            } else {
                updated = state.setValue(EXTRACTS[face.ordinal()], true);
                pitch = 1.6F;
            }
            updated = updated.setValue(CONNECTIONS[face.ordinal()], this.connected(updated, level, pos, face));
            level.setBlockAndUpdate(pos, updated);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, pitch);
        }
        return InteractionResult.SUCCESS;
    }
}
