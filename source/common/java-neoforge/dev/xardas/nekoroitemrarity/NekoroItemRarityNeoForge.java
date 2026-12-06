package dev.xardas.nekoroitemrarity;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import dev.xardas.nekoroitemrarity.neoforge.NeoForgeClient;

/** NeoForge entry point. */
@Mod(NekoroItemRarity.MOD_ID)
public final class NekoroItemRarityNeoForge {
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, NekoroItemRarity.MOD_ID);

    static {
        COMPONENTS.register("rarity", () -> NekoroItemRarity.RARITY);
    }

    public NekoroItemRarityNeoForge(IEventBus modBus) {
        COMPONENTS.register(modBus);
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> IrConfig.load());
        if (FMLEnvironment.dist == Dist.CLIENT) NeoForgeClient.init(modBus);
    }
}
