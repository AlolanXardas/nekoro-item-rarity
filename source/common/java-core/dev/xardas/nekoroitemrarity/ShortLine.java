package dev.xardas.nekoroitemrarity;

import java.util.function.Function;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * The one tooltip line a rolled item shows without Shift: an icon and a number for each main stat (attack damage,
 * attack speed, armor, toughness, arrow damage, durability left). Icons are glyphs of the font
 * nekoroitemrarity:icons (vanilla textures, so resource packs change them too).
 */
public final class ShortLine {
    private static final ResourceLocation FONT = ResourceLocation.fromNamespaceAndPath(NekoroItemRarity.MOD_ID, "icons");
    private static final String DAMAGE = "", SPEED = "", ARMOR = "", TOUGHNESS = "",
            DURABILITY = "", ARROW = "";

    private ShortLine() { }

    /** The line, or null when the item has nothing to show. */
    public static Component build(ItemStack stack, Player player) {
        MutableComponent out = Component.empty();
        boolean any = false;
        EquipmentSlotGroup group = stack.getItem() instanceof ArmorItem armor
                ? EquipmentSlotGroup.bySlot(armor.getEquipmentSlot()) : EquipmentSlotGroup.MAINHAND;
        ItemAttributeModifiers modifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        // attack damage and speed count from the player's own base, as the vanilla lines do
        Function<Holder<Attribute>, Double> playerBase = a -> player != null && player.getAttributes().hasAttribute(a)
                ? player.getAttributeBaseValue(a) : a.value().getDefaultValue();
        any |= add(out, DAMAGE, total(modifiers, group, Attributes.ATTACK_DAMAGE, playerBase), any);
        any |= add(out, SPEED, total(modifiers, group, Attributes.ATTACK_SPEED, playerBase), any);
        any |= add(out, ARMOR, total(modifiers, group, Attributes.ARMOR, a -> 0.0), any);
        Double toughness = total(modifiers, group, Attributes.ARMOR_TOUGHNESS, a -> 0.0);
        any |= add(out, TOUGHNESS, toughness != null && toughness > 0 ? toughness : null, any);
        if (Roller.categories(stack).contains(IrConfig.Category.RANGED)) {
            // arrows hit this much harder or softer than from a plain bow, in percent
            any |= addText(out, ARROW, Math.round(Roller.arrowDamage(stack) * 100) + "%", any);
        }
        if (stack.isDamageableItem()) {
            any |= addText(out, DURABILITY, String.valueOf(stack.getMaxDamage() - stack.getDamageValue()), any);
        }
        return any ? out : null;
    }

    /** The value the player would have with this item, or null when the item does not touch the attribute. */
    private static Double total(ItemAttributeModifiers modifiers, EquipmentSlotGroup group, Holder<Attribute> attribute,
                                Function<Holder<Attribute>, Double> base) {
        double add = 0, multiplyBase = 0, multiplyTotal = 1;
        boolean found = false;
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (!entry.attribute().equals(attribute)) continue;
            if (entry.slot() != group && entry.slot() != EquipmentSlotGroup.ANY) continue;
            found = true;
            AttributeModifier modifier = entry.modifier();
            switch (modifier.operation()) {
                case ADD_VALUE -> add += modifier.amount();
                case ADD_MULTIPLIED_BASE -> multiplyBase += modifier.amount();
                case ADD_MULTIPLIED_TOTAL -> multiplyTotal *= 1 + modifier.amount();
            }
        }
        if (!found) return null;
        double start = base.apply(attribute) + add;
        return start * (1 + multiplyBase) * multiplyTotal;
    }

    private static boolean add(MutableComponent out, String icon, Double value, boolean gap) {
        return value != null && addText(out, icon, number(value), gap);
    }

    private static boolean addText(MutableComponent out, String icon, String text, boolean gap) {
        if (gap) out.append(Component.literal("  "));
        out.append(Component.literal(icon).withStyle(Style.EMPTY.withFont(FONT).withColor(0xFFFFFF)));
        out.append(Component.literal(" " + text).withStyle(ChatFormatting.GRAY));
        return true;
    }

    /** At most one decimal, none when it is a whole number. */
    private static String number(double value) {
        double rounded = Math.round(value * 10) / 10.0;
        return rounded == Math.rint(rounded) ? String.valueOf((long) rounded) : String.valueOf(rounded);
    }
}
