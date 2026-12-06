package dev.xardas.nekoroitemrarity.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekoroitemrarity.client.Frames;

/** Tier frames around items in the hotbar. */
@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "renderSlot", at = @At("HEAD"))
    private void nekoroitemrarity$frame(GuiGraphics graphics, int x, int y, DeltaTracker delta, Player player, ItemStack stack,
                                        int seed, CallbackInfo ci) {
        Frames.draw(graphics, stack, x, y);
    }
}
