package com.chinaex123.elementum_valence.common.compat.jei;

import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.util.List;

public final class EVJeiClickables {

    public static IGuiClickableArea withClickSound(IGuiClickableArea area) {
        return new IGuiClickableArea() {
            @Override
            public Rect2i getArea() {
                return area.getArea();
            }

            @Override
            public boolean isTooltipEnabled() {
                return area.isTooltipEnabled();
            }

            @Override
            public void getTooltip(ITooltipBuilder tooltip) {
                area.getTooltip(tooltip);
            }

            @Override
            public void onClick(IFocusFactory focusFactory, IRecipesGui recipesGui) {
                Minecraft.getInstance().getSoundManager()
                        .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                area.onClick(focusFactory, recipesGui);
            }
        };
    }

    public static List<IGuiClickableArea> soundArea(int x, int y, int width, int height, IRecipeType<?>... types) {
        return List.of(withClickSound(IGuiClickableArea.createBasic(x, y, width, height, types)));
    }
}
