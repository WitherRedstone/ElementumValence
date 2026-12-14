package com.chinaex123.elementum_valence.common.compat.jade.block;

import com.chinaex123.elementum_core.util.ECColors;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import snownee.jade.api.ui.Element;

public class GasBarElement extends Element {

    private static final int BAR_WIDTH = 100;
    private static final int BAR_HEIGHT = 12;
    private static final int ICON_SIZE = 10;

    private final int color;
    private final float fraction;

    public GasBarElement(int color, float fraction) {
        this.color = color;
        this.fraction = Math.clamp(fraction, 0.0F, 1.0F);
        this.width = BAR_WIDTH;
        this.height = BAR_HEIGHT;
    }

    @Override
    public Component getNarration() {
        return Component.empty();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int x, int y, float partialTick) {
        int drawX = x >= 0 ? x : this.getX();
        int drawY = y >= 0 ? y : this.getY();
        if (drawX < 0 || drawY < 0) {
            return;
        }

        int right = drawX + BAR_WIDTH;
        int bottom = drawY + BAR_HEIGHT;

        graphics.fill(drawX, drawY, right, bottom, 0xFF2B2B2B);
        graphics.fill(drawX, drawY, right, drawY + 1, 0xFF565656);
        graphics.fill(drawX, bottom - 1, right, bottom, 0xFF565656);

        int filled = Math.round(BAR_WIDTH * this.fraction);
        if (filled > 0) {
            graphics.fill(drawX, drawY + 1, drawX + filled, bottom - 1, (this.color & 0xFFFFFF) | 0xC0000000);
        }

        if (this.fraction > 0.0F) {
            ECColors.renderGasIcon(graphics, drawX + 1, drawY + 1, ICON_SIZE, ICON_SIZE, this.color);
        }
    }
}
