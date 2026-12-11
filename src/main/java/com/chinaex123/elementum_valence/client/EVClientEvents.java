package com.chinaex123.elementum_valence.client;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.client.machine.MachineConfigScreen;
import com.chinaex123.elementum_valence.client.machine.MaterialAlloyForgeScreen;
import com.chinaex123.elementum_valence.client.pipe.GasPipeParticles;
import com.chinaex123.elementum_valence.compat.jei.EVRecipeCache;
import com.chinaex123.elementum_valence.init.EVMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = ElementumValence.MODID, value = Dist.CLIENT)
public final class EVClientEvents {
    private EVClientEvents() {
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(EVMenus.MATERIAL_ALLOY_FORGE.get(), MaterialAlloyForgeScreen::new);
        event.register(EVMenus.MACHINE_CONFIG.get(), MachineConfigScreen::new);
    }

    @SubscribeEvent
    public static void onRecipesReceived(RecipesReceivedEvent event) {
        EVRecipeCache.update(event.getRecipeMap().values());
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        GasPipeParticles.tick();
    }
}
