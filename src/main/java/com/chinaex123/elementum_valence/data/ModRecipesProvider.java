package com.chinaex123.elementum_valence.data;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.data.recipes.HydroGeneratorRecipes;
import com.chinaex123.elementum_valence.data.recipes.MaterialAlloyForgeRecipes;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;

public class ModRecipesProvider extends RecipeProvider {

    public ModRecipesProvider(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements, ElementumValence.MODID);
    }

    @Override
    protected void buildRecipes() {
        MaterialAlloyForgeRecipes.materialAlloyForgeRecipes(this.output);
        HydroGeneratorRecipes.hydroGeneratorRecipes(this.output);
    }
}
