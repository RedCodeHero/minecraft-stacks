package com.example;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public interface ExtendedInventory {
    NonNullList<ItemStack> modid$getExtendedSlots();
    void modid$setExtendedSlots(NonNullList<ItemStack> slots);
}
