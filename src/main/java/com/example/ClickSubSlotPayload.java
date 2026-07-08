package com.example;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ClickSubSlotPayload(int parentSlotIndex, int subSlotIndex, int button, boolean isShift) implements CustomPacketPayload {
    public static final Type<ClickSubSlotPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("modid", "click_sub_slot"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClickSubSlotPayload> CODEC = StreamCodec.of(
        (buf, val) -> {
            buf.writeInt(val.parentSlotIndex);
            buf.writeInt(val.subSlotIndex);
            buf.writeInt(val.button);
            buf.writeBoolean(val.isShift);
        },
        buf -> new ClickSubSlotPayload(buf.readInt(), buf.readInt(), buf.readInt(), buf.readBoolean())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
