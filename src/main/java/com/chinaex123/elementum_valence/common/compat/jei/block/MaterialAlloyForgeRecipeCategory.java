package com.chinaex123.elementum_valence.common.compat.jei.block;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.api.jei.AbstractMachineRecipeCategory;
import com.chinaex123.elementum_valence.common.blockentity.machine.MaterialAlloyForgeBlockEntity;
import com.chinaex123.elementum_valence.common.compat.jei.EVJeiRecipeTypes;
import com.chinaex123.elementum_valence.common.crafting.recipe.MaterialAlloyForgeRecipe;
import com.chinaex123.elementum_valence.common.init.EVBlocks;
import com.chinaex123.elementum_valence.common.util.EVTimeUtils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class MaterialAlloyForgeRecipeCategory extends AbstractMachineRecipeCategory<RecipeHolder<MaterialAlloyForgeRecipe>> {

    private static final Identifier JEI_CANVAS = ElementumValence.id("textures/gui/jei/material_alloy_forge.png");

    private static final int[] INPUT_X = {26, 44};
    private static final int[] INPUT_Y = {15, 33, 51};
    private static final int[] OUTPUT_X = {116, 134};
    private static final int[] OUTPUT_Y = {15, 33, 51};
    private static final int FLUID_X = 152;
    private static final int FLUID_Y = 15;
    private static final int FLUID_WIDTH = 11;
    private static final int FLUID_HEIGHT = 52;

    public MaterialAlloyForgeRecipeCategory(IJeiHelpers helpers) {
        super(helpers, EVJeiRecipeTypes.MATERIAL_ALLOY_FORGE,
                Component.translatable("container.elementum_valence.material_alloy_forge"),
                JEI_CANVAS, 176, 79,
                new ItemStack(EVBlocks.MATERIAL_ALLOY_FORGE.get()));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<MaterialAlloyForgeRecipe> holder, IFocusGroup focuses) {
        MaterialAlloyForgeRecipe recipe = holder.value();

        this.addInputSlot(builder, INPUT_X[0], INPUT_Y[0], recipe.input1());
        this.addInputSlot(builder, INPUT_X[1], INPUT_Y[0], recipe.input2());
        this.addOutputSlot(builder, OUTPUT_X[0], OUTPUT_Y[0], recipe.resultCopy());

        int chancedIndex = 0;
        for (MaterialAlloyForgeRecipe.ChancedOutput chanced : recipe.chancedOutputs()) {
            if (chancedIndex >= 5) {
                break;
            }
            int index = chancedIndex + 1;
            this.addOutputSlot(builder, OUTPUT_X[index % 2], OUTPUT_Y[index / 2], chanced.stack().create());
            chancedIndex++;
        }
    }

    @Override
    public void draw(RecipeHolder<MaterialAlloyForgeRecipe> holder, IRecipeSlotsView slotsView,
                     GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        MaterialAlloyForgeRecipe recipe = holder.value();
        this.drawBackground(graphics);
        this.drawFluidBar(graphics, recipe.fluidOutputCopy(), FLUID_X + 3, FLUID_Y,
                FLUID_WIDTH, FLUID_HEIGHT, MaterialAlloyForgeBlockEntity.fluidCapacity());
        this.drawEnergyBar(graphics, recipe.totalEnergy(), MaterialAlloyForgeBlockEntity.MAX_ENERGY);
        this.drawProcessingTime(graphics, EVTimeUtils.formatTicks(recipe.cookingTime()), 78, 48);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<MaterialAlloyForgeRecipe> holder, IFocusGroup focuses) {
        MaterialAlloyForgeRecipe recipe = holder.value();
        this.addEnergyWidget(builder, recipe.totalEnergy(), recipe.energyPerTick());
        if (recipe.hasFluidOutput()) {
            this.addFluidWidget(builder, recipe.fluidOutputCopy(), FLUID_X + 3, FLUID_Y,
                    FLUID_WIDTH, FLUID_HEIGHT, MaterialAlloyForgeBlockEntity.fluidCapacity());
        }
    }
}
