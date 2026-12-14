package com.chinaex123.elementum_valence.common.blockentity.pipe;

import com.chinaex123.elementum_valence.common.block.pipe.PipeFaceConfig;
import com.chinaex123.elementum_valence.common.block.pipe.AbstractPipeBlock;
import com.chinaex123.elementum_valence.common.block.pipe.ItemPipeBlock;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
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

import java.util.*;

/**
 * 物品管道方块实体。
 * <p>
 * 相邻的物品管道视作同一网络：总容量为「管道数量 × 单管容量」，
 * 物品在网络成员间共享存取；每 tick 的传输上限同样是网络总容量。
 */
public class ItemPipeBlockEntity extends BlockEntity implements ResourceHandler<ItemResource> , PipeFaceConfig {
    private int disconnectedMask;

    public static final int CAPACITY = 64;
    private final int capacity;
    private static final int MAX_NETWORK_SIZE = 1024;

    private ItemStack stack = ItemStack.EMPTY;
    private List<ItemPipeBlockEntity> network;
    private long networkScanTick = -1L;

    public ItemPipeBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.ITEM_PIPE.get(), pos, state);
        this.capacity = state.getBlock() instanceof AbstractPipeBlock pipeBlock ? pipeBlock.getPipeCapacity() : CAPACITY;
    }

    public static void serverTick(ItemPipeBlockEntity pipe, ServerLevel level) {
        BlockPos pos = pipe.getBlockPos();
        List<ItemPipeBlockEntity> net = pipe.network();
        long capacity = pipe.networkCapacity(net);
        long total = 0L;
        for (ItemPipeBlockEntity member : net) {
            total += member.stack.getCount();
        }

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            if (level.getBlockState(neighborPos).getBlock() instanceof ItemPipeBlock) {
                continue;
            }
            if (!pipe.getBlockState().getValue(ItemPipeBlock.EXTRACTS[direction.ordinal()])) {
                continue;
            }
            ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, neighborPos,
                    direction.getOpposite());
            if (handler == null) {
                continue;
            }
            long room = capacity - total;
            if (room <= 0L) {
                continue;
            }
            try (Transaction transaction = Transaction.openRoot()) {
                for (int i = 0; i < handler.size() && room > 0L; i++) {
                    ItemResource resource = handler.getResource(i);
                    if (resource.isEmpty()) {
                        continue;
                    }
                    int amount = (int) Math.min(capacity, room);
                    int taken = handler.extract(i, resource, amount, transaction);
                    if (taken > 0) {
                        int inserted = pipe.insertInternal(resource, taken);
                        if (inserted > 0) {
                            total += inserted;
                            room -= inserted;
                            transaction.commit();
                            pipe.setChanged();
                        }
                    }
                }
            }
        }

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            if (level.getBlockState(neighborPos).getBlock() instanceof ItemPipeBlock) {
                continue;
            }
            ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, neighborPos,
                    direction.getOpposite());
            if (handler == null) {
                continue;
            }
            if (pipe.getBlockState().getValue(ItemPipeBlock.EXTRACTS[direction.ordinal()])) {
                continue;
            }
            if (total <= 0L) {
                continue;
            }
            for (ItemPipeBlockEntity member : net) {
                if (member.stack.isEmpty()) {
                    continue;
                }
                ItemResource resource = ItemResource.of(member.stack);
                int amount = (int) Math.min(capacity, member.stack.getCount());
                try (Transaction transaction = Transaction.openRoot()) {
                    int inserted = 0;
                    for (int i = 0; i < handler.size() && amount > 0; i++) {
                        int ins = handler.insert(i, resource, amount, transaction);
                        if (ins > 0) {
                            inserted += ins;
                            amount -= ins;
                        }
                    }
                    if (inserted > 0) {
                        member.stack.shrink(inserted);
                        if (member.stack.isEmpty()) {
                            member.stack = ItemStack.EMPTY;
                        }
                        total -= inserted;
                        transaction.commit();
                        pipe.setChanged();
                    }
                }
            }
        }
    }

    public List<ItemPipeBlockEntity> network() {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return List.of(this);
        }
        long now = serverLevel.getGameTime();
        if (this.network != null && this.networkScanTick == now) {
            return this.network;
        }

        List<ItemPipeBlockEntity> members = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        seen.add(this.worldPosition);
        queue.add(this.worldPosition);

        while (!queue.isEmpty() && members.size() < MAX_NETWORK_SIZE) {
            BlockPos current = queue.poll();
            if (!serverLevel.isLoaded(current)) {
                continue;
            }
            if (!(serverLevel.getBlockEntity(current) instanceof ItemPipeBlockEntity member)) {
                continue;
            }
            members.add(member);
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = current.relative(direction);
                BlockState currentState = serverLevel.getBlockState(current);
                BlockState neighborState = serverLevel.getBlockState(neighbor);
                if (seen.add(neighbor)
                        && currentState.getValue(ItemPipeBlock.CONNECTIONS[direction.ordinal()])
                        && neighborState.getBlock() instanceof ItemPipeBlock
                        && neighborState.getValue(ItemPipeBlock.CONNECTIONS[direction.getOpposite().ordinal()])) {
                    queue.add(neighbor);
                }
            }
        }

        if (members.isEmpty()) {
            members.add(this);
        }
        this.network = members;
        this.networkScanTick = now;
        return members;
    }

    public long getNetworkCapacity() {
        return this.networkCapacity(this.network());
    }

    public long getNetworkAmount() {
        long total = 0L;
        for (ItemPipeBlockEntity member : this.network()) {
            total += member.stack.getCount();
        }
        return total;
    }

    private boolean networkAccepts(ItemResource resource) {
        for (ItemPipeBlockEntity member : this.network()) {
            if (member.stack.isEmpty()) {
                continue;
            }
            if (!ItemStack.isSameItemSameComponents(member.stack, resource.toStack(1))) {
                return false;
            }
        }
        return true;
    }

    private int insertInternal(ItemResource resource, int amount) {
        if (resource.isEmpty() || amount <= 0) {
            return 0;
        }
        List<ItemPipeBlockEntity> net = this.network();
        long capacity = this.networkCapacity(net);
        long total = 0L;
        for (ItemPipeBlockEntity member : net) {
            total += member.stack.getCount();
        }
        if (total >= capacity || !this.networkAccepts(resource)) {
            return 0;
        }
        int remaining = (int) Math.min(amount, capacity - total);
        int inserted = 0;
        for (ItemPipeBlockEntity member : net) {
            if (remaining <= 0) {
                break;
            }
            if (!member.stack.isEmpty()
                    && !ItemStack.isSameItemSameComponents(member.stack, resource.toStack(1))) {
                continue;
            }
            int room = member.capacity - member.stack.getCount();
            if (room <= 0) {
                continue;
            }
            int add = Math.min(remaining, room);
            if (member.stack.isEmpty()) {
                member.stack = resource.toStack(add);
            } else {
                member.stack.grow(add);
            }
            remaining -= add;
            inserted += add;
        }
        if (inserted > 0) {
            this.setChanged();
        }
        return inserted;
    }

    private int extractInternal(ItemResource resource, int amount) {
        if (resource.isEmpty() || amount <= 0) {
            return 0;
        }
        int remaining = amount;
        int taken = 0;
        for (ItemPipeBlockEntity member : this.network()) {
            if (remaining <= 0) {
                break;
            }
            if (member.stack.isEmpty()
                    || !ItemStack.isSameItemSameComponents(member.stack, resource.toStack(1))) {
                continue;
            }
            int take = Math.min(remaining, member.stack.getCount());
            member.stack.shrink(take);
            if (member.stack.isEmpty()) {
                member.stack = ItemStack.EMPTY;
            }
            remaining -= take;
            taken += take;
        }
        if (taken > 0) {
            this.setChanged();
        }
        return taken;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public ItemResource getResource(int index) {
        for (ItemPipeBlockEntity member : this.network()) {
            if (!member.stack.isEmpty()) {
                return ItemResource.of(member.stack);
            }
        }
        return ItemResource.EMPTY;
    }

    @Override
    public long getAmountAsLong(int index) {
        return this.getNetworkAmount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return this.getNetworkCapacity();
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return !resource.isEmpty();
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return this.insertInternal(resource, amount);
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return this.extractInternal(resource, amount);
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
        output.store("Item", ItemStack.OPTIONAL_CODEC, this.stack);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.disconnectedMask = input.getIntOr("Disconnected", 0);
        this.stack = input.read("Item", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
    }

    private long networkCapacity(List<? extends ItemPipeBlockEntity> net) {
        long sum = 0L;
        for (ItemPipeBlockEntity member : net) {
            sum += member.capacity;
        }
        return sum;
    }
}
