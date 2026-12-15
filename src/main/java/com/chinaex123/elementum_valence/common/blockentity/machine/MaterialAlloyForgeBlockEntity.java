package com.chinaex123.elementum_valence.common.blockentity.machine;

import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.api.machine.MachineSpec;
import com.chinaex123.elementum_valence.client.menu.MaterialAlloyForgeMenu;
import com.chinaex123.elementum_valence.common.block.machine.MaterialAlloyForgeBlock;
import com.chinaex123.elementum_valence.common.config.EVServerConfig;
import com.chinaex123.elementum_valence.common.crafting.recipe.MaterialAlloyForgeInput;
import com.chinaex123.elementum_valence.common.crafting.recipe.MaterialAlloyForgeRecipe;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import com.chinaex123.elementum_valence.common.init.EVRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class MaterialAlloyForgeBlockEntity extends AbstractMachineBlockEntity {

    public static final int MAX_ENERGY = 1_0000;
    public static int fluidCapacity() {
        return EVServerConfig.ALLOY_FORGE_FLUID_CAPACITY.get();
    }
    public static final int INPUT_SLOTS = 6;
    public static final int OUTPUT_SLOTS = 6;

    public MaterialAlloyForgeBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.MATERIAL_ALLOY_FORGE.get(), pos, state,
                new MachineSpec(EVServerConfig.ALLOY_FORGE_ENERGY_CAPACITY.get(), fluidCapacity(), 0,
                        INPUT_SLOTS, OUTPUT_SLOTS, 6, true, false));
    }

    @Override
    protected void processRecipe(ServerLevel level, BlockPos pos) {
        ItemStack input0 = this.getInput(0);
        ItemStack input1 = this.getInput(1);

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
            if (this.progress != 0) {
                this.progress = 0;
                this.setChanged();
            }
            return;
        }

        int energyPerTick = MaterialAlloyForgeRecipe.DEFAULT_ENERGY_PER_TICK;
        int cookingTime = MaterialAlloyForgeRecipe.DEFAULT_COOKING_TIME;
        if (forgeRecipe.isPresent()) {
            energyPerTick = forgeRecipe.get().value().energyPerTick();
            cookingTime = forgeRecipe.get().value().cookingTime();
        }
        this.setCurrentProcessTime(cookingTime);

        if (!result.isEmpty() && !this.canPlaceResult(result)) {
            if (this.progress != 0) {
                this.progress = 0;
                this.setChanged();
            }
            return;
        }

        if (!fluidResult.isEmpty() && !this.canAcceptFluid(fluidResult)) {
            if (this.progress != 0) {
                this.progress = 0;
                this.setChanged();
            }
            return;
        }

        if (this.energy < energyPerTick) {
            return;
        }

        this.energy -= energyPerTick;
        this.progress++;
        if (this.progress >= cookingTime) {
            this.consumeInput(0, 1);
            if (consumesSecondInput) {
                this.consumeInput(1, 1);
            }
            if (!result.isEmpty()) {
                this.pushResult(result);
            }
            if (forgeRecipe.isPresent()) {
                for (MaterialAlloyForgeRecipe.ChancedOutput chanced : forgeRecipe.get().value().chancedOutputs()) {
                    if (chanced.test(level.getRandom())) {
                        this.pushResult(chanced.stack().create());
                    }
                }
            }
            if (!fluidResult.isEmpty()) {
                this.addFluid(fluidResult);
            }
            this.progress = 0;
        }
        this.setChanged();
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null && !(this.level instanceof ServerLevel)) {
            return;
        }
        if (this.level != null) {
            BlockState state = this.getBlockState();
            boolean active = this.progress > 0;
            if (state.hasProperty(MaterialAlloyForgeBlock.ACTIVE) && state.getValue(MaterialAlloyForgeBlock.ACTIVE) != active) {
                this.level.setBlock(this.worldPosition, state.setValue(MaterialAlloyForgeBlock.ACTIVE, active),
                        Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.elementum_valence.material_alloy_forge");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new MaterialAlloyForgeMenu(containerId, playerInventory, this.inventory, this.upgradeInventory, this.energySlot, this.data);
    }
}
