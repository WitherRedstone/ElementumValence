package com.chinaex123.elementum_valence.client.machine;

import com.chinaex123.elementum_core.api.gas.Gas;
import com.chinaex123.elementum_core.api.gas.GasStack;
import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineScreen;
import com.chinaex123.elementum_valence.common.blockentity.machine.GasTankBlockEntity;
import com.chinaex123.elementum_valence.client.menu.GasTankMenu;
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
import net.minecraft.world.level.material.Fluids;

public class GasTankScreen extends AbstractMachineScreen<GasTankMenu> {

    private static final Rect GAS_BAR = new Rect(56, 20, 63, 49);

    public GasTankScreen(GasTankMenu menu, Inventory playerInventory, Component title) {
        this(menu, playerInventory, title, ElementumValence.id("textures/gui/machine/gas_tank.png"));
    }

    protected GasTankScreen(GasTankMenu menu, Inventory playerInventory, Component title, Identifier texture) {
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
        return null;
    }

    private GasTankBlockEntity tank() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return null;
        }
        BlockEntity be = minecraft.level.getBlockEntity(this.menu.getBlockPos());
        return be instanceof GasTankBlockEntity tank ? tank : null;
    }

    @Override
    protected void renderFluidBar(GuiGraphicsExtractor graphics) {
        GasTankBlockEntity tank = this.tank();
        if (tank == null) {
            return;
        }
        GasStack gas = tank.getGasForRender();
        int capacity = tank.getGasCapacity();
        if (gas.isEmpty() || capacity <= 0) {
            return;
        }
        int filled = (int) (GAS_BAR.height() * Math.min(1.0, gas.amount() / (double) capacity));
        if (filled <= 0) {
            return;
        }
        int top = this.topPos + GAS_BAR.y() + GAS_BAR.height() - filled;
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(Fluids.WATER.defaultFluidState());
        TextureAtlasSprite sprite = model.stillMaterial().sprite();
        int color = 0xFF000000 | (gas.gas().getTint() & 0xFFFFFF);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite,
                this.leftPos + GAS_BAR.x(), top, GAS_BAR.width(), filled, color);
    }

    @Override
    protected void renderTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (!this.config.isOpen() && !this.upgradeConfig.isOpen()
                && mouseX >= this.leftPos + GAS_BAR.x()
                && mouseX < this.leftPos + GAS_BAR.x() + GAS_BAR.width()
                && mouseY >= this.topPos + GAS_BAR.y()
                && mouseY < this.topPos + GAS_BAR.y() + GAS_BAR.height()) {
            GasTankBlockEntity tank = this.tank();
            if (tank == null) {
                return;
            }
            GasStack gas = tank.getGasForRender();
            int capacity = tank.getGasCapacity();
            Component amount = capacity >= Integer.MAX_VALUE
                    ? Component.translatable("tooltip.elementum_valence.unlimited")
                    : Component.translatable("gui.elementum_valence.gas", AmountFormat.format(gas.amount()), AmountFormat.format(capacity));
            java.util.List<net.minecraft.util.FormattedCharSequence> tooltip = new java.util.ArrayList<>();
            Gas content = gas.isEmpty() ? null : gas.gas();
            if (content != null) {
                tooltip.add(Component.translatable(content.getTranslationKey()).getVisualOrderText());
            }
            tooltip.add(amount.getVisualOrderText());
            graphics.setTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
            return;
        }
        super.renderTooltips(graphics, mouseX, mouseY);
    }
}
