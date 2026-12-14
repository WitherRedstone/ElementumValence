package com.chinaex123.elementum_valence.common.init;

import com.chinaex123.elementum_valence.ElementumValence;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class EVCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ElementumValence.MODID);

    public static final String MAIN_TAB_ID = "elementum_valence";

    public static final Supplier<CreativeModeTab> ELEMENTUM_VALENCE_TAB = CREATIVE_MODE_TAB.register(MAIN_TAB_ID, () -> {
        EVCreativeSections.Tab tab = EVCreativeSections.byId(MAIN_TAB_ID);
        return CreativeModeTab.builder()
                .icon(tab.icon())
                .title(tab.title())
                .displayItems((parameters, output) -> EVCreativeSections.addItems(MAIN_TAB_ID, output))
                .build();
    });

    public static String tabIdOf(CreativeModeTab tab) {
        return tab == ELEMENTUM_VALENCE_TAB.get() ? MAIN_TAB_ID : null;
    }

    public static void register(IEventBus bus) {
        CREATIVE_MODE_TAB.register(bus);
    }
}
