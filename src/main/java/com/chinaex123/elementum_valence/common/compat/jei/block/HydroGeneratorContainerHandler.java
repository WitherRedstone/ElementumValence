package com.chinaex123.elementum_valence.common.compat.jei.block;

import com.chinaex123.elementum_valence.client.machine.HydroGeneratorScreen;
import com.chinaex123.elementum_valence.common.compat.jei.EVJeiClickables;
import com.chinaex123.elementum_valence.common.compat.jei.EVJeiRecipeTypes;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;

import java.util.Collection;

public class HydroGeneratorContainerHandler implements IGuiContainerHandler<HydroGeneratorScreen> {
    private static final int FLUID_X = 56;
    private static final int FLUID_Y = 20;
    private static final int FLUID_WIDTH = 63;
    private static final int FLUID_HEIGHT = 49;

    @Override
    public Collection<IGuiClickableArea> getGuiClickableAreas(HydroGeneratorScreen screen, double mouseX, double mouseY) {
        if (screen.isConfigOpen() || screen.isUpgradeOpen()) {
            return java.util.List.of();
        }
        return EVJeiClickables.soundArea(FLUID_X, FLUID_Y, FLUID_WIDTH, FLUID_HEIGHT,
                EVJeiRecipeTypes.HYDRO_GENERATOR);
    }
}
