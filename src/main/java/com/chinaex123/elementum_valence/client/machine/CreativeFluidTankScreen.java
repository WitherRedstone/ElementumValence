package com.chinaex123.elementum_valence.client.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.client.menu.FluidTankMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class CreativeFluidTankScreen extends FluidTankScreen {

    private static final Identifier TEXTURE = ElementumValence.id("textures/gui/machine/creative_fluid_tank.png");

    public CreativeFluidTankScreen(FluidTankMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE);
    }
}
