package dev.xardas.nekoroitemrarity.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.GatherSkippedAttributeTooltipsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

import dev.xardas.nekoroitemrarity.Hooks;
import dev.xardas.nekoroitemrarity.client.Frames;

/** Client-only NeoForge hooks. */
public final class NeoForgeClient {
    private NeoForgeClient() { }

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(Frames.TOGGLE_KEY));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> Frames.clientTick());
        Hooks.setShift(Screen::hasShiftDown);
        // the attribute lines of rolled items wait for Shift
        NeoForge.EVENT_BUS.addListener((GatherSkippedAttributeTooltipsEvent event) -> {
            if (Hooks.shortTooltip(event.getStack())) event.setSkipAll(true);
        });
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,
                (net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) -> Hooks.lateTooltip(event.getItemStack(), event.getToolTip()));
    }
}
