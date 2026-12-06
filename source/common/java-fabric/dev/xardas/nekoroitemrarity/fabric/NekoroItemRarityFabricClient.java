package dev.xardas.nekoroitemrarity.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import dev.xardas.nekoroitemrarity.Hooks;
import dev.xardas.nekoroitemrarity.client.Frames;

/** Fabric client entry point. */
public final class NekoroItemRarityFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBindingHelper.registerKeyBinding(Frames.TOGGLE_KEY);
        ClientTickEvents.END_CLIENT_TICK.register(client -> Frames.clientTick());
        Hooks.setShift(net.minecraft.client.gui.screens.Screen::hasShiftDown);
        // after the other mods' tooltip lines
        var late = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("nekoroitemrarity", "late");
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.addPhaseOrdering(net.fabricmc.fabric.api.event.Event.DEFAULT_PHASE, late);
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register(late,
                (stack, context, flags, lines) -> Hooks.lateTooltip(stack, lines));
    }
}
