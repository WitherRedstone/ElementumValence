package com.chinaex123.elementum_valence.client.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineScreen;
import com.chinaex123.elementum_valence.client.menu.HydroGeneratorMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class HydroGeneratorScreen extends AbstractMachineScreen<HydroGeneratorMenu> {

    private static final Rect ENERGY_BAR = new Rect(130, 16, 18, 58);
    private static final Rect FLUID_BAR = new Rect(56, 20, 63, 49);

    public HydroGeneratorScreen(HydroGeneratorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title,
                ElementumValence.id("textures/gui/machine/hydro_generator.png"), 176, 166);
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
        return FLUID_BAR;
    }
}
