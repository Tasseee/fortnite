package dev.boostcore.config;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Persistent, validated client configuration. */
public final class BoostConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("BoostCore/Config");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("boostcore.properties");

    public boolean fpsHud = true;
    public boolean performance = true;
    public boolean pearlHud = true;
    public boolean eatingHud = true;
    public boolean gappleHud = true;
    public boolean inventoryPeek = true;
    public boolean inventoryPeekDuringEating = true;
    public boolean totemHud = true;
    public boolean totemMissingWarning = true;

    public boolean hudEnabled = true;
    public boolean showFrameTime = true;
    public boolean showPing = true;
    public int hudX = 8;
    public int hudY = 8;
    public int hudAlpha = 190;
    public int hudColor = 0;
    public double hudScale = 1.0;

    public String profile = "BALANCED";
    public int fpsCap = 144;
    public int renderDistance = 12;
    public int simulationDistance = 8;
    public boolean vsync = true;
    public boolean entityShadows = true;
    public boolean ambientOcclusion = true;
    public boolean clouds = true;

    private BoostConfig() { }

    public static BoostConfig load() {
        BoostConfig config = new BoostConfig();
        if (!Files.isRegularFile(FILE)) {
            config.save();
            return config;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            config.fpsHud = bool(properties, "module.fps_hud", config.fpsHud);
            config.performance = bool(properties, "module.performance", config.performance);
            config.pearlHud = bool(properties, "module.pearl_hud", config.pearlHud);
            config.eatingHud = bool(properties, "module.eating_hud", config.eatingHud);
            config.gappleHud = bool(properties, "module.gapple_hud", config.gappleHud);
            config.inventoryPeek = bool(properties, "module.inventory_peek", config.inventoryPeek);
            config.inventoryPeekDuringEating = bool(properties, "gapple.peek_while_eating", config.inventoryPeekDuringEating);
            config.totemHud = bool(properties, "module.totem_hud", config.totemHud);
            config.totemMissingWarning = bool(properties, "totem.missing_warning", config.totemMissingWarning);

            config.hudEnabled = bool(properties, "hud.enabled", config.hudEnabled);
            config.showFrameTime = bool(properties, "hud.frame_time", config.showFrameTime);
            config.showPing = bool(properties, "hud.ping", config.showPing);
            config.hudX = integer(properties, "hud.x", config.hudX, 0, 10000);
            config.hudY = integer(properties, "hud.y", config.hudY, 0, 10000);
            config.hudAlpha = integer(properties, "hud.alpha", config.hudAlpha, 32, 255);
            config.hudColor = integer(properties, "hud.color", config.hudColor, 0, 4);
            config.hudScale = decimal(properties, "hud.scale", config.hudScale, 0.5, 2.0);

            String loadedProfile = properties.getProperty("performance.profile", config.profile).trim().toUpperCase();
            config.profile = switch (loadedProfile) {
                case "LOW_LATENCY", "MAX_FPS", "BALANCED" -> loadedProfile;
                default -> "BALANCED";
            };
            config.fpsCap = integer(properties, "performance.fps_cap", config.fpsCap, 30, 260);
            config.renderDistance = integer(properties, "performance.render_distance", config.renderDistance, 2, 32);
            config.simulationDistance = integer(properties, "performance.simulation_distance", config.simulationDistance, 2, 32);
            config.vsync = bool(properties, "performance.vsync", config.vsync);
            config.entityShadows = bool(properties, "performance.entity_shadows", config.entityShadows);
            config.ambientOcclusion = bool(properties, "performance.ambient_occlusion", config.ambientOcclusion);
            config.clouds = bool(properties, "performance.clouds", config.clouds);
        } catch (IOException exception) {
            LOGGER.error("Could not read {}. Safe defaults will be used.", FILE, exception);
            return new BoostConfig();
        }
        return config;
    }

    public void save() {
        Properties properties = new Properties();
        properties.setProperty("module.fps_hud", Boolean.toString(fpsHud));
        properties.setProperty("module.performance", Boolean.toString(performance));
        properties.setProperty("module.pearl_hud", Boolean.toString(pearlHud));
        properties.setProperty("module.eating_hud", Boolean.toString(eatingHud));
        properties.setProperty("module.gapple_hud", Boolean.toString(gappleHud));
        properties.setProperty("module.inventory_peek", Boolean.toString(inventoryPeek));
        properties.setProperty("gapple.peek_while_eating", Boolean.toString(inventoryPeekDuringEating));
        properties.setProperty("module.totem_hud", Boolean.toString(totemHud));
        properties.setProperty("totem.missing_warning", Boolean.toString(totemMissingWarning));

        properties.setProperty("hud.enabled", Boolean.toString(hudEnabled));
        properties.setProperty("hud.frame_time", Boolean.toString(showFrameTime));
        properties.setProperty("hud.ping", Boolean.toString(showPing));
        properties.setProperty("hud.x", Integer.toString(hudX));
        properties.setProperty("hud.y", Integer.toString(hudY));
        properties.setProperty("hud.alpha", Integer.toString(hudAlpha));
        properties.setProperty("hud.color", Integer.toString(hudColor));
        properties.setProperty("hud.scale", Double.toString(hudScale));

        properties.setProperty("performance.profile", profile);
        properties.setProperty("performance.fps_cap", Integer.toString(fpsCap));
        properties.setProperty("performance.render_distance", Integer.toString(renderDistance));
        properties.setProperty("performance.simulation_distance", Integer.toString(simulationDistance));
        properties.setProperty("performance.vsync", Boolean.toString(vsync));
        properties.setProperty("performance.entity_shadows", Boolean.toString(entityShadows));
        properties.setProperty("performance.ambient_occlusion", Boolean.toString(ambientOcclusion));
        properties.setProperty("performance.clouds", Boolean.toString(clouds));

        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "BoostCore client settings");
            }
        } catch (IOException exception) {
            LOGGER.error("Could not save {}.", FILE, exception);
        }
    }

    private static boolean bool(Properties properties, String key, boolean fallback) {
        String value = properties.getProperty(key);
        if (value == null) return fallback;
        if ("true".equalsIgnoreCase(value.trim())) return true;
        if ("false".equalsIgnoreCase(value.trim())) return false;
        return fallback;
    }

    private static int integer(Properties properties, String key, int fallback, int min, int max) {
        try {
            int value = Integer.parseInt(properties.getProperty(key, Integer.toString(fallback)).trim());
            return value >= min && value <= max ? value : fallback;
        } catch (RuntimeException exception) {
            return fallback;
        }
    }

    private static double decimal(Properties properties, String key, double fallback, double min, double max) {
        try {
            double value = Double.parseDouble(properties.getProperty(key, Double.toString(fallback)).trim());
            return Double.isFinite(value) && value >= min && value <= max ? value : fallback;
        } catch (RuntimeException exception) {
            return fallback;
        }
    }
}
