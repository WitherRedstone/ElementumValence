package com.chinaex123.elementum_valence.api.machine;

import com.chinaex123.elementum_core.api.gas.Gas;
import com.chinaex123.elementum_core.api.gas.GasStack;
import com.chinaex123.elementum_core.api.gas.IGasHandler;
import com.chinaex123.elementum_core.api.gas.IGasProvider;
import com.chinaex123.elementum_core.init.ECCapabilities;
import com.chinaex123.elementum_core.init.ECGas;
import com.chinaex123.elementum_valence.api.energy.ItemEnergyHelper;
import com.chinaex123.elementum_valence.common.item.BatteryItem;
import com.chinaex123.elementum_valence.common.util.machine.IOMode;
import com.chinaex123.elementum_valence.common.util.machine.IOType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

/**
 * 机器方块实体基类
 * <p>
 * 能量、流体、气体、物品、IO 配置、升级、自动输出等通用逻辑。
 */
public abstract class AbstractMachineBlockEntity extends BlockEntity implements MenuProvider, EnergyHandler {

    public static final int ENERGY_INDEX = 0;
    public static final int MAX_ENERGY_INDEX = 1;
    public static final int PROGRESS_INDEX = 2;
    public static final int MAX_PROGRESS_INDEX = 3;
    public static final int FLUID_AMOUNT_INDEX = 4;
    public static final int FLUID_CAPACITY_INDEX = 5;
    public static final int FLUID_ID_INDEX = 6;
    public static final int POS_X_INDEX = 7;
    public static final int POS_Y_INDEX = 8;
    public static final int POS_Z_INDEX = 9;
    public static final int MODE_BASE = 10;
    public static final int MODE_COUNT = 24;
    public static final int PAGE_INDEX = 34;
    public static final int FACING_INDEX = 35;
    public static final int AUTO_EJECT_INDEX = 36;
    public static final int GAS_AMOUNT_INDEX = 37;
    public static final int GAS_CAPACITY_INDEX = 38;
    public static final int GAS_ID_INDEX = 39;
    public static final int TYPE_MASK_INDEX = 40;
    public static final int REDSTONE_MODE_INDEX = 41;
    public static final int AUTO_PULL_INDEX = 42;
    public static final int LOCK_MASK_INDEX = 43;
    public static final int GENERATION_INDEX = 44;
    public static final int MAX_GENERATION_INDEX = 45;
    public static final int DATA_COUNT = 46;

    protected final MachineSpec spec;
    protected final SimpleContainer inventory;
    protected final SimpleContainer upgradeInventory;

    protected final SimpleContainer energySlot = new SimpleContainer(1);

    private final EnumMap<Direction, EnumMap<IOType, IOMode>> ioConfig = new EnumMap<>(Direction.class);

