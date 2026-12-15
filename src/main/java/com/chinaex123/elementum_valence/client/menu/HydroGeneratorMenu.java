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
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;

public class HydroGeneratorMenu extends AbstractMachineMenu {

    private static final int CONTAINER_SLOTS = 3;
    private static final int UPGRADE_SLOT_COUNT = 6;
    private static final int PLAYER_START = CONTAINER_SLOTS + UPGRADE_SLOT_COUNT;

    private static final int BUCKET_INPUT_SLOT = 0;
    private static final int EMPTY_BUCKET_SLOT = 1;
    private static final int CHARGE_SLOT = 2;

    private static final int BUCKET_INPUT_X = 26;
    private static final int BUCKET_INPUT_Y = 24;
    private static final int EMPTY_BUCKET_X = 26;
    private static final int EMPTY_BUCKET_Y = 49;
    private static final int CHARGE_X = 152;
    private static final int CHARGE_Y = 37;
    private static final int INVENTORY_Y = 84;
    private static final int HOTBAR_Y = 142;

    public HydroGeneratorMenu(int containerId, Inventory playerInventory) {
        this(EVMenus.HYDRO_GENERATOR.get(), containerId, playerInventory,
                new SimpleContainer(CONTAINER_SLOTS),
                new SimpleContainer(UPGRADE_SLOT_COUNT),
                new SimpleContainerData(AbstractMachineBlockEntity.DATA_COUNT));
    }

    public HydroGeneratorMenu(int containerId, Inventory playerInventory, Container itemSlots,
                              Container upgradeContainer, ContainerData data) {
        this(EVMenus.HYDRO_GENERATOR.get(), containerId, playerInventory, itemSlots, upgradeContainer, data);
    }

    protected HydroGeneratorMenu(MenuType<?> menuType, int containerId, Inventory playerInventory,
                                 Container itemSlots, Container upgradeContainer, ContainerData data) {
        super(menuType, containerId, itemSlots, upgradeContainer, data,
                CONTAINER_SLOTS, UPGRADE_SLOT_COUNT);

        this.addSlot(new Slot(itemSlots, BUCKET_INPUT_SLOT, BUCKET_INPUT_X, BUCKET_INPUT_Y) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return isFluidContainer(stack);
            }
        });
        this.addSlot(new Slot(itemSlots, EMPTY_BUCKET_SLOT, EMPTY_BUCKET_X, EMPTY_BUCKET_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        this.addSlot(new Slot(itemSlots, CHARGE_SLOT, CHARGE_X, CHARGE_Y));
        this.addUpgradeSlots(upgradeContainer, UPGRADE_SLOT_COUNT);
        this.addPlayerSlots(playerInventory, INVENTORY_Y, HOTBAR_Y);
        this.addDataSlots(data);
    }

    private static boolean isFluidContainer(ItemStack stack) {
        return !stack.isEmpty()
                && ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM) != null;
    }

    private boolean moveToChargeSlot(ItemStack stack) {
        if (!ItemEnergyHelper.isEnergyItem(stack)) {
            return false;
        }
        return this.moveItemStackTo(stack, CHARGE_SLOT, CHARGE_SLOT + 1, false);
    }

    private boolean moveToBucketSlot(ItemStack stack) {
        if (!isFluidContainer(stack)) {
            return false;
        }
        return this.moveItemStackTo(stack, BUCKET_INPUT_SLOT, BUCKET_INPUT_SLOT + 1, false);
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
            if (!this.moveToChargeSlot(stack)
                    && !this.moveToBucketSlot(stack)
                    && !this.moveItemStackTo(stack, PLAYER_START + 27, this.slots.size(), false)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveToChargeSlot(stack)
                && !this.moveToBucketSlot(stack)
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
}
