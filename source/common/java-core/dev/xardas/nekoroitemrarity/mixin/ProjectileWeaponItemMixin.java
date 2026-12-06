package dev.xardas.nekoroitemrarity.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.xardas.nekoroitemrarity.Roller;

/** Arrows from a bow or crossbow with a rarity: base and arrow_damage change their damage. */
@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponItemMixin {
    @Inject(method = "createProjectile", at = @At("RETURN"))
    private void nekoroitemrarity$damage(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean crit,
                                         CallbackInfoReturnable<Projectile> cir) {
        if (cir.getReturnValue() instanceof AbstractArrow arrow) {
            double factor = Roller.arrowDamage(weapon);
            if (factor != 1.0) arrow.setBaseDamage(arrow.getBaseDamage() * factor);
        }
    }
}
