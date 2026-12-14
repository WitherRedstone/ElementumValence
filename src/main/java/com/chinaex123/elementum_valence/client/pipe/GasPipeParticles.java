package com.chinaex123.elementum_valence.client.pipe;

import com.chinaex123.elementum_core.api.gas.GasStack;
import com.chinaex123.elementum_core.init.ECGasAttributes;
import com.chinaex123.elementum_core.init.ECParticles;
import com.chinaex123.elementum_valence.common.block.pipe.GasPipeBlock;
import com.chinaex123.elementum_valence.common.blockentity.pipe.GasPipeBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public final class GasPipeParticles {

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        if (minecraft.level.getGameTime() % 4L != 0L) {
            return;
        }
        RandomSource random = minecraft.level.getRandom();
        BlockPos origin = minecraft.player.blockPosition();
        int radius = 12;
        for (int i = 0; i < 24; i++) {
            BlockPos pos = origin.offset(random.nextInt(radius * 2 + 1) - radius,
                    random.nextInt(9) - 4,
                    random.nextInt(radius * 2 + 1) - radius);
            BlockState state = minecraft.level.getBlockState(pos);
            if (!(state.getBlock() instanceof GasPipeBlock)) {
                continue;
            }
            if (!(minecraft.level.getBlockEntity(pos) instanceof GasPipeBlockEntity pipe)) {
                continue;
            }
            GasStack gas = pipe.getGas();
            if (gas.isEmpty()) {
                continue;
            }
            if (ECGasAttributes.radioactivity(minecraft.level.registryAccess(), gas.gas()) == null) {
                continue;
            }
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();
            minecraft.level.addParticle(ECParticles.RADIATION.get(), x, y, z, 0.0, 0.02, 0.0);
            return;
        }
    }
}
