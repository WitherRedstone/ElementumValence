package com.chinaex123.elementum_valence.client.menu;

import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.common.init.EVMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;

public class LargeSolarPanelMenu extends SolarPanelMenu {

    private static final int CONTAINER_SLOTS = 1;
    private static final int UPGRADE_SLOT_COUNT = 6;

    public LargeSolarPanelMenu(int containerId, Inventory playerInventory) {
        this(EVMenus.LARGE_SOLAR_PANEL.get(), containerId, playerInventory,
                new SimpleContainer(CONTAINER_SLOTS),
                new SimpleContainer(UPGRADE_SLOT_COUNT),
                new SimpleContainerData(AbstractMachineBlockEntity.DATA_COUNT));
    }

    public LargeSolarPanelMenu(int containerId, Inventory playerInventory, Container itemSlots,
                               Container upgradeContainer, ContainerData data) {
        this(EVMenus.LARGE_SOLAR_PANEL.get(), containerId, playerInventory, itemSlots, upgradeContainer, data);
    }

    private LargeSolarPanelMenu(MenuType<?> menuType, int containerId, Inventory playerInventory,
                                Container itemSlots, Container upgradeContainer, ContainerData data) {
        super(menuType, containerId, playerInventory, itemSlots, upgradeContainer, data);
    }
}
