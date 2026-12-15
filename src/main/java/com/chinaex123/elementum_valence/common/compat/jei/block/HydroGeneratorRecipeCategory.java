package com.chinaex123.elementum_valence.common.compat.jei.block;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.api.jei.AbstractMachineRecipeCategory;
import com.chinaex123.elementum_valence.common.blockentity.machine.HydroGeneratorBlockEntity;
import com.chinaex123.elementum_valence.common.compat.jei.EVJeiRecipeTypes;
import com.chinaex123.elementum_valence.common.crafting.recipe.HydroGeneratorRecipe;
import com.chinaex123.elementum_valence.common.init.EVBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

public class HydroGeneratorRecipeCategory extends AbstractMachineRecipeCategory<RecipeHolder<HydroGeneratorRecipe>> {

    private static final Identifier JEI_CANVAS = ElementumValence.id("textures/gui/jei/hydro_generator.png");

    private static final int FLUID_X = 56;
    private static final int FLUID_Y = 20;
    private static final int FLUID_WIDTH = 63;
    private static final int FLUID_HEIGHT = 49;
    private static final int ENERGY_X = 130;
    private static final int ENERGY_Y = 16;
    private static final int ENERGY_WIDTH = 18;
    private static final int ENERGY_HEIGHT = 58;

    public HydroGeneratorRecipeCategory(IJeiHelpers helpers) {
        super(helpers, EVJeiRecipeTypes.HYDRO_GENERATOR,
                Component.translatable("block.elementum_valence.hydro_generator"),
                JEI_CANVAS, 176, 79,
                new ItemStack(EVBlocks.HYDRO_GENERATOR.get()));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<HydroGeneratorRecipe> holder, IFocusGroup focuses) {
    }

    @Override
    public void draw(RecipeHolder<HydroGeneratorRecipe> holder, IRecipeSlotsView slotsView,
                     GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        HydroGeneratorRecipe recipe = holder.value();
        this.drawBackground(graphics);
        Fluid fluid = BuiltInRegistries.FLUID.getValue(recipe.fluid());
        if (fluid != null) {
            this.drawFluidBar(graphics, new FluidStack(fluid, 1000), FLUID_X, FLUID_Y,
                    FLUID_WIDTH, FLUID_HEIGHT, HydroGeneratorBlockEntity.defaultFluidCapacity());
        }
        this.drawEnergyBar(graphics, ENERGY_X, ENERGY_Y, ENERGY_WIDTH, ENERGY_HEIGHT,
                recipe.energyPerTick(), HydroGeneratorBlockEntity.defaultCapacity());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<HydroGeneratorRecipe> holder, IFocusGroup focuses) {
        HydroGeneratorRecipe recipe = holder.value();
        builder.addDrawableWidget(this.helpers.getGuiHelper().createBlankDrawable(FLUID_WIDTH, FLUID_HEIGHT))
                .setPosition(FLUID_X, FLUID_Y)
                .setTooltip(Component.translatable("jei.elementum_valence.hydro_generator.fluid_tooltip", recipe.fluidPerTick()));
        builder.addDrawableWidget(this.helpers.getGuiHelper().createBlankDrawable(ENERGY_WIDTH, ENERGY_HEIGHT))
                .setPosition(ENERGY_X, ENERGY_Y)
                .setTooltip(Component.translatable("jei.elementum_valence.hydro_generator.energy_tooltip", recipe.energyPerTick()));
    }
}
