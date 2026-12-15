package com.chinaex123.elementum_valence.client.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineScreen;
import com.chinaex123.elementum_valence.client.menu.SolarPanelMenu;
import com.chinaex123.elementum_valence.common.util.AmountFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.Level;

import java.util.List;

public class SolarPanelScreen<M extends SolarPanelMenu> extends AbstractMachineScreen<M> {

    private static final Identifier SUN_TEXTURE = ElementumValence.id("textures/gui/sun.png");
    private static final Identifier MOON_TEXTURE = ElementumValence.id("textures/gui/sun_no.png");
    private static final int SUN_X = 27;
    private static final int SUN_Y = 38;
    private static final int SUN_SIZE = 14;

    protected static final Rect ENERGY_BAR = new Rect(55, 18, 66, 53);

    public SolarPanelScreen(M menu, Inventory playerInventory, Component title) {
        this(menu, playerInventory, title, ElementumValence.id("textures/gui/machine/solar_panel.png"));
    }

    protected SolarPanelScreen(M menu, Inventory playerInventory, Component title, Identifier texture) {
        super(menu, playerInventory, title, texture, 176, 166);
    }

    @Override
    protected Rect energyBar() {
        return ENERGY_BAR;
    }

    @Override
    protected Rect progressBar() {
        return null;
    }

    @Override
    protected Rect fluidBar() {
        return null;
    }

    @Override
    protected void renderMachineContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Level level = Minecraft.getInstance().level;
        boolean daytime = level != null && level.isBrightOutside();
        graphics.blit(RenderPipelines.GUI_TEXTURED, daytime ? SUN_TEXTURE : MOON_TEXTURE,
                this.leftPos + SUN_X, this.topPos + SUN_Y, 0.0F, 0.0F,
                SUN_SIZE, SUN_SIZE, SUN_SIZE, SUN_SIZE);
    }

    @Override
    protected void renderEnergyBar(GuiGraphicsExtractor graphics) {
        EnergyCellScreen.drawLargeEnergyBar(graphics, this.leftPos, this.topPos, this.menu.getEnergy(), this.menu.getMaxEnergy());
    }

    @Override
    protected void renderTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (!this.config.isOpen() && !this.upgradeConfig.isOpen() && this.hoveredSlot == null) {
            int x = mouseX - this.leftPos;
            int y = mouseY - this.topPos;
            if (x >= SUN_X && x < SUN_X + SUN_SIZE && y >= SUN_Y && y < SUN_Y + SUN_SIZE) {
                graphics.setComponentTooltipForNextFrame(this.font, this.buildGenerationTooltip(), mouseX, mouseY);
                return;
            }
        }
        super.renderTooltips(graphics, mouseX, mouseY);
    }

    protected List<Component> buildGenerationTooltip() {
        return List.of(
                Component.translatable("gui.elementum_valence.solar.generation",
                        AmountFormat.format(this.menu.getGenerationRate())),
                Component.translatable("gui.elementum_valence.solar.max_generation",
                        AmountFormat.format(this.menu.getMaxGenerationRate())));
    }
}
