package com.chinaex123.elementum_valence.common.blockentity.machine;

import com.chinaex123.elementum_core.api.gas.GasStack;
import com.chinaex123.elementum_core.api.gas.IGasHandler;
import com.chinaex123.elementum_core.api.gas.IGasProvider;
import com.chinaex123.elementum_valence.client.menu.CreativeGasTankMenu;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CreativeGasTankBlockEntity extends GasTankBlockEntity {

    public CreativeGasTankBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.CREATIVE_GAS_TANK.get(), pos, state, Integer.MAX_VALUE);
    }

    @Override
    protected boolean isCreative() {
        return true;
    }

    @Override
    public @Nullable IGasHandler gasHandler(@Nullable Direction side) {
        IGasHandler base = super.gasHandler(side);
        if (base == null) {
            return null;
        }
        return new IGasHandler() {
            @Override
            public int getTanks() {
                return base.getTanks();
            }

            @Override
            public GasStack getGasInTank(int tank) {
                return base.getGasInTank(tank);
            }

            @Override
            public long getTankCapacity(int tank) {
                return base.getTankCapacity(tank);
            }

            @Override
            public boolean isGasValid(int tank, GasStack stack) {
                return base.isGasValid(tank, stack);
            }

            @Override
            public int insertGas(GasStack stack, IGasProvider.Action action) {
                if (stack == null || stack.isEmpty()) {
                    return 0;
                }
                GasStack current = getGasOutput();
                if (current.isEmpty()) {
                    return base.insertGas(stack, action);
                }
                return current.gas() == stack.gas() ? stack.amount() : 0;
            }

            @Override
            public GasStack extractGas(long amount, IGasProvider.Action action) {
                return base.extractGas(amount, action);
            }

            @Override
            public GasStack extractGas(GasStack stack, IGasProvider.Action action) {
                return base.extractGas(stack, action);
            }
        };
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.elementum_valence.creative_gas_tank");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CreativeGasTankMenu(containerId, playerInventory,
                this.inventory, this.upgradeInventory, this.data);
    }
}
