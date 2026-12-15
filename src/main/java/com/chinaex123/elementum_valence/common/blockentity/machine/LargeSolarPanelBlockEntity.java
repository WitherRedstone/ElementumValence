package com.chinaex123.elementum_valence.common.blockentity.machine;

import com.chinaex123.elementum_valence.client.menu.LargeSolarPanelMenu;
import com.chinaex123.elementum_valence.common.config.EVServerConfig;
import com.chinaex123.elementum_valence.common.init.EVBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class LargeSolarPanelBlockEntity extends SolarPanelBlockEntity {

    public static final double OFF_SUN_PENALTY = 0.3;

    public enum SunFacing {
        FRONT(1.0, "gui.elementum_valence.solar.facing_front"),
        BACK(1.0 - OFF_SUN_PENALTY, "gui.elementum_valence.solar.facing_back"),
        SIDE(1.0, "gui.elementum_valence.solar.facing_side");

        private final double factor;
        private final String translationKey;

        SunFacing(double factor, String translationKey) {
            this.factor = factor;
            this.translationKey = translationKey;
        }

        public double factor() {
            return this.factor;
        }

        public String translationKey() {
            return this.translationKey;
        }
    }

    public static int defaultCapacity() {
        return EVServerConfig.safeGet(EVServerConfig.LARGE_SOLAR_PANEL_CAPACITY, 120_0000);
    }

    public static int maxGeneration() {
        return EVServerConfig.safeGet(EVServerConfig.LARGE_SOLAR_PANEL_MAX_GENERATION, 6400);
    }

    public static int minGeneration() {
        return EVServerConfig.safeGet(EVServerConfig.LARGE_SOLAR_PANEL_MIN_GENERATION, 1280);
    }

    public static int chargeRate() {
        return EVServerConfig.safeGet(EVServerConfig.LARGE_SOLAR_PANEL_CHARGE_RATE, 1_0000);
    }

    public LargeSolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(EVBlockEntities.LARGE_SOLAR_PANEL.get(), pos, state, defaultCapacity());
    }

    public static Direction sunDirection(long timeOfDay) {
        long t = Math.floorMod(timeOfDay, 24000L);
        return (t < 6000L || t >= 18000L) ? Direction.EAST : Direction.WEST;
    }

    public static SunFacing sunFacing(Direction facing, long timeOfDay) {
        Direction sun = sunDirection(timeOfDay);
        if (facing == sun) {
            return SunFacing.FRONT;
        }
        if (facing == sun.getOpposite()) {
            return SunFacing.BACK;
        }
        return SunFacing.SIDE;
    }

    @Override
    public int getMaxGenerationRate() {
        return maxGeneration();
    }

    @Override
    protected long generationRate(ServerLevel level) {
        if (!level.isBrightOutside()) {
            return 0L;
        }
        long timeOfDay = Math.floorMod(level.getDefaultClockTime(), 24000L);
        if (timeOfDay >= 12000L) {
            return 0L;
        }
        double height = Math.sin(Math.PI * timeOfDay / 12000.0);
        double max = maxGeneration();
        double min = minGeneration();
        double base = min + (max - min) * Math.max(0.0, height);
        Direction facing = this.getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)
                ? this.getBlockState().getValue(HorizontalDirectionalBlock.FACING)
                : Direction.NORTH;
        return Math.round(base * sunFacing(facing, timeOfDay).factor());
    }

    @Override
    protected int chargeRatePerTick() {
        return chargeRate();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.elementum_valence.large_solar_panel");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new LargeSolarPanelMenu(containerId, playerInventory,
                this.itemSlots, this.upgradeInventory, this.data);
    }
}
