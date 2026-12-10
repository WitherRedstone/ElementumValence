package com.chinaex123.elementum_valence.api.machine;

import com.chinaex123.elementum_valence.util.machine.IOMode;
import com.chinaex123.elementum_valence.util.machine.IOType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

/**
 * 所有机器的通用方块实体基类。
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
    public static final int DATA_COUNT = 42;

    protected final MachineSpec spec;
    protected final SimpleContainer inventory;
    protected final SimpleContainer upgradeInventory;

    private final EnumMap<Direction, EnumMap<IOType, IOMode>> ioConfig = new EnumMap<>(Direction.class);

    protected long energy;
    protected int progress;
    protected int currentProcessTime;
    protected FluidStack fluidOutput = FluidStack.EMPTY;
    protected FluidStack gasOutput = FluidStack.EMPTY;
    protected boolean autoEject;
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
                case FLUID_AMOUNT_INDEX -> spec.hasFluid() ? fluidOutput.getAmount() : 0;
                case FLUID_CAPACITY_INDEX -> spec.fluidCapacity();
                case FLUID_ID_INDEX ->
                        spec.hasFluid() && !fluidOutput.isEmpty() ? BuiltInRegistries.FLUID.getId(fluidOutput.getFluid()) : 0;
                case POS_X_INDEX -> AbstractMachineBlockEntity.this.getBlockPos().getX();
                case POS_Y_INDEX -> AbstractMachineBlockEntity.this.getBlockPos().getY();
                case POS_Z_INDEX -> AbstractMachineBlockEntity.this.getBlockPos().getZ();
                case PAGE_INDEX -> AbstractMachineBlockEntity.this.configPage;
                case FACING_INDEX -> {
                    BlockState state = AbstractMachineBlockEntity.this.getBlockState();
                    yield state.hasProperty(HorizontalDirectionalBlock.FACING)
                            ? state.getValue(HorizontalDirectionalBlock.FACING).ordinal() : 0;
                }
                case AUTO_EJECT_INDEX -> AbstractMachineBlockEntity.this.autoEject ? 1 : 0;
                case GAS_AMOUNT_INDEX -> spec.hasGas() ? gasOutput.getAmount() : 0;
                case GAS_CAPACITY_INDEX -> spec.gasCapacity();
                case GAS_ID_INDEX ->
                        spec.hasGas() && !gasOutput.isEmpty() ? BuiltInRegistries.FLUID.getId(gasOutput.getFluid()) : 0;
                case TYPE_MASK_INDEX -> AbstractMachineBlockEntity.this.getTypeMask();
                case REDSTONE_MODE_INDEX -> AbstractMachineBlockEntity.this.redstoneMode.ordinal();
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

    public void setIOMode(Direction direction, IOType type, IOMode mode) {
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

    public FluidStack getGasOutput() {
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

    public FluidStack getGasOutputForDisplay() {
        if (!this.spec.hasGas()) {
            return FluidStack.EMPTY;
        }
        return this.gasOutput.copy();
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
                && this.fluidOutput.getAmount() + fluid.getAmount() <= this.spec.fluidCapacity();
    }

    protected void addFluid(FluidStack fluid) {
        if (!this.spec.hasFluid()) {
            return;
        }
        int total = this.fluidOutput.isEmpty() ? 0 : this.fluidOutput.getAmount();
        this.fluidOutput = new FluidStack(fluid.getFluid(),
                Math.min(this.spec.fluidCapacity(), total + fluid.getAmount()));
        this.setChanged();
    }

    protected boolean canAcceptGas(FluidStack gas) {
        if (!this.spec.hasGas()) {
            return false;
        }
        if (this.gasOutput.isEmpty()) {
            return true;
        }
        return FluidStack.isSameFluidSameComponents(this.gasOutput, gas)
                && this.gasOutput.getAmount() + gas.getAmount() <= this.spec.gasCapacity();
    }

    protected void addGas(FluidStack gas) {
        if (!this.spec.hasGas()) {
            return;
        }
        int total = this.gasOutput.isEmpty() ? 0 : this.gasOutput.getAmount();
        this.gasOutput = new FluidStack(gas.getFluid(),
                Math.min(this.spec.gasCapacity(), total + gas.getAmount()));
        this.setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AbstractMachineBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }
        if (be.autoEject) {
            be.ejectOutputs(level, pos);
        }
        be.updateRedstonePulse(level, pos);
        if (be.isRedstoneAllowed(level, pos)) {
            be.processRecipe((ServerLevel) level, pos);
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
        // 物品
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
        // 流体
        ejectFluid(level, pos, this.fluidOutput, IOType.FLUID);
        // 气体
        if (this.spec.hasGas()) {
            ejectFluid(level, pos, this.gasOutput, IOType.GAS);
        }
        // 能量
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

    private void ejectFluid(Level level, BlockPos pos, FluidStack stack, IOType type) {
        if (stack.isEmpty()) {
            return;
        }
        for (Direction direction : Direction.values()) {
            IOMode mode = this.getIOMode(direction, type);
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
                FluidResource resource = FluidResource.of(stack);
                int inserted = handler.insert(resource, stack.getAmount(), transaction);
                if (inserted > 0) {
                    stack.shrink(inserted);
                    if (stack.isEmpty()) {
                        stack = FluidStack.EMPTY;
                        // 写回字段
                        if (type == IOType.FLUID) {
                            this.fluidOutput = FluidStack.EMPTY;
                        } else {
                            this.gasOutput = FluidStack.EMPTY;
                        }
                    } else if (type == IOType.FLUID) {
                        this.fluidOutput = stack;
                    } else {
                        this.gasOutput = stack;
                    }
                    transaction.commit();
                    this.setChanged();
                }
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

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("Energy", this.energy);
        output.putBoolean("AutoEject", this.autoEject);
        output.putInt("RedstoneMode", this.redstoneMode.ordinal());
        output.putInt("Progress", this.progress);
        output.putInt("CurrentProcessTime", this.currentProcessTime);
        output.store("FluidOutput", FluidStack.OPTIONAL_CODEC, this.fluidOutput);
        if (this.spec.hasGas()) {
            output.store("GasOutput", FluidStack.OPTIONAL_CODEC, this.gasOutput);
        }
        for (int slot = 0; slot < this.spec.totalSlots(); slot++) {
            output.store("Slot" + slot, ItemStack.OPTIONAL_CODEC, this.inventory.getItem(slot));
        }
        for (int slot = 0; slot < this.spec.upgradeSlots(); slot++) {
            output.store("UpgradeSlot" + slot, ItemStack.OPTIONAL_CODEC, this.upgradeInventory.getItem(slot));
        }
        for (Direction direction : Direction.values()) {
            for (IOType type : IOType.values()) {
                output.putInt("io_" + direction.ordinal() + "_" + type.ordinal(),
                        this.getIOMode(direction, type).ordinal());
            }
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.energy = input.getLongOr("Energy", 0L);
        this.autoEject = input.getBooleanOr("AutoEject", false);
        RedstoneMode[] redstoneModes = RedstoneMode.values();
        this.redstoneMode = redstoneModes[Math.floorMod(input.getIntOr("RedstoneMode", 0), redstoneModes.length)];
        this.progress = input.getIntOr("Progress", 0);
        this.currentProcessTime = input.getIntOr("CurrentProcessTime", 0);
        input.read("FluidOutput", FluidStack.OPTIONAL_CODEC).ifPresent(stack -> this.fluidOutput = stack);
        if (this.spec.hasGas()) {
            input.read("GasOutput", FluidStack.OPTIONAL_CODEC).ifPresent(stack -> this.gasOutput = stack);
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
        for (Direction direction : Direction.values()) {
            for (IOType type : IOType.values()) {
                int ordinal = input.getIntOr("io_" + direction.ordinal() + "_" + type.ordinal(), 0);
                IOMode[] modes = IOMode.values();
                this.ioConfig.get(direction).put(type, modes[Math.max(0, Math.min(modes.length - 1, ordinal))]);
            }
        }
    }
}
