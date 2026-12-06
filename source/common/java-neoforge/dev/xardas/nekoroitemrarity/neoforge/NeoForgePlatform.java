package dev.xardas.nekoroitemrarity.neoforge;

import java.nio.file.Path;

import net.neoforged.fml.loading.FMLPaths;

import dev.xardas.nekoroitemrarity.Platform;

public final class NeoForgePlatform implements Platform {
    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }
}
