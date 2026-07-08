package com.example.client;

import com.example.ExtendedInventory;
import com.example.SyncExtendedInventoryPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.util.List;

public class ExampleModClient implements ClientModInitializer {
	private static final Logger LOGGER = LogUtils.getLogger();

	@Override
	public void onInitializeClient() {
		LOGGER.info("ExampleModClient initialized!");

		// Register client receiver for extended inventory sync
		ClientPlayNetworking.registerGlobalReceiver(SyncExtendedInventoryPayload.TYPE, (payload, context) -> {
			context.client().execute(() -> {
				if (context.client().player != null) {
					NonNullList<ItemStack> slots = ((ExtendedInventory) context.client().player.getInventory()).modid$getExtendedSlots();
					List<ItemStack> incoming = payload.extendedSlots();
					for (int i = 0; i < Math.min(slots.size(), incoming.size()); i++) {
						slots.set(i, incoming.get(i));
					}
				}
			});
		});
	}
}