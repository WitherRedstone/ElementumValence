package com.chinaex123.elementum_valence.blockentity.machine;

import com.chinaex123.elementum_valence.client.menu.CreativeEnergyCellMenu;
import com.chinaex123.elementum_valence.init.EVBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CreativeEnergyCellBlockEntity extends EnergyCellBlockEntity {

    public CreativeEnergyCellBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.CREATIVE_ENERGY_CELL.get(), pos, state, Integer.MAX_VALUE);
    }

    @Override
    protected boolean isCreative() {
        return true;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.elementum_valence.creative_energy_cell");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CreativeEnergyCellMenu(containerId, playerInventory,
                this.itemSlots, this.upgradeInventory, this.data);
    }
}