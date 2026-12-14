package com.chinaex123.elementum_valence.common.item;

import com.chinaex123.elementum_valence.api.energy.ItemEnergyHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

public class EnergyCellItem extends BlockItem {

    private static final int FILL_COLOR = 0x3DFF4A;

    public EnergyCellItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        EnergyHandler handler = ItemEnergyHelper.getHandler(stack);
        return handler != null && handler.getCapacityAsLong() > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        EnergyHandler handler = ItemEnergyHelper.getHandler(stack);
        if (handler == null) {
            return 0;
        }
        long capacity = handler.getCapacityAsLong();
        if (capacity <= 0) {
            return 0;
        }
        long stored = Math.clamp(handler.getAmountAsLong(), 0L, capacity);
        return (int) Math.round(13.0D * stored / capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return FILL_COLOR;
    }
}
