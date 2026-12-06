package dev.xardas.nekoroitemrarity.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekoroitemrarity.Hooks;

/** Items roll when they first enter a player's inventory (checked twice a second). */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void nekoroitemrarity$roll(CallbackInfo ci) {
        Hooks.playerTick((ServerPlayer) (Object) this);
    }
}
