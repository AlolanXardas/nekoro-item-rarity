package dev.xardas.nekoroitemrarity;

/** The default config files, written when missing. */
final class DefaultConfig {
    private DefaultConfig() { }

    static final String RARITY = """
            // Nekoro Item Rarity: rarity tiers on tools, weapons and armor. /reload applies changes.
            // Items roll once, when they first enter a player's inventory; mobs' equipment rolls when they spawn.
            {
              "roll_player_items": true,
              // items taken in creative mode roll too
              "roll_in_creative": false,
              // the equipment of spawning mobs rolls, and the mobs use its bonuses
              "mob_equipment": true,

              // An item with a rarity and this item in the anvil loses its rarity, so it rolls again
              // when it enters your inventory.
              "reroll": {
                "enabled": true,
                "item": "minecraft:amethyst_shard",
                "levels": 5
              },

              // Which items can roll, by kind. An item may be of several kinds (axes are melee weapons and tools).
              "items": {
                "melee": ["#minecraft:swords", "#minecraft:axes", "minecraft:trident", "minecraft:mace"],
                "tool": ["#minecraft:pickaxes", "#minecraft:shovels", "#minecraft:hoes", "#minecraft:axes"],
                "armor": ["#minecraft:head_armor", "#minecraft:chest_armor", "#minecraft:leg_armor", "#minecraft:foot_armor"],
                "ranged": ["minecraft:bow", "minecraft:crossbow"]
              },
              // also swords, tools, armor and bows of other mods that are not in the lists above
              "detect_modded_items": true,
              // items that never roll (ids, "mod:*" or "#tags")
              "exclude": ["minecraft:elytra"],

              // The tiers, from the worst to the best. "weight" is the chance against the other tiers.
              // "base" scales the main stats: damage, mining speed, armor, arrow damage and durability (1 = vanilla).
              // "buffs" and "debuffs" are how many random bonuses and weaknesses the tier gets.
              // "quality" is how strong they are, from 0 (the low end of a stat's range) to 1 (the high end).
              // "guaranteed": stats that are always among the buffs, by kind of item.
              // "color": the name color ("none" keeps the vanilla color).
              "tiers": [
                { "id": "junk",      "color": "#7a7a7a", "weight": 20, "base": 0.7,  "buffs": 0, "debuffs": 3, "quality": [0.6, 1.0] },
                { "id": "shoddy",    "color": "#a08466", "weight": 17, "base": 0.8,  "buffs": 0, "debuffs": 2, "quality": [0.4, 0.9] },
                { "id": "damaged",   "color": "#b8875c", "weight": 15, "base": 0.9,  "buffs": 0, "debuffs": 1, "quality": [0.3, 0.8] },
                { "id": "worn",      "color": "#cbbd98", "weight": 13, "base": 0.95, "buffs": 1, "debuffs": 1, "quality": [0.1, 0.5] },
                { "id": "common",    "color": "none",    "weight": 12, "base": 1.0,  "buffs": 0, "debuffs": 0, "quality": [0.0, 0.0] },
                { "id": "uncommon",  "color": "#55e055", "weight": 10, "base": 1.05, "buffs": 1, "debuffs": 0, "quality": [0.2, 0.6] },
                { "id": "rare",      "color": "#4f9dff", "weight": 7,  "base": 1.1,  "buffs": 2, "debuffs": 0, "quality": [0.3, 0.7] },
                { "id": "epic",      "color": "#b45cff", "weight": 4,  "base": 1.2,  "buffs": 3, "debuffs": 0, "quality": [0.5, 0.9] },
                { "id": "legendary", "color": "#ffaa00", "weight": 2,  "base": 1.3,  "buffs": 4, "debuffs": 0, "quality": [0.7, 1.0],
                  "guaranteed": { "melee": ["damage"], "tool": ["mining_speed"], "armor": ["armor"], "ranged": ["arrow_damage"] } }
              ],

              // The stats. "mode": "item_percent" = a share of the item's own value of that attribute (0.1 = +10%),
              // "multiply" = the whole value times 1 + n while the item is used or worn, "flat" = + n,
              // "durability" and "arrow_damage" = special stats, as a share.
              // "range": a buff rolls between these numbers, a debuff the same amount the other way.
              // "buff" / "debuff": the kinds of items that can roll it ("all" = every kind). A debuff may land on a
              // stat the item does not use; then it does nothing.
              "stats": {
                "damage":            { "attribute": "minecraft:generic.attack_damage", "mode": "item_percent", "range": [0.05, 0.25], "buff": ["melee"], "debuff": ["melee", "tool"] },
                "attack_speed":      { "attribute": "minecraft:generic.attack_speed", "mode": "multiply", "range": [0.03, 0.15], "buff": ["melee"], "debuff": ["melee", "tool"] },
                "knockback":         { "attribute": "minecraft:generic.attack_knockback", "mode": "flat", "range": [0.2, 1.0], "buff": ["melee"], "debuff": [] },
                "sweeping":          { "attribute": "minecraft:player.sweeping_damage_ratio", "mode": "flat", "range": [0.1, 0.5], "buff": ["melee"], "debuff": [] },
                "reach":             { "attribute": "minecraft:player.entity_interaction_range", "mode": "flat", "range": [0.25, 1.0], "buff": ["melee"], "debuff": ["melee"] },
                "mining_speed":      { "attribute": "minecraft:player.block_break_speed", "mode": "multiply", "range": [0.05, 0.35], "buff": ["tool"], "debuff": ["tool"] },
                "underwater_mining": { "attribute": "minecraft:player.submerged_mining_speed", "mode": "flat", "range": [0.1, 0.5], "buff": ["tool"], "debuff": [] },
                "block_reach":       { "attribute": "minecraft:player.block_interaction_range", "mode": "flat", "range": [0.25, 1.5], "buff": ["tool"], "debuff": ["tool"] },
                "armor":             { "attribute": "minecraft:generic.armor", "mode": "item_percent", "range": [0.05, 0.3], "buff": ["armor"], "debuff": ["armor"] },
                "toughness":         { "attribute": "minecraft:generic.armor_toughness", "mode": "flat", "range": [0.5, 2.0], "buff": ["armor"], "debuff": ["armor"] },
                "knockback_resistance": { "attribute": "minecraft:generic.knockback_resistance", "mode": "flat", "range": [0.02, 0.1], "buff": ["armor"], "debuff": [] },
                "health":            { "attribute": "minecraft:generic.max_health", "mode": "flat", "range": [1.0, 4.0], "buff": ["armor"], "debuff": ["armor", "melee"] },
                "speed":             { "attribute": "minecraft:generic.movement_speed", "mode": "multiply", "range": [0.02, 0.08], "buff": ["armor", "ranged"], "debuff": ["all"] },
                "safe_fall":         { "attribute": "minecraft:generic.safe_fall_distance", "mode": "flat", "range": [0.5, 2.0], "buff": ["armor"], "debuff": [] },
                "breath":            { "attribute": "minecraft:generic.oxygen_bonus", "mode": "flat", "range": [0.5, 2.0], "buff": ["armor"], "debuff": [] },
                "fire_time":         { "attribute": "minecraft:generic.burning_time", "mode": "multiply", "range": [-0.05, -0.25], "buff": ["armor"], "debuff": ["armor"] },
                "luck":              { "attribute": "minecraft:generic.luck", "mode": "flat", "range": [0.5, 2.0], "buff": ["all"], "debuff": ["all"] },
                "durability":        { "mode": "durability", "range": [0.1, 0.5], "buff": ["all"], "debuff": ["all"] },
                "arrow_damage":      { "mode": "arrow_damage", "range": [0.05, 0.3], "buff": ["ranged"], "debuff": ["ranged"] }
              }
            }
            """;

    static final String CLIENT = """
            // Nekoro Item Rarity: your own game.
            {
              // a frame in the tier color around items in inventory slots and the hotbar (the key "Rarity frames" switches it)
              "slot_frames": true,
              // the tier name under the item name in tooltips (while Shift is held, with short_tooltip)
              "tooltip_tier": true,
              // without Shift only one line of icons and numbers; the stats and their changes while Shift is held
              "short_tooltip": true,
              // frames for common items too
              "frame_common": false
            }
            """;
}
