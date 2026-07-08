package com.example;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExampleMod implements ModInitializer {
	public static final String MOD_ID = "modid";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing Minecraft Expandable Inventory Slots Mod...");

		// Register Packets
		PayloadTypeRegistry.clientboundPlay().register(SyncExtendedInventoryPayload.TYPE, SyncExtendedInventoryPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ClickSubSlotPayload.TYPE, ClickSubSlotPayload.CODEC);

		// Handle C2S clicks
		ServerPlayNetworking.registerGlobalReceiver(ClickSubSlotPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			int parentSlot = payload.parentSlotIndex();
			int subSlot = payload.subSlotIndex();
			int button = payload.button();
			boolean isShift = payload.isShift();

			if (parentSlot < 0 || parentSlot >= 36 || subSlot < 0 || subSlot >= 5) {
				return;
			}

			int targetIdx = parentSlot * 5 + subSlot;
			NonNullList<ItemStack> extendedSlots = ((ExtendedInventory) player.getInventory()).modid$getExtendedSlots();
			ItemStack subSlotStack = extendedSlots.get(targetIdx);
			ItemStack cursorStack = player.containerMenu.getCarried();

			if (isShift) {
				// Shift click: move items between sub-slot and main inventory
				if (!subSlotStack.isEmpty()) {
					boolean added = player.getInventory().add(subSlotStack);
					if (subSlotStack.isEmpty() || subSlotStack.getCount() <= 0) {
						extendedSlots.set(targetIdx, ItemStack.EMPTY);
					} else {
						extendedSlots.set(targetIdx, subSlotStack);
					}
				}
			} else {
				if (button == 0) {
					// Left click: swap or merge
					if (cursorStack.isEmpty()) {
						player.containerMenu.setCarried(subSlotStack);
						extendedSlots.set(targetIdx, ItemStack.EMPTY);
					} else {
						if (subSlotStack.isEmpty()) {
							extendedSlots.set(targetIdx, cursorStack);
							player.containerMenu.setCarried(ItemStack.EMPTY);
						} else {
							if (ItemStack.isSameItemSameComponents(cursorStack, subSlotStack)) {
								int max = subSlotStack.getMaxStackSize();
								int space = max - subSlotStack.getCount();
								int toMove = Math.min(space, cursorStack.getCount());
								if (toMove > 0) {
									subSlotStack.grow(toMove);
									cursorStack.shrink(toMove);
								}
							} else {
								player.containerMenu.setCarried(subSlotStack);
								extendedSlots.set(targetIdx, cursorStack);
							}
						}
					}
				} else if (button == 1) {
					// Right click: half stack or place 1 item
					if (cursorStack.isEmpty()) {
						if (!subSlotStack.isEmpty()) {
							int count = subSlotStack.getCount();
							int take = (count + 1) / 2;
							ItemStack splitStack = subSlotStack.split(take);
							player.containerMenu.setCarried(splitStack);
							if (subSlotStack.isEmpty() || subSlotStack.getCount() <= 0) {
								extendedSlots.set(targetIdx, ItemStack.EMPTY);
							}
						}
					} else {
						if (subSlotStack.isEmpty()) {
							ItemStack placeStack = cursorStack.split(1);
							extendedSlots.set(targetIdx, placeStack);
						} else {
							if (ItemStack.isSameItemSameComponents(cursorStack, subSlotStack)) {
								if (subSlotStack.getCount() < subSlotStack.getMaxStackSize()) {
									subSlotStack.grow(1);
									cursorStack.shrink(1);
								}
							} else {
								player.containerMenu.setCarried(subSlotStack);
								extendedSlots.set(targetIdx, cursorStack);
							}
						}
					}
				}
			}

			// Clean up cursor and subSlotStack if count is 0
			if (!cursorStack.isEmpty() && cursorStack.getCount() <= 0) {
				player.containerMenu.setCarried(ItemStack.EMPTY);
			}
			ItemStack newSubSlot = extendedSlots.get(targetIdx);
			if (!newSubSlot.isEmpty() && newSubSlot.getCount() <= 0) {
				extendedSlots.set(targetIdx, ItemStack.EMPTY);
			}

			// Synchronize changes to client
			player.containerMenu.broadcastChanges();
			ServerPlayNetworking.send(player, new SyncExtendedInventoryPayload(extendedSlots));
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
