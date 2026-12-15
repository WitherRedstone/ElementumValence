package com.chinaex123.elementum_valence.common.blockentity.machine;

import com.chinaex123.elementum_valence.api.energy.ItemEnergyHelper;
import com.chinaex123.elementum_valence.api.fluid.FluidContainerTransfer;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.api.machine.MachineSpec;
import com.chinaex123.elementum_valence.client.menu.HydroGeneratorMenu;
import com.chinaex123.elementum_valence.common.block.machine.HydroGeneratorBlock;
import com.chinaex123.elementum_valence.common.config.EVServerConfig;
import com.chinaex123.elementum_valence.common.crafting.recipe.HydroGeneratorInput;
import com.chinaex123.elementum_valence.common.crafting.recipe.HydroGeneratorRecipe;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import com.chinaex123.elementum_valence.common.init.EVRecipes;
import com.chinaex123.elementum_valence.common.item.BatteryItem;
import com.chinaex123.elementum_valence.common.util.machine.IOMode;
import com.chinaex123.elementum_valence.common.util.machine.IOType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class HydroGeneratorBlockEntity extends AbstractMachineBlockEntity {

    public static int defaultCapacity() {
        return EVServerConfig.safeGet(EVServerConfig.HYDRO_GENERATOR_CAPACITY, 1_0000);
    }

    public static int defaultFluidCapacity() {
        return EVServerConfig.safeGet(EVServerConfig.HYDRO_GENERATOR_FLUID_CAPACITY, 4000);
    }

    public static int chargeRate() {
        return EVServerConfig.safeGet(EVServerConfig.HYDRO_GENERATOR_CHARGE_RATE, 1_0000);
    }

    public static final int BUCKET_INPUT_SLOT = 0;
    public static final int EMPTY_BUCKET_SLOT = 1;
    public static final int CHARGE_SLOT = 2;
    private static final int TRANSFER_PER_TICK = 1000;

    protected final int capacity;
    protected final int fluidCapacity;
    protected final FluidStacksResourceHandler tank;
    private boolean active;
    private int generation;

    protected final SimpleContainer itemSlots = new SimpleContainer(3) {
        @Override
        public void setChanged() {
            super.setChanged();
            HydroGeneratorBlockEntity.this.setChanged();
        }
    };

    public HydroGeneratorBlockEntity(BlockPos pos, BlockState state) {
        this(EVBlockEntities.HYDRO_GENERATOR.get(), pos, state,
                defaultCapacity(), defaultFluidCapacity());
    }

    protected HydroGeneratorBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type,
                                        BlockPos pos, BlockState state, int capacity, int fluidCapacity) {
        super(type, pos, state, new MachineSpec(capacity, fluidCapacity, 0, 0, 0, 6, false, false));
        this.capacity = capacity;
        this.fluidCapacity = fluidCapacity;
        this.tank = new FluidStacksResourceHandler(1, fluidCapacity) {
            @Override
            protected void onContentsChanged(int index, FluidStack stack) {
                HydroGeneratorBlockEntity.this.syncMirror(stack);
                HydroGeneratorBlockEntity.this.setChanged();
            }
        };
        for (Direction direction : Direction.values()) {
            this.forceIOMode(direction, IOType.ENERGY, IOMode.OUTPUT);
            this.forceIOMode(direction, IOType.FLUID, IOMode.INPUT);
        }
        this.autoEject = true;
        this.autoPull = false;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null && !(this.level instanceof ServerLevel)) {
            return;
        }
        if (this.level != null) {
            BlockState state = this.getBlockState();
            if (state.hasProperty(HydroGeneratorBlock.ACTIVE) && state.getValue(HydroGeneratorBlock.ACTIVE) != this.active) {
                this.level.setBlock(this.worldPosition, state.setValue(HydroGeneratorBlock.ACTIVE, this.active),
                        Block.UPDATE_CLIENTS);
            }
        }
    }

    private void syncMirror(FluidStack stack) {
        this.fluidOutput = stack == null || stack.isEmpty() ? FluidStack.EMPTY : stack.copy();
    }

    public FluidStack getFluidForRender() {
        FluidResource resource = this.tank.getResource(0);
        long amount = this.tank.getAmountAsLong(0);
        if (resource.isEmpty() || amount <= 0) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(resource.getFluid(), (int) Math.min(amount, Integer.MAX_VALUE));
    }

    @Override
    public FluidStack getFluidOutput() {
        return this.getFluidForRender();
    }

    public Container getItemSlots() {
        return this.itemSlots;
    }

    @Override
    protected void processRecipe(ServerLevel level, BlockPos pos) {
        this.fluidOutput = this.getFluidForRender();
        FluidContainerTransfer.processContainerSlot(this.itemSlots, BUCKET_INPUT_SLOT, EMPTY_BUCKET_SLOT,
                this.tank, 0, () -> (long) this.fluidCapacity, TRANSFER_PER_TICK,
                this::canAcceptFluid, this::setChanged);
        this.fluidOutput = this.getFluidForRender();

        boolean producing = false;
        Optional<RecipeHolder<HydroGeneratorRecipe>> recipeHolder = level.getServer().getRecipeManager()
                .getRecipeFor(EVRecipes.HYDRO_GENERATOR.get(), new HydroGeneratorInput(this.fluidOutput), level);
        if (recipeHolder.isPresent()) {
            HydroGeneratorRecipe recipe = recipeHolder.get().value();
            if (!this.fluidOutput.isEmpty()
                    && this.fluidOutput.getAmount() >= recipe.fluidPerTick()
                    && this.energy + recipe.energyPerTick() <= this.capacity) {
                try (Transaction transaction = Transaction.openRoot()) {
                    FluidResource resource = FluidResource.of(this.fluidOutput);
                    int extracted = this.tank.extract(0, resource, recipe.fluidPerTick(), transaction);
                    if (extracted >= recipe.fluidPerTick()) {
                        transaction.commit();
                        this.setEnergy(this.energy + recipe.energyPerTick());
                        producing = true;
                        this.generation = recipe.energyPerTick();
                    }
                }
            }
        }

        this.chargeSlotItem();
        if (!producing) {
            this.generation = 0;
        }
        if (this.active != producing) {
            this.active = producing;
            this.setChanged();
        } else if (producing) {
            this.setChanged();
        }
    }

    private void chargeSlotItem() {
        ItemStack stack = this.itemSlots.getItem(CHARGE_SLOT);
        if (stack.isEmpty() || this.energy <= 0) {
            return;
        }
        if (stack.getItem() instanceof BatteryItem battery && battery.isFull(stack)) {
            return;
        }
        int want = (int) Math.min(this.energy, chargeRate());
        int inserted = ItemEnergyHelper.receive(stack, want);
        if (inserted > 0) {
            this.energy -= inserted;
            this.setChanged();
        }
    }

    @Override
    public int getGenerationRate() {
        return this.generation;
    }

    @Override
    public int getMaxGenerationRate() {
        return 1;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        this.fluidOutput = this.getFluidForRender();
        super.saveAdditional(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        if (this.fluidOutput.isEmpty()) {
            Identifier fluidId = input.read("FluidId", Identifier.CODEC).orElse(null);
            int amount = input.getIntOr("FluidAmount", 0);
            if (fluidId != null && amount > 0) {
                Fluid fluid = BuiltInRegistries.FLUID.getValue(fluidId);
                if (fluid != null) {
                    this.fluidOutput = new FluidStack(fluid, amount);
                }
            }
        }
        this.tank.set(0, FluidResource.of(this.fluidOutput), this.fluidOutput.getAmount());
    }

    public @Nullable ResourceHandler<FluidResource> fluidHandlerForInteraction() {
        return this.tank;
    }

    @Override
    public @Nullable ResourceHandler<FluidResource> fluidHandler(@Nullable Direction side) {
        if (side == null) {
            return this.tank;
        }
        IOMode mode = this.getIOMode(side, IOType.FLUID);
        if (mode == IOMode.NONE) {
            return null;
        }
        return new TankHandler(this.tank, mode);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.elementum_valence.hydro_generator");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new HydroGeneratorMenu(containerId, playerInventory,
                this.itemSlots, this.upgradeInventory, this.data);
    }

    private record TankHandler(FluidStacksResourceHandler tank, IOMode mode) implements ResourceHandler<FluidResource> {

        @Override
        public int size() {
            return this.tank.size();
        }

        @Override
        public FluidResource getResource(int index) {
            return this.tank.getResource(index);
        }

        @Override
        public long getAmountAsLong(int index) {
            return this.tank.getAmountAsLong(index);
        }

        @Override
        public long getCapacityAsLong(int index, FluidResource resource) {
            return this.tank.getCapacityAsLong(index, resource);
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return this.tank.isValid(index, resource);
        }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
            if (this.mode != IOMode.INPUT && this.mode != IOMode.BOTH) {
                return 0;
            }
            return this.tank.insert(index, resource, amount, transaction);
        }

        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
            if (this.mode != IOMode.OUTPUT && this.mode != IOMode.BOTH) {
                return 0;
            }
            return this.tank.extract(index, resource, amount, transaction);
        }
    }
}
