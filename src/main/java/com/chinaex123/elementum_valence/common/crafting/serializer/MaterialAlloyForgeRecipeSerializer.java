package com.chinaex123.elementum_valence.common.crafting.serializer;

import com.chinaex123.elementum_valence.common.crafting.recipe.MaterialAlloyForgeRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class MaterialAlloyForgeRecipeSerializer {
    public static final RecipeSerializer<MaterialAlloyForgeRecipe> SERIALIZER =
            new RecipeSerializer<>(MaterialAlloyForgeRecipe.MAP_CODEC, MaterialAlloyForgeRecipe.STREAM_CODEC);
}
