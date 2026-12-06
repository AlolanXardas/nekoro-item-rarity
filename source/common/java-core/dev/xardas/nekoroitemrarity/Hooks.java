package dev.xardas.nekoroitemrarity;

import java.util.List;
import java.util.Locale;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** What the mixins call. */
public final class Hooks {
    private static final int CHECK_EVERY = 10;

    private Hooks() { }

    public static void playerTick(ServerPlayer player) {
        if (player.tickCount % CHECK_EVERY != 0) return;
        IrConfig cfg = IrConfig.get();
        if (!cfg.rollPlayerItems || player.isSpectator() || (player.isCreative() && !cfg.rollInCreative)) return;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && Roller.rollIfNew(stack, player.getRandom())) inv.setChanged();
        }
    }

    public static void newEntity(ServerLevel level, Entity entity) {
        if (!(entity instanceof Mob mob) || !IrConfig.get().mobEquipment) return;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = mob.getItemBySlot(slot);
            if (!stack.isEmpty()) Roller.rollIfNew(stack, level.getRandom());
        }
    }

    /** The name in the tier color, or null to keep it (no rarity, no color, or a name with its own color). */
    public static Component coloredName(ItemStack stack, Component name) {
        RarityData data = stack.get(NekoroItemRarity.RARITY);
        if (data == null || data.color() < 0 || name.getStyle().getColor() != null) return null;
        return name.copy().withColor(data.color());
    }

    /** Whether Shift is held; the client sets it (the server never shows tooltips). */
    private static java.util.function.BooleanSupplier shift = () -> false;

    public static void setShift(java.util.function.BooleanSupplier supplier) {
        shift = supplier;
    }

    /**
     * Short tooltip (user, 2026-12-06): without Shift a rolled item shows its name in the tier color and one line of
     * icons with numbers; the attribute lines, the tier and the special stats only while Shift is held.
     */
    public static boolean shortTooltip(ItemStack stack) {
        return IrConfig.client().compactTooltip && !shift.getAsBoolean() && stack.has(NekoroItemRarity.RARITY);
    }

    public static void tooltip(ItemStack stack, Player player, List<Component> lines) {
        RarityData data = stack.get(NekoroItemRarity.RARITY);
        if (data == null || lines.isEmpty()) return;
        if (shortTooltip(stack)) {
            Component icons = ShortLine.build(stack, player);
            if (icons != null) lines.add(1, icons);
            return;
        }
        if (IrConfig.client().tierLine) {
            // a star and a darker shade of the name color, so it stands apart from the name
            int color = data.color() >= 0 ? darker(data.color()) : 0x909090;
            lines.add(1, Component.literal("\u2605 ").append(tierName(data)).withColor(color));
        }
        double durability = data.base() * (1 + data.value("durability")) - 1;
        if (Math.abs(durability) >= 0.005) lines.add(percentLine("durability", durability));
        if (Roller.categories(stack).contains(IrConfig.Category.RANGED)) {
            double arrows = Roller.arrowDamage(stack) - 1;
            if (Math.abs(arrows) >= 0.005) lines.add(percentLine("arrow_damage", arrows));
        }
    }

    /** Durability lines that the short line already shows (vanilla's advanced one, Nekoro Quality of Life's). */
    private static final java.util.Set<String> DURABILITY_KEYS = java.util.Set.of("item.durability", "tooltip.nekoroqualityoflife.durability");

    /**
     * After every other mod's tooltip lines (the last tooltip event): the short form drops their durability lines and
     * ends with the Shift hint.
     */
    public static void lateTooltip(ItemStack stack, List<Component> lines) {
        if (lines.isEmpty() || !shortTooltip(stack)) return;
        lines.subList(1, lines.size()).removeIf(line -> DURABILITY_KEYS.contains(key(line)));
        lines.add(Component.translatable("nekoroitemrarity.shift_for_more").withStyle(ChatFormatting.DARK_GRAY));
    }

    private static int darker(int rgb) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        return ((r * 7 / 10) << 16) | ((g * 7 / 10) << 8) | (b * 7 / 10);
    }

    /** The translation key of a line (or of its first translatable part), or "". */
    private static String key(Component line) {
        if (line.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t) return t.getKey();
        for (Component part : line.getSiblings()) {
            if (part.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t) return t.getKey();
        }
        return "";
    }

    public static Component tierName(RarityData data) {
        String id = data.tier();
        String fallback = id.isEmpty() ? id : id.substring(0, 1).toUpperCase(Locale.ROOT) + id.substring(1).replace('_', ' ');
        return Component.translatableWithFallback("nekoroitemrarity.tier." + id, fallback);
    }

    private static Component percentLine(String key, double value) {
        String amount = (value > 0 ? "+" : "") + Math.round(value * 100) + "%";
        return Component.translatable("nekoroitemrarity.stat." + key, amount)
                .withStyle(value > 0 ? ChatFormatting.BLUE : ChatFormatting.RED);
    }
}
