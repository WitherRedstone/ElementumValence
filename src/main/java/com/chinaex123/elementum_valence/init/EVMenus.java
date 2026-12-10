package com.chinaex123.elementum_valence.init;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.client.menu.MachineConfigMenu;
import com.chinaex123.elementum_valence.client.menu.MaterialAlloyForgeMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface EVMenus {
    DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, ElementumValence.MODID);

    /** 物质合金炉屏幕。 */
    DeferredHolder<MenuType<?>, MenuType<MaterialAlloyForgeMenu>> MATERIAL_ALLOY_FORGE = MENUS.register("material_alloy_forge",
            () -> new MenuType<>(MaterialAlloyForgeMenu::new, FeatureFlags.VANILLA_SET));

    /** 机器配置界面。 */
    DeferredHolder<MenuType<?>, MenuType<MachineConfigMenu>> MACHINE_CONFIG = MENUS.register("machine_config",
            () -> new MenuType<>(MachineConfigMenu::new, FeatureFlags.VANILLA_SET));

    static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
