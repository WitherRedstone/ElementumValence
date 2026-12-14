package com.chinaex123.elementum_valence.client.menu;

import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.common.init.EVMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class CreativeFluidTankMenu extends FluidTankMenu {

    public CreativeFluidTankMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory,
                new SimpleContainer(2),
                new SimpleContainer(6),
                new SimpleContainerData(AbstractMachineBlockEntity.DATA_COUNT));
    }

    public CreativeFluidTankMenu(int containerId, Inventory playerInventory, Container container,
                                 Container upgradeContainer, ContainerData data) {
        super(EVMenus.CREATIVE_FLUID_TANK.get(), containerId, playerInventory, container, upgradeContainer, data);
    }
}
