package dev.xardas.nekoroitemrarity;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import dev.xardas.nekoroitemrarity.IrConfig.Category;
import dev.xardas.nekoroitemrarity.IrConfig.Mode;
import dev.xardas.nekoroitemrarity.IrConfig.Stat;
import dev.xardas.nekoroitemrarity.IrConfig.Tier;

/** Rolls a rarity onto an item, writes its effects into the item's components, and takes them off again. */
public final class Roller {
    private Roller() { }

    /** The kinds of item this is (empty = it never rolls). */
    public static Set<Category> categories(ItemStack stack) {
        IrConfig cfg = IrConfig.get();
        Set<Category> out = EnumSet.noneOf(Category.class);
        if (stack.isEmpty() || !stack.isDamageableItem() || cfg.exclude.matches(stack)) return out;
        for (Category c : Category.values()) if (cfg.items.get(c).matches(stack)) out.add(c);
        if (out.isEmpty() && cfg.detectModded) {
            var item = stack.getItem();
            if (item instanceof SwordItem || item instanceof TridentItem) out.add(Category.MELEE);
            if (item instanceof DiggerItem) out.add(Category.TOOL);
            if (item instanceof ArmorItem) out.add(Category.ARMOR);
            if (item instanceof ProjectileWeaponItem) out.add(Category.RANGED);
        }
        return out;
    }

    /** Rolls the item when it can roll and has not rolled yet. True when it rolled now. */
    public static boolean rollIfNew(ItemStack stack, RandomSource random) {
        if (stack.has(NekoroItemRarity.RARITY)) return false;
        Set<Category> kinds = categories(stack);
        if (kinds.isEmpty()) return false;
        IrConfig cfg = IrConfig.get();
        Tier tier = pickTier(cfg, random);
        if (tier == null) return false;
        apply(stack, roll(cfg, tier, kinds, random), kinds);
        return true;
    }

    private static Tier pickTier(IrConfig cfg, RandomSource random) {
        if (cfg.totalWeight <= 0) return null;
        int n = random.nextInt(cfg.totalWeight);
        for (Tier t : cfg.tiers) {
            n -= t.weight();
            if (n < 0) return t;
        }
        return null;
    }

    private static RarityData roll(IrConfig cfg, Tier tier, Set<Category> kinds, RandomSource random) {
        List<RarityData.Roll> rolls = new ArrayList<>();
        Set<String> used = new LinkedHashSet<>();
        // guaranteed buffs first
        for (Category c : kinds) {
            for (String id : tier.guaranteed().getOrDefault(c, List.of())) {
                Stat stat = cfg.stats.get(id);
                if (stat != null && used.size() < tier.buffs() && used.add(id)) rolls.add(new RarityData.Roll(id, value(stat, tier, random, true)));
            }
        }
        addRandom(cfg, tier, kinds, random, rolls, used, true, tier.buffs() - rolls.size());
        addRandom(cfg, tier, kinds, random, rolls, used, false, tier.debuffs());
        return new RarityData(tier.id(), tier.color(), tier.base(), List.copyOf(rolls));
    }

    private static void addRandom(IrConfig cfg, Tier tier, Set<Category> kinds, RandomSource random,
                                  List<RarityData.Roll> rolls, Set<String> used, boolean buff, int count) {
        List<Stat> pool = new ArrayList<>();
        for (Stat s : cfg.stats.values()) {
            List<Category> allowed = buff ? s.buff() : s.debuff();
            if (used.contains(s.id())) continue;
            for (Category c : kinds) {
                if (allowed.contains(c)) {
                    pool.add(s);
                    break;
                }
            }
        }
        for (int i = 0; i < count && !pool.isEmpty(); i++) {
            Stat s = pool.remove(random.nextInt(pool.size()));
            used.add(s.id());
            rolls.add(new RarityData.Roll(s.id(), value(s, tier, random, buff)));
        }
    }

    private static double value(Stat s, Tier tier, RandomSource random, boolean buff) {
        double quality = Mth.lerp(random.nextDouble(), tier.qualityMin(), tier.qualityMax());
        double v = Mth.lerp(quality, s.min(), s.max());
        // two decimals for shares, so tooltips show round numbers
        v = Math.round(v * 100) / 100.0;
        return buff ? v : -v;
    }

    // ---- effects

    /** Writes the rarity, its attribute modifiers and its durability onto the item. */
    public static void apply(ItemStack stack, RarityData data, Set<Category> kinds) {
        IrConfig cfg = IrConfig.get();
        ItemAttributeModifiers base = withoutOurs(currentModifiers(stack));
        EquipmentSlotGroup slot = slotGroup(stack);
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        base.modifiers().forEach(e -> builder.add(e.attribute(), e.modifier(), e.slot()));

        double b = data.base() - 1;
        if (b != 0) {
            if (kinds.contains(Category.MELEE)) add(builder, base, slot, Attributes.ATTACK_DAMAGE, Mode.ITEM_PERCENT, b, "base_damage");
            if (kinds.contains(Category.TOOL)) add(builder, base, slot, Attributes.BLOCK_BREAK_SPEED, Mode.MULTIPLY, b, "base_mining_speed");
            if (kinds.contains(Category.ARMOR)) {
                add(builder, base, slot, Attributes.ARMOR, Mode.ITEM_PERCENT, b, "base_armor");
                add(builder, base, slot, Attributes.ARMOR_TOUGHNESS, Mode.ITEM_PERCENT, b, "base_toughness");
            }
        }
        for (RarityData.Roll roll : data.rolls()) {
            Stat stat = cfg.stats.get(roll.stat());
            if (stat == null || stat.attribute() == null) continue;
            Optional<Holder.Reference<Attribute>> attribute = BuiltInRegistries.ATTRIBUTE.getHolder(stat.attribute());
            if (attribute.isEmpty()) continue;
            add(builder, base, slot, attribute.get(), stat.mode(), roll.value(), roll.stat());
        }
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, builder.build().withTooltip(base.showInTooltip()));

