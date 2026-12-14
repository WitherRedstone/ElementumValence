package com.chinaex123.elementum_valence.common.network;

import com.chinaex123.elementum_valence.ElementumValence;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record OpenMachineConfigPayload(BlockPos pos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<OpenMachineConfigPayload> TYPE =
            new CustomPacketPayload.Type<>(ElementumValence.id("open_machine_config"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenMachineConfigPayload> STREAM_CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, OpenMachineConfigPayload::pos, OpenMachineConfigPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
