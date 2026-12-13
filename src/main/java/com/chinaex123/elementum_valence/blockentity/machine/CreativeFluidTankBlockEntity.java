package com.chinaex123.elementum_valence.blockentity.machine;

import com.chinaex123.elementum_valence.client.menu.CreativeFluidTankMenu;
import com.chinaex123.elementum_valence.init.EVBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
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
    public Component getDisplayName() {
        return Component.translatable("block.elementum_valence.creative_fluid_tank");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CreativeFluidTankMenu(containerId, playerInventory,
                this.inventory, this.upgradeInventory, this.data);
    }
}
