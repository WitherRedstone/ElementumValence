package com.chinaex123.elementum_valence.client.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineScreen;
import com.chinaex123.elementum_valence.client.menu.MaterialAlloyForgeMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * 物质合金炉界面。
 */
public class MaterialAlloyForgeScreen extends AbstractMachineScreen<MaterialAlloyForgeMenu> {

    private static final Identifier TEXTURE = ElementumValence.id("textures/gui/machine/material_alloy_forge.png");

    public MaterialAlloyForgeScreen(MaterialAlloyForgeMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected Rect energyBar() {
        return new Rect(7, 14, 10, 52);
    }

    @Override
    protected Rect progressBar() {
        return new Rect(77, 38, 22, 7);
    }

    @Override
    protected Rect fluidBar() {
        return new Rect(155, 15, 11, 52);
    }
}
