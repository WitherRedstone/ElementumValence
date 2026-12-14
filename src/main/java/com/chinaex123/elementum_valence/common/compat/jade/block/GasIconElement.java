package com.chinaex123.elementum_valence.common.compat.jade.block;

import com.chinaex123.elementum_core.util.ECColors;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import snownee.jade.api.ui.Element;
import snownee.jade.gui.ResizeableLayout;

public class GasIconElement extends Element implements ResizeableLayout {

    private static final int ICON_SIZE = 10;

    private final int color;
    private int freeWidth;
    private int freeHeight;
    private int flexGrow;

    public GasIconElement(int color) {
        this.color = color;
        this.width = ICON_SIZE;
        this.height = ICON_SIZE;
    }

    @Override
    public void setFreeSpace(int width, int height) {
        this.freeWidth = width;
        this.freeHeight = height;
    }

    @Override
    public void setFlexGrow(int flexGrow) {
        this.flexGrow = flexGrow;
    }

    @Override
    public int getFlexGrow() {
        return this.flexGrow;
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
        int drawWidth = this.freeWidth > 0 ? this.freeWidth : ICON_SIZE;
        int drawHeight = this.freeHeight > 0 ? this.freeHeight : ICON_SIZE;
        ECColors.renderGasIcon(graphics, drawX, drawY, drawWidth, drawHeight, this.color);
    }
}
