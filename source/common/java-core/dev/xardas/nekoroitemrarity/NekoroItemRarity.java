package dev.xardas.nekoroitemrarity;

import com.mojang.logging.LogUtils;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/** Shared names; the entry points are NekoroItemRarityNeoForge and NekoroItemRarityFabric. */
public final class NekoroItemRarity {
    public static final String MOD_ID = "nekoroitemrarity";
    public static final Logger LOGGER = LogUtils.getLogger();

    /** The rolled rarity of an item; registered as nekoroitemrarity:rarity by each loader. */
    public static final DataComponentType<RarityData> RARITY = DataComponentType.<RarityData>builder()
            .persistent(RarityData.CODEC).networkSynchronized(RarityData.STREAM_CODEC).build();

    private NekoroItemRarity() { }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
