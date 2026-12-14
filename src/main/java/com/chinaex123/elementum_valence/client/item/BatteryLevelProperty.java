package com.chinaex123.elementum_valence.client.item;

import com.chinaex123.elementum_valence.common.item.BatteryItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

public class BatteryLevelProperty implements RangeSelectItemModelProperty {

    public static final MapCodec<BatteryLevelProperty> MAP_CODEC = MapCodec.unit(new BatteryLevelProperty());

    @Override
    public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
        if (!(stack.getItem() instanceof BatteryItem battery)) {
            return 0.0F;
        }
        if (battery.isCreative()) {
            return 1.0F;
        }
        long capacity = battery.getCapacity();
        if (capacity <= 0) {
            return 0.0F;
        }
        return Math.clamp((float) ((double) battery.getStored(stack) / (double) capacity), 0.0F, 1.0F);
    }

    @Override
    public MapCodec<? extends RangeSelectItemModelProperty> type() {
        return MAP_CODEC;
    }
}
