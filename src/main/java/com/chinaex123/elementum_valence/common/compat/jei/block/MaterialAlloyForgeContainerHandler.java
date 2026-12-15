package com.chinaex123.elementum_valence.common.compat.jei.block;

import com.chinaex123.elementum_valence.client.machine.MaterialAlloyForgeScreen;
import com.chinaex123.elementum_valence.common.compat.jei.EVJeiClickables;
import com.chinaex123.elementum_valence.common.compat.jei.EVJeiRecipeTypes;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;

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
        return EVJeiClickables.soundArea(PROGRESS_X, PROGRESS_Y, PROGRESS_WIDTH, PROGRESS_HEIGHT,
                EVJeiRecipeTypes.MATERIAL_ALLOY_FORGE);
    }
}
