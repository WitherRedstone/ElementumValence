package com.chinaex123.elementum_valence.common.blockentity.machine;

import com.chinaex123.elementum_valence.client.menu.CreativeFluidTankMenu;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

public class CreativeFluidTankBlockEntity extends FluidTankBlockEntity {

    public CreativeFluidTankBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.CREATIVE_FLUID_TANK.get(), pos, state, Integer.MAX_VALUE);
    }

    @Override
    protected boolean isCreative() {
        return true;
    }

    @Override
    public @Nullable ResourceHandler<FluidResource> fluidHandler(@Nullable Direction side) {
        ResourceHandler<FluidResource> base = super.fluidHandler(side);
        if (base == null) {
            return null;
        }
        return new ResourceHandler<FluidResource>() {
            @Override
            public int size() {
                return base.size();
            }

            @Override
            public FluidResource getResource(int index) {
                return base.getResource(index);
            }

            @Override
            public long getAmountAsLong(int index) {
                return base.getAmountAsLong(index);
            }

            @Override
            public long getCapacityAsLong(int index, FluidResource resource) {
                return base.getCapacityAsLong(index, resource);
            }

            @Override
            public boolean isValid(int index, FluidResource resource) {
                return base.isValid(index, resource);
            }

            @Override
            public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
                if (amount <= 0 || !base.isValid(index, resource)) {
                    return 0;
                }
                FluidStack current = getFluidOutput();
                if (current.isEmpty()) {
                    return base.insert(index, resource, amount, transaction);
                }
                return current.getFluid() == resource.getFluid() ? amount : 0;
            }

            @Override
            public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
                return base.extract(index, resource, amount, transaction);
            }
        };
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.elementum_valence.creative_fluid_tank");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CreativeFluidTankMenu(containerId, playerInventory,
                this.inventory, this.upgradeInventory, this.data);
    }
}
