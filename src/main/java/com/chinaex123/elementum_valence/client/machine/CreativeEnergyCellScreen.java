package com.chinaex123.elementum_valence.client.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineScreen;
import com.chinaex123.elementum_valence.client.menu.CreativeEnergyCellMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class CreativeEnergyCellScreen extends AbstractMachineScreen<CreativeEnergyCellMenu> {

    public CreativeEnergyCellScreen(CreativeEnergyCellMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title,
                ElementumValence.id("textures/gui/machine/creative_energy_cell.png"), 176, 166);
    }

    @Override
    protected Rect energyBar() {
        return EnergyCellScreen.ENERGY_BAR;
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
    protected void renderEnergyBar(GuiGraphicsExtractor graphics) {
        EnergyCellScreen.drawLargeEnergyBar(graphics, this.leftPos, this.topPos,
                this.menu.getEnergy(), this.menu.getMaxEnergy());
    }
}