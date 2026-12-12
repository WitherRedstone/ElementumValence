package com.chinaex123.elementum_valence.client.menu;

import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineMenu;
import com.chinaex123.elementum_valence.init.EVMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;

/**
 * 物质合金炉菜单。
 */
public class MaterialAlloyForgeMenu extends AbstractMachineMenu {

    private static final int INPUT_SLOT_COUNT = 6;
    private static final int OUTPUT_SLOT_COUNT = 6;
    private static final int CONTAINER_SLOTS = INPUT_SLOT_COUNT + OUTPUT_SLOT_COUNT;
    private static final int UPGRADE_SLOT_COUNT = 6;
    private static final int ENERGY_SLOT_INDEX = CONTAINER_SLOTS + UPGRADE_SLOT_COUNT;
    private static final int PLAYER_START = ENERGY_SLOT_INDEX + 1;

    private static final int ENERGY_SLOT_X = 80;
    private static final int ENERGY_SLOT_Y = 51;

    private static final int[] INPUT_X = {26, 44};
    private static final int[] INPUT_Y = {15, 33, 51};
    private static final int[] OUTPUT_X = {116, 134};
    private static final int[] OUTPUT_Y = {15, 33, 51};
    private static final int INVENTORY_Y = 84;
    private static final int HOTBAR_Y = 142;

    public MaterialAlloyForgeMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory,
                new SimpleContainer(CONTAINER_SLOTS),
                new SimpleContainer(UPGRADE_SLOT_COUNT),
                new SimpleContainer(1),
                new SimpleContainerData(AbstractMachineBlockEntity.DATA_COUNT));
    }

    public MaterialAlloyForgeMenu(int containerId, Inventory playerInventory, Container container,
                                  Container upgradeContainer, Container energyContainer, ContainerData data) {
        super(EVMenus.MATERIAL_ALLOY_FORGE.get(), containerId, container, upgradeContainer, data,
                CONTAINER_SLOTS, UPGRADE_SLOT_COUNT);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 2; col++) {
                this.addSlot(new Slot(container, row * 2 + col, INPUT_X[col], INPUT_Y[row]));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 2; col++) {
                this.addSlot(new Slot(container, INPUT_SLOT_COUNT + row * 2 + col, OUTPUT_X[col], OUTPUT_Y[row]) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }
                });
            }
        }
        this.addUpgradeSlots(upgradeContainer, UPGRADE_SLOT_COUNT);
        this.addSlot(new Slot(energyContainer, 0, ENERGY_SLOT_X, ENERGY_SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return !stack.isEmpty()
                        && Capabilities.Energy.ITEM.getCapability(stack, ItemAccess.forStack(stack)) != null;
            }
        });
        this.addPlayerSlots(playerInventory, INVENTORY_Y, HOTBAR_Y);
        this.addDataSlots(data);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index >= INPUT_SLOT_COUNT && index < CONTAINER_SLOTS) {
            if (!this.moveItemStackTo(stack, PLAYER_START, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (index >= CONTAINER_SLOTS && index < ENERGY_SLOT_INDEX) {
            if (!this.moveItemStackTo(stack, PLAYER_START, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (index == ENERGY_SLOT_INDEX) {
            if (!this.moveItemStackTo(stack, PLAYER_START, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (Capabilities.Energy.ITEM.getCapability(stack, ItemAccess.forStack(stack)) != null
                    && this.slots.get(ENERGY_SLOT_INDEX).getItem().isEmpty()
                    && this.moveItemStackTo(stack, ENERGY_SLOT_INDEX, ENERGY_SLOT_INDEX + 1, false)) {
            } else if (!this.moveItemStackTo(stack, 0, INPUT_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }
}
