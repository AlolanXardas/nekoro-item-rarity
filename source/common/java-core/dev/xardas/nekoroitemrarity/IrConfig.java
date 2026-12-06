package dev.xardas.nekoroitemrarity;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * config/Nekoro/ItemRarity/rarity.json (server rules) and client.json (frames, tooltip). Each load builds a new
 * immutable snapshot.
 */
public final class IrConfig {
    private static volatile IrConfig current;
    private static volatile Client client;

    public enum Category { MELEE, TOOL, ARMOR, RANGED }

    public enum Mode { ITEM_PERCENT, MULTIPLY, FLAT, DURABILITY, ARROW_DAMAGE }

    public record Tier(String id, int color, int weight, double base, int buffs, int debuffs, double qualityMin,
                       double qualityMax, Map<Category, List<String>> guaranteed) { }

    public record Stat(String id, ResourceLocation attribute, Mode mode, double min, double max,
                       List<Category> buff, List<Category> debuff) { }

    public final boolean rollPlayerItems;
    public final boolean rollInCreative;
    public final boolean mobEquipment;
    public final boolean reroll;
    public final ItemMatcher rerollItem;
    public final int rerollLevels;
    public final Map<Category, ItemMatcher> items = new EnumMap<>(Category.class);
    public final boolean detectModded;
    public final ItemMatcher exclude;
    public final List<Tier> tiers = new ArrayList<>();
    public final int totalWeight;
    public final Map<String, Stat> stats = new LinkedHashMap<>();

    private IrConfig(JsonObject o) {
        rollPlayerItems = JsonFile.bool(o, "roll_player_items", true);
        rollInCreative = JsonFile.bool(o, "roll_in_creative", false);
        mobEquipment = JsonFile.bool(o, "mob_equipment", true);
        JsonObject r = JsonFile.obj(o, "reroll");
        reroll = JsonFile.bool(r, "enabled", true);
        rerollItem = new ItemMatcher(JsonFile.strings(r, "item"));
        rerollLevels = Math.max(0, JsonFile.integer(r, "levels", 5));
        JsonObject it = JsonFile.obj(o, "items");
        for (Category c : Category.values()) {
            items.put(c, new ItemMatcher(JsonFile.strings(it, c.name().toLowerCase(Locale.ROOT))));
        }
        detectModded = JsonFile.bool(o, "detect_modded_items", true);
        exclude = new ItemMatcher(JsonFile.strings(o, "exclude"));

        int total = 0;
        for (JsonObject t : JsonFile.objects(o, "tiers")) {
            try {
                String id = JsonFile.string(t, "id", "tier").toLowerCase(Locale.ROOT);
                String colorText = JsonFile.string(t, "color", "none");
                int color = colorText.startsWith("#") ? Integer.parseInt(colorText.substring(1), 16) : -1;
                double[] q = pair(t, "quality", 0, 1);
                Map<Category, List<String>> guaranteed = new EnumMap<>(Category.class);
                JsonObject g = JsonFile.obj(t, "guaranteed");
                for (Category c : Category.values()) {
                    List<String> list = JsonFile.strings(g, c.name().toLowerCase(Locale.ROOT));
                    if (!list.isEmpty()) guaranteed.put(c, list);
                }
                Tier tier = new Tier(id, color, Math.max(0, JsonFile.integer(t, "weight", 1)), JsonFile.number(t, "base", 1.0),
                        Math.max(0, JsonFile.integer(t, "buffs", 0)), Math.max(0, JsonFile.integer(t, "debuffs", 0)),
                        q[0], q[1], guaranteed);
                tiers.add(tier);
                total += tier.weight();
            } catch (RuntimeException e) {
                NekoroItemRarity.LOGGER.warn("Skipping an invalid tier in rarity.json: {}", e.getMessage());
            }
        }
        totalWeight = total;

        for (Map.Entry<String, JsonElement> e : JsonFile.obj(o, "stats").entrySet()) {
            try {
                JsonObject s = e.getValue().getAsJsonObject();
                Mode mode = Mode.valueOf(JsonFile.string(s, "mode", "flat").toUpperCase(Locale.ROOT));
                String attr = JsonFile.string(s, "attribute", "");
                ResourceLocation attribute = attr.isEmpty() ? null : ResourceLocation.parse(attr);
                if (attribute == null && mode != Mode.DURABILITY && mode != Mode.ARROW_DAMAGE) {
                    throw new IllegalArgumentException("no attribute");
                }
                double[] range = pair(s, "range", 0, 0);
                stats.put(e.getKey(), new Stat(e.getKey(), attribute, mode, range[0], range[1],
                        categories(JsonFile.strings(s, "buff")), categories(JsonFile.strings(s, "debuff"))));
            } catch (RuntimeException ex) {
                NekoroItemRarity.LOGGER.warn("Skipping stat {} in rarity.json: {}", e.getKey(), ex.getMessage());
            }
        }
    }

