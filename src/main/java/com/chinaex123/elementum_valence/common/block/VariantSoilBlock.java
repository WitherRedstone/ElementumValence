package com.chinaex123.elementum_valence.common.block;

import com.chinaex123.elementum_valence.common.blockentity.SoilFarmlandBlockEntity;
import com.chinaex123.elementum_valence.common.init.EVDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

public class VariantSoilBlock extends Block implements EntityBlock {
    private final Supplier<? extends Block> farmland;

    public VariantSoilBlock(Supplier<? extends Block> farmland, BlockBehaviour.Properties properties) {
        super(properties);
        this.farmland = farmland;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SoilFarmlandBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof SoilFarmlandBlockEntity soil) {
            int harvestCount = stack.getOrDefault(EVDataComponents.SOIL_HARVEST_COUNT.get(), 0);
            soil.setHarvestCount(Math.max(0, harvestCount));
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hitResult) {
        if (player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (!itemStack.isEmpty() && !itemStack.is(ItemTags.HOES)) {
            if (itemStack.getItem() instanceof BlockItem) {
                return InteractionResult.PASS;
            }
        }
        if (this.till(level, pos, player)) {
            if (!itemStack.isEmpty()) {
                itemStack.hurtAndBreak(1, player, hand);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!player.isShiftKeyDown() && this.till(level, pos, player)) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private boolean till(Level level, BlockPos pos, Player player) {
        BlockState farmlandState = this.farmland.get().defaultBlockState();
        if (level.getBlockState(pos).is(farmlandState.getBlock())) {
            return false;
        }
        int inheritedHarvestCount = 0;
        if (level.getBlockEntity(pos) instanceof SoilFarmlandBlockEntity soil) {
            inheritedHarvestCount = soil.getHarvestCount();
        }
        level.setBlockAndUpdate(pos, farmlandState);
        if (level.getBlockEntity(pos) instanceof SoilFarmlandBlockEntity newSoil) {
            newSoil.setHarvestCount(inheritedHarvestCount);
        }
        if (!level.isClientSide()) {
            level.playSound(null, pos, SoundEvents.HOE_TILL.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, farmlandState));
        return true;
    }
}
