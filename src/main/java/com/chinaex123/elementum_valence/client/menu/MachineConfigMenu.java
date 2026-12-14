package com.chinaex123.elementum_valence.client.menu;

import com.chinaex123.elementum_valence.common.blockentity.machine.MaterialAlloyForgeBlockEntity;
import com.chinaex123.elementum_valence.common.util.machine.IOMode;
import com.chinaex123.elementum_valence.common.util.machine.IOType;
import com.chinaex123.elementum_valence.common.init.EVCommonTags;
import com.chinaex123.elementum_valence.common.init.EVMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

public class MachineConfigMenu extends AbstractContainerMenu {
    private static final int MODE_COUNT = IOType.values().length * Direction.values().length;
    private static final int DATA_COUNT = MODE_COUNT + 4;
    private static final int POS_X_INDEX = MODE_COUNT;
    private static final int POS_Y_INDEX = MODE_COUNT + 1;
    private static final int POS_Z_INDEX = MODE_COUNT + 2;
    private static final int FACING_INDEX = MODE_COUNT + 3;

    private static final int UPGRADE_SLOT_X = 30;
    private static final int UPGRADE_SLOT_Y = 38;

    private final Container upgradeInventory;
    private final ContainerData data;
    private final BlockPos blockPos;
    private int page;

    public MachineConfigMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(1), new SimpleContainerData(DATA_COUNT), BlockPos.ZERO);
    }

    public MachineConfigMenu(int containerId, Inventory playerInventory, MaterialAlloyForgeBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity.getUpgradeInventory(),
                createData(blockEntity), blockEntity.getBlockPos());
    }

    private MachineConfigMenu(int containerId, Inventory playerInventory, Container upgradeInventory,
                              ContainerData data, BlockPos blockPos) {
        super(EVMenus.MACHINE_CONFIG.get(), containerId);
        this.upgradeInventory = upgradeInventory;
        this.data = data;
        this.blockPos = blockPos;
        this.addDataSlots(data);

        this.addSlot(new Slot(upgradeInventory, 0, UPGRADE_SLOT_X, UPGRADE_SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(EVCommonTags.ItemTags.MODULE);
            }

            @Override
            public boolean isActive() {
                return MachineConfigMenu.this.page == 4;
            }
        });
    }

    private static ContainerData createData(MaterialAlloyForgeBlockEntity blockEntity) {
        SimpleContainerData data = new SimpleContainerData(DATA_COUNT);
        for (IOType type : IOType.values()) {
            for (Direction direction : Direction.values()) {
                data.set(type.ordinal() * Direction.values().length + direction.ordinal(),
                        blockEntity.getIOMode(direction, type).ordinal());
            }
        }
        BlockPos pos = blockEntity.getBlockPos();
        data.set(POS_X_INDEX, pos.getX());
        data.set(POS_Y_INDEX, pos.getY());
        data.set(POS_Z_INDEX, pos.getZ());
        data.set(FACING_INDEX, blockEntity.getBlockState()
                .hasProperty(HorizontalDirectionalBlock.FACING)
                ? blockEntity.getBlockState().getValue(HorizontalDirectionalBlock.FACING).get3DDataValue()
                : Direction.NORTH.get3DDataValue());
        return data;
    }

    public static int modeIndex(IOType type, Direction direction) {
        return type.ordinal() * Direction.values().length + direction.ordinal();
    }

    public IOMode getMode(IOType type, Direction direction) {
        IOMode[] modes = IOMode.values();
        int ordinal = this.data.get(modeIndex(type, direction));
        return modes[Math.clamp(modes.length - 1, 0, ordinal)];
    }

    public BlockPos getBlockPos() {
        return this.blockPos;
    }

    public Direction getFacing() {
        Direction facing = Direction.values()[Math.floorMod(this.data.get(FACING_INDEX), Direction.values().length)];
        return facing.getAxis().isHorizontal() ? facing : Direction.NORTH;
    }

    public int getPage() {
        return this.page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public void refreshFrom(MaterialAlloyForgeBlockEntity blockEntity) {
        for (IOType type : IOType.values()) {
            for (Direction direction : Direction.values()) {
                this.data.set(modeIndex(type, direction), blockEntity.getIOMode(direction, type).ordinal());
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.upgradeInventory.stillValid(player);
    }
}
