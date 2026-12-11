package com.chinaex123.elementum_valence.blockentity.pipe;

import com.chinaex123.elementum_valence.block.pipe.ItemPipeBlock;
import com.chinaex123.elementum_valence.init.EVBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 物品管道方块实体。
 */
public class ItemPipeBlockEntity extends BlockEntity implements ResourceHandler<ItemResource> {
    public static final int CAPACITY = 64;
    public static final int TRANSFER_RATE = 8;

    private ItemStack stack = ItemStack.EMPTY;

    public ItemPipeBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.ITEM_PIPE.get(), pos, state);
    }

    public static void serverTick(ItemPipeBlockEntity pipe, ServerLevel level) {
        BlockPos pos = pipe.getBlockPos();
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (neighborState.getBlock() instanceof ItemPipeBlock) {
                if (level.getBlockEntity(neighborPos) instanceof ItemPipeBlockEntity other) {
                    if (!pipe.stack.isEmpty() && other.stack.isEmpty()) {
                        other.stack = pipe.stack;
                        pipe.stack = ItemStack.EMPTY;
                        pipe.setChanged();
                        other.setChanged();
                    } else if (!pipe.stack.isEmpty() && !other.stack.isEmpty()
                            && ItemStack.isSameItemSameComponents(pipe.stack, other.stack)
                            && other.stack.getCount() < other.stack.getMaxStackSize()) {
                        other.stack.grow(pipe.stack.getCount());
                        pipe.stack = ItemStack.EMPTY;
                        pipe.setChanged();
                        other.setChanged();
                    }
                }
                continue;
            }
            ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, neighborPos,
                    direction.getOpposite());
            if (handler == null) {
                continue;
            }
            boolean extractFace = pipe.getBlockState().getValue(ItemPipeBlock.EXTRACTS[direction.ordinal()]);
            if (extractFace) {
                if (!pipe.stack.isEmpty() && pipe.stack.getCount() >= pipe.stack.getMaxStackSize()) {
                    continue;
                }
                try (Transaction transaction = Transaction.openRoot()) {
                    for (int i = 0; i < handler.size(); i++) {
                        ItemResource resource = handler.getResource(i);
                        if (resource.isEmpty()) {
                            continue;
                        }
                        int amount = Math.min(TRANSFER_RATE, CAPACITY - (pipe.stack.isEmpty() ? 0 : pipe.stack.getCount()));
                        int taken = handler.extract(i, resource, amount, transaction);
                        if (taken > 0) {
                            if (pipe.stack.isEmpty()) {
                                pipe.stack = resource.toStack(taken);
                            } else {
                                pipe.stack.grow(taken);
                            }
                            transaction.commit();
                            pipe.setChanged();
                        }
                        break;
                    }
                }
            } else if (!pipe.stack.isEmpty()) {
                ItemResource resource = ItemResource.of(pipe.stack);
                try (Transaction transaction = Transaction.openRoot()) {
                    int remaining = pipe.stack.getCount();
                    int insertedTotal = 0;
                    for (int i = 0; i < handler.size() && remaining > 0; i++) {
                        int inserted = handler.insert(i, resource, remaining, transaction);
                        if (inserted > 0) {
                            remaining -= inserted;
                            insertedTotal += inserted;
                        }
                    }
                    if (insertedTotal > 0) {
                        pipe.stack.shrink(insertedTotal);
                        if (pipe.stack.isEmpty()) {
                            pipe.stack = ItemStack.EMPTY;
                        }
                        transaction.commit();
                        pipe.setChanged();
                    }
                }
            }
        }
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.of(this.stack);
    }

    @Override
    public long getAmountAsLong(int index) {
        return this.stack.getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return CAPACITY;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return !resource.isEmpty();
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0) {
            return 0;
        }
        if (!this.stack.isEmpty() && !ItemStack.isSameItemSameComponents(this.stack, resource.toStack(1))) {
            return 0;
        }
        int inserted = Math.min(amount, CAPACITY - this.stack.getCount());
        if (inserted <= 0) {
            return 0;
        }
        if (this.stack.isEmpty()) {
            this.stack = resource.toStack(inserted);
        } else {
            this.stack.grow(inserted);
        }
        this.setChanged();
        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (this.stack.isEmpty() || amount <= 0 || resource.isEmpty()
                || !ItemStack.isSameItemSameComponents(this.stack, resource.toStack(1))) {
            return 0;
        }
        int taken = Math.min(amount, this.stack.getCount());
        this.stack.shrink(taken);
        if (this.stack.isEmpty()) {
            this.stack = ItemStack.EMPTY;
        }
        this.setChanged();
        return taken;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("Item", ItemStack.OPTIONAL_CODEC, this.stack);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.stack = input.read("Item", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
    }
}
