package com.chinaex123.elementum_valence.common.init;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.crafting.recipe.HydroGeneratorRecipe;
import com.chinaex123.elementum_valence.common.crafting.recipe.MaterialAlloyForgeRecipe;
import com.chinaex123.elementum_valence.common.crafting.serializer.HydroGeneratorRecipeSerializer;
import com.chinaex123.elementum_valence.common.crafting.serializer.MaterialAlloyForgeRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface EVRecipes {
    DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, ElementumValence.MODID);
    DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ElementumValence.MODID);

    /** 熔炉配方类型。 */
    RecipeType<SmeltingRecipe> SMELTING = RecipeType.SMELTING;

    /** 物质合金炉配方类型。 */
    DeferredHolder<RecipeType<?>, RecipeType<MaterialAlloyForgeRecipe>> MATERIAL_ALLOY_FORGE = RECIPE_TYPES.register("material_alloy_forge",
            () -> RecipeType.<MaterialAlloyForgeRecipe>simple(ElementumValence.id("material_alloy_forge")));

    DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MaterialAlloyForgeRecipe>> MATERIAL_ALLOY_FORGE_SERIALIZER = RECIPE_SERIALIZERS.register("material_alloy_forge",
            () -> MaterialAlloyForgeRecipeSerializer.SERIALIZER);

    /** 水力发电机配方类型 */
    DeferredHolder<RecipeType<?>, RecipeType<HydroGeneratorRecipe>> HYDRO_GENERATOR = RECIPE_TYPES.register("hydro_generator",
            () -> RecipeType.<HydroGeneratorRecipe>simple(ElementumValence.id("hydro_generator")));

    DeferredHolder<RecipeSerializer<?>, RecipeSerializer<HydroGeneratorRecipe>> HYDRO_GENERATOR_SERIALIZER = RECIPE_SERIALIZERS.register("hydro_generator",
            () -> HydroGeneratorRecipeSerializer.SERIALIZER);

    static void register(IEventBus eventBus) {
        RECIPE_TYPES.register(eventBus);
        RECIPE_SERIALIZERS.register(eventBus);
    }
}
