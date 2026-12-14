package com.chinaex123.elementum_valence.client.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineScreen;
import com.chinaex123.elementum_valence.client.menu.FluidTankMenu;
import com.chinaex123.elementum_valence.common.util.AmountFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;

public class FluidTankScreen extends AbstractMachineScreen<FluidTankMenu> {

    private static final Rect FLUID_BAR = new Rect(56, 20, 63, 49);

    public FluidTankScreen(FluidTankMenu menu, Inventory playerInventory, Component title) {
        this(menu, playerInventory, title, ElementumValence.id("textures/gui/machine/fluid_tank.png"));
    }

    protected FluidTankScreen(FluidTankMenu menu, Inventory playerInventory, Component title, Identifier texture) {
        super(menu, playerInventory, title, texture, 176, 166);
    }

    @Override
    protected Rect energyBar() {
        return null;
    }

    @Override
    protected Rect progressBar() {
        return null;
    }

    @Override
    protected Rect fluidBar() {
        return FLUID_BAR;
    }

    private FluidStack tankFluid() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return FluidStack.EMPTY;
        }
        BlockEntity be = minecraft.level.getBlockEntity(this.menu.getBlockPos());
        return be instanceof AbstractMachineBlockEntity machine ? machine.getFluidOutput() : FluidStack.EMPTY;
    }

    private int tankCapacity() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return 0;
        }
        BlockEntity be = minecraft.level.getBlockEntity(this.menu.getBlockPos());
        return be instanceof AbstractMachineBlockEntity machine ? machine.getFluidCapacity() : 0;
    }

    @Override
    protected void renderFluidBar(GuiGraphicsExtractor graphics) {
        FluidStack fluid = this.tankFluid();
        int capacity = this.tankCapacity();
        if (fluid.isEmpty() || capacity <= 0) {
            return;
        }
        int filled = (int) (FLUID_BAR.height() * (fluid.getAmount() / (double) capacity));
        if (filled <= 0) {
            return;
        }
        int top = this.topPos + FLUID_BAR.y() + FLUID_BAR.height() - filled;
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(fluid.getFluid().defaultFluidState());
        TextureAtlasSprite sprite = model.stillMaterial().sprite();
        int color = model.fluidTintSource() != null ? model.fluidTintSource().colorAsStack(fluid) : 0xFFFFFFFF;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite,
                this.leftPos + FLUID_BAR.x(), top, FLUID_BAR.width(), filled, color);
    }

    @Override
    protected void renderTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (!this.config.isOpen() && !this.upgradeConfig.isOpen()
                && mouseX >= this.leftPos + FLUID_BAR.x()
                && mouseX < this.leftPos + FLUID_BAR.x() + FLUID_BAR.width()
                && mouseY >= this.topPos + FLUID_BAR.y()
                && mouseY < this.topPos + FLUID_BAR.y() + FLUID_BAR.height()) {
            FluidStack fluid = this.tankFluid();
            int capacity = this.tankCapacity();
            boolean unlimited = capacity >= Integer.MAX_VALUE;
            Component amount = unlimited
                    ? Component.translatable("tooltip.elementum_valence.unlimited")
                    : Component.translatable("gui.elementum_valence.fluid", AmountFormat.format(fluid.getAmount()), AmountFormat.format(capacity));
            java.util.List<net.minecraft.util.FormattedCharSequence> tooltip = new java.util.ArrayList<>();
            if (!fluid.isEmpty()) {
                tooltip.add(fluid.getHoverName().getVisualOrderText());
            }
            tooltip.add(amount.getVisualOrderText());
            graphics.setTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
            return;
        }
        super.renderTooltips(graphics, mouseX, mouseY);
    }
}