        Integer defaultMax = stack.getPrototype().get(DataComponents.MAX_DAMAGE);
        if (defaultMax != null) {
            double factor = data.base() * (1 + data.value("durability"));
            int max = Math.max(1, (int) Math.round(defaultMax * factor));
            stack.set(DataComponents.MAX_DAMAGE, max);
            if (stack.getDamageValue() >= max) stack.setDamageValue(max - 1);
        }
        stack.set(NekoroItemRarity.RARITY, data);
    }

    private static void add(ItemAttributeModifiers.Builder builder, ItemAttributeModifiers base, EquipmentSlotGroup slot,
                            Holder<Attribute> attribute, Mode mode, double value, String name) {
        double amount;
        AttributeModifier.Operation op;
        switch (mode) {
            case ITEM_PERCENT -> {
                double own = 0;
                for (ItemAttributeModifiers.Entry e : base.modifiers()) {
                    if (e.attribute().equals(attribute) && e.modifier().operation() == AttributeModifier.Operation.ADD_VALUE) {
                        own += e.modifier().amount();
                    }
                }
                amount = own * value;
                op = AttributeModifier.Operation.ADD_VALUE;
            }
            case MULTIPLY -> {
                amount = value;
                op = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
            }
            case FLAT -> {
                amount = value;
                op = AttributeModifier.Operation.ADD_VALUE;
            }
            default -> {
                return;
            }
        }
        if (amount == 0) return;
        // one id per stat and slot, so pieces of armor in different slots never replace each other
        ResourceLocation id = NekoroItemRarity.id(name + "/" + slot.getSerializedName());
        builder.add(attribute, new AttributeModifier(id, amount, op), slot);
    }

    /** Takes the rarity and all its effects off (the item rolls again when it enters an inventory). */
    public static void clear(ItemStack stack) {
        if (!stack.has(NekoroItemRarity.RARITY)) return;
        ItemAttributeModifiers clean = withoutOurs(currentModifiers(stack));
        ItemAttributeModifiers prototype = stack.getPrototype().get(DataComponents.ATTRIBUTE_MODIFIERS);
        if ((prototype == null || prototype.modifiers().isEmpty())
                && clean.modifiers().equals(stack.getItem().getDefaultAttributeModifiers().modifiers())) {
            stack.remove(DataComponents.ATTRIBUTE_MODIFIERS);
        } else {
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, clean);
        }
        Integer defaultMax = stack.getPrototype().get(DataComponents.MAX_DAMAGE);
        if (defaultMax != null) {
            stack.set(DataComponents.MAX_DAMAGE, defaultMax);
            if (stack.getDamageValue() >= defaultMax) stack.setDamageValue(defaultMax - 1);
        }
        stack.remove(NekoroItemRarity.RARITY);
    }

    /** The modifiers the item has now: its component, or the item's defaults (armor keeps them there). */
    @SuppressWarnings("deprecation")
    private static ItemAttributeModifiers currentModifiers(ItemStack stack) {
        ItemAttributeModifiers own = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        return own.modifiers().isEmpty() ? stack.getItem().getDefaultAttributeModifiers() : own;
    }

    private static ItemAttributeModifiers withoutOurs(ItemAttributeModifiers modifiers) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry e : modifiers.modifiers()) {
            if (!e.modifier().id().getNamespace().equals(NekoroItemRarity.MOD_ID)) builder.add(e.attribute(), e.modifier(), e.slot());
        }
        return builder.build().withTooltip(modifiers.showInTooltip());
    }

    private static EquipmentSlotGroup slotGroup(ItemStack stack) {
        if (stack.getItem() instanceof ArmorItem armor) return EquipmentSlotGroup.bySlot(armor.getEquipmentSlot());
        EquipmentSlot slot = stack.getItem() instanceof net.minecraft.world.item.Equipable eq ? eq.getEquipmentSlot() : EquipmentSlot.MAINHAND;
        return EquipmentSlotGroup.bySlot(slot);
    }

    // ---- arrows

    /** Arrow damage multiplier of a bow or crossbow (base and arrow_damage roll). */
    public static double arrowDamage(ItemStack weapon) {
        RarityData data = weapon.get(NekoroItemRarity.RARITY);
        if (data == null || !categories(weapon).contains(Category.RANGED)) return 1.0;
        return data.base() * (1 + data.value("arrow_damage"));
    }
}
