package com.chinaex123.elementum_valence.common.network;

import com.chinaex123.elementum_valence.ElementumValence;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SetRedstoneModePayload(BlockPos pos, int mode) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SetRedstoneModePayload> TYPE =
            new CustomPacketPayload.Type<>(ElementumValence.id("set_redstone_mode"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetRedstoneModePayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, SetRedstoneModePayload::pos,
                    ByteBufCodecs.VAR_INT, SetRedstoneModePayload::mode,
                    SetRedstoneModePayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
