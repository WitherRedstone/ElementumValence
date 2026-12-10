package com.chinaex123.elementum_valence.api.machine;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 红石控制按钮
 */
public class RedstoneModeButton extends Button {
    private static final int SIZE = 26;

    private final Supplier<RedstoneMode> mode;
    private final Consumer<RedstoneMode> onNext;
    private final Consumer<RedstoneMode> onPrevious;

    public RedstoneModeButton(int x, int y, Supplier<RedstoneMode> mode, Consumer<RedstoneMode> onNext, Consumer<RedstoneMode> onPrevious) {
        super(x, y, SIZE, SIZE, Component.empty(), button -> {}, DEFAULT_NARRATION);
        this.mode = mode;
        this.onNext = onNext;
        this.onPrevious = onPrevious;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!this.active || !this.visible) {
            return false;
        }
        if (!this.isMouseOver(event.x(), event.y())) {
            return false;
        }
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            this.playClickSound();
            this.onNext.accept(this.mode.get());
            return true;
        }
        if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            this.playClickSound();
            this.onPrevious.accept(this.mode.get());
            return true;
        }
        return true;
    }

    private void playClickSound() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        RedstoneMode current = this.mode.get();
        graphics.blit(RenderPipelines.GUI_TEXTURED, current.texture(), this.getX(), this.getY(),
                0.0F, 0.0F, SIZE, SIZE, SIZE, SIZE);
        if (this.isHovered()) {
            graphics.fill(this.getX(), this.getY(), this.getX() + SIZE, this.getY() + SIZE, 0x30FFFFFF);
            graphics.setComponentTooltipForNextFrame(Minecraft.getInstance().font,
                    List.of(Component.translatable(current.langKey())), mouseX, mouseY);
        }
    }
}
