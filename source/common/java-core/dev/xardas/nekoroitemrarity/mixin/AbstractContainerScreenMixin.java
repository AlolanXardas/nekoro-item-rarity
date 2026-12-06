package dev.xardas.nekoroitemrarity.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekoroitemrarity.client.Frames;

/** Tier frames around items in container slots. */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Inject(method = "renderSlot", at = @At("HEAD"))
    private void nekoroitemrarity$frame(GuiGraphics graphics, Slot slot, CallbackInfo ci) {
        Frames.draw(graphics, slot.getItem(), slot.x, slot.y);
    }
}
