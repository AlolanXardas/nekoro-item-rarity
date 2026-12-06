package dev.xardas.nekoroitemrarity.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.xardas.nekoroitemrarity.Hooks;

/** New mobs (natural spawns, spawners, eggs, commands) get their equipment rolled before they enter the world. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "addFreshEntity", at = @At("HEAD"))
    private void nekoroitemrarity$mob(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        Hooks.newEntity((ServerLevel) (Object) this, entity);
    }
}
