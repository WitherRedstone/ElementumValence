package com.chinaex123.elementum_valence.client.menu;

import com.chinaex123.elementum_valence.common.blockentity.machine.MaterialAlloyForgeBlockEntity;
import com.chinaex123.elementum_valence.common.machine.IOMode;
import com.chinaex123.elementum_valence.common.machine.IOType;
import com.chinaex123.elementum_valence.init.EVCommonTags;
import com.chinaex123.elementum_valence.init.EVMenus;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

public class MaterialAlloyForgeMenu extends AbstractContainerMenu {
    private static final int INPUT_SLOT_COUNT = 6;
    private static final int OUTPUT_SLOT_COUNT = 6;
    private static final int CONTAINER_SLOTS = INPUT_SLOT_COUNT + OUTPUT_SLOT_COUNT;
    private static final int UPGRADE_SLOT_COUNT = 6;
    private static final int UPGRADE_SLOT_INDEX = CONTAINER_SLOTS;
    private static final int PLAYER_START = CONTAINER_SLOTS + UPGRADE_SLOT_COUNT;

    private static final int[] INPUT_X = {26, 44};
    private static final int[] INPUT_Y = {15, 33, 51};
    private static final int[] OUTPUT_X = {116, 134};
    private static final int[] OUTPUT_Y = {15, 33, 51};
    private static final int INVENTORY_Y = 84;
    private static final int HOTBAR_Y = 142;

    private final Container container;
    private final ContainerData data;

    public MaterialAlloyForgeMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(CONTAINER_SLOTS), new SimpleContainer(UPGRADE_SLOT_COUNT),
                new SimpleContainerData(MaterialAlloyForgeBlockEntity.DATA_COUNT));
    }

    public MaterialAlloyForgeMenu(int containerId, Inventory playerInventory, Container container,
                                  Container upgradeContainer, ContainerData data) {
        super(EVMenus.MATERIAL_ALLOY_FORGE.get(), containerId);
        checkContainerSize(container, CONTAINER_SLOTS);
        checkContainerSize(upgradeContainer, UPGRADE_SLOT_COUNT);
        checkContainerDataCount(data, MaterialAlloyForgeBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;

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
        for (int slot = 0; slot < UPGRADE_SLOT_COUNT; slot++) {
            final int upgradeSlot = slot;
            this.addSlot(new Slot(upgradeContainer, upgradeSlot, -1000 + upgradeSlot * 2, -1000) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.is(EVCommonTags.ItemTags.MODULE);
                }
            });
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, INVENTORY_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, HOTBAR_Y));
        }

        this.addDataSlots(data);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < PLAYER_START) {
                if (!this.moveItemStackTo(stack, PLAYER_START, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < PLAYER_START + 27) {
                if (!this.moveItemStackTo(stack, 0, INPUT_SLOT_COUNT, false)) {
                    if (!this.moveItemStackTo(stack, PLAYER_START + 27, this.slots.size(), false)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!this.moveItemStackTo(stack, 0, INPUT_SLOT_COUNT, false)) {
                if (!this.moveItemStackTo(stack, PLAYER_START, PLAYER_START + 27, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    public int getUpgradeSlotIndex() {
        return UPGRADE_SLOT_INDEX;
    }

    public int getEnergy() {
        return this.data.get(0);
    }

    public int getMaxEnergy() {
        return this.data.get(1);
    }

    public int getProgress() {
        return this.data.get(2);
    }

    public int getMaxProgress() {
        return this.data.get(3);
    }

    public int getFluidAmount() {
        return this.data.get(4);
    }

    public int getFluidCapacity() {
        return this.data.get(5);
    }

    public FluidStack getFluidStack() {
        int amount = this.getFluidAmount();
        int fluidId = this.data.get(6);
        if (amount <= 0) {
            return FluidStack.EMPTY;
        }
        Fluid fluid = BuiltInRegistries.FLUID.byId(fluidId);
        return fluid == null ? FluidStack.EMPTY : new FluidStack(fluid, amount);
    }

    public net.minecraft.core.BlockPos getBlockPos() {
        return new net.minecraft.core.BlockPos(this.data.get(7), this.data.get(8), this.data.get(9));
    }

    public int getPage() {
        return this.data.get(MaterialAlloyForgeBlockEntity.PAGE_INDEX);
    }

    public Direction getFacing() {
        return Direction.values()[Math.floorMod(this.data.get(MaterialAlloyForgeBlockEntity.FACING_INDEX), Direction.values().length)];
    }

    public boolean getAutoEject() {
        return this.data.get(MaterialAlloyForgeBlockEntity.AUTO_EJECT_INDEX) != 0;
    }

    public IOMode getMode(IOType type, Direction direction) {
        int index = MaterialAlloyForgeBlockEntity.MODE_BASE + type.ordinal() * 6 + direction.ordinal();
        return IOMode.values()[Math.floorMod(this.data.get(index), IOMode.values().length)];
    }
}
