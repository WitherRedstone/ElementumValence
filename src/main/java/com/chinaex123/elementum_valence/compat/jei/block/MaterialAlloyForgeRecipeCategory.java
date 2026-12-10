package com.chinaex123.elementum_valence.compat.jei.block;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.blockentity.machine.MaterialAlloyForgeBlockEntity;
import com.chinaex123.elementum_valence.compat.jei.EVJeiRecipeTypes;
import com.chinaex123.elementum_valence.crafting.recipe.MaterialAlloyForgeRecipe;
import com.chinaex123.elementum_valence.init.EVBlocks;
import com.chinaex123.elementum_valence.util.EVTimeUtils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;

public class MaterialAlloyForgeRecipeCategory implements IRecipeCategory<RecipeHolder<MaterialAlloyForgeRecipe>> {

    private static final Identifier JEI_CANVAS = ElementumValence.id("textures/gui/jei/material_alloy_forge.png");
    private static final Identifier ENERGY_TEXTURE = ElementumValence.id("textures/gui/slot/energy_filled.png");

    private static final int[] INPUT_X = {26, 44};
    private static final int[] INPUT_Y = {15, 33, 51};
    private static final int[] OUTPUT_X = {116, 134};
    private static final int[] OUTPUT_Y = {15, 33, 51};
    private static final int FLUID_X = 152;
    private static final int FLUID_Y = 15;
    private static final int FLUID_WIDTH = 11;
    private static final int FLUID_HEIGHT = 52;

    private final IJeiHelpers helpers;
    private final IDrawable background;
    private final IDrawable icon;

    public MaterialAlloyForgeRecipeCategory(IJeiHelpers helpers) {
        this.helpers = helpers;
        this.background = helpers.getGuiHelper().drawableBuilder(JEI_CANVAS, 0, 0, 176, 79).build();
        this.icon = helpers.getGuiHelper().createDrawableItemStack(new ItemStack(EVBlocks.MATERIAL_ALLOY_FORGE.get()));
    }

    @Override
    public IRecipeType<RecipeHolder<MaterialAlloyForgeRecipe>> getRecipeType() {
        return EVJeiRecipeTypes.MATERIAL_ALLOY_FORGE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("container.elementum_valence.material_alloy_forge");
    }

    @Override
    public int getWidth() {
        return this.background.getWidth();
    }

    @Override
    public int getHeight() {
        return this.background.getHeight();
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<MaterialAlloyForgeRecipe> holder, IFocusGroup focuses) {
        MaterialAlloyForgeRecipe recipe = holder.value();

        builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X[0], INPUT_Y[0]).add(recipe.input1());
        builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X[1], INPUT_Y[0]).add(recipe.input2());
        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X[0], OUTPUT_Y[0]).add(recipe.resultCopy());

        int chancedIndex = 0;
        for (MaterialAlloyForgeRecipe.ChancedOutput chanced : recipe.chancedOutputs()) {
            if (chancedIndex >= 5) {
                break;
            }
            int index = chancedIndex + 1;
            builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X[index % 2], OUTPUT_Y[index / 2])
                    .add(chanced.stack().create());
            chancedIndex++;
        }
    }

    @Override
    public void draw(RecipeHolder<MaterialAlloyForgeRecipe> holder, IRecipeSlotsView slotsView,
                     GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        MaterialAlloyForgeRecipe recipe = holder.value();
        this.background.draw(graphics, 0, 0);
        this.drawFluid(graphics, recipe);
        this.drawEnergy(graphics, recipe);
        this.drawRecipeTime(graphics, recipe);
    }

    private void drawEnergy(GuiGraphicsExtractor graphics, MaterialAlloyForgeRecipe recipe) {
        int filled = (int) (53 * Math.min(1.0, recipe.totalEnergy() / (double) MaterialAlloyForgeBlockEntity.MAX_ENERGY));
        if (filled <= 0) return;
        int srcHeight = Math.min(58, (int) Math.ceil(58 * filled / 53.0));
        int srcY = 58 - srcHeight;
        int destY = 14 + 53 - filled;
        graphics.blit(RenderPipelines.GUI_TEXTURED, ENERGY_TEXTURE, 7, destY, 0.0F, (float) srcY, 10, filled, 10, 58);
    }

    private void drawFluid(GuiGraphicsExtractor graphics, MaterialAlloyForgeRecipe recipe) {
        FluidStack fluid = recipe.fluidOutputCopy();
        if (fluid.isEmpty()) {
            return;
        }
        int capacity = Math.max(1, MaterialAlloyForgeBlockEntity.FLUID_CAPACITY);
        int filled = (int) (FLUID_HEIGHT * (fluid.getAmount() / (double) capacity));
        if (filled <= 0) {
            return;
        }
        int top = FLUID_Y + FLUID_HEIGHT - filled;
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(fluid.getFluid().defaultFluidState());
        TextureAtlasSprite sprite = model.stillMaterial().sprite();
        int color = model.fluidTintSource() != null ? model.fluidTintSource().colorAsStack(fluid) : 0xFFFFFFFF;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, FLUID_X + 3, top, FLUID_WIDTH, filled, color);
    }

    private void drawRecipeTime(GuiGraphicsExtractor graphics, MaterialAlloyForgeRecipe recipe) {
        graphics.text(Minecraft.getInstance().font, EVTimeUtils.formatTicks(recipe.cookingTime()),
                78, 48, 0xFF404040, false);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<MaterialAlloyForgeRecipe> holder, IFocusGroup focuses) {
        MaterialAlloyForgeRecipe recipe = holder.value();
        builder.addDrawableWidget(this.helpers.getGuiHelper().createBlankDrawable(11, 53))
                .setPosition(7, 14)
                .setTooltip(Component.translatable("jei.elementum_valence.material_alloy_forge.energy",
                        recipe.totalEnergy(), recipe.energyPerTick()));
        if (recipe.hasFluidOutput()) {
            FluidStack fluid = recipe.fluidOutputCopy();
            builder.addDrawableWidget(this.helpers.getGuiHelper().createBlankDrawable(FLUID_WIDTH, FLUID_HEIGHT))
                    .setPosition(FLUID_X + 3, FLUID_Y)
                    .setTooltip(java.util.List.of(fluid.getHoverName(),
                            Component.translatable("gui.elementum_valence.fluid",
                                    fluid.getAmount(), MaterialAlloyForgeBlockEntity.FLUID_CAPACITY)));
        }
    }
}
