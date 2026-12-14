package com.chinaex123.elementum_valence.common.item;

import com.chinaex123.elementum_valence.common.block.FertilizedFarmlandBlock;
import com.chinaex123.elementum_valence.common.block.FertilizerType;
import com.chinaex123.elementum_valence.common.block.VariantFarmlandBlock;
import com.chinaex123.elementum_valence.common.init.EVBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;

public class FertilizerItem extends Item {
    private final FertilizerType type;

    public FertilizerItem(FertilizerType type, Item.Properties properties) {
        super(properties);
        this.type = type;
    }

    public FertilizerType getType() {
        return this.type;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();
        if (tryApply(level, pos, player, stack) || tryApply(level, pos.below(), player, stack)) {
            return InteractionResult.SUCCESS;
        }
        return super.useOn(context);
    }

    private boolean tryApply(Level level, BlockPos pos, Player player, ItemStack stack) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof VariantFarmlandBlock) {
            if (state.getValue(VariantFarmlandBlock.FERTILIZER) != FertilizerType.NONE) {
                notifyAlreadyFertilized(player);
                return true;
            }
            level.setBlock(pos, state.setValue(VariantFarmlandBlock.FERTILIZER, this.type), 3);
        } else if (state.getBlock() instanceof FertilizedFarmlandBlock) {
            notifyAlreadyFertilized(player);
            return true;
        } else if (state.getBlock() == Blocks.FARMLAND) {
            BlockState fertilized = EVBlocks.FERTILIZED_FARMLAND.get().defaultBlockState()
                    .setValue(FarmlandBlock.MOISTURE, state.getValue(FarmlandBlock.MOISTURE))
                    .setValue(FertilizedFarmlandBlock.FERTILIZER, this.type);
            level.setBlock(pos, fertilized, 3);
        } else {
            return false;
        }
        spawnParticles(level, pos);
        consumeDurability(player, stack);
        return true;
    }

    private static void notifyAlreadyFertilized(Player player) {
        player.sendOverlayMessage(Component.translatable("item.elementum_valence.fertilizer.already"));
    }

    private static void spawnParticles(Level level, BlockPos pos) {
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5,
                    8, 0.35, 0.2, 0.35, 0.02);
        }
    }

    private static void consumeDurability(Player player, ItemStack stack) {
        if (!player.getAbilities().instabuild) {
            stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        }
    }
}
