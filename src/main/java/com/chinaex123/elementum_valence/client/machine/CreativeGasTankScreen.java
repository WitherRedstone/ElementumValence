package com.chinaex123.elementum_valence.client.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.client.menu.GasTankMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class CreativeGasTankScreen extends GasTankScreen {

    private static final Identifier TEXTURE = ElementumValence.id("textures/gui/machine/creative_gas_tank.png");

    public CreativeGasTankScreen(GasTankMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE);
    }
}
