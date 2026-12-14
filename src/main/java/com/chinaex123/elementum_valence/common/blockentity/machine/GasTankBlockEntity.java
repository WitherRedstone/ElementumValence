package com.chinaex123.elementum_valence.common.blockentity.machine;

import com.chinaex123.elementum_core.api.gas.GasStack;
import com.chinaex123.elementum_core.api.gas.IGasHandler;
import com.chinaex123.elementum_valence.api.gas.GasContainerTransfer;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.api.machine.MachineSpec;
import com.chinaex123.elementum_valence.client.menu.GasTankMenu;
import com.chinaex123.elementum_valence.common.config.EVServerConfig;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import com.chinaex123.elementum_valence.common.util.machine.IOMode;
import com.chinaex123.elementum_valence.common.util.machine.IOType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class GasTankBlockEntity extends AbstractMachineBlockEntity {

    public static int defaultCapacity() {
        return EVServerConfig.GAS_TANK_CAPACITY.get();
    }

    protected final int capacity;
    private static final int TRANSFER_PER_TICK = 1000;

    public GasTankBlockEntity(BlockPos pos, BlockState state) {
        this(EVBlockEntities.GAS_TANK.get(), pos, state, defaultCapacity());
    }

    protected GasTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacity) {
        super(type, pos, state, new MachineSpec(0, 0, capacity, 1, 1, 6, false, true));
        this.capacity = capacity;
        for (Direction direction : Direction.values()) {
            this.setIOMode(direction, IOType.GAS, IOMode.BOTH);
        }
    }

    protected boolean isCreative() {
        return false;
    }

    @Override
    protected void processRecipe(ServerLevel level, BlockPos pos) {
        this.transferInput();
        if (this.isCreative()) {
            this.topUpCreativeTank();
        }
    }

    private void transferInput() {
        IGasHandler tank = this.gasHandler(null);
        if (tank == null) {
            return;
        }
        GasContainerTransfer.processContainerSlot(this.inventory, 0, 1, tank, TRANSFER_PER_TICK,
                this::canAcceptGas, this::setChanged);
    }

    private void topUpCreativeTank() {
        if (this.gasOutput.isEmpty()) {
            return;
        }
        int capacity = this.spec.gasCapacity();
        if (capacity > 0 && this.gasOutput.amount() < capacity) {
            this.gasOutput = this.gasOutput.copyWithAmount(capacity);
            this.setChanged();
        }
    }

    public GasStack getGasForRender() {
        return this.gasOutput;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.elementum_valence.gas_tank");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new GasTankMenu(containerId, playerInventory,
                this.inventory, this.upgradeInventory, this.data);
    }
}
