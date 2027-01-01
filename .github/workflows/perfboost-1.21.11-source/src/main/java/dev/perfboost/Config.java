package dev.perfboost;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Settings from config/perfboost.properties, read once at startup. */
public final class Config {
    private static final Properties P = load();

    public static final int GUI_FPS = num("guiFpsLimit", 60);
    public static final boolean OCCLUSION = num("occlusionCulling", 1) == 1;
    public static final int ENTITY_DIST = num("entityDistance", 96);
    public static final int PLAYER_DIST = num("playerDistance", 128);
    public static final int ITEM_DIST = num("itemDistance", 32);

    private static int num(String key, int def) {
        try {
            return Integer.parseInt(P.getProperty(key, "" + def).trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static Properties load() {
        Properties p = new Properties();
        Path file = FabricLoader.getInstance().getConfigDir().resolve("perfboost.properties");
        try {
            if (Files.exists(file)) {
                try (var in = Files.newInputStream(file)) {
                    p.load(in);
                }
            } else {
                Files.writeString(file, """
                        # guiFpsLimit: 0 turns the menu cap off
                        guiFpsLimit=60
                        # occlusionCulling: 1 = hide things behind solid blocks, 0 = off
                        occlusionCulling=1
                        # distances in blocks
                        entityDistance=96
                        playerDistance=128
                        itemDistance=32
                        """);
            }
        } catch (IOException e) {
            System.err.println("[PerfBoost] Config error: " + e.getMessage());
        }
        return p;
    }
}
