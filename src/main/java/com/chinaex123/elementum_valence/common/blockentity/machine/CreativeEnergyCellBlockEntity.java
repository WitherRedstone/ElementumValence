package com.chinaex123.elementum_valence.common.blockentity.machine;

import com.chinaex123.elementum_valence.client.menu.CreativeEnergyCellMenu;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import org.jetbrains.annotations.Nullable;

public class CreativeEnergyCellBlockEntity extends EnergyCellBlockEntity {

    public CreativeEnergyCellBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.CREATIVE_ENERGY_CELL.get(), pos, state, Integer.MAX_VALUE);
        // 一放下就是满的，避免首 tick 之前显示 0 FE
        this.energy = Integer.MAX_VALUE;
    }

    @Override
    protected boolean isCreative() {
        return true;
    }

    @Override
    public long getEnergy() {
        return this.spec.energyCapacity();
    }

    @Override
    public long getAmountAsLong() {
        return this.spec.energyCapacity();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.energy = Integer.MAX_VALUE;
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
