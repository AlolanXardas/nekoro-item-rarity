package dev.xardas.nekoroitemrarity.mixin;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.xardas.nekoroitemrarity.Hooks;

/** The name in the tier color, and the tier and special stats in the tooltip. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "getHoverName", at = @At("RETURN"), cancellable = true)
    private void nekoroitemrarity$color(CallbackInfoReturnable<Component> cir) {
        Component colored = Hooks.coloredName((ItemStack) (Object) this, cir.getReturnValue());
        if (colored != null) cir.setReturnValue(colored);
    }

    /** Fabric (vanilla): the attribute lines wait for Shift on rolled items. NeoForge uses its own event instead. */
    @Inject(method = "addAttributeTooltips", at = @At("HEAD"), cancellable = true, require = 0)
    private void nekoroitemrarity$attributes(java.util.function.Consumer<Component> adder, Player player,
                                             org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if (Hooks.shortTooltip((ItemStack) (Object) this)) ci.cancel();
    }

    @Inject(method = "getTooltipLines", at = @At("RETURN"))
    private void nekoroitemrarity$tooltip(Item.TooltipContext context, Player player, TooltipFlag flag,
                                          CallbackInfoReturnable<List<Component>> cir) {
        Hooks.tooltip((ItemStack) (Object) this, player, cir.getReturnValue());
    }
}
