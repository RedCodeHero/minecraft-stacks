package com.example.mixin;

import com.example.ExtendedInventory;
import com.example.SyncExtendedInventoryPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerEntityMixin {
    @Inject(method = "initInventoryMenu", at = @At("TAIL"))
    private void syncExtendedInventoryOnInit(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        ServerPlayNetworking.send(player, new SyncExtendedInventoryPayload(((ExtendedInventory) player.getInventory()).modid$getExtendedSlots()));
    }
}
