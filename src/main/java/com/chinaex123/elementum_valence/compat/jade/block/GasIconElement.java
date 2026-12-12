package com.chinaex123.elementum_valence.compat.jade.block;

import com.chinaex123.elementum_core.util.ECColors;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import snownee.jade.api.ui.Element;

public class GasIconElement extends Element {

    private final int color;

    public GasIconElement(int color) {
        this.color = color;
        this.width = 16;
        this.height = 16;
    }

    @Override
    public Component getNarration() {
        return Component.empty();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int x, int y, float partialTick) {
        ECColors.renderGasIcon(graphics, x, y, 16, 16, this.color);
    }
}
