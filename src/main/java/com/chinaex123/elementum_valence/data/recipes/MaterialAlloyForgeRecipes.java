package com.chinaex123.elementum_valence.data.recipes;

import com.chinaex123.elementum_valence.data.builder.MaterialAlloyForgeRecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluids;

/**
 * 物质合金炉的配方。
 */
public final class MaterialAlloyForgeRecipes {

    public static void materialAlloyForgeRecipes(RecipeOutput output) {
        // ====================== 临时配方 ======================
        // 石头 + 钻石 -> 绿宝石（默认 50 FE/t，3 秒）
        MaterialAlloyForgeRecipeBuilder.builder()
                .setInput1(Ingredient.of(Items.STONE))
                .setInput2(Ingredient.of(Items.DIAMOND))
                .setResult(new ItemStackTemplate(Items.EMERALD))
                .save(output, "material_alloy_forge/stone_diamond_to_emerald");

        // 圆石 + 玻璃 -> 玻璃瓶 + 1000mB 水（5 秒，100 FE/t）
        MaterialAlloyForgeRecipeBuilder.builder()
                .setInput1(Ingredient.of(Items.COBBLESTONE))
                .setInput2(Ingredient.of(Items.GLASS))
                .setResult(new ItemStackTemplate(Items.GLASS_BOTTLE))
                .setFluidOutput(Fluids.WATER, 1000)
                .setEnergyPerTick(100)
                .setCookingTime(100)
                .save(output, "material_alloy_forge/water_forge");

        // 铁矿石 + 煤炭 -> 铁锭，并概率产出金锭/石英/钻石（默认 50 FE/t，3 秒）
        MaterialAlloyForgeRecipeBuilder.builder()
                .setInput1(Ingredient.of(Items.IRON_ORE))
                .setInput2(Ingredient.of(Items.COAL))
                .setResult(new ItemStackTemplate(Items.IRON_INGOT))
                .addChancedOutput(new ItemStackTemplate(Items.GOLD_INGOT), 0.5F)
                .addChancedOutput(new ItemStackTemplate(Items.QUARTZ), 0.25F)
                .addChancedOutput(new ItemStackTemplate(Items.DIAMOND), 0.1F)
                .save(output, "material_alloy_forge/iron_ore_chance");

        // 金矿石 + 煤炭 -> 金锭 + 10% 绿宝石（5 秒，100 FE/t）
        MaterialAlloyForgeRecipeBuilder.builder()
                .setInput1(Ingredient.of(Items.GOLD_ORE))
                .setInput2(Ingredient.of(Items.COAL))
                .setResult(new ItemStackTemplate(Items.GOLD_INGOT))
                .addChancedOutput(new ItemStackTemplate(Items.EMERALD), 0.1F)
                .setEnergyPerTick(100)
                .setCookingTime(100)
                .save(output, "material_alloy_forge/gold_ore_forge");
    }
}
