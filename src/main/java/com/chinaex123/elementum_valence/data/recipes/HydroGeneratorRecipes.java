package com.chinaex123.elementum_valence.data.recipes;

import com.chinaex123.elementum_valence.common.crafting.recipe.HydroGeneratorRecipe;
import com.chinaex123.elementum_valence.data.builder.HydroGeneratorRecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.level.material.Fluids;

/**
 * 水力发电机的配方。
 */
public final class HydroGeneratorRecipes {

    public static void hydroGeneratorRecipes(RecipeOutput output) {
        HydroGeneratorRecipeBuilder.builder()
                .setFluid(Fluids.WATER)
                .setFluidPerTick(HydroGeneratorRecipe.DEFAULT_FLUID_PER_TICK)
                .setEnergyPerTick(HydroGeneratorRecipe.DEFAULT_ENERGY_PER_TICK)
                .save(output, "hydro_generator/water");
    }
}