    protected long energy;
    protected int progress;
    protected int currentProcessTime;
    protected FluidStack fluidOutput = FluidStack.EMPTY;
    protected GasStack gasOutput = GasStack.EMPTY;
    protected boolean autoEject;
    protected boolean autoPull;
    protected RedstoneMode redstoneMode = RedstoneMode.IGNORED;
    private int redstonePulse;
    private int lastSignal;
    private int configPage = -1;

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (index >= MODE_BASE && index < MODE_BASE + MODE_COUNT) {
                int offset = index - MODE_BASE;
                IOType type = IOType.values()[offset / 6];
                Direction direction = Direction.values()[offset % 6];
                return AbstractMachineBlockEntity.this.getIOMode(direction, type).ordinal();
            }
            return switch (index) {
                case ENERGY_INDEX -> (int) energy;
                case MAX_ENERGY_INDEX -> spec.energyCapacity();
                case PROGRESS_INDEX -> progress;
                case MAX_PROGRESS_INDEX -> currentProcessTime;
                case FLUID_AMOUNT_INDEX -> spec.hasFluid() ? fluidOutput.amount() : 0;
                case FLUID_CAPACITY_INDEX -> spec.fluidCapacity();
                case FLUID_ID_INDEX -> spec.hasFluid() && !fluidOutput.isEmpty() ? BuiltInRegistries.FLUID.getId(fluidOutput.getFluid()) : 0;
                case POS_X_INDEX -> AbstractMachineBlockEntity.this.getBlockPos().getX();
                case POS_Y_INDEX -> AbstractMachineBlockEntity.this.getBlockPos().getY();
                case POS_Z_INDEX -> AbstractMachineBlockEntity.this.getBlockPos().getZ();
                case PAGE_INDEX -> AbstractMachineBlockEntity.this.configPage;
                case FACING_INDEX -> {
                    BlockState state = AbstractMachineBlockEntity.this.getBlockState();
                    yield state.hasProperty(HorizontalDirectionalBlock.FACING)
                            ? state.getValue(HorizontalDirectionalBlock.FACING).get3DDataValue()
                            : Direction.NORTH.get3DDataValue();
                }
                case AUTO_EJECT_INDEX -> AbstractMachineBlockEntity.this.autoEject ? 1 : 0;
                case GAS_AMOUNT_INDEX -> spec.hasGas() ? gasOutput.amount() : 0;
                case GAS_CAPACITY_INDEX -> spec.gasCapacity();
                case GAS_ID_INDEX -> spec.hasGas() && !gasOutput.isEmpty()
                        ? AbstractMachineBlockEntity.this.gasRegistryId(gasOutput.gas()) : 0;
                case TYPE_MASK_INDEX -> AbstractMachineBlockEntity.this.getTypeMask();
                case REDSTONE_MODE_INDEX -> AbstractMachineBlockEntity.this.redstoneMode.ordinal();
                case AUTO_PULL_INDEX -> AbstractMachineBlockEntity.this.autoPull ? 1 : 0;
                case LOCK_MASK_INDEX -> AbstractMachineBlockEntity.this.getLockMask();
                case GENERATION_INDEX -> AbstractMachineBlockEntity.this.getGenerationRate();
                case MAX_GENERATION_INDEX -> AbstractMachineBlockEntity.this.getMaxGenerationRate();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    protected AbstractMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineSpec spec) {
        super(type, pos, state);
        this.spec = spec;
        this.inventory = new SimpleContainer(spec.totalSlots()) {
            @Override
            public void setChanged() {
                super.setChanged();
                AbstractMachineBlockEntity.this.setChanged();
            }
        };
        this.upgradeInventory = new SimpleContainer(spec.upgradeSlots()) {
            @Override
            public void setChanged() {
                super.setChanged();
                AbstractMachineBlockEntity.this.setChanged();
            }
        };
        for (Direction direction : Direction.values()) {
            EnumMap<IOType, IOMode> modes = new EnumMap<>(IOType.class);
            for (IOType ioType : IOType.values()) {
                modes.put(ioType, IOMode.NONE);
            }
            this.ioConfig.put(direction, modes);
        }
        for (Direction direction : Direction.values()) {
            this.ioConfig.get(direction).put(IOType.ENERGY, IOMode.INPUT);
        }
        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            Direction front = state.getValue(HorizontalDirectionalBlock.FACING);
            Direction left = front.getClockWise();
            Direction right = front.getCounterClockWise();
            for (IOType ioType : IOType.values()) {
                if (ioType == IOType.ENERGY || !this.supports(ioType)) {
                    continue;
                }
                this.ioConfig.get(left).put(ioType, IOMode.INPUT);
                this.ioConfig.get(right).put(ioType, IOMode.OUTPUT);
            }
        }
    }

    protected abstract void processRecipe(ServerLevel level, BlockPos pos);

    @Override
    public abstract net.minecraft.network.chat.Component getDisplayName();

    public MachineSpec getSpec() {
        return this.spec;
    }

    public Container getInventory() {
        return this.inventory;
    }

    public Container getUpgradeInventory() {
        return this.upgradeInventory;
    }

    public Container getEnergySlot() {
        return this.energySlot;
    }

    public ContainerData getData() {
        return this.data;
    }

    public List<IOType> getSupportedTypes() {
        List<IOType> types = new ArrayList<>(4);
        types.add(IOType.ENERGY);
        types.add(IOType.ITEM);
        if (this.spec.hasFluid()) {
            types.add(IOType.FLUID);
        }
        if (this.spec.hasGas()) {
            types.add(IOType.GAS);
        }
        return types;
    }

    public boolean supports(IOType type) {
        return switch (type) {
            case ENERGY, ITEM -> true;
            case FLUID -> this.spec.hasFluid();
            case GAS -> this.spec.hasGas();
        };
    }

    private int getTypeMask() {
        int mask = (1 << IOType.ENERGY.ordinal()) | (1 << IOType.ITEM.ordinal());
        if (this.spec.hasFluid()) {
            mask |= 1 << IOType.FLUID.ordinal();
        }
        if (this.spec.hasGas()) {
            mask |= 1 << IOType.GAS.ordinal();
        }
        return mask;
    }

    public IOMode getIOMode(Direction direction, IOType type) {
        return this.ioConfig.get(direction).get(type);
    }

    public boolean isIOModeLocked(Direction direction, IOType type) {
        return false;
    }

    public int getGenerationRate() {
        return 0;
    }

    public int getMaxGenerationRate() {
        return 0;
    }

    protected void forceIOMode(Direction direction, IOType type, IOMode mode) {
        this.ioConfig.get(direction).put(type, mode);
    }

    private int getLockMask() {
        int mask = 0;
        for (IOType type : IOType.values()) {
            for (Direction direction : Direction.values()) {
                if (this.isIOModeLocked(direction, type)) {
                    mask |= 1 << (type.ordinal() * 6 + direction.ordinal());
                }
            }
        }
        return mask;
    }

    public void setIOMode(Direction direction, IOType type, IOMode mode) {
        if (this.isIOModeLocked(direction, type)) {
            return;
        }
        this.ioConfig.get(direction).put(type, mode);
        this.setChanged();
    }

    public int getConfigPage() {
        return this.configPage;
    }

    public void setConfigPage(int configPage) {
        this.configPage = configPage;
        this.setChanged();
    }

    public boolean isAutoEject() {
        return this.autoEject;
    }

    public void setAutoEject(boolean autoEject) {
        this.autoEject = autoEject;
        this.setChanged();
    }

    public boolean isAutoPull() {
        return this.autoPull;
    }

    public void setAutoPull(boolean autoPull) {
        this.autoPull = autoPull;
        this.setChanged();
    }

    public RedstoneMode getRedstoneMode() {
        return this.redstoneMode;
    }

    public void setRedstoneMode(RedstoneMode mode) {
        this.redstoneMode = mode == null ? RedstoneMode.IGNORED : mode;
        this.setChanged();
    }

    public long getEnergy() {
        return this.energy;
    }

    public void setEnergy(long energy) {
        this.energy = Math.clamp(energy, 0, this.spec.energyCapacity());
    }

    public int getProgress() {
        return this.progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public int getCurrentProcessTime() {
        return this.currentProcessTime;
    }

    public void setCurrentProcessTime(int time) {
        this.currentProcessTime = time;
    }

    public FluidStack getFluidOutput() {
        return this.fluidOutput;
    }

    public int getFluidCapacity() {
        return this.spec.fluidCapacity();
    }

    public GasStack getGasOutput() {
        return this.gasOutput;
    }

    public int getGasCapacity() {
        return this.spec.gasCapacity();
    }

    public FluidStack getFluidOutputForDisplay() {
        if (!this.spec.hasFluid()) {
            return FluidStack.EMPTY;
        }
        return this.fluidOutput.copy();
    }

    public GasStack getGasOutputForDisplay() {
        if (!this.spec.hasGas()) {
            return GasStack.EMPTY;
        }
        int amount = this.data.get(GAS_AMOUNT_INDEX);
        int id = this.data.get(GAS_ID_INDEX);
        if (amount <= 0 || id <= 0) {
            return GasStack.EMPTY;
        }
        Gas gas = this.gasById(id);
        return gas == null ? GasStack.EMPTY : new GasStack(gas, amount);
    }

    public int getInputSlots() {
        return this.spec.inputSlots();
    }

    public int getOutputSlots() {
        return this.spec.outputSlots();
    }

    public int getTotalSlots() {
        return this.spec.totalSlots();
    }

    public boolean isOutputSlot(int slot) {
        return slot >= this.spec.inputSlots() && slot < this.spec.totalSlots();
    }

    protected ItemStack getInput(int slot) {
        return this.inventory.getItem(slot);
    }

    protected void consumeInput(int slot, int count) {
        this.inventory.removeItem(slot, count);
    }

    protected boolean canPlaceResult(ItemStack result) {
        for (int slot = this.spec.inputSlots(); slot < this.spec.totalSlots(); slot++) {
            ItemStack output = this.inventory.getItem(slot);
            if (output.isEmpty()) {
                return true;
            }
            if (ItemStack.isSameItemSameComponents(output, result)
                    && output.getCount() + result.getCount() <= output.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    protected void pushResult(ItemStack result) {
        for (int slot = this.spec.inputSlots(); slot < this.spec.totalSlots(); slot++) {
            ItemStack existing = this.inventory.getItem(slot);
            if (existing.isEmpty()) {
                this.inventory.setItem(slot, result.copy());
                return;
            }
            if (ItemStack.isSameItemSameComponents(existing, result)
                    && existing.getCount() + result.getCount() <= existing.getMaxStackSize()) {
                existing.grow(result.getCount());
                return;
            }
        }
    }

    protected boolean canAcceptFluid(FluidStack fluid) {
        if (!this.spec.hasFluid()) {
            return false;
        }
        if (this.fluidOutput.isEmpty()) {
            return true;
        }
        return FluidStack.isSameFluidSameComponents(this.fluidOutput, fluid)
                && this.fluidOutput.amount() + fluid.amount() <= this.spec.fluidCapacity();
    }

    protected void addFluid(FluidStack fluid) {
        if (!this.spec.hasFluid()) {
            return;
        }
        int total = this.fluidOutput.isEmpty() ? 0 : this.fluidOutput.amount();
        this.fluidOutput = new FluidStack(fluid.getFluid(),
                Math.min(this.spec.fluidCapacity(), total + fluid.amount()));
        this.setChanged();
    }

    protected void onFluidInserted(int inserted, long total) {
    }

    protected boolean canAcceptGas(GasStack gas) {
        if (!this.spec.hasGas()) {
            return false;
        }
        if (this.gasOutput.isEmpty()) {
            return true;
        }
        return this.gasOutput.is(gas)
                && this.gasOutput.amount() + gas.amount() <= this.spec.gasCapacity();
    }

    protected void addGas(GasStack gas) {
        if (!this.spec.hasGas()) {
            return;
        }
        int total = this.gasOutput.isEmpty() ? 0 : this.gasOutput.amount();
        this.gasOutput = new GasStack(gas.gas(),
                Math.min(this.spec.gasCapacity(), total + gas.amount()));
        this.setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AbstractMachineBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }
        if (be.autoEject) {
            be.ejectOutputs(level, pos);
        }
        if (be.autoPull) {
            be.pullInputs(level, pos);
        }
        if (be.spec.hasEnergySlot()) {
            be.transferItemEnergy(level, pos);
        }
        be.updateRedstonePulse(level, pos);
        be.tickBatteries();
        if (be.isRedstoneAllowed(level, pos)) {
            be.processRecipe((ServerLevel) level, pos);
        }
    }

    protected void tickBatteries() {
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack stack = this.inventory.getItem(i);
            if (stack.getItem() instanceof BatteryItem battery && !battery.isFull(stack)) {
                battery.recharge(stack);
            }
        }
        ItemStack energyItem = this.energySlot.getItem(0);
        if (energyItem.getItem() instanceof BatteryItem battery && !battery.isFull(energyItem)) {
            battery.recharge(energyItem);
        }
        for (int i = 0; i < this.upgradeInventory.getContainerSize(); i++) {
            ItemStack stack = this.upgradeInventory.getItem(i);
            if (stack.getItem() instanceof BatteryItem battery && !battery.isFull(stack)) {
                battery.recharge(stack);
            }
        }
    }

    protected void updateRedstonePulse(Level level, BlockPos pos) {
        int signal = level.getBestNeighborSignal(pos);
        if (this.redstoneMode == RedstoneMode.PULSE && signal > 0 && this.lastSignal == 0) {
            this.redstonePulse = 20;
        }
        this.lastSignal = signal;
        if (this.redstonePulse > 0) {
            this.redstonePulse--;
        }
    }

    public boolean isRedstoneAllowed(Level level, BlockPos pos) {
        int signal = level.getBestNeighborSignal(pos);
        return switch (this.redstoneMode) {
            case IGNORED -> true;
            case NO_SIGNAL, INVERTED -> signal == 0;
            case WITH_SIGNAL -> signal > 0;
            case PULSE -> this.redstonePulse > 0;
        };
    }

    protected void ejectOutputs(Level level, BlockPos pos) {
        // 输出物品
        for (Direction direction : Direction.values()) {
            IOMode itemMode = this.getIOMode(direction, IOType.ITEM);
            if (itemMode != IOMode.OUTPUT && itemMode != IOMode.BOTH) {
                continue;
            }
            if (!(level.getBlockEntity(pos.relative(direction)) instanceof Container container)) {
                continue;
            }
            for (int slot = this.spec.inputSlots(); slot < this.spec.totalSlots(); slot++) {
                ItemStack stack = this.inventory.getItem(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                this.inventory.setItem(slot, insertIntoContainer(container, stack));
            }
        }
        // 输出流体
        ejectFluid(level, pos);
        // 输出气体
        if (this.spec.hasGas()) {
            ejectGas(level, pos);
        }
        // 输出能量
        if (this.energy > 0) {
            for (Direction direction : Direction.values()) {
                IOMode energyMode = this.getIOMode(direction, IOType.ENERGY);
                if (energyMode != IOMode.OUTPUT && energyMode != IOMode.BOTH) {
                    continue;
                }
                BlockPos target = pos.relative(direction);
                BlockState state = level.getBlockState(target);
                BlockEntity neighbor = level.getBlockEntity(target);
                EnergyHandler handler = Capabilities.Energy.BLOCK.getCapability(level, target, state, neighbor,
                        direction.getOpposite());
                if (handler == null) {
                    continue;
                }
                try (Transaction transaction = Transaction.openRoot()) {
                    int inserted = handler.insert((int) Math.min(this.energy, Integer.MAX_VALUE), transaction);
                    if (inserted > 0) {
                        this.energy -= inserted;
                        transaction.commit();
                        this.setChanged();
                    }
                }
            }
        }
    }

    private void ejectFluid(Level level, BlockPos pos) {
        if (this.fluidOutput.isEmpty()) {
            return;
        }
        for (Direction direction : Direction.values()) {
            IOMode mode = this.getIOMode(direction, IOType.FLUID);
            if (mode != IOMode.OUTPUT && mode != IOMode.BOTH) {
                continue;
            }
            BlockPos target = pos.relative(direction);
            BlockState state = level.getBlockState(target);
            BlockEntity neighbor = level.getBlockEntity(target);
            var handler = Capabilities.Fluid.BLOCK.getCapability(level, target, state, neighbor,
                    direction.getOpposite());
            if (handler == null) {
                continue;
            }
            try (Transaction transaction = Transaction.openRoot()) {
                FluidResource resource = FluidResource.of(this.fluidOutput);
                int inserted = handler.insert(resource, this.fluidOutput.amount(), transaction);
                if (inserted > 0) {
                    this.fluidOutput.shrink(inserted);
                    if (this.fluidOutput.isEmpty()) {
                        this.fluidOutput = FluidStack.EMPTY;
                    }
                    transaction.commit();
                    this.setChanged();
                }
            }
        }
    }

    private void ejectGas(Level level, BlockPos pos) {
        if (this.gasOutput.isEmpty()) {
            return;
        }
        for (Direction direction : Direction.values()) {
            IOMode mode = this.getIOMode(direction, IOType.GAS);
            if (mode != IOMode.OUTPUT && mode != IOMode.BOTH) {
                continue;
            }
            BlockPos target = pos.relative(direction);
            BlockState state = level.getBlockState(target);
            BlockEntity neighbor = level.getBlockEntity(target);
            IGasHandler handler = ECCapabilities.GAS.getCapability(level, target, state, neighbor,
                    direction.getOpposite());
            if (handler == null) {
                continue;
            }
            int inserted = handler.insertGas(new GasStack(this.gasOutput.gas(), this.gasOutput.amount()),
                    IGasProvider.Action.EXECUTE);
            if (inserted > 0) {
                this.gasOutput = this.gasOutput.shrink(inserted);
                this.setChanged();
            }
        }
    }

    protected void transferItemEnergy(Level level, BlockPos pos) {
        ItemStack stack = this.energySlot.getItem(0);
        if (stack.isEmpty()) {
            return;
        }
        if (stack.getItem() instanceof BatteryItem battery && battery.isFull(stack)) {
            return;
        }
        if (this.energy < this.spec.energyCapacity()) {
            long room = this.spec.energyCapacity() - this.energy;
            int extracted = ItemEnergyHelper.extract(stack, (int) Math.min(room, Integer.MAX_VALUE));
            if (extracted > 0) {
                this.energy += extracted;
                this.setChanged();
            }
        }
        if (this.spec.hasEnergySlotOutput() && this.energy > 0) {
            int inserted = ItemEnergyHelper.receive(stack, (int) Math.min(this.energy, Integer.MAX_VALUE));
            if (inserted > 0) {
                this.energy -= inserted;
                this.setChanged();
            }
        }
    }

    protected void pullInputs(Level level, BlockPos pos) {
        if (this.spec.inputSlots() <= 0) {
            if (this.spec.hasFluid()) {
                this.pullFluid(level, pos);
            }
            if (this.spec.hasGas()) {
                this.pullGas(level, pos);
            }
            this.pullEnergy(level, pos);
            return;
        }
        for (Direction direction : Direction.values()) {
            IOMode mode = this.getIOMode(direction, IOType.ITEM);
            if (mode != IOMode.INPUT && mode != IOMode.BOTH) {
                continue;
            }
            if (!(level.getBlockEntity(pos.relative(direction)) instanceof Container container)) {
                continue;
            }
            for (int slot = 0; slot < container.getContainerSize(); slot++) {
                ItemStack stack = container.getItem(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                ItemStack taken = container.removeItem(slot, stack.getCount());
                if (taken.isEmpty()) {
                    continue;
                }
                ItemStack remainder = this.insertIntoInputSlots(taken);
                if (!remainder.isEmpty()) {
                    insertIntoContainer(container, remainder);
                }
            }
        }
        // 抽取流体
        if (this.spec.hasFluid()) {
            this.pullFluid(level, pos);
        }
        // 抽取气体
        if (this.spec.hasGas()) {
            this.pullGas(level, pos);
        }
        // 抽取能量
        this.pullEnergy(level, pos);
        this.setChanged();
    }

    private ItemStack insertIntoInputSlots(ItemStack stack) {
        ItemStack remaining = stack;
        int inputSlots = this.spec.inputSlots();
        for (int slot = 0; slot < inputSlots; slot++) {
            if (!this.inventory.canPlaceItem(slot, remaining)) {
                continue;
            }
            ItemStack existing = this.inventory.getItem(slot);
            if (existing.isEmpty()) {
                this.inventory.setItem(slot, remaining.copy());
                return ItemStack.EMPTY;
            }
            if (ItemStack.isSameItemSameComponents(existing, remaining)) {
                int moved = Math.min(existing.getMaxStackSize() - existing.getCount(), remaining.getCount());
                if (moved > 0) {
                    existing.grow(moved);
                    remaining.shrink(moved);
                    this.inventory.setItem(slot, existing);
                    if (remaining.isEmpty()) {
                        return ItemStack.EMPTY;
                    }
                }
            }
        }
        return remaining;
    }

    private void pullFluid(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            IOMode mode = this.getIOMode(direction, IOType.FLUID);
            if (mode != IOMode.INPUT && mode != IOMode.BOTH) {
                continue;
            }
            BlockPos target = pos.relative(direction);
            BlockState state = level.getBlockState(target);
            BlockEntity neighbor = level.getBlockEntity(target);
            var handler = Capabilities.Fluid.BLOCK.getCapability(level, target, state, neighbor,
                    direction.getOpposite());
            if (handler == null) {
                continue;
            }
            for (int tank = 0; tank < handler.size(); tank++) {
                FluidResource resource = handler.getResource(tank);
                if (resource.isEmpty()) {
                    continue;
                }
                FluidStack incoming = new FluidStack(resource.getFluid(),
                        (int) Math.min(Integer.MAX_VALUE, handler.getAmountAsLong(tank)));
                if (!this.canAcceptFluid(incoming)) {
                    continue;
                }
                try (Transaction transaction = Transaction.openRoot()) {
                    int extracted = handler.extract(tank, resource, this.spec.fluidCapacity(), transaction);
                    if (extracted > 0) {
                        this.addFluid(new FluidStack(resource.getFluid(), extracted));
                        transaction.commit();
                    }
                }
            }
        }
    }

    private void pullGas(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            IOMode mode = this.getIOMode(direction, IOType.GAS);
            if (mode != IOMode.INPUT && mode != IOMode.BOTH) {
                continue;
            }
            BlockPos target = pos.relative(direction);
            BlockState state = level.getBlockState(target);
            BlockEntity neighbor = level.getBlockEntity(target);
            IGasHandler handler = ECCapabilities.GAS.getCapability(level, target, state, neighbor,
                    direction.getOpposite());
            if (handler == null) {
                continue;
            }
            GasStack first = GasStack.EMPTY;
            for (int tank = 0; tank < handler.getTanks(); tank++) {
                GasStack gas = handler.getGasInTank(tank);
                if (!gas.isEmpty()) {
                    first = gas;
                    break;
                }
            }
            if (first.isEmpty() || !this.canAcceptGas(first)) {
                continue;
            }
            GasStack pulled = handler.extractGas(this.spec.gasCapacity(), IGasProvider.Action.EXECUTE);
            if (!pulled.isEmpty() && (this.gasOutput.isEmpty() || this.gasOutput.is(pulled))) {
                this.addGas(pulled);
            }
        }
    }

    private void pullEnergy(Level level, BlockPos pos) {
        long needed = this.spec.energyCapacity() - this.energy;
        if (needed <= 0) {
            return;
        }
        for (Direction direction : Direction.values()) {
            IOMode mode = this.getIOMode(direction, IOType.ENERGY);
            if (mode != IOMode.INPUT && mode != IOMode.BOTH) {
                continue;
            }
            BlockPos target = pos.relative(direction);
            BlockState state = level.getBlockState(target);
            BlockEntity neighbor = level.getBlockEntity(target);
            EnergyHandler handler = Capabilities.Energy.BLOCK.getCapability(level, target, state, neighbor,
                    direction.getOpposite());
            if (handler == null) {
                continue;
            }
            try (Transaction transaction = Transaction.openRoot()) {
                int extracted = handler.extract((int) Math.min(needed, Integer.MAX_VALUE), transaction);
                if (extracted > 0) {
                    this.energy += extracted;
                    transaction.commit();
                }
            }
            if (this.energy >= this.spec.energyCapacity()) {
                break;
            }
        }
    }

    private static ItemStack insertIntoContainer(Container container, ItemStack stack) {
        ItemStack remaining = stack;
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            if (!container.canPlaceItem(slot, remaining)) {
                continue;
            }
            ItemStack existing = container.getItem(slot);
            if (existing.isEmpty()) {
                container.setItem(slot, remaining.copy());
                return ItemStack.EMPTY;
            }
            if (ItemStack.isSameItemSameComponents(existing, remaining)) {
                int moved = Math.min(existing.getMaxStackSize() - existing.getCount(), remaining.getCount());
                if (moved > 0) {
                    existing.grow(moved);
                    remaining.shrink(moved);
                    container.setItem(slot, existing);
                    if (remaining.isEmpty()) {
                        return ItemStack.EMPTY;
                    }
                }
            }
        }
        return remaining;
    }

    @Override
    public long getAmountAsLong() {
        return this.energy;
    }

    @Override
    public long getCapacityAsLong() {
        return this.spec.energyCapacity();
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        int accepted = (int) Math.min(amount, this.spec.energyCapacity() - this.energy);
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

    public @Nullable ResourceHandler<ItemResource> itemHandler(@Nullable Direction side) {
        if (side == null) {
            return null;
        }
        IOMode mode = this.getIOMode(side, IOType.ITEM);
        if (mode == IOMode.NONE) {
            return null;
        }
        int inputSlots = this.spec.inputSlots();
        int totalSlots = this.spec.totalSlots();
        return new ResourceHandler<ItemResource>() {
            @Override
            public int size() {
                return totalSlots;
            }

            @Override
            public ItemResource getResource(int index) {
                return ItemResource.of(AbstractMachineBlockEntity.this.inventory.getItem(index));
            }

            @Override
            public long getAmountAsLong(int index) {
                return AbstractMachineBlockEntity.this.inventory.getItem(index).getCount();
            }

            @Override
            public long getCapacityAsLong(int index, ItemResource resource) {
                return AbstractMachineBlockEntity.this.inventory.getMaxStackSize();
            }

            @Override
            public boolean isValid(int index, ItemResource resource) {
                return !resource.isEmpty() && index >= 0 && index < inputSlots
                        && (mode == IOMode.INPUT || mode == IOMode.BOTH);
            }

            @Override
            public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
                if (!this.isValid(index, resource) || amount <= 0) {
                    return 0;
                }
                int maxStack = Math.min(AbstractMachineBlockEntity.this.inventory.getMaxStackSize(), resource.getMaxStackSize());
                ItemStack current = AbstractMachineBlockEntity.this.inventory.getItem(index);
                if (current.isEmpty()) {
                    ItemStack stack = resource.toStack(Math.min(amount, maxStack));
                    int inserted = stack.getCount();
                    AbstractMachineBlockEntity.this.inventory.setItem(index, stack);
                    return inserted;
                }
                if (!ItemStack.isSameItemSameComponents(current, resource.toStack(1))) {
                    return 0;
                }
                int inserted = Math.min(amount, maxStack - current.getCount());
                if (inserted > 0) {
                    current.grow(inserted);
                    AbstractMachineBlockEntity.this.inventory.setItem(index, current);
                }
                return inserted;
            }

            @Override
            public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
                if (amount <= 0 || resource.isEmpty() || index < inputSlots || index >= totalSlots
                        || (mode != IOMode.OUTPUT && mode != IOMode.BOTH)) {
                    return 0;
                }
                ItemStack current = AbstractMachineBlockEntity.this.inventory.getItem(index);
                if (current.isEmpty() || !ItemStack.isSameItemSameComponents(current, resource.toStack(1))) {
                    return 0;
                }
                int taken = Math.min(amount, current.getCount());
                current.shrink(taken);
                AbstractMachineBlockEntity.this.inventory.setItem(index, current.isEmpty() ? ItemStack.EMPTY : current);
                return taken;
            }
        };
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public @Nullable ResourceHandler<FluidResource> fluidHandler(@Nullable Direction side) {
        if (side == null || !this.spec.hasFluid()) {
            return null;
        }
        IOMode mode = this.getIOMode(side, IOType.FLUID);
        if (mode == IOMode.NONE) {
            return null;
        }
        int capacity = this.spec.fluidCapacity();
        return new ResourceHandler<FluidResource>() {
            @Override
            public int size() {
                return 1;
            }

            @Override
            public FluidResource getResource(int index) {
                return FluidResource.of(AbstractMachineBlockEntity.this.fluidOutput);
            }

            @Override
            public long getAmountAsLong(int index) {
                return AbstractMachineBlockEntity.this.fluidOutput.amount();
            }

            @Override
            public long getCapacityAsLong(int index, FluidResource resource) {
                return capacity;
            }

            @Override
            public boolean isValid(int index, FluidResource resource) {
                return !resource.isEmpty() && (mode == IOMode.INPUT || mode == IOMode.BOTH);
            }

            @Override
            public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
                if (!this.isValid(index, resource) || amount <= 0) {
                    return 0;
                }
                FluidStack current = AbstractMachineBlockEntity.this.fluidOutput;
                if (!current.isEmpty() && current.getFluid() != resource.getFluid()) {
                    return 0;
                }
                int inserted = Math.min(amount, capacity - current.amount());
                if (inserted <= 0) {
                    return 0;
                }
                if (current.isEmpty()) {
                    AbstractMachineBlockEntity.this.fluidOutput = new FluidStack(resource.getFluid(), inserted);
                } else {
                    current.grow(inserted);
                }
                AbstractMachineBlockEntity.this.setChanged();
                AbstractMachineBlockEntity.this.onFluidInserted(inserted, AbstractMachineBlockEntity.this.fluidOutput.amount());
                return inserted;
            }

            @Override
            public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
                if (amount <= 0 || resource.isEmpty() || (mode != IOMode.OUTPUT && mode != IOMode.BOTH)) {
                    return 0;
                }
                FluidStack current = AbstractMachineBlockEntity.this.fluidOutput;
                if (current.isEmpty() || current.getFluid() != resource.getFluid()) {
                    return 0;
                }
                int taken = Math.min(amount, current.amount());
                current.shrink(taken);
                AbstractMachineBlockEntity.this.setChanged();
                return taken;
            }
        };
    }

    public @Nullable IGasHandler gasHandler(@Nullable Direction side) {
        if (!this.spec.hasGas()) {
            return null;
        }
        IOMode mode = side == null ? IOMode.BOTH : this.getIOMode(side, IOType.GAS);
        if (mode == IOMode.NONE) {
            return null;
        }
        return new IGasHandler() {
            @Override
            public int getTanks() {
                return 1;
            }

            @Override
            public GasStack getGasInTank(int tank) {
                return AbstractMachineBlockEntity.this.gasOutput;
            }

            @Override
            public long getTankCapacity(int tank) {
                return AbstractMachineBlockEntity.this.spec.gasCapacity();
            }

            @Override
            public boolean isGasValid(int tank, GasStack stack) {
                if (stack.isEmpty()) {
                    return false;
                }
                return AbstractMachineBlockEntity.this.gasOutput.isEmpty()
                        || AbstractMachineBlockEntity.this.gasOutput.is(stack);
            }

            @Override
            public int insertGas(GasStack stack, IGasProvider.Action action) {
                if (mode != IOMode.INPUT && mode != IOMode.BOTH) {
                    return 0;
                }
                if (!this.isGasValid(0, stack)) {
                    return 0;
                }
                int room = AbstractMachineBlockEntity.this.spec.gasCapacity()
                        - AbstractMachineBlockEntity.this.gasOutput.amount();
                int accepted = Math.min(stack.amount(), room);
                if (accepted <= 0) {
                    return 0;
                }
                if (action == IGasProvider.Action.EXECUTE) {
                    if (AbstractMachineBlockEntity.this.gasOutput.isEmpty()) {
                        AbstractMachineBlockEntity.this.gasOutput = new GasStack(stack.gas(), accepted);
                    } else {
                        AbstractMachineBlockEntity.this.gasOutput =
                                AbstractMachineBlockEntity.this.gasOutput.grow(accepted);
                    }
                    AbstractMachineBlockEntity.this.setChanged();
                }
                return accepted;
            }

            @Override
            public GasStack extractGas(long amount, IGasProvider.Action action) {
                if (AbstractMachineBlockEntity.this.gasOutput.isEmpty() || amount <= 0) {
                    return GasStack.EMPTY;
                }
                return this.extractGas(new GasStack(AbstractMachineBlockEntity.this.gasOutput.gas(),
                        (int) Math.min(amount, Integer.MAX_VALUE)), action);
            }

            @Override
            public GasStack extractGas(GasStack stack, IGasProvider.Action action) {
                if (mode != IOMode.OUTPUT && mode != IOMode.BOTH) {
                    return GasStack.EMPTY;
                }
                if (AbstractMachineBlockEntity.this.gasOutput.isEmpty()
                        || !AbstractMachineBlockEntity.this.gasOutput.is(stack)) {
                    return GasStack.EMPTY;
                }
                int taken = Math.min(stack.amount(), AbstractMachineBlockEntity.this.gasOutput.amount());
                if (taken <= 0) {
                    return GasStack.EMPTY;
                }
                GasStack result = new GasStack(AbstractMachineBlockEntity.this.gasOutput.gas(), taken);
                if (action == IGasProvider.Action.EXECUTE) {
                    AbstractMachineBlockEntity.this.gasOutput =
                            AbstractMachineBlockEntity.this.gasOutput.shrink(taken);
                    AbstractMachineBlockEntity.this.setChanged();
                }
                return result;
            }
        };
    }

    private int gasRegistryId(Gas gas) {
        if (this.level == null) {
            return 0;
        }
        return this.level.registryAccess().lookupOrThrow(ECGas.GAS_REGISTRY_KEY).getId(gas);
    }

    private @Nullable Gas gasById(int id) {
        if (this.level == null) {
            return null;
        }
        return this.level.registryAccess().lookupOrThrow(ECGas.GAS_REGISTRY_KEY).byId(id);
    }

    private static @Nullable Gas gasById(Identifier id) {
        for (var holder : ECGas.GASES.getEntries()) {
            if (holder.getId().equals(id)) {
                return holder.get();
            }
        }
        return null;
    }

    private @Nullable Identifier gasIdOf(GasStack stack) {
        if (!this.spec.hasGas() || stack.isEmpty() || this.level == null) {
            return null;
        }
        return this.level.registryAccess().lookupOrThrow(ECGas.GAS_REGISTRY_KEY).getKey(stack.gas());
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("Energy", this.energy);
        output.putInt("EnergyCapacity", this.spec.energyCapacity());
        output.putInt("FluidCapacity", this.spec.fluidCapacity());
        output.putInt("GasCapacity", this.spec.gasCapacity());
        output.putBoolean("AutoEject", this.autoEject);
        output.putBoolean("AutoPull", this.autoPull);
        output.putInt("RedstoneMode", this.redstoneMode.ordinal());
        output.putInt("Progress", this.progress);
        output.putInt("CurrentProcessTime", this.currentProcessTime);
        output.store("FluidOutput", FluidStack.OPTIONAL_CODEC, this.fluidOutput);
        if (!this.fluidOutput.isEmpty()) {
            output.putString("FluidId", BuiltInRegistries.FLUID.getKey(this.fluidOutput.getFluid()).toString());
            output.putInt("FluidAmount", this.fluidOutput.getAmount());
        }
        if (this.spec.hasGas()) {
            Identifier gasId = this.gasIdOf(this.gasOutput);
            if (gasId != null) {
                output.store("GasId", Identifier.CODEC, gasId);
                output.putInt("GasAmount", this.gasOutput.amount());
                output.putString("GasName", this.gasOutput.gas().getTranslationKey());
            }
        }
        for (int slot = 0; slot < this.spec.totalSlots(); slot++) {
            output.store("Slot" + slot, ItemStack.OPTIONAL_CODEC, this.inventory.getItem(slot));
        }
        for (int slot = 0; slot < this.spec.upgradeSlots(); slot++) {
            output.store("UpgradeSlot" + slot, ItemStack.OPTIONAL_CODEC, this.upgradeInventory.getItem(slot));
        }
        output.store("EnergySlot", ItemStack.OPTIONAL_CODEC, this.energySlot.getItem(0));
        for (Direction direction : Direction.values()) {
            for (IOType type : IOType.values()) {
                output.putInt("io_" + direction.ordinal() + "_" + type.ordinal(),
                        this.getIOMode(direction, type).ordinal());
            }
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (this.level == null) {
            return;
        }
        CompoundTag tag = this.saveCustomOnly(this.level.registryAccess());
        components.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(this.getType(), tag));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.energy = input.getLongOr("Energy", 0L);
        this.autoEject = input.getBooleanOr("AutoEject", false);
        this.autoPull = input.getBooleanOr("AutoPull", false);
        RedstoneMode[] redstoneModes = RedstoneMode.values();
        this.redstoneMode = redstoneModes[Math.floorMod(input.getIntOr("RedstoneMode", 0), redstoneModes.length)];
        this.progress = input.getIntOr("Progress", 0);
        this.currentProcessTime = input.getIntOr("CurrentProcessTime", 0);
        input.read("FluidOutput", FluidStack.OPTIONAL_CODEC).ifPresent(stack -> this.fluidOutput = stack);
        if (this.spec.hasGas()) {
            Identifier gasId = input.read("GasId", Identifier.CODEC).orElse(null);
            int gasAmount = input.getIntOr("GasAmount", 0);
            if (gasId != null && gasAmount > 0) {
                Gas gas = gasById(gasId);
                if (gas != null) {
                    this.gasOutput = new GasStack(gas, gasAmount);
                }
            }
        }
        for (int slot = 0; slot < this.spec.totalSlots(); slot++) {
            final int index = slot;
            input.read("Slot" + slot, ItemStack.OPTIONAL_CODEC)
                    .ifPresent(stack -> this.inventory.setItem(index, stack));
        }
        for (int slot = 0; slot < this.spec.upgradeSlots(); slot++) {
            final int index = slot;
            input.read("UpgradeSlot" + slot, ItemStack.OPTIONAL_CODEC)
                    .ifPresent(stack -> this.upgradeInventory.setItem(index, stack));
        }
        input.read("UpgradeSlot", ItemStack.OPTIONAL_CODEC)
                .ifPresent(stack -> this.upgradeInventory.setItem(0, stack));
        input.read("EnergySlot", ItemStack.OPTIONAL_CODEC)
                .ifPresent(stack -> this.energySlot.setItem(0, stack));
        for (Direction direction : Direction.values()) {
            for (IOType type : IOType.values()) {
                if (this.isIOModeLocked(direction, type)) {
                    continue;
                }
                int ordinal = input.getIntOr("io_" + direction.ordinal() + "_" + type.ordinal(), 0);
                IOMode[] modes = IOMode.values();
                this.ioConfig.get(direction).put(type, modes[Math.clamp(modes.length - 1, 0, ordinal)]);
            }
        }
    }
}
