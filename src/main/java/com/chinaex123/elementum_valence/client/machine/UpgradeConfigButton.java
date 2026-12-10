package com.chinaex123.elementum_valence.client.machine;

import com.chinaex123.elementum_valence.ElementumValence;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class UpgradeConfigButton extends Button {
    private static final Identifier NORMAL = ElementumValence.id("textures/gui/config/upgrade_config.png");
    private static final Identifier HOVERED = ElementumValence.id("textures/gui/config/upgrade_config_hovered.png");
    private static final int SIZE = 26;

    private boolean active;

    public UpgradeConfigButton(int x, int y, OnPress onPress) {
        super(x, y, SIZE, SIZE, Component.empty(), onPress, DEFAULT_NARRATION);
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, this.isHovered() || this.active ? HOVERED : NORMAL,
                this.getX(), this.getY(), 0.0F, 0.0F, SIZE, SIZE, SIZE, SIZE);
    }
}