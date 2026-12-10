package com.chinaex123.elementum_valence.common.blockentity.machine;

import com.chinaex123.elementum_valence.client.menu.MaterialAlloyForgeMenu;
import com.chinaex123.elementum_valence.common.machine.IOMode;
import com.chinaex123.elementum_valence.common.machine.IOType;
import com.chinaex123.elementum_valence.crafting.recipe.MaterialAlloyForgeInput;
import com.chinaex123.elementum_valence.crafting.recipe.MaterialAlloyForgeRecipe;
import com.chinaex123.elementum_valence.init.EVBlockEntities;
import com.chinaex123.elementum_valence.init.EVRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Optional;

public class MaterialAlloyForgeBlockEntity extends BlockEntity implements MenuProvider, EnergyHandler {

    public static final int MODE_BASE = 10;
    public static final int MODE_COUNT = 24;
    public static final int PAGE_INDEX = 34;
    public static final int FACING_INDEX = 35;
    public static final int AUTO_EJECT_INDEX = 36;
    public static final int DATA_COUNT = 37;

    public static final int MAX_ENERGY = 10_000;
    public static final int FLUID_CAPACITY = 8_000;
    public static final int GAS_CAPACITY = 8_000;
    public static final int INPUT_SLOTS = 6;
    public static final int OUTPUT_SLOTS = 6;
    public static final int TOTAL_SLOTS = INPUT_SLOTS + OUTPUT_SLOTS;

    private int configPage = -1;
    private long energy;
    private int progress;
    private int currentCookingTime = MaterialAlloyForgeRecipe.DEFAULT_COOKING_TIME;
    private FluidStack fluidOutput = FluidStack.EMPTY;
    private FluidStack gasOutput = FluidStack.EMPTY;
    private boolean autoEject;

