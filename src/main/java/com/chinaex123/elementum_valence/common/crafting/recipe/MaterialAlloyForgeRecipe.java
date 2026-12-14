package com.chinaex123.elementum_valence.common.crafting.recipe;

import com.chinaex123.elementum_valence.common.init.EVRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
import java.util.Optional;

public record MaterialAlloyForgeRecipe(Ingredient input1, Ingredient input2, ItemStackTemplate result,
                                       Optional<Identifier> fluidOutput, int fluidOutputAmount,
                                       int energyPerTick, int cookingTime,
                                       List<ChancedOutput> chancedOutputs)
        implements Recipe<MaterialAlloyForgeInput> {

    /** 默认每 tick 消耗能量。 */
    public static final int DEFAULT_ENERGY_PER_TICK = 50;
    /** 默认加工时间（tick）。 */
    public static final int DEFAULT_COOKING_TIME = 60;

    public record ChancedOutput(ItemStackTemplate stack, float chance) {
        public static final StreamCodec<RegistryFriendlyByteBuf, ChancedOutput> STREAM_CODEC = StreamCodec.composite(
                ItemStackTemplate.STREAM_CODEC, ChancedOutput::stack,
                ByteBufCodecs.FLOAT, ChancedOutput::chance,
                ChancedOutput::new);
        public static final Codec<ChancedOutput> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ItemStackTemplate.CODEC.fieldOf("stack").forGetter(ChancedOutput::stack),
                Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(ChancedOutput::chance)
        ).apply(instance, ChancedOutput::new));

        public boolean test(RandomSource random) {
            return this.chance > 0.0F && random.nextFloat() < this.chance;
        }
    }

    private static final StreamCodec<ByteBuf, Optional<Identifier>> OPTIONAL_FLUID_ID =
            ByteBufCodecs.STRING_UTF8.map(
                    text -> text.isEmpty() ? Optional.empty() : Optional.of(Identifier.parse(text)),
                    optional -> optional.map(Identifier::toString).orElse(""));

    public static final MapCodec<MaterialAlloyForgeRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.fieldOf("input1").forGetter(MaterialAlloyForgeRecipe::input1),
            Ingredient.CODEC.fieldOf("input2").forGetter(MaterialAlloyForgeRecipe::input2),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(MaterialAlloyForgeRecipe::result),
            Identifier.CODEC.optionalFieldOf("fluid_output").forGetter(MaterialAlloyForgeRecipe::fluidOutput),
            Codec.INT.optionalFieldOf("fluid_amount", 0).forGetter(MaterialAlloyForgeRecipe::fluidOutputAmount),
            Codec.INT.optionalFieldOf("energy_per_tick", DEFAULT_ENERGY_PER_TICK)
                    .forGetter(MaterialAlloyForgeRecipe::energyPerTick),
            Codec.INT.optionalFieldOf("cooking_time", DEFAULT_COOKING_TIME)
                    .forGetter(MaterialAlloyForgeRecipe::cookingTime),
            ChancedOutput.CODEC.listOf().optionalFieldOf("chanced_outputs", List.of())
                    .forGetter(MaterialAlloyForgeRecipe::chancedOutputs)
    ).apply(instance, MaterialAlloyForgeRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MaterialAlloyForgeRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, MaterialAlloyForgeRecipe::input1,
            Ingredient.CONTENTS_STREAM_CODEC, MaterialAlloyForgeRecipe::input2,
            ItemStackTemplate.STREAM_CODEC, MaterialAlloyForgeRecipe::result,
            OPTIONAL_FLUID_ID, MaterialAlloyForgeRecipe::fluidOutput,
            ByteBufCodecs.VAR_INT, MaterialAlloyForgeRecipe::fluidOutputAmount,
            ByteBufCodecs.VAR_INT, MaterialAlloyForgeRecipe::energyPerTick,
            ByteBufCodecs.VAR_INT, MaterialAlloyForgeRecipe::cookingTime,
            ChancedOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), MaterialAlloyForgeRecipe::chancedOutputs,
            MaterialAlloyForgeRecipe::new);

    public MaterialAlloyForgeRecipe(Ingredient input1, Ingredient input2, ItemStackTemplate result,
                                    int energyPerTick, int cookingTime) {
        this(input1, input2, result, Optional.empty(), 0, energyPerTick, cookingTime, List.of());
    }

    public MaterialAlloyForgeRecipe(Ingredient input1, Ingredient input2, ItemStackTemplate result) {
        this(input1, input2, result, Optional.empty(), 0, DEFAULT_ENERGY_PER_TICK, DEFAULT_COOKING_TIME, List.of());
    }

    public int totalEnergy() {
        return this.energyPerTick * this.cookingTime;
    }

    @Override
    public boolean matches(MaterialAlloyForgeInput input, Level level) {
        return (this.input1.test(input.input1()) && this.input2.test(input.input2()))
                || (this.input1.test(input.input2()) && this.input2.test(input.input1()));
    }

    @Override
    public ItemStack assemble(MaterialAlloyForgeInput input) {
        return this.result.create();
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public RecipeSerializer<MaterialAlloyForgeRecipe> getSerializer() {
        return EVRecipes.MATERIAL_ALLOY_FORGE_SERIALIZER.get();
    }

    @Override
    public RecipeType<MaterialAlloyForgeRecipe> getType() {
        return EVRecipes.MATERIAL_ALLOY_FORGE.get();
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    public ItemStack resultCopy() {
        return this.result.create();
    }

    public FluidStack fluidOutputCopy() {
        if (this.fluidOutput.isEmpty() || this.fluidOutputAmount <= 0) {
            return FluidStack.EMPTY;
        }
        Fluid fluid = BuiltInRegistries.FLUID.getOptional(this.fluidOutput.get()).orElse(null);
        if (fluid == null) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(fluid, this.fluidOutputAmount);
    }

    public boolean hasFluidOutput() {
        return this.fluidOutput.isPresent() && this.fluidOutputAmount > 0;
    }
}
