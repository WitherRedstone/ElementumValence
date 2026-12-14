package com.chinaex123.elementum_valence.data.builder;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.crafting.recipe.MaterialAlloyForgeRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.material.Fluid;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MaterialAlloyForgeRecipeBuilder {

    /** 第一个输入原料 */
    private Ingredient input1;
    /** 第二个输入原料 */
    private Ingredient input2;
    /** 产出结果物品 */
    private ItemStackTemplate result;
    /** 产出流体注册名（可为空） */
    private Optional<Identifier> fluidOutput = Optional.empty();
    /** 产出流体数量（mB） */
    private int fluidOutputAmount = 0;
    /** 每 tick 消耗的 FE */
    private int energyPerTick = MaterialAlloyForgeRecipe.DEFAULT_ENERGY_PER_TICK;
    /** 加工时间（tick） */
    private int cookingTime = MaterialAlloyForgeRecipe.DEFAULT_COOKING_TIME;
    /** 概率输出列表 */
    private final List<MaterialAlloyForgeRecipe.ChancedOutput> chancedOutputs = new ArrayList<>();

    public static MaterialAlloyForgeRecipeBuilder builder() {
        return new MaterialAlloyForgeRecipeBuilder();
    }

    /**
     * 设置第一个输入原料。
     *
     * @param input1 输入原料
     * @return 当前构建器实例
     */
    public MaterialAlloyForgeRecipeBuilder setInput1(Ingredient input1) {
        this.input1 = input1;
        return this;
    }

    /**
     * 设置第二个输入原料。
     *
     * @param input2 输入原料
     * @return 当前构建器实例
     */
    public MaterialAlloyForgeRecipeBuilder setInput2(Ingredient input2) {
        this.input2 = input2;
        return this;
    }

    /**
     * 设置产出结果物品。
     *
     * @param result 产出物品
     * @return 当前构建器实例
     */
    public MaterialAlloyForgeRecipeBuilder setResult(ItemStackTemplate result) {
        this.result = result;
        return this;
    }

    /**
     * 设置产出流体（可选）。
     *
     * @param fluid  流体
     * @param amount 流体数量（mB）
     * @return 当前构建器实例
     */
    public MaterialAlloyForgeRecipeBuilder setFluidOutput(Fluid fluid, int amount) {
        this.fluidOutput = Optional.of(BuiltInRegistries.FLUID.getKey(fluid));
        this.fluidOutputAmount = amount;
        return this;
    }

    /**
     * 设置每 tick 消耗的能量（FE）。
     *
     * @param energyPerTick 每 tick 消耗的 FE
     * @return 当前构建器实例
     */
    public MaterialAlloyForgeRecipeBuilder setEnergyPerTick(int energyPerTick) {
        this.energyPerTick = energyPerTick;
        return this;
    }

    /**
     * 设置加工时间（tick）。
     *
     * @param cookingTime 加工时间（tick）
     * @return 当前构建器实例
     */
    public MaterialAlloyForgeRecipeBuilder setCookingTime(int cookingTime) {
        this.cookingTime = cookingTime;
        return this;
    }

    /**
     * 添加一个概率输出。
     *
     * @param stack  输出物品模板
     * @param chance 概率（0~1）
     * @return 当前构建器实例
     */
    public MaterialAlloyForgeRecipeBuilder addChancedOutput(ItemStackTemplate stack, float chance) {
        this.chancedOutputs.add(new MaterialAlloyForgeRecipe.ChancedOutput(stack, chance));
        return this;
    }

    /**
     * 保存配方，使用基于产出物品路径自动生成的标识符。
     *
     * @param output 配方输出
     */
    public void save(RecipeOutput output) {
        String path = BuiltInRegistries.ITEM.getKey(this.result.item().value()).getPath();
        save(output, "material_alloy_forge/" + path);
    }

    /**
     * 保存配方，使用指定标识符字符串。
     *
     * @param output 配方输出
     * @param name   配方标识符字符串
     */
    public void save(RecipeOutput output, String name) {
        ResourceKey<Recipe<?>> id = ResourceKey.create(Registries.RECIPE, ElementumValence.id(name));
        output.accept(id, new MaterialAlloyForgeRecipe(this.input1, this.input2, this.result, this.fluidOutput,
                this.fluidOutputAmount, this.energyPerTick, this.cookingTime, List.copyOf(this.chancedOutputs)), null);
    }
}
