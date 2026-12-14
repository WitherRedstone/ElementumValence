package com.chinaex123.elementum_valence.client.creative;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.init.EVCreativeSections;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class EVCreativeTabSectionButton extends Button {

    private static final Identifier TEXTURE = ElementumValence.id("textures/gui/creative_inventory/section_button.png");
    private static final Identifier TEXTURE_SELECTED = ElementumValence.id("textures/gui/creative_inventory/section_button_selected.png");

    public static final int SIZE = 24;

    private static final int ITEM_OFFSET = (SIZE - 16) / 2;

    private final String tabId;
    private final int index;
    private final EVCreativeSections.Section section;

    public EVCreativeTabSectionButton(int x, int y, String tabId, int index, EVCreativeSections.Section section, OnPress onPress) {
        super(x, y, SIZE, SIZE, Component.empty(), onPress, Button.DEFAULT_NARRATION);
        this.tabId = tabId;
        this.index = index;
        this.section = section;
        this.setTooltip(Tooltip.create(section.name().copy()
                .append("\n")
                .append(Component.translatable("creative_tab." + ElementumValence.MODID + ".shift_hint")
                        .withStyle(ChatFormatting.GRAY))));
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Identifier texture = EVCreativeSections.isActive(this.tabId, this.index) ? TEXTURE_SELECTED : TEXTURE;
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture,
                this.getX(), this.getY(), 0.0F, 0.0F, SIZE, SIZE, SIZE, SIZE);
        graphics.item(this.section.icon().get(), this.getX() + ITEM_OFFSET, this.getY() + ITEM_OFFSET);
    }
}
