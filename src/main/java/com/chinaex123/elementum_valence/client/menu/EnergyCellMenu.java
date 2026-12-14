package com.chinaex123.elementum_valence.client.menu;

import com.chinaex123.elementum_valence.api.energy.ItemEnergyHelper;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineMenu;
import com.chinaex123.elementum_valence.common.init.EVMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class EnergyCellMenu extends AbstractMachineMenu {

    private static final int CONTAINER_SLOTS = 2;
    private static final int UPGRADE_SLOT_COUNT = 6;
    private static final int PLAYER_START = CONTAINER_SLOTS + UPGRADE_SLOT_COUNT;

    private static final int INPUT_X = 26;
    private static final int INPUT_Y = 37;
    private static final int OUTPUT_X = 134;
    private static final int OUTPUT_Y = 37;
    private static final int INVENTORY_Y = 84;
    private static final int HOTBAR_Y = 142;

    private static final int INPUT_SLOT = 0;
    private static final int OUTPUT_SLOT = 1;

    public EnergyCellMenu(int containerId, Inventory playerInventory) {
        this(EVMenus.ENERGY_CELL.get(), containerId, playerInventory,
                new SimpleContainer(CONTAINER_SLOTS),
                new SimpleContainer(UPGRADE_SLOT_COUNT),
                new SimpleContainerData(AbstractMachineBlockEntity.DATA_COUNT));
    }

    public EnergyCellMenu(int containerId, Inventory playerInventory, Container itemSlots,
                          Container upgradeContainer, ContainerData data) {
        this(EVMenus.ENERGY_CELL.get(), containerId, playerInventory, itemSlots, upgradeContainer, data);
    }

    protected EnergyCellMenu(MenuType<?> menuType, int containerId, Inventory playerInventory,
                             Container itemSlots, Container upgradeContainer, ContainerData data) {
        super(menuType, containerId, itemSlots, upgradeContainer, data,
                CONTAINER_SLOTS, UPGRADE_SLOT_COUNT);

        // 左槽：任何物品都能放，只有带 FE 能力的物品会被放电
        this.addSlot(new Slot(itemSlots, INPUT_SLOT, INPUT_X, INPUT_Y));
        // 右槽：任何物品都能放，只有带 FE 能力的物品会被充电
        this.addSlot(new Slot(itemSlots, OUTPUT_SLOT, OUTPUT_X, OUTPUT_Y));
        this.addUpgradeSlots(upgradeContainer, UPGRADE_SLOT_COUNT);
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
        if (index < PLAYER_START) {
            if (!this.moveItemStackTo(stack, PLAYER_START, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (index < PLAYER_START + 27) {
            if (!this.moveToEnergySlots(stack)
                    && !this.moveItemStackTo(stack, PLAYER_START + 27, this.slots.size(), false)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveToEnergySlots(stack)
                && !this.moveItemStackTo(stack, PLAYER_START, PLAYER_START + 27, false)) {
            return ItemStack.EMPTY;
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

    private boolean moveToEnergySlots(ItemStack stack) {
        if (!ItemEnergyHelper.isEnergyItem(stack)) {
            return false;
        }
        return this.moveItemStackTo(stack, INPUT_SLOT, INPUT_SLOT + 1, false)
                || this.moveItemStackTo(stack, OUTPUT_SLOT, OUTPUT_SLOT + 1, false);
    }
}