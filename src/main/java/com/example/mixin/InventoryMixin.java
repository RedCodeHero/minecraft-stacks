package com.example.mixin;

import com.example.ExtendedInventory;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Inventory.class)
public class InventoryMixin implements ExtendedInventory {
    @Shadow @Final public Player player;

    @Unique
    private final NonNullList<ItemStack> modid$extendedSlots = NonNullList.withSize(36 * 5, ItemStack.EMPTY);

    @Override
    public NonNullList<ItemStack> modid$getExtendedSlots() {
        return this.modid$extendedSlots;
    }

    @Override
    public void modid$setExtendedSlots(NonNullList<ItemStack> slots) {
        for (int i = 0; i < Math.min(this.modid$extendedSlots.size(), slots.size()); i++) {
            this.modid$extendedSlots.set(i, slots.get(i));
        }
    }

    @Inject(method = "dropAll", at = @At("TAIL"))
    private void dropAllExtended(CallbackInfo ci) {
        for (int i = 0; i < this.modid$extendedSlots.size(); i++) {
            ItemStack itemStack = this.modid$extendedSlots.get(i);
            if (!itemStack.isEmpty()) {
                this.player.drop(itemStack, true, false);
                this.modid$extendedSlots.set(i, ItemStack.EMPTY);
            }
        }
    }

    @Inject(method = "replaceWith", at = @At("TAIL"))
    private void replaceWithExtended(Inventory other, CallbackInfo ci) {
        NonNullList<ItemStack> otherSlots = ((ExtendedInventory) other).modid$getExtendedSlots();
        for (int i = 0; i < this.modid$extendedSlots.size(); i++) {
            this.modid$extendedSlots.set(i, otherSlots.get(i).copy());
        }
    }
}
