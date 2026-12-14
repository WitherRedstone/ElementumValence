package com.chinaex123.elementum_valence.common.network;

import com.chinaex123.elementum_valence.ElementumValence;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ToggleAutoPullPayload(BlockPos pos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ToggleAutoPullPayload> TYPE = new CustomPacketPayload.Type<>(ElementumValence.id("toggle_auto_pull"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleAutoPullPayload> STREAM_CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, ToggleAutoPullPayload::pos, ToggleAutoPullPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
