package com.example;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record SyncExtendedInventoryPayload(List<ItemStack> extendedSlots) implements CustomPacketPayload {
    public static final Type<SyncExtendedInventoryPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("modid", "sync_extended_inventory"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncExtendedInventoryPayload> CODEC = StreamCodec.of(
        (buf, val) -> {
            ItemStack.OPTIONAL_LIST_STREAM_CODEC.encode(buf, val.extendedSlots);
        },
        buf -> new SyncExtendedInventoryPayload(ItemStack.OPTIONAL_LIST_STREAM_CODEC.decode(buf))
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
