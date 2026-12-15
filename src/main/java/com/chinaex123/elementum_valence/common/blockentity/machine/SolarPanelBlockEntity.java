package com.chinaex123.elementum_valence.common.blockentity.machine;

import com.chinaex123.elementum_valence.api.energy.ItemEnergyHelper;
import com.chinaex123.elementum_valence.api.machine.AbstractMachineBlockEntity;
import com.chinaex123.elementum_valence.api.machine.MachineSpec;
import com.chinaex123.elementum_valence.client.menu.SolarPanelMenu;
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

public class SolarPanelBlockEntity extends AbstractMachineBlockEntity {

    public static int defaultCapacity() {
        return EVServerConfig.safeGet(EVServerConfig.SOLAR_PANEL_CAPACITY, 1_0000);
    }

    public static int maxGeneration() {
        return EVServerConfig.safeGet(EVServerConfig.SOLAR_PANEL_MAX_GENERATION, 360);
    }

    public static int minGeneration() {
        return EVServerConfig.safeGet(EVServerConfig.SOLAR_PANEL_MIN_GENERATION, 24);
    }

    public static int chargeRate() {
        return EVServerConfig.safeGet(EVServerConfig.SOLAR_PANEL_CHARGE_RATE, 1_0000);
    }

    public static final int CHARGE_SLOT = 0;

    protected final int capacity;

    private int currentGeneration;

    protected final SimpleContainer itemSlots = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            SolarPanelBlockEntity.this.setChanged();
        }
    };

    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        this(EVBlockEntities.SOLAR_PANEL.get(), pos, state, defaultCapacity());
    }

    protected SolarPanelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacity) {
        super(type, pos, state, new MachineSpec(capacity, 0, 0, 0, 0, 6, false, false));
        this.capacity = capacity;
        for (Direction direction : Direction.values()) {
            this.forceIOMode(direction, IOType.ENERGY, direction == Direction.DOWN ? IOMode.OUTPUT : IOMode.NONE);
            this.forceIOMode(direction, IOType.ITEM, IOMode.NONE);
        }
        this.autoEject = true;
        this.autoPull = false;
    }

    @Override
    public boolean isIOModeLocked(Direction direction, IOType type) {
        return true;
    }

    @Override
    public int getGenerationRate() {
        return this.currentGeneration;
    }

    @Override
    public int getMaxGenerationRate() {
        return maxGeneration();
    }

    public Container getItemSlots() {
        return this.itemSlots;
    }

    @Override
    protected void processRecipe(ServerLevel level, BlockPos pos) {
        long generated = generationRate(level);
        int display = (int) Math.min(Integer.MAX_VALUE, generated);
        if (display != this.currentGeneration) {
            this.currentGeneration = display;
            this.setChanged();
        }
        if (generated > 0 && this.energy < this.spec.energyCapacity()) {
            this.setEnergy(Math.min(this.spec.energyCapacity(), this.energy + generated));
            this.setChanged();
        }
        this.chargeSlotItem();
    }

    protected long generationRate(ServerLevel level) {
        if (!level.isBrightOutside()) {
            return 0;
        }
        long timeOfDay = Math.floorMod(level.getDefaultClockTime(), 24000L);
        if (timeOfDay >= 12000L) {
            return 0;
        }
        double height = Math.sin(Math.PI * timeOfDay / 12000.0);
        double max = maxGeneration();
        double min = minGeneration();
        return Math.round(min + (max - min) * Math.max(0.0, height));
    }

    protected int chargeRatePerTick() {
        return chargeRate();
    }

    private void chargeSlotItem() {
        ItemStack stack = this.itemSlots.getItem(CHARGE_SLOT);
        if (stack.isEmpty() || this.energy <= 0) {
            return;
        }
        if (stack.getItem() instanceof BatteryItem battery && battery.isFull(stack)) {
            return;
        }
        int want = (int) Math.min(this.energy, chargeRatePerTick());
        int inserted = ItemEnergyHelper.receive(stack, want);
        if (inserted > 0) {
            this.energy -= inserted;
            this.setChanged();
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.elementum_valence.solar_panel");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new SolarPanelMenu(containerId, playerInventory,
                this.itemSlots, this.upgradeInventory, this.data);
    }
}
