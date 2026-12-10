package com.chinaex123.elementum_valence.compat.jei.block;

import com.chinaex123.elementum_valence.client.machine.MaterialAlloyForgeScreen;
import com.chinaex123.elementum_valence.compat.jei.EVJeiRecipeTypes;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.Collection;
import java.util.List;

public class MaterialAlloyForgeContainerHandler implements IGuiContainerHandler<MaterialAlloyForgeScreen> {
    private static final int PROGRESS_X = 77;
    private static final int PROGRESS_Y = 38;
    private static final int PROGRESS_WIDTH = 22;
    private static final int PROGRESS_HEIGHT = 7;

    @Override
    public Collection<IGuiClickableArea> getGuiClickableAreas(MaterialAlloyForgeScreen screen, double mouseX, double mouseY) {
        if (screen.isConfigOpen() || screen.isUpgradeOpen()) {
            return List.of();
        }
        return List.of(new IGuiClickableArea() {
            @Override
            public Rect2i getArea() {
                return new Rect2i(PROGRESS_X, PROGRESS_Y, PROGRESS_WIDTH, PROGRESS_HEIGHT);
            }

            @Override
            public void getTooltip(ITooltipBuilder tooltip) {
                tooltip.add(Component.translatable("jei.tooltip.show.recipes"));
            }

            @Override
            public void onClick(IFocusFactory focusFactory, IRecipesGui recipesGui) {
                Minecraft.getInstance().getSoundManager()
                        .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                recipesGui.showTypes(List.of(EVJeiRecipeTypes.MATERIAL_ALLOY_FORGE));
            }
        });
    }
}
