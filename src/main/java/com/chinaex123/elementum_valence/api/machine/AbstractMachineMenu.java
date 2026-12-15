package com.chinaex123.elementum_valence.api.machine;

import com.chinaex123.elementum_valence.common.init.EVCommonTags;
import com.chinaex123.elementum_valence.common.util.machine.IOMode;
import com.chinaex123.elementum_valence.common.util.machine.IOType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 所有机器菜单的通用基类。
 */
public abstract class AbstractMachineMenu extends AbstractContainerMenu {

    protected final Container container;
    protected final ContainerData data;
    private int upgradeSlotIndex;

    protected AbstractMachineMenu(MenuType<?> menuType, int containerId, Container container,
                                  Container upgradeContainer, ContainerData data,
                                  int containerSlots, int upgradeSlots) {
        super(menuType, containerId);
        checkContainerSize(container, containerSlots);
        checkContainerSize(upgradeContainer, upgradeSlots);
        checkContainerDataCount(data, AbstractMachineBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;
        this.upgradeSlotIndex = containerSlots;
    }

    protected void addUpgradeSlots(Container upgradeContainer, int count) {
        this.upgradeSlotIndex = this.slots.size();
        for (int slot = 0; slot < count; slot++) {
            final int upgradeSlot = slot;
            this.addSlot(new Slot(upgradeContainer, upgradeSlot, -1000 + upgradeSlot * 2, -1000) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.is(EVCommonTags.ItemTags.MODULE);
                }
            });
        }
    }

    protected void addPlayerSlots(Inventory playerInventory, int inventoryY, int hotbarY) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, inventoryY + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, hotbarY));
        }
    }

    public int getUpgradeSlotIndex() {
        return this.upgradeSlotIndex;
    }

    public int getEnergy() {
        return this.data.get(AbstractMachineBlockEntity.ENERGY_INDEX);
    }

    public int getMaxEnergy() {
        return this.data.get(AbstractMachineBlockEntity.MAX_ENERGY_INDEX);
    }

    public int getProgress() {
        return this.data.get(AbstractMachineBlockEntity.PROGRESS_INDEX);
    }

    public int getMaxProgress() {
        return this.data.get(AbstractMachineBlockEntity.MAX_PROGRESS_INDEX);
    }

    public int getFluidAmount() {
        return this.data.get(AbstractMachineBlockEntity.FLUID_AMOUNT_INDEX);
    }

    public int getFluidCapacity() {
        return this.data.get(AbstractMachineBlockEntity.FLUID_CAPACITY_INDEX);
    }

    public FluidStack getFluidStack() {
        int amount = this.getFluidAmount();
        int fluidId = this.data.get(AbstractMachineBlockEntity.FLUID_ID_INDEX);
        if (amount <= 0 || fluidId <= 0) {
            return FluidStack.EMPTY;
        }
        Fluid fluid = BuiltInRegistries.FLUID.byId(fluidId);
        return fluid == null ? FluidStack.EMPTY : new FluidStack(fluid, amount);
    }

    public BlockPos getBlockPos() {
        return new BlockPos(
                this.data.get(AbstractMachineBlockEntity.POS_X_INDEX),
                this.data.get(AbstractMachineBlockEntity.POS_Y_INDEX),
                this.data.get(AbstractMachineBlockEntity.POS_Z_INDEX));
    }

    public int getPage() {
        return this.data.get(AbstractMachineBlockEntity.PAGE_INDEX);
    }

    public Direction getFacing() {
        int index = this.data.get(AbstractMachineBlockEntity.FACING_INDEX);
        Direction facing = Direction.values()[Math.floorMod(index, Direction.values().length)];
        return facing.getAxis().isHorizontal() ? facing : Direction.NORTH;
    }

    public boolean getAutoEject() {
        return this.data.get(AbstractMachineBlockEntity.AUTO_EJECT_INDEX) != 0;
    }

    public boolean getAutoPull() {
        return this.data.get(AbstractMachineBlockEntity.AUTO_PULL_INDEX) != 0;
    }

    public RedstoneMode getRedstoneMode() {
        RedstoneMode[] modes = RedstoneMode.values();
        return modes[Math.floorMod(this.data.get(AbstractMachineBlockEntity.REDSTONE_MODE_INDEX), modes.length)];
    }

    public IOMode getMode(IOType type, Direction direction) {
        int index = AbstractMachineBlockEntity.MODE_BASE + type.ordinal() * 6 + direction.ordinal();
        return IOMode.values()[Math.floorMod(this.data.get(index), IOMode.values().length)];
    }

    public int getGenerationRate() {
        return this.data.get(AbstractMachineBlockEntity.GENERATION_INDEX);
    }

    public int getMaxGenerationRate() {
        return this.data.get(AbstractMachineBlockEntity.MAX_GENERATION_INDEX);
    }

    public boolean isModeLocked(IOType type, Direction direction) {
        int mask = this.data.get(AbstractMachineBlockEntity.LOCK_MASK_INDEX);
        return (mask & (1 << (type.ordinal() * 6 + direction.ordinal()))) != 0;
    }

    public List<IOType> getSupportedTypes() {
        int mask = this.data.get(AbstractMachineBlockEntity.TYPE_MASK_INDEX);
        List<IOType> types = new ArrayList<>(4);
        types.add(IOType.ENERGY);
        if ((mask & (1 << IOType.ITEM.ordinal())) != 0) {
            types.add(IOType.ITEM);
        }
        if ((mask & (1 << IOType.FLUID.ordinal())) != 0) {
            types.add(IOType.FLUID);
        }
        if ((mask & (1 << IOType.GAS.ordinal())) != 0) {
            types.add(IOType.GAS);
        }
        return types;
    }

    public boolean supports(IOType type) {
        return this.getSupportedTypes().contains(type);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }
}
