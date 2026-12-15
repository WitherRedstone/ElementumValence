package com.chinaex123.elementum_valence.common.compat.jei;

import com.chinaex123.elementum_valence.common.crafting.recipe.HydroGeneratorRecipe;
import com.chinaex123.elementum_valence.common.crafting.recipe.MaterialAlloyForgeRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmeltingRecipe;

import java.util.ArrayList;
import java.util.List;

public final class EVRecipeCache {
    private static volatile List<RecipeHolder<MaterialAlloyForgeRecipe>> materialAlloyForge = List.of();
    private static volatile List<RecipeHolder<HydroGeneratorRecipe>> hydroGenerator = List.of();
    private static volatile List<RecipeHolder<SmeltingRecipe>> smelting = List.of();

    public static List<RecipeHolder<MaterialAlloyForgeRecipe>> materialAlloyForge() {
        return materialAlloyForge;
    }

    public static List<RecipeHolder<HydroGeneratorRecipe>> hydroGenerator() {
        return hydroGenerator;
    }

    public static List<RecipeHolder<SmeltingRecipe>> smelting() {
        return smelting;
    }

    public static void update(Iterable<RecipeHolder<?>> recipes) {
        materialAlloyForge = collect(recipes);
        hydroGenerator = collectHydro(recipes);
        smelting = collectSmelting(recipes);
    }

    public static List<RecipeHolder<MaterialAlloyForgeRecipe>> collect(Iterable<RecipeHolder<?>> recipes) {
        List<RecipeHolder<MaterialAlloyForgeRecipe>> list = new ArrayList<>();
        for (RecipeHolder<?> holder : recipes) {
            if (holder.value() instanceof MaterialAlloyForgeRecipe recipe) {
                list.add(new RecipeHolder<>(holder.id(), recipe));
            }
        }
        return List.copyOf(list);
    }

    public static List<RecipeHolder<HydroGeneratorRecipe>> collectHydro(Iterable<RecipeHolder<?>> recipes) {
        List<RecipeHolder<HydroGeneratorRecipe>> list = new ArrayList<>();
        for (RecipeHolder<?> holder : recipes) {
            if (holder.value() instanceof HydroGeneratorRecipe recipe) {
                list.add(new RecipeHolder<>(holder.id(), recipe));
            }
        }
        return List.copyOf(list);
    }

    public static List<RecipeHolder<SmeltingRecipe>> collectSmelting(Iterable<RecipeHolder<?>> recipes) {
        List<RecipeHolder<SmeltingRecipe>> list = new ArrayList<>();
        for (RecipeHolder<?> holder : recipes) {
            if (holder.value() instanceof SmeltingRecipe recipe) {
                list.add(new RecipeHolder<>(holder.id(), recipe));
            }
        }
        return List.copyOf(list);
    }
}
