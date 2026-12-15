package com.chinaex123.elementum_valence.client;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.client.item.BatteryLevelProperty;
import com.chinaex123.elementum_valence.client.machine.*;
import com.chinaex123.elementum_valence.client.machine.tank.FluidTankRenderer;
import com.chinaex123.elementum_valence.client.machine.tank.GasTankRenderer;
import com.chinaex123.elementum_valence.client.menu.SolarPanelMenu;
import com.chinaex123.elementum_valence.client.model.TankItemModelRenderer;
import com.chinaex123.elementum_valence.client.pipe.GasPipeParticles;
import com.chinaex123.elementum_valence.common.compat.jei.EVRecipeCache;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import com.chinaex123.elementum_valence.common.init.EVMenus;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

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
        event.register(EVMenus.SOLAR_PANEL.get(), (SolarPanelMenu menu, Inventory inv, Component title) ->
                new SolarPanelScreen<>(menu, inv, title));
        event.register(EVMenus.LARGE_SOLAR_PANEL.get(), LargeSolarPanelScreen::new);
        event.register(EVMenus.HYDRO_GENERATOR.get(), HydroGeneratorScreen::new);
        event.register(EVMenus.MACHINE_CONFIG.get(), MachineConfigScreen::new);
    }

    @SubscribeEvent
    public static void registerRangeProperties(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(ElementumValence.id("battery_level"), BatteryLevelProperty.MAP_CODEC);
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
