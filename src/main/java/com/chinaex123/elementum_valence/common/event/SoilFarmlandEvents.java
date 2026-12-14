package com.chinaex123.elementum_valence.common.event;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.block.VariantFarmlandBlock;
import com.chinaex123.elementum_valence.common.blockentity.SoilFarmlandBlockEntity;
import com.chinaex123.elementum_valence.common.item.VariantSoilItem;
import com.chinaex123.elementum_valence.common.init.EVDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

@EventBusSubscriber(modid = ElementumValence.MODID)
public final class SoilFarmlandEvents {

    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        BlockState state = event.getState();
        if (state.getBlock() instanceof VariantFarmlandBlock
                && event.getBlockEntity() instanceof SoilFarmlandBlockEntity soil) {
            for (ItemEntity drop : event.getDrops()) {
                if (drop.getItem().getItem() instanceof VariantSoilItem) {
                    drop.getItem().set(EVDataComponents.SOIL_HARVEST_COUNT.get(), soil.getHarvestCount());
                }
            }
        }
        if (!(state.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(state)) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState farmlandState = event.getLevel().getBlockState(pos.below());
        if (!(farmlandState.getBlock() instanceof VariantFarmlandBlock farmland)) {
            return;
        }
        if (!(event.getLevel().getBlockEntity(pos.below()) instanceof SoilFarmlandBlockEntity soil)) {
            return;
        }
        float multiplier = farmland.getHarvestMultiplier(soil.getHarvestCount(), farmlandState);
        if (multiplier != 1.0F) {
            for (ItemEntity drop : event.getDrops()) {
                ItemStack stack = drop.getItem();
                stack.setCount(Math.max(0, Math.round(stack.getCount() * multiplier)));
            }
        }
        int harvestCount = soil.addHarvest();
        if (farmland.hasHarvestLimit() && harvestCount >= farmland.getMaxHarvests()) {
            Block target = farmland.getDegradeTarget().get();
            event.getLevel().setBlockAndUpdate(pos.below(), target.defaultBlockState());
            if (event.getLevel().getBlockEntity(pos.below()) instanceof SoilFarmlandBlockEntity newSoil) {
                newSoil.setHarvestCount(0);
            }
        }
    }
}
