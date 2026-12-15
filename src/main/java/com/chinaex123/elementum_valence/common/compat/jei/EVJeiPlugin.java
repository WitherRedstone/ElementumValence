package com.chinaex123.elementum_valence.common.compat.jei;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.client.machine.HydroGeneratorScreen;
import com.chinaex123.elementum_valence.client.machine.MaterialAlloyForgeScreen;
import com.chinaex123.elementum_valence.common.compat.jei.block.HydroGeneratorContainerHandler;
import com.chinaex123.elementum_valence.common.compat.jei.block.HydroGeneratorRecipeCategory;
import com.chinaex123.elementum_valence.common.compat.jei.block.MaterialAlloyForgeContainerHandler;
import com.chinaex123.elementum_valence.common.compat.jei.block.MaterialAlloyForgeRecipeCategory;
import com.chinaex123.elementum_valence.common.crafting.recipe.HydroGeneratorRecipe;
import com.chinaex123.elementum_valence.common.crafting.recipe.MaterialAlloyForgeRecipe;
import com.chinaex123.elementum_valence.common.init.EVBlocks;
import com.chinaex123.elementum_valence.common.init.EVItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.registration.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.List;

@JeiPlugin
public class EVJeiPlugin implements IModPlugin {
    private static final Identifier UID = ElementumValence.id("jei_plugin");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new MaterialAlloyForgeRecipeCategory(registration.getJeiHelpers()));
        registration.addRecipeCategories(new HydroGeneratorRecipeCategory(registration.getJeiHelpers()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<RecipeHolder<MaterialAlloyForgeRecipe>> recipes = EVRecipeCache.materialAlloyForge();
        if (recipes.isEmpty()) {
            MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
            if (server != null) {
                recipes = EVRecipeCache.collect(server.getRecipeManager().getRecipes());
            }
        }
        if (!recipes.isEmpty()) {
            registration.addRecipes(EVJeiRecipeTypes.MATERIAL_ALLOY_FORGE, recipes);
        }
        List<RecipeHolder<HydroGeneratorRecipe>> hydroRecipes = EVRecipeCache.hydroGenerator();
        if (hydroRecipes.isEmpty()) {
            MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
            if (server != null) {
                hydroRecipes = EVRecipeCache.collectHydro(server.getRecipeManager().getRecipes());
            }
        }
        if (!hydroRecipes.isEmpty()) {
            registration.addRecipes(EVJeiRecipeTypes.HYDRO_GENERATOR, hydroRecipes);
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(EVJeiRecipeTypes.MATERIAL_ALLOY_FORGE, EVBlocks.MATERIAL_ALLOY_FORGE.get());
        registration.addCraftingStation(IRecipeHolderType.create(RecipeType.SMELTING),
                EVBlocks.MATERIAL_ALLOY_FORGE.get());
        registration.addCraftingStation(EVJeiRecipeTypes.HYDRO_GENERATOR, EVBlocks.HYDRO_GENERATOR.get());
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        ISubtypeInterpreter<ItemStack> byName = (stack, context) -> {
            Component name = stack.get(DataComponents.CUSTOM_NAME);
            return name == null ? "" : name.getString();
        };
        registration.registerSubtypeInterpreter(EVItems.CREATIVE_FLUID_TANK.get(), byName);
        registration.registerSubtypeInterpreter(EVItems.CREATIVE_GAS_TANK.get(), byName);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(MaterialAlloyForgeScreen.class, new MaterialAlloyForgeContainerHandler());
        registration.addGuiContainerHandler(HydroGeneratorScreen.class, new HydroGeneratorContainerHandler());
    }
}
