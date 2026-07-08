package com.example.mixin;

import com.example.ExtendedInventory;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Shadow @Final private Inventory inventory;

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void saveExtendedInventory(ValueOutput output, CallbackInfo ci) {
        ValueOutput extOutput = output.child("ExtendedInventorySlots");
        ContainerHelper.saveAllItems(extOutput, ((ExtendedInventory) this.inventory).modid$getExtendedSlots());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void loadExtendedInventory(ValueInput input, CallbackInfo ci) {
        Optional<ValueInput> extInputOpt = input.child("ExtendedInventorySlots");
        if (extInputOpt.isPresent()) {
            ContainerHelper.loadAllItems(extInputOpt.get(), ((ExtendedInventory) this.inventory).modid$getExtendedSlots());
        }
    }
}
