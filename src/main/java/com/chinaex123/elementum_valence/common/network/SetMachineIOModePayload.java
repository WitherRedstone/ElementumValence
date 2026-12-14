package com.chinaex123.elementum_valence.common.network;

import com.chinaex123.elementum_valence.ElementumValence;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SetMachineIOModePayload(BlockPos pos, int ioType, int direction, int mode) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SetMachineIOModePayload> TYPE =
            new CustomPacketPayload.Type<>(ElementumValence.id("set_machine_io_mode"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetMachineIOModePayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, SetMachineIOModePayload::pos,
                    ByteBufCodecs.VAR_INT, SetMachineIOModePayload::ioType,
                    ByteBufCodecs.VAR_INT, SetMachineIOModePayload::direction,
                    ByteBufCodecs.VAR_INT, SetMachineIOModePayload::mode,
                    SetMachineIOModePayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
