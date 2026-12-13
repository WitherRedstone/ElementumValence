package com.chinaex123.elementum_valence.client.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineScreen;
import com.chinaex123.elementum_valence.client.menu.EnergyCellMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class EnergyCellScreen extends AbstractMachineScreen<EnergyCellMenu> {

    private static final Identifier LARGE_ENERGY_FILLED = ElementumValence.id("textures/gui/slot/large_energy_filled.png");
    private static final Identifier LARGE_ENERGY_EMPTY = ElementumValence.id("textures/gui/slot/large_energy_empty.png");

    protected static final Rect ENERGY_BAR = new Rect(55, 18, 66, 53);

    public EnergyCellScreen(EnergyCellMenu menu, Inventory playerInventory, Component title) {
        this(menu, playerInventory, title, ElementumValence.id("textures/gui/machine/energy_cell.png"));
    }

    protected EnergyCellScreen(EnergyCellMenu menu, Inventory playerInventory, Component title, Identifier texture) {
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

    protected static void drawLargeEnergyBar(GuiGraphicsExtractor graphics, int leftPos, int topPos,
                                             int energy, int maxEnergy) {
        int x = leftPos + ENERGY_BAR.x();
        int y = topPos + ENERGY_BAR.y();
        graphics.blit(RenderPipelines.GUI_TEXTURED, LARGE_ENERGY_EMPTY, x, y, 0.0F, 0.0F,
                ENERGY_BAR.width(), ENERGY_BAR.height(), ENERGY_BAR.width(), ENERGY_BAR.height());
        if (maxEnergy <= 0 || energy <= 0) {
            return;
        }
        int filled = (int) Math.min(ENERGY_BAR.height(), Math.round(ENERGY_BAR.height() * (energy / (double) maxEnergy)));
        if (filled <= 0) {
            return;
        }
        int srcY = ENERGY_BAR.height() - filled;
        graphics.blit(RenderPipelines.GUI_TEXTURED, LARGE_ENERGY_FILLED, x, y + srcY, 0.0F, srcY,
                ENERGY_BAR.width(), filled, ENERGY_BAR.width(), ENERGY_BAR.height());
    }

    @Override
    protected void renderEnergyBar(GuiGraphicsExtractor graphics) {
        drawLargeEnergyBar(graphics, this.leftPos, this.topPos, this.menu.getEnergy(), this.menu.getMaxEnergy());
    }
}