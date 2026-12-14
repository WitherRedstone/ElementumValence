package com.chinaex123.elementum_valence;

import com.chinaex123.elementum_valence.common.init.*;
import com.chinaex123.elementum_valence.common.network.EVNetwork;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import com.chinaex123.elementum_valence.common.config.EVServerConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(ElementumValence.MODID)
public class ElementumValence {
    public static final String MODID = "elementum_valence";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ElementumValence(IEventBus modEventBus, ModContainer modContainer) {
        EVItems.register(modEventBus);
        EVBlocks.register(modEventBus);
        EVDataComponents.register(modEventBus);
        EVBlockEntities.register(modEventBus);
        EVCreativeModeTabs.register(modEventBus);
        EVRecipes.register(modEventBus);
        EVMenus.register(modEventBus);
        modEventBus.addListener(EVNetwork::register);
        modContainer.registerConfig(ModConfig.Type.SYNCED, EVServerConfig.SPEC);
    }

    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(MODID, name);
    }
}
