package com.chinaex123.elementum_valence.client;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.client.machine.CreativeFluidTankScreen;
import com.chinaex123.elementum_valence.client.machine.FluidTankScreen;
import com.chinaex123.elementum_valence.client.machine.GasTankScreen;
import com.chinaex123.elementum_valence.client.machine.CreativeGasTankScreen;
import com.chinaex123.elementum_valence.client.machine.MachineConfigScreen;
import com.chinaex123.elementum_valence.client.machine.EnergyCellScreen;
import com.chinaex123.elementum_valence.client.machine.CreativeEnergyCellScreen;
import com.chinaex123.elementum_valence.client.model.TankItemModelRenderer;
import com.chinaex123.elementum_valence.client.machine.MaterialAlloyForgeScreen;
import com.chinaex123.elementum_valence.client.machine.tank.FluidTankRenderer;
import com.chinaex123.elementum_valence.client.machine.tank.GasTankRenderer;
import com.chinaex123.elementum_valence.client.pipe.GasPipeParticles;
import com.chinaex123.elementum_valence.common.compat.jei.EVRecipeCache;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import com.chinaex123.elementum_valence.common.init.EVMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = ElementumValence.MODID, value = Dist.CLIENT)
public final class EVClientEvents {

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(EVMenus.MATERIAL_ALLOY_FORGE.get(), MaterialAlloyForgeScreen::new);
        event.register(EVMenus.FLUID_TANK.get(), FluidTankScreen::new);
        event.register(EVMenus.CREATIVE_FLUID_TANK.get(), CreativeFluidTankScreen::new);
        event.register(EVMenus.GAS_TANK.get(), GasTankScreen::new);
        event.register(EVMenus.CREATIVE_GAS_TANK.get(), CreativeGasTankScreen::new);
        event.register(EVMenus.ENERGY_CELL.get(), EnergyCellScreen::new);
        event.register(EVMenus.CREATIVE_ENERGY_CELL.get(), CreativeEnergyCellScreen::new);
        event.register(EVMenus.MACHINE_CONFIG.get(), MachineConfigScreen::new);
    }

    @SubscribeEvent
    public static void registerSpecialRenderers(RegisterSpecialModelRendererEvent event) {
        event.register(ElementumValence.id("tank"), TankItemModelRenderer.Unbaked.FLUID_CODEC);
        event.register(ElementumValence.id("gas_tank"), TankItemModelRenderer.Unbaked.GAS_CODEC);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(EVBlockEntities.FLUID_TANK.get(), ctx -> new FluidTankRenderer<>());
        event.registerBlockEntityRenderer(EVBlockEntities.CREATIVE_FLUID_TANK.get(), ctx -> new FluidTankRenderer<>());
        event.registerBlockEntityRenderer(EVBlockEntities.GAS_TANK.get(), ctx -> new GasTankRenderer<>());
        event.registerBlockEntityRenderer(EVBlockEntities.CREATIVE_GAS_TANK.get(), ctx -> new GasTankRenderer<>());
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
