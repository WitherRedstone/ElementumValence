package com.chinaex123.elementum_valence.blockentity.machine;

import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.api.machine.MachineSpec;
import com.chinaex123.elementum_valence.client.menu.EnergyCellMenu;
import com.chinaex123.elementum_valence.init.EVBlockEntities;
import com.chinaex123.elementum_valence.util.machine.IOMode;
import com.chinaex123.elementum_valence.util.machine.IOType;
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
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

public class EnergyCellBlockEntity extends AbstractMachineBlockEntity {

    public static final int CAPACITY = 50_0000;
    public static final int TRANSFER_RATE = 1_0000;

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
        this(EVBlockEntities.ENERGY_CELL.get(), pos, state, CAPACITY);
    }

    protected EnergyCellBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacity) {
        super(type, pos, state, new MachineSpec(capacity, 0, 0, 0, 0, 6, false, false));
        this.capacity = capacity;
        for (Direction direction : Direction.values()) {
            this.setIOMode(direction, IOType.ENERGY, IOMode.BOTH);
        }
        // 储能舱默认与相邻方块自动交换能量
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
        this.transferFromItem();
        this.transferToItem();
    }

    private void transferFromItem() {
        ItemStack stack = this.itemSlots.getItem(INPUT_SLOT);
        if (stack.isEmpty() || this.energy >= this.spec.energyCapacity()) {
            return;
        }
        EnergyHandler handler = ItemAccess.forStack(stack).getCapability(Capabilities.Energy.ITEM);
        if (handler == null) {
            return;
        }
        long room = this.spec.energyCapacity() - this.energy;
        int want = (int) Math.min(Math.min(room, TRANSFER_RATE), Integer.MAX_VALUE);
        try (Transaction transaction = Transaction.openRoot()) {
            int extracted = handler.extract(want, transaction);
            if (extracted > 0) {
                this.energy += extracted;
                transaction.commit();
                this.setChanged();
            }
        }
    }

    private void transferToItem() {
        ItemStack stack = this.itemSlots.getItem(OUTPUT_SLOT);
        if (stack.isEmpty() || this.energy <= 0) {
            return;
        }
        EnergyHandler handler = ItemAccess.forStack(stack).getCapability(Capabilities.Energy.ITEM);
        if (handler == null) {
            return;
        }
        int want = (int) Math.min(Math.min(this.energy, TRANSFER_RATE), Integer.MAX_VALUE);
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = handler.insert(want, transaction);
            if (inserted > 0) {
                this.energy -= inserted;
                transaction.commit();
                this.setChanged();
            }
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