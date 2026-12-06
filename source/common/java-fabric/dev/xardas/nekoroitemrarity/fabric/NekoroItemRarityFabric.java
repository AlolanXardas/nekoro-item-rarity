package dev.xardas.nekoroitemrarity.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

import dev.xardas.nekoroitemrarity.IrConfig;
import dev.xardas.nekoroitemrarity.NekoroItemRarity;

/** Fabric entry point. */
public final class NekoroItemRarityFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, NekoroItemRarity.id("rarity"), NekoroItemRarity.RARITY);
        ServerLifecycleEvents.SERVER_STARTING.register(server -> IrConfig.load());
        ServerLifecycleEvents.START_DATA_PACK_RELOAD.register((server, resources) -> IrConfig.load());
    }
}
