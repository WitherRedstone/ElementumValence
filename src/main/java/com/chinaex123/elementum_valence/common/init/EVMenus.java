package com.chinaex123.elementum_valence.common.init;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.client.menu.CreativeFluidTankMenu;
import com.chinaex123.elementum_valence.client.menu.FluidTankMenu;
import com.chinaex123.elementum_valence.client.menu.GasTankMenu;
import com.chinaex123.elementum_valence.client.menu.CreativeGasTankMenu;
import com.chinaex123.elementum_valence.client.menu.EnergyCellMenu;
import com.chinaex123.elementum_valence.client.menu.CreativeEnergyCellMenu;
import com.chinaex123.elementum_valence.client.menu.LargeSolarPanelMenu;
import com.chinaex123.elementum_valence.client.menu.SolarPanelMenu;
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

    /** 物质合金炉界面 */
    DeferredHolder<MenuType<?>, MenuType<MaterialAlloyForgeMenu>> MATERIAL_ALLOY_FORGE = MENUS.register("material_alloy_forge",
            () -> new MenuType<>(MaterialAlloyForgeMenu::new, FeatureFlags.VANILLA_SET));

    /** 机器配置界面 */
    DeferredHolder<MenuType<?>, MenuType<MachineConfigMenu>> MACHINE_CONFIG = MENUS.register("machine_config",
            () -> new MenuType<>(MachineConfigMenu::new, FeatureFlags.VANILLA_SET));

    /** 储液罐界面 */
    DeferredHolder<MenuType<?>, MenuType<FluidTankMenu>> FLUID_TANK = MENUS.register("fluid_tank",
            () -> new MenuType<>(FluidTankMenu::new, FeatureFlags.VANILLA_SET));

    /** 创造储液罐界面 */
    DeferredHolder<MenuType<?>, MenuType<CreativeFluidTankMenu>> CREATIVE_FLUID_TANK = MENUS.register("creative_fluid_tank",
            () -> new MenuType<>(CreativeFluidTankMenu::new, FeatureFlags.VANILLA_SET));

    /** 储气罐界面 */
    DeferredHolder<MenuType<?>, MenuType<GasTankMenu>> GAS_TANK = MENUS.register("gas_tank",
            () -> new MenuType<>(GasTankMenu::new, FeatureFlags.VANILLA_SET));

    /** 创造储气罐界面 */
    DeferredHolder<MenuType<?>, MenuType<CreativeGasTankMenu>> CREATIVE_GAS_TANK = MENUS.register("creative_gas_tank",
            () -> new MenuType<>(CreativeGasTankMenu::new, FeatureFlags.VANILLA_SET));

    /** 储能舱界面 */
    DeferredHolder<MenuType<?>, MenuType<EnergyCellMenu>> ENERGY_CELL = MENUS.register("energy_cell",
            () -> new MenuType<>(EnergyCellMenu::new, FeatureFlags.VANILLA_SET));

    /** 创造储能舱界面 */
    DeferredHolder<MenuType<?>, MenuType<CreativeEnergyCellMenu>> CREATIVE_ENERGY_CELL = MENUS.register("creative_energy_cell",
            () -> new MenuType<>(CreativeEnergyCellMenu::new, FeatureFlags.VANILLA_SET));

    /** 太阳能电池板界面 */
    DeferredHolder<MenuType<?>, MenuType<SolarPanelMenu>> SOLAR_PANEL = MENUS.register("solar_panel",
            () -> new MenuType<>(SolarPanelMenu::new, FeatureFlags.VANILLA_SET));
    /** 大型太阳能电池板界面 */
    DeferredHolder<MenuType<?>, MenuType<LargeSolarPanelMenu>> LARGE_SOLAR_PANEL = MENUS.register("large_solar_panel",
            () -> new MenuType<>(LargeSolarPanelMenu::new, FeatureFlags.VANILLA_SET));

    static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
