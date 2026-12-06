package dev.xardas.nekoroitemrarity.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.platform.InputConstants;

import dev.xardas.nekoroitemrarity.IrConfig;
import dev.xardas.nekoroitemrarity.NekoroItemRarity;
import dev.xardas.nekoroitemrarity.RarityData;

/** Frames in the tier color around items in slots, switched by a key (no default key). */
public final class Frames {
    public static final KeyMapping TOGGLE_KEY = new KeyMapping("key.nekoroitemrarity.frames",
            InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), "key.categories.nekoroitemrarity");

    private Frames() { }

    public static void clientTick() {
        while (TOGGLE_KEY.consumeClick()) IrConfig.client().toggleFrames();
    }

    public static void draw(GuiGraphics graphics, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        RarityData data = stack.get(NekoroItemRarity.RARITY);
        if (data == null) return;
        IrConfig.Client cfg = IrConfig.client();
        if (!cfg.frames) return;
        int color = data.color();
        if (color < 0) {
            if (!cfg.commonFrame) return;
            color = 0xFFFFFF;
        }
        graphics.fill(x, y, x + 16, y + 16, 0x30000000 | color);
        graphics.renderOutline(x - 1, y - 1, 18, 18, 0xFF000000 | color);
    }
}
