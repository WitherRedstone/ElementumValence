package com.chinaex123.elementum_valence.data.builder;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.crafting.recipe.HydroGeneratorRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.material.Fluid;

public class HydroGeneratorRecipeBuilder {
    private Identifier fluid;
    private int fluidPerTick = HydroGeneratorRecipe.DEFAULT_FLUID_PER_TICK;
    private int energyPerTick = HydroGeneratorRecipe.DEFAULT_ENERGY_PER_TICK;

    public static HydroGeneratorRecipeBuilder builder() {
        return new HydroGeneratorRecipeBuilder();
    }

    public HydroGeneratorRecipeBuilder setFluid(Fluid fluid) {
        this.fluid = BuiltInRegistries.FLUID.getKey(fluid);
        return this;
    }

    public HydroGeneratorRecipeBuilder setFluidPerTick(int fluidPerTick) {
        this.fluidPerTick = fluidPerTick;
        return this;
    }

    public HydroGeneratorRecipeBuilder setEnergyPerTick(int energyPerTick) {
        this.energyPerTick = energyPerTick;
        return this;
    }

    public void save(RecipeOutput output) {
        String path = this.fluid == null ? "water" : this.fluid.getPath();
        save(output, "hydro_generator/" + path);
    }

    public void save(RecipeOutput output, String name) {
        ResourceKey<Recipe<?>> id = ResourceKey.create(Registries.RECIPE, ElementumValence.id(name));
        output.accept(id, new HydroGeneratorRecipe(this.fluid, this.fluidPerTick, this.energyPerTick), null);
    }
}
