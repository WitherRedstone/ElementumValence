package com.chinaex123.elementum_valence.common.network;

import com.chinaex123.elementum_valence.ElementumValence;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SetMachineConfigPagePayload(BlockPos pos, int page) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SetMachineConfigPagePayload> TYPE =
            new CustomPacketPayload.Type<>(ElementumValence.id("set_machine_config_page"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetMachineConfigPagePayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, SetMachineConfigPagePayload::pos,
                    ByteBufCodecs.VAR_INT, SetMachineConfigPagePayload::page,
                    SetMachineConfigPagePayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
