package com.chinaex123.elementum_valence.item;

import com.chinaex123.elementum_valence.block.pipe.AbstractPipeBlock;
import com.chinaex123.elementum_valence.block.pipe.EnergyPipeBlock;
import com.chinaex123.elementum_valence.block.pipe.ItemPipeBlock;
import com.chinaex123.elementum_valence.util.EnergyFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

public class PipeBlockItem extends BlockItem {

    public PipeBlockItem(Block block, Properties properties, Rarity rarity) {
        super(block, properties.rarity(rarity));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> consumer, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, consumer, flag);
        if (!(this.getBlock() instanceof AbstractPipeBlock pipe)) {
            return;
        }
        String unit = this.unit();
        consumer.accept(Component.translatable("tooltip.elementum_valence.pipe.transfer")
                .withStyle(ChatFormatting.AQUA)
                .append(Component.literal(EnergyFormat.format(pipe.getPipeTransferRate())).withStyle(ChatFormatting.WHITE))
                .append(Component.literal(" " + unit + "/t").withStyle(ChatFormatting.AQUA)));
        consumer.accept(Component.translatable("tooltip.elementum_valence.pipe.capacity")
                .withStyle(ChatFormatting.AQUA)
                .append(Component.literal(EnergyFormat.format(pipe.getPipeCapacity())).withStyle(ChatFormatting.WHITE))
                .append(Component.literal(" " + unit).withStyle(ChatFormatting.AQUA)));
    }

    private String unit() {
        Block block = this.getBlock();
        if (block instanceof EnergyPipeBlock) {
            return "FE";
        }
        if (block instanceof ItemPipeBlock) {
            return Component.translatable("tooltip.elementum_valence.pipe.unit_item").getString();
        }
        return "mB";
    }
}
