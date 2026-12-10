package com.chinaex123.elementum_valence.api.jei;

import com.chinaex123.elementum_valence.ElementumValence;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IJeiHelpers;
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
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/**
 * 机器 JEI 配方类别基类。
 * 统一处理：背景/图标/尺寸、槽位、能量条与提示、流体条与提示、处理时间文本。
 * 子类只需提供贴图、标题、图标、槽位坐标与配方适配。
 */
public abstract class AbstractMachineRecipeCategory<T> implements IRecipeCategory<T> {

    protected static final int ENERGY_X = 7;
    protected static final int ENERGY_Y = 14;
    protected static final int ENERGY_WIDTH = 10;
    protected static final int ENERGY_HEIGHT = 53;
    protected static final Identifier ENERGY_TEXTURE = ElementumValence.id("textures/gui/slot/energy_filled.png");

    protected final IJeiHelpers helpers;

    private final IDrawable background;
    private final IDrawable icon;
    private final IRecipeType<T> recipeType;
    private final Component title;

    protected AbstractMachineRecipeCategory(IJeiHelpers helpers, IRecipeType<T> recipeType, Component title,
                                            Identifier backgroundTexture, int width, int height, ItemStack iconStack) {
        this.helpers = helpers;
        this.recipeType = recipeType;
        this.title = title;
        this.background = helpers.getGuiHelper().drawableBuilder(backgroundTexture, 0, 0, width, height).build();
        this.icon = helpers.getGuiHelper().createDrawableItemStack(iconStack);
    }

    @Override
    public IRecipeType<T> getRecipeType() {
        return this.recipeType;
    }

    @Override
    public Component getTitle() {
        return this.title;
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

    /** 绘制背景。 */
    protected void drawBackground(GuiGraphicsExtractor graphics) {
        this.background.draw(graphics, 0, 0);
    }

    /** 添加输入槽。 */
    protected void addInputSlot(IRecipeLayoutBuilder builder, int x, int y, Ingredient ingredient) {
        builder.addSlot(RecipeIngredientRole.INPUT, x, y).add(ingredient);
    }

    /** 添加输出槽。 */
    protected void addOutputSlot(IRecipeLayoutBuilder builder, int x, int y, ItemStack stack) {
        builder.addSlot(RecipeIngredientRole.OUTPUT, x, y).add(stack);
    }

    /** 默认位置绘制能量条（从下往上填充）。 */
    protected void drawEnergyBar(GuiGraphicsExtractor graphics, long energy, long capacity) {
        this.drawEnergyBar(graphics, ENERGY_X, ENERGY_Y, ENERGY_WIDTH, ENERGY_HEIGHT, energy, capacity);
    }

    protected void drawEnergyBar(GuiGraphicsExtractor graphics, int x, int y, int width, int height, long energy, long capacity) {
        int filled = (int) (height * Math.min(1.0, energy / (double) capacity));
        if (filled <= 0) {
            return;
        }
        int srcHeight = Math.min(58, (int) Math.ceil(58 * filled / (double) height));
        int srcY = 58 - srcHeight;
        int destY = y + height - filled;
        graphics.blit(RenderPipelines.GUI_TEXTURED, ENERGY_TEXTURE, x, destY, 0.0F, (float) srcY, width, filled, width, 58);
    }

    /** 绘制流体条（从下往上填充）。 */
    protected void drawFluidBar(GuiGraphicsExtractor graphics, FluidStack fluid, int x, int y, int width, int height, int capacity) {
        if (fluid.isEmpty()) {
            return;
        }
        int filled = (int) (height * Math.min(1.0, fluid.getAmount() / (double) Math.max(1, capacity)));
        if (filled <= 0) {
            return;
        }
        int top = y + height - filled;
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(fluid.getFluid().defaultFluidState());
        TextureAtlasSprite sprite = model.stillMaterial().sprite();
        int color = model.fluidTintSource() != null ? model.fluidTintSource().colorAsStack(fluid) : 0xFFFFFFFF;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, top, width, filled, color);
    }

    /** 绘制处理时间文本。 */
    protected void drawProcessingTime(GuiGraphicsExtractor graphics, Component timeText, int x, int y) {
        graphics.text(Minecraft.getInstance().font, timeText, x, y, 0xFF404040, false);
    }

    /** 能量悬停提示控件（默认能量条位置）。 */
    protected void addEnergyWidget(IRecipeExtrasBuilder builder, long totalEnergy, int energyPerTick) {
        builder.addDrawableWidget(this.helpers.getGuiHelper().createBlankDrawable(ENERGY_WIDTH, ENERGY_HEIGHT))
                .setPosition(ENERGY_X, ENERGY_Y)
                .setTooltip(Component.translatable("jei.elementum_valence.energy.tooltip", totalEnergy, energyPerTick));
    }

    /** 流体悬停提示控件。 */
    protected void addFluidWidget(IRecipeExtrasBuilder builder, FluidStack fluid, int x, int y, int width, int height, int capacity) {
        if (fluid.isEmpty()) {
            return;
        }
        builder.addDrawableWidget(this.helpers.getGuiHelper().createBlankDrawable(width, height))
                .setPosition(x, y)
                .setTooltip(List.of(fluid.getHoverName(),
                        Component.translatable("gui.elementum_valence.fluid", fluid.getAmount(), capacity)));
    }
}
