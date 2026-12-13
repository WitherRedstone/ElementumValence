package com.chinaex123.elementum_valence.event;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.util.TooltipHelper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = ElementumValence.MODID)
public final class EVTooltipEvents {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        TooltipHelper.addBlockInfo(event.getItemStack(), event.getToolTip());
    }
}