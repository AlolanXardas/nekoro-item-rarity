package dev.xardas.nekoroitemrarity.mixin;

import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.StringUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekoroitemrarity.IrConfig;
import dev.xardas.nekoroitemrarity.NekoroItemRarity;
import dev.xardas.nekoroitemrarity.Roller;

/**
 * Reroll: an item with a rarity on the left and the reroll item on the right give the same item without a rarity,
 * for "levels" levels and one reroll item. It rolls again when it enters the inventory, so the result cannot be seen
 * before paying.
 */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
    @Shadow @Final private DataSlot cost;
    @Shadow public int repairItemCountCost;
    @Shadow private String itemName;

    @Inject(method = "createResult", at = @At("TAIL"))
    private void nekoroitemrarity$reroll(CallbackInfo ci) {
        IrConfig cfg = IrConfig.get();
        if (!cfg.reroll) return;
        AnvilMenu menu = (AnvilMenu) (Object) this;
        ItemStack left = menu.getSlot(0).getItem();
        ItemStack right = menu.getSlot(1).getItem();
        if (!left.has(NekoroItemRarity.RARITY) || !cfg.rerollItem.matches(right)) return;
        // renaming at the same time is not mixed in
        if (itemName != null && !StringUtils.isBlank(itemName) && !itemName.equals(left.getHoverName().getString())) return;
        ItemStack result = left.copy();
        Roller.clear(result);
        menu.getSlot(2).set(result);
        cost.set(Math.max(1, cfg.rerollLevels));
        repairItemCountCost = 1;
        menu.broadcastChanges();
    }
}
