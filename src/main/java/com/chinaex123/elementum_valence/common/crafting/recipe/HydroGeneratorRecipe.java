package com.chinaex123.elementum_valence.common.crafting.recipe;

import com.chinaex123.elementum_valence.common.init.EVRecipes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

public record HydroGeneratorRecipe(Identifier fluid, int fluidPerTick, int energyPerTick)
        implements Recipe<HydroGeneratorInput> {

    public static final int DEFAULT_FLUID_PER_TICK = 10;
    public static final int DEFAULT_ENERGY_PER_TICK = 1;

    private static final StreamCodec<ByteBuf, Identifier> IDENTIFIER_STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(Identifier::parse, Identifier::toString);

    public static final MapCodec<HydroGeneratorRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("fluid").forGetter(HydroGeneratorRecipe::fluid),
            com.mojang.serialization.Codec.INT.fieldOf("fluid_per_tick")
                    .forGetter(HydroGeneratorRecipe::fluidPerTick),
            com.mojang.serialization.Codec.INT.fieldOf("energy_per_tick")
                    .forGetter(HydroGeneratorRecipe::energyPerTick)
    ).apply(instance, HydroGeneratorRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, HydroGeneratorRecipe> STREAM_CODEC = StreamCodec.composite(
            IDENTIFIER_STREAM_CODEC, HydroGeneratorRecipe::fluid,
            ByteBufCodecs.VAR_INT, HydroGeneratorRecipe::fluidPerTick,
            ByteBufCodecs.VAR_INT, HydroGeneratorRecipe::energyPerTick,
            HydroGeneratorRecipe::new);

    @Override
    public boolean matches(HydroGeneratorInput input, Level level) {
        FluidStack stack = input.fluid();
        if (stack.isEmpty() || stack.getAmount() < this.fluidPerTick) {
            return false;
        }
        Fluid fluid = BuiltInRegistries.FLUID.getValue(this.fluid);
        return fluid != null && stack.getFluid() == fluid;
    }

    @Override
    public ItemStack assemble(HydroGeneratorInput input) {
        return ItemStack.EMPTY;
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
    public RecipeSerializer<HydroGeneratorRecipe> getSerializer() {
        return EVRecipes.HYDRO_GENERATOR_SERIALIZER.get();
    }

    @Override
    public RecipeType<HydroGeneratorRecipe> getType() {
        return EVRecipes.HYDRO_GENERATOR.get();
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }
}