    private final SimpleContainer inventory = new SimpleContainer(TOTAL_SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            MaterialAlloyForgeBlockEntity.this.setChanged();
        }
    };

    private final SimpleContainer upgradeInventory = new SimpleContainer(6) {
        @Override
        public void setChanged() {
            super.setChanged();
            MaterialAlloyForgeBlockEntity.this.setChanged();
        }
    };

    private final EnumMap<Direction, EnumMap<IOType, IOMode>> ioConfig = new EnumMap<>(Direction.class);

    {
        for (Direction direction : Direction.values()) {
            EnumMap<IOType, IOMode> modes = new EnumMap<>(IOType.class);
            for (IOType type : IOType.values()) {
                modes.put(type, IOMode.NONE);
            }
            ioConfig.put(direction, modes);
        }
    }

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (index >= MODE_BASE && index < MODE_BASE + MODE_COUNT) {
                int offset = index - MODE_BASE;
                IOType type = IOType.values()[offset / 6];
                Direction direction = Direction.values()[offset % 6];
                return MaterialAlloyForgeBlockEntity.this.getIOMode(direction, type).ordinal();
            }
            return switch (index) {
                case 0 -> (int) energy;
                case 1 -> MAX_ENERGY;
                case 2 -> progress;
                case 3 -> MaterialAlloyForgeBlockEntity.this.currentCookingTime;
                case 4 -> fluidOutput.getAmount();
                case 5 -> FLUID_CAPACITY;
                case 6 -> fluidOutput.isEmpty() ? 0 : BuiltInRegistries.FLUID.getId(fluidOutput.getFluid());
                case 7 -> MaterialAlloyForgeBlockEntity.this.getBlockPos().getX();
                case 8 -> MaterialAlloyForgeBlockEntity.this.getBlockPos().getY();
                case 9 -> MaterialAlloyForgeBlockEntity.this.getBlockPos().getZ();
                case PAGE_INDEX -> MaterialAlloyForgeBlockEntity.this.configPage;
                case FACING_INDEX -> MaterialAlloyForgeBlockEntity.this.getBlockState().getValue(HorizontalDirectionalBlock.FACING).ordinal();
                case AUTO_EJECT_INDEX -> MaterialAlloyForgeBlockEntity.this.autoEject ? 1 : 0;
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

    public MaterialAlloyForgeBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.MATERIAL_ALLOY_FORGE.get(), pos, state);
    }

    public Container getInventory() {
        return this.inventory;
    }

    public Container getUpgradeInventory() {
        return this.upgradeInventory;
    }

    public IOMode getIOMode(Direction direction, IOType type) {
        return this.ioConfig.get(direction).get(type);
    }

    public void setIOMode(Direction direction, IOType type, IOMode mode) {
        this.ioConfig.get(direction).put(type, mode);
        this.setChanged();
    }

    public ContainerData getData() {
        return this.data;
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

    public long getEnergy() {
        return this.energy;
    }

    public int getProgress() {
        return this.progress;
    }

    public FluidStack getFluidOutput() {
        return this.fluidOutput;
    }

    public int getFluidCapacity() {
        return FLUID_CAPACITY;
    }

    public FluidStack getGasOutput() {
        return this.gasOutput;
    }

    public int getGasCapacity() {
        return GAS_CAPACITY;
    }

    public FluidStack getFluidOutputForDisplay() {
        int amount = this.data.get(4);
        int fluidId = this.data.get(6);
        if (amount <= 0) {
            return FluidStack.EMPTY;
        }
        Fluid fluid = BuiltInRegistries.FLUID.byId(fluidId);
        return fluid == null ? FluidStack.EMPTY : new FluidStack(fluid, amount);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MaterialAlloyForgeBlockEntity forge) {
        if (level.isClientSide()) {
            return;
        }

        if (forge.autoEject) {
            forge.ejectOutputs(level, pos);
        }

        SimpleContainer inv = forge.inventory;
        ItemStack input0 = inv.getItem(0);
        ItemStack input1 = inv.getItem(1);

        Optional<RecipeHolder<MaterialAlloyForgeRecipe>> forgeRecipe = level.getServer().getRecipeManager()
                .getRecipeFor(EVRecipes.MATERIAL_ALLOY_FORGE.get(),
                        new MaterialAlloyForgeInput(input0, input1), level);

        ItemStack result = ItemStack.EMPTY;
        FluidStack fluidResult = FluidStack.EMPTY;
        boolean consumesSecondInput = false;
        if (forgeRecipe.isPresent()) {
            result = forgeRecipe.get().value().resultCopy();
            fluidResult = forgeRecipe.get().value().fluidOutputCopy();
            consumesSecondInput = true;
        } else if (input1.isEmpty()) {
            Optional<RecipeHolder<SmeltingRecipe>> smelting = level.getServer().getRecipeManager()
                    .getRecipeFor(EVRecipes.SMELTING, new SingleRecipeInput(input0), level);
            if (smelting.isPresent()) {
                result = smelting.get().value().assemble(new SingleRecipeInput(input0));
            }
        }

        if (result.isEmpty() && fluidResult.isEmpty()) {
            if (forge.progress != 0) {
                forge.progress = 0;
                forge.setChanged();
            }
            return;
        }

        int energyPerTick = MaterialAlloyForgeRecipe.DEFAULT_ENERGY_PER_TICK;
        int cookingTime = MaterialAlloyForgeRecipe.DEFAULT_COOKING_TIME;
        if (forgeRecipe.isPresent()) {
            energyPerTick = forgeRecipe.get().value().energyPerTick();
            cookingTime = forgeRecipe.get().value().cookingTime();
        }
        forge.currentCookingTime = cookingTime;

        if (!result.isEmpty() && !forge.canPlaceResult(result)) {
            if (forge.progress != 0) {
                forge.progress = 0;
                forge.setChanged();
            }
            return;
        }

        if (!fluidResult.isEmpty() && !forge.canAcceptFluid(fluidResult)) {
            if (forge.progress != 0) {
                forge.progress = 0;
                forge.setChanged();
            }
            return;
        }

        if (forge.energy < energyPerTick) {
            return;
        }

        forge.energy -= energyPerTick;
        forge.progress++;
        if (forge.progress >= cookingTime) {
            inv.removeItem(0, 1);
            if (consumesSecondInput) {
                inv.removeItem(1, 1);
            }
            if (!result.isEmpty()) {
                forge.pushResult(result);
            }
            if (forgeRecipe.isPresent()) {
                for (MaterialAlloyForgeRecipe.ChancedOutput chanced : forgeRecipe.get().value().chancedOutputs()) {
                    if (chanced.test(level.getRandom())) {
                        forge.pushResult(chanced.stack().create());
                    }
                }
            }
            if (!fluidResult.isEmpty()) {
                forge.addFluid(fluidResult);
            }
            forge.progress = 0;
        }
        forge.setChanged();
    }

    private void ejectOutputs(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            IOMode itemMode = this.getIOMode(direction, IOType.ITEM);
            if (itemMode != IOMode.OUTPUT && itemMode != IOMode.BOTH) {
                continue;
            }
            BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
            if (!(neighbor instanceof Container container)) {
                continue;
            }
            for (int slot = INPUT_SLOTS; slot < TOTAL_SLOTS; slot++) {
                ItemStack stack = this.inventory.getItem(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                this.inventory.setItem(slot, insertIntoContainer(container, stack));
            }
        }
        if (!this.fluidOutput.isEmpty()) {
            for (Direction direction : Direction.values()) {
                IOMode fluidMode = this.getIOMode(direction, IOType.FLUID);
                if (fluidMode != IOMode.OUTPUT && fluidMode != IOMode.BOTH) {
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
                    int inserted = handler.insert(resource, this.fluidOutput.getAmount(), transaction);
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
        if (!this.gasOutput.isEmpty()) {
            for (Direction direction : Direction.values()) {
                IOMode gasMode = this.getIOMode(direction, IOType.GAS);
                if (gasMode != IOMode.OUTPUT && gasMode != IOMode.BOTH) {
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
                    FluidResource resource = FluidResource.of(this.gasOutput);
                    int inserted = handler.insert(resource, this.gasOutput.getAmount(), transaction);
                    if (inserted > 0) {
                        this.gasOutput.shrink(inserted);
                        if (this.gasOutput.isEmpty()) {
                            this.gasOutput = FluidStack.EMPTY;
                        }
                        transaction.commit();
                        this.setChanged();
                    }
                }
            }
        }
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

    private void pushResult(ItemStack result) {
        for (int slot = INPUT_SLOTS; slot < TOTAL_SLOTS; slot++) {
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

    private boolean canPlaceResult(ItemStack result) {
        for (int slot = INPUT_SLOTS; slot < TOTAL_SLOTS; slot++) {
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

    private boolean canAcceptFluid(FluidStack fluid) {
        if (this.fluidOutput.isEmpty()) {
            return true;
        }
        return FluidStack.isSameFluidSameComponents(this.fluidOutput, fluid)
                && this.fluidOutput.getAmount() + fluid.getAmount() <= FLUID_CAPACITY;
    }

    private void addFluid(FluidStack fluid) {
        if (this.fluidOutput.isEmpty()) {
            this.fluidOutput = fluid.copy();
        } else {
            this.fluidOutput = new FluidStack(this.fluidOutput.getFluid(),
                    this.fluidOutput.getAmount() + fluid.getAmount());
        }
        this.setChanged();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.elementum_valence.material_alloy_forge");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new MaterialAlloyForgeMenu(containerId, playerInventory, this.inventory, this.upgradeInventory, this.data);
    }

    @Override
    public long getAmountAsLong() {
        return this.energy;
    }

    @Override
    public long getCapacityAsLong() {
        return MAX_ENERGY;
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        int accepted = (int) Math.min(amount, MAX_ENERGY - this.energy);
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
        output.putInt("Progress", this.progress);
        output.store("FluidOutput", FluidStack.OPTIONAL_CODEC, this.fluidOutput);
        output.store("GasOutput", FluidStack.OPTIONAL_CODEC, this.gasOutput);
        for (int slot = 0; slot < TOTAL_SLOTS; slot++) {
            output.store("Slot" + slot, ItemStack.OPTIONAL_CODEC, this.inventory.getItem(slot));
        }
        for (int slot = 0; slot < 6; slot++) {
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
        this.progress = input.getIntOr("Progress", 0);
        input.read("FluidOutput", FluidStack.OPTIONAL_CODEC).ifPresent(stack -> this.fluidOutput = stack);
        input.read("GasOutput", FluidStack.OPTIONAL_CODEC).ifPresent(stack -> this.gasOutput = stack);
        for (int slot = 0; slot < TOTAL_SLOTS; slot++) {
            final int index = slot;
            input.read("Slot" + slot, ItemStack.OPTIONAL_CODEC)
                    .ifPresent(stack -> this.inventory.setItem(index, stack));
        }
        for (int slot = 0; slot < 6; slot++) {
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