    private static double[] pair(JsonObject o, String key, double a, double b) {
        if (o.has(key) && o.get(key).isJsonArray()) {
            JsonArray arr = o.getAsJsonArray(key);
            if (arr.size() >= 2) return new double[] {arr.get(0).getAsDouble(), arr.get(1).getAsDouble()};
        }
        return new double[] {a, b};
    }

    private static List<Category> categories(List<String> names) {
        List<Category> out = new ArrayList<>();
        for (String n : names) {
            if (n.equalsIgnoreCase("all")) return List.of(Category.values());
            out.add(Category.valueOf(n.toUpperCase(Locale.ROOT)));
        }
        return out;
    }

    public static IrConfig get() {
        if (current == null) load();
        return current;
    }

    public static Client client() {
        if (client == null) load();
        return client;
    }

    public static Path dir() {
        return Platform.INSTANCE.configDir().resolve("Nekoro").resolve("ItemRarity");
    }

    public static synchronized void load() {
        current = new IrConfig(JsonFile.read(dir().resolve("rarity.json"), DefaultConfig.RARITY));
        client = new Client(JsonFile.read(dir().resolve("client.json"), DefaultConfig.CLIENT));
    }

    /** Your own game: frames on slots and the tooltip line. */
    public static final class Client {
        public volatile boolean frames;
        public final boolean tierLine;
        public final boolean compactTooltip;
        public final boolean commonFrame;

        Client(JsonObject o) {
            frames = JsonFile.bool(o, "slot_frames", true);
            tierLine = JsonFile.bool(o, "tooltip_tier", true);
            compactTooltip = JsonFile.bool(o, "short_tooltip", true);
            commonFrame = JsonFile.bool(o, "frame_common", false);
        }

        /** The toggle key flips the frames and writes the file again. */
        public void toggleFrames() {
            frames = !frames;
            try {
                java.nio.file.Files.writeString(dir().resolve("client.json"),
                        DefaultConfig.CLIENT.replace("\"slot_frames\": true", "\"slot_frames\": " + frames)
                                .replace("\"tooltip_tier\": true", "\"tooltip_tier\": " + tierLine)
                                .replace("\"short_tooltip\": true", "\"short_tooltip\": " + compactTooltip)
                                .replace("\"frame_common\": false", "\"frame_common\": " + commonFrame));
            } catch (java.io.IOException e) {
                NekoroItemRarity.LOGGER.warn("Could not save client.json: {}", e.getMessage());
            }
        }
    }

    /** Item ids, "mod:*" and "#tags". */
    public static final class ItemMatcher {
        private final List<ResourceLocation> ids = new ArrayList<>();
        private final List<String> namespaces = new ArrayList<>();
        private final List<TagKey<Item>> tags = new ArrayList<>();

        ItemMatcher(List<String> entries) {
            for (String entry : entries) {
                String e = entry.trim();
                try {
                    if (e.startsWith("#")) tags.add(TagKey.create(Registries.ITEM, ResourceLocation.parse(e.substring(1))));
                    else if (e.endsWith(":*")) namespaces.add(e.substring(0, e.length() - 2));
                    else if (!e.isEmpty()) ids.add(ResourceLocation.parse(e));
                } catch (RuntimeException ex) {
                    NekoroItemRarity.LOGGER.warn("Skipping invalid item entry \"{}\": {}", entry, ex.getMessage());
                }
            }
        }

        public boolean matches(ItemStack stack) {
            if (stack.isEmpty()) return false;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (ids.contains(id) || namespaces.contains(id.getNamespace())) return true;
            for (TagKey<Item> tag : tags) if (stack.is(tag)) return true;
            return false;
        }
    }
}
