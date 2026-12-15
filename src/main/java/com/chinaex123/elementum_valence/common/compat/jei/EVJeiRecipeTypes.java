package com.chinaex123.elementum_valence.common.compat.jei;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.crafting.recipe.HydroGeneratorRecipe;
import com.chinaex123.elementum_valence.common.crafting.recipe.MaterialAlloyForgeRecipe;
import mezz.jei.api.recipe.types.IRecipeHolderType;

public final class EVJeiRecipeTypes {
    public static final IRecipeHolderType<MaterialAlloyForgeRecipe> MATERIAL_ALLOY_FORGE = IRecipeHolderType.create(ElementumValence.id("material_alloy_forge"));
    public static final IRecipeHolderType<HydroGeneratorRecipe> HYDRO_GENERATOR = IRecipeHolderType.create(ElementumValence.id("hydro_generator"));
}
