package com.chinaex123.elementum_valence.common.mixin;

import com.chinaex123.elementum_valence.common.block.FertilizerCarrier;
import com.chinaex123.elementum_valence.common.block.VariantFarmlandBlock;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CropBlock.class)
public abstract class CropBlockMixin {
    @ModifyExpressionValue(method = "randomTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;getRawBrightness(Lnet/minecraft/core/BlockPos;I)I"))
    private int elementumValence$ignoreLightRequirement(int original, BlockState state, ServerLevel level, BlockPos pos,
            RandomSource random) {
        if (level.getBlockState(pos.below()).getBlock() instanceof VariantFarmlandBlock farmland
                && farmland.growsWithoutLight()) {
            return Math.max(original, 9);
        }
        return original;
    }

    @ModifyExpressionValue(method = "randomTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/CropBlock;getGrowthSpeed(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F"))
    private float elementumValence$applyGrowthBoost(float original, BlockState state, ServerLevel level, BlockPos pos,
            RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        if (below.getBlock() instanceof FertilizerCarrier carrier) {
            float multiplier = carrier.getFertilizerGrowthMultiplier(below);
            if (below.getBlock() instanceof VariantFarmlandBlock farmland) {
                multiplier *= farmland.getGrowthSpeedMultiplier();
            }
            return original * multiplier;
        }
        return original;
    }

    @ModifyExpressionValue(method = "canSurvive", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/CropBlock;hasSufficientLight(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean elementumValence$allowDarkPlacement(boolean original, BlockState state, LevelReader level,
            BlockPos pos) {
        if (level.getBlockState(pos.below()).getBlock() instanceof VariantFarmlandBlock farmland
                && farmland.growsWithoutLight()) {
            return true;
        }
        return original;
    }
}
