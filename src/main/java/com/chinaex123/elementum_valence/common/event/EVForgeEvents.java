package com.chinaex123.elementum_valence.common.event;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.compat.jei.EVRecipeCache;
import com.chinaex123.elementum_valence.init.EVBlockEntities;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

@EventBusSubscriber(modid = ElementumValence.MODID)
public final class EVForgeEvents {

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Energy.BLOCK, EVBlockEntities.MATERIAL_ALLOY_FORGE.get(),
                (forge, side) -> forge);
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        EVRecipeCache.update(event.getPlayerList().getServer().getRecipeManager().getRecipes());
    }
}
