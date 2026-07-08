package com.example.client.mixin;

import com.example.ClickSubSlotPayload;
import com.example.ExtendedInventory;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import java.util.List;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected Slot hoveredSlot;

    @Shadow protected abstract List<Component> getTooltipFromContainerItem(ItemStack itemStack);

    private Slot lockedSlot = null;

    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void onInit(CallbackInfo ci) {
        this.lockedSlot = null;
    }

    @Inject(method = "extractContents", at = @At("TAIL"))
    private void renderExtendedSlots(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }

        Slot activeSlot = null;
        if (InputConstants.isKeyDown(this.minecraft.getWindow(), GLFW.GLFW_KEY_S)) {
            if (this.lockedSlot == null && this.hoveredSlot != null && this.hoveredSlot.isActive() && this.hoveredSlot.container instanceof Inventory) {
                int slotIndex = this.hoveredSlot.getContainerSlot();
                if (slotIndex >= 0 && slotIndex < 36) {
                    this.lockedSlot = this.hoveredSlot;
                }
            }
            activeSlot = this.lockedSlot;
        } else {
            this.lockedSlot = null;
            if (this.hoveredSlot != null && this.hoveredSlot.isActive() && this.hoveredSlot.container instanceof Inventory) {
                int slotIndex = this.hoveredSlot.getContainerSlot();
                if (slotIndex >= 0 && slotIndex < 36) {
                    activeSlot = this.hoveredSlot;
                }
            }
        }

        if (activeSlot != null) {
            int slotScreenX = this.leftPos + activeSlot.x;
            int slotScreenY = this.topPos + activeSlot.y;

            // Layout 5 sub-slots horizontally
            int subSlotStartX;
            if (slotScreenX + 18 + 5 * 18 > this.width) {
                subSlotStartX = slotScreenX - 5 * 18;
            } else {
                subSlotStartX = slotScreenX + 18;
            }

            NonNullList<ItemStack> extendedSlots = ((ExtendedInventory) this.minecraft.player.getInventory()).modid$getExtendedSlots();
            int slotIndex = activeSlot.getContainerSlot();

            for (int i = 0; i < 5; i++) {
                int subSlotX = subSlotStartX + i * 18;
                int subSlotY = slotScreenY;

                // Draw empty slot background
                guiGraphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("minecraft", "container/slot"), subSlotX, subSlotY, 18, 18);

                // Draw item stack
                int targetIdx = slotIndex * 5 + i;
                ItemStack stack = extendedSlots.get(targetIdx);
                if (!stack.isEmpty()) {
                    guiGraphics.item(stack, subSlotX + 1, subSlotY + 1);
                    guiGraphics.itemDecorations(this.font, stack, subSlotX + 1, subSlotY + 1);
                }

                // Draw slot hover highlight if mouse is over this sub-slot
                if (mouseX >= subSlotX && mouseX < subSlotX + 18 && mouseY >= subSlotY && mouseY < subSlotY + 18) {
                    guiGraphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("minecraft", "container/slot_highlight_back"), subSlotX - 3, subSlotY - 3, 24, 24);
                    guiGraphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("minecraft", "container/slot_highlight_front"), subSlotX - 3, subSlotY - 3, 24, 24);
                }
            }
        }
    }

    @Inject(method = "extractTooltip", at = @At("HEAD"), cancellable = true)
    private void renderExtendedTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }

        Slot activeSlot = null;
        if (InputConstants.isKeyDown(this.minecraft.getWindow(), GLFW.GLFW_KEY_S)) {
            activeSlot = this.lockedSlot;
        } else {
            if (this.hoveredSlot != null && this.hoveredSlot.isActive() && this.hoveredSlot.container instanceof Inventory) {
                int slotIndex = this.hoveredSlot.getContainerSlot();
                if (slotIndex >= 0 && slotIndex < 36) {
                    activeSlot = this.hoveredSlot;
                }
            }
        }

        if (activeSlot != null) {
            int slotScreenX = this.leftPos + activeSlot.x;
            int subSlotStartX;
            if (slotScreenX + 18 + 5 * 18 > this.width) {
                subSlotStartX = slotScreenX - 5 * 18;
            } else {
                subSlotStartX = slotScreenX + 18;
            }

            NonNullList<ItemStack> extendedSlots = ((ExtendedInventory) this.minecraft.player.getInventory()).modid$getExtendedSlots();
            int slotIndex = activeSlot.getContainerSlot();

            for (int i = 0; i < 5; i++) {
                int subSlotX = subSlotStartX + i * 18;
                int subSlotY = this.topPos + activeSlot.y;

                if (mouseX >= subSlotX && mouseX < subSlotX + 18 && mouseY >= subSlotY && mouseY < subSlotY + 18) {
                    int targetIdx = slotIndex * 5 + i;
                    ItemStack stack = extendedSlots.get(targetIdx);
                    if (!stack.isEmpty()) {
                        guiGraphics.setTooltipForNextFrame(this.font, this.getTooltipFromContainerItem(stack), stack.getTooltipImage(), mouseX, mouseY, (Identifier)stack.get(net.minecraft.core.component.DataComponents.TOOLTIP_STYLE));
                        ci.cancel(); // Cancel standard main slot tooltip
                        return;
                    }
                }
            }
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void onSubSlotClicked(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (this.minecraft == null) {
            return;
        }

        if (InputConstants.isKeyDown(this.minecraft.getWindow(), GLFW.GLFW_KEY_S)) {
            Slot activeSlot = this.lockedSlot;
            if (activeSlot != null) {
                double mouseX = event.x();
                double mouseY = event.y();
                int button = event.button();
                int slotScreenX = this.leftPos + activeSlot.x;
                int subSlotStartX;
                if (slotScreenX + 18 + 5 * 18 > this.width) {
                    subSlotStartX = slotScreenX - 5 * 18;
                } else {
                    subSlotStartX = slotScreenX + 18;
                }

                int slotIndex = activeSlot.getContainerSlot();

                for (int i = 0; i < 5; i++) {
                    int subSlotX = subSlotStartX + i * 18;
                    int subSlotY = this.topPos + activeSlot.y;

                    if (mouseX >= subSlotX && mouseX < subSlotX + 18 && mouseY >= subSlotY && mouseY < subSlotY + 18) {
                        boolean isShift = this.minecraft.hasShiftDown();
                        ClientPlayNetworking.send(new ClickSubSlotPayload(slotIndex, i, button, isShift));
                        cir.setReturnValue(true);
                        cir.cancel();
                        return;
                    }
                }
            }
        }
    }
}
