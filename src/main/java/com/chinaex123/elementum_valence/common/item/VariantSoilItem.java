package com.chinaex123.elementum_valence.common.item;

import com.chinaex123.elementum_valence.common.init.EVDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

public class VariantSoilItem extends BlockItem {
    public VariantSoilItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> builder, TooltipFlag tooltipFlag) {
        if (itemStack.has(EVDataComponents.SOIL_HARVEST_COUNT.get())) {
            int harvestCount = itemStack.getOrDefault(EVDataComponents.SOIL_HARVEST_COUNT.get(), 0);
            builder.accept(Component.translatable("item.elementum_valence.soil.harvest_count", harvestCount)
                    .withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(itemStack, context, display, builder, tooltipFlag);
    }
}
