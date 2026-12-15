package com.chinaex123.elementum_valence.common.crafting.serializer;

import com.chinaex123.elementum_valence.common.crafting.recipe.HydroGeneratorRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class HydroGeneratorRecipeSerializer {
    public static final RecipeSerializer<HydroGeneratorRecipe> SERIALIZER =
            new RecipeSerializer<>(HydroGeneratorRecipe.MAP_CODEC, HydroGeneratorRecipe.STREAM_CODEC);
}
