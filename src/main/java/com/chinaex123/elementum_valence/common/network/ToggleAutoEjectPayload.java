package com.chinaex123.elementum_valence.common.network;

import com.chinaex123.elementum_valence.ElementumValence;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ToggleAutoEjectPayload(BlockPos pos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ToggleAutoEjectPayload> TYPE =
            new CustomPacketPayload.Type<>(ElementumValence.id("toggle_auto_eject"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleAutoEjectPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, ToggleAutoEjectPayload::pos,
                    ToggleAutoEjectPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
