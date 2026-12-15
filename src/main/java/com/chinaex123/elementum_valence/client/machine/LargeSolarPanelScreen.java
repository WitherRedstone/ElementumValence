package com.chinaex123.elementum_valence.client.machine;

import com.chinaex123.elementum_valence.client.menu.LargeSolarPanelMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class LargeSolarPanelScreen extends SolarPanelScreen<LargeSolarPanelMenu> {

    public LargeSolarPanelScreen(LargeSolarPanelMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }
}
