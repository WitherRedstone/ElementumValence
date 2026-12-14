package com.chinaex123.elementum_valence.common.blockentity.machine;

import com.chinaex123.elementum_valence.api.energy.ItemEnergyHelper;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.api.machine.MachineSpec;
import com.chinaex123.elementum_valence.client.menu.EnergyCellMenu;
import com.chinaex123.elementum_valence.common.config.EVServerConfig;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import com.chinaex123.elementum_valence.common.item.BatteryItem;
import com.chinaex123.elementum_valence.common.util.machine.IOMode;
import com.chinaex123.elementum_valence.common.util.machine.IOType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class EnergyCellBlockEntity extends AbstractMachineBlockEntity {

    public static int defaultCapacity() {
        return EVServerConfig.safeGet(EVServerConfig.ENERGY_CELL_CAPACITY, 50_0000);
    }

    public static int transferRate() {
        return EVServerConfig.safeGet(EVServerConfig.ENERGY_CELL_TRANSFER_RATE, 1_0000);
    }

    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;

    protected final int capacity;

    protected final SimpleContainer itemSlots = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            EnergyCellBlockEntity.this.setChanged();
        }
    };

    public EnergyCellBlockEntity(BlockPos pos, BlockState state) {
        this(EVBlockEntities.ENERGY_CELL.get(), pos, state, defaultCapacity());
    }

    protected EnergyCellBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacity) {
        super(type, pos, state, new MachineSpec(capacity, 0, 0, 0, 0, 6, false, false));
        this.capacity = capacity;
        for (Direction direction : Direction.values()) {
            this.setIOMode(direction, IOType.ENERGY, IOMode.BOTH);
        }
        this.autoPull = true;
        this.autoEject = false;
    }

    protected boolean isCreative() {
        return false;
    }

    public Container getItemSlots() {
        return this.itemSlots;
    }

    @Override
    protected void processRecipe(ServerLevel level, BlockPos pos) {
        if (this.isCreative() && this.getEnergy() < this.spec.energyCapacity()) {
            this.setEnergy(this.spec.energyCapacity());
            this.setChanged();
        }
        this.itemToCell();
        this.cellToItem();
        for (int i = 0; i < this.itemSlots.getContainerSize(); i++) {
            ItemStack stack = this.itemSlots.getItem(i);
            if (stack.getItem() instanceof BatteryItem battery
                    && !battery.isFull(stack)) {
                battery.recharge(stack);
            }
        }
    }

    private void itemToCell() {
        ItemStack stack = this.itemSlots.getItem(INPUT_SLOT);
        if (stack.isEmpty() || this.energy >= this.spec.energyCapacity()) {
            return;
        }
        if (stack.getItem() instanceof BatteryItem battery
                && battery.isFull(stack)) {
            return;
        }
        long room = this.spec.energyCapacity() - this.energy;
        int want = (int) Math.min(room, transferRate());
        int extracted = ItemEnergyHelper.extract(stack, want);
        if (extracted > 0) {
            this.energy += extracted;
            this.setChanged();
        }
    }

    private void cellToItem() {
        ItemStack stack = this.itemSlots.getItem(OUTPUT_SLOT);
        if (stack.isEmpty() || this.energy <= 0) {
            return;
        }
        if (stack.getItem() instanceof BatteryItem battery2 && battery2.isFull(stack)) {
            return;
        }
        int want = (int) Math.min(this.energy, transferRate());
        int inserted = ItemEnergyHelper.receive(stack, want);
        if (inserted > 0) {
            this.energy -= inserted;
            this.setChanged();
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.elementum_valence.energy_cell");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new EnergyCellMenu(containerId, playerInventory,
                this.itemSlots, this.upgradeInventory, this.data);
    }
}