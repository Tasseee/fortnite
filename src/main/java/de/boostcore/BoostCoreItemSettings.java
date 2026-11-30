package de.boostcore;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

public final class BoostCoreItemSettings {
    public enum Module {
        PEARL("pearl"),
        WINDCHARGE("windcharge"),
        COBWEB("cobweb"),
        EAT("eat"),
        GOLDEN_APPLE("golden_apple");

        private final String key;

        Module(String key) {
            this.key = key;
        }

        public String key() {
            return key;
        }
    }

    private static final Map<Module, Boolean> ENABLED = new EnumMap<>(Module.class);
    private static final Path CONFIG = FabricLoader.getInstance()
            .getConfigDir().resolve("boostcore.properties");

    private static boolean totemPopEnabled = true;
    private static int totemParticlePercent = 100;
    private static int totemSizePercent = 100;
    private static int ambientReductionPercent = 35;

    private BoostCoreItemSettings() {}

    public static void load() {
        for (Module module : Module.values()) ENABLED.put(module, false);

        Properties properties = new Properties();
        if (Files.exists(CONFIG)) {
            try (InputStream input = Files.newInputStream(CONFIG)) {
                properties.load(input);
            } catch (IOException exception) {
                System.err.println("[BoostCore] Could not read config: " + exception.getMessage());
            }
        }

        for (Module module : Module.values()) {
            ENABLED.put(module, Boolean.parseBoolean(properties.getProperty(
                    "module." + module.key(), "false")));
        }

        totemPopEnabled = Boolean.parseBoolean(properties.getProperty("totem.enabled", "true"));
        totemParticlePercent = clamp(parseInt(properties, "totem.particles", 100), 0, 200);
        totemSizePercent = clamp(parseInt(properties, "totem.size", 100), 25, 200);
        ambientReductionPercent = clamp(parseInt(properties, "ambient.reduction", 35), 0, 90);
    }

    public static boolean isEnabled(Module module) {
        return ENABLED.getOrDefault(module, false);
    }

    public static void setEnabled(Module module, boolean enabled) {
        ENABLED.put(module, enabled);
        save();
    }

    public static boolean isTotemPopEnabled() {
        return totemPopEnabled;
    }

    public static void toggleTotemPop() {
        totemPopEnabled = !totemPopEnabled;
        save();
    }

    public static int getTotemParticlePercent() {
        return totemParticlePercent;
    }

    public static void cycleTotemParticlePercent() {
        totemParticlePercent = next(totemParticlePercent, 0, 200, 25);
        save();
    }

    public static int getTotemSizePercent() {
        return totemSizePercent;
    }

    public static void cycleTotemSizePercent() {
        totemSizePercent = next(totemSizePercent, 25, 200, 25);
        save();
    }

    public static int getAmbientReductionPercent() {
        return ambientReductionPercent;
    }

    public static void cycleAmbientReductionPercent() {
        ambientReductionPercent = next(ambientReductionPercent, 0, 90, 15);
        save();
    }

    public static boolean shouldReduceAmbientParticles() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return false;

        ItemStack main = client.player.getMainHandStack();
        ItemStack off = client.player.getOffHandStack();

        if (isEnabled(Module.PEARL) &&
                (isItem(main, "ender_pearl") || isItem(off, "ender_pearl"))) return true;
        if (isEnabled(Module.WINDCHARGE) &&
                (isItem(main, "wind_charge") || isItem(off, "wind_charge"))) return true;
        if (isEnabled(Module.COBWEB) &&
                (isItem(main, "cobweb") || isItem(off, "cobweb"))) return true;

        if (client.player.isUsingItem()) {
            ItemStack active = client.player.getActiveItem();
            if (isEnabled(Module.EAT) && isFood(active)) return true;
            if (isEnabled(Module.GOLDEN_APPLE) &&
                    (isItem(active, "golden_apple") || isItem(active, "enchanted_golden_apple"))) return true;
        }

        return false;
    }

    private static boolean isFood(ItemStack stack) {
        return !stack.isEmpty() && stack.get(DataComponentTypes.FOOD) != null;
    }

    private static boolean isItem(ItemStack stack, String path) {
        return !stack.isEmpty() &&
                Registries.ITEM.getId(stack.getItem()).getPath().equals(path);
    }

    private static int parseInt(Properties properties, String key, int fallback) {
        try {
            return Integer.parseInt(properties.getProperty(key, Integer.toString(fallback)));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static int next(int value, int min, int max, int step) {
        return value >= max ? min : Math.min(max, value + step);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static void save() {
        Properties properties = new Properties();
        for (Module module : Module.values()) {
            properties.setProperty("module." + module.key(), Boolean.toString(isEnabled(module)));
        }
        properties.setProperty("totem.enabled", Boolean.toString(totemPopEnabled));
        properties.setProperty("totem.particles", Integer.toString(totemParticlePercent));
        properties.setProperty("totem.size", Integer.toString(totemSizePercent));
        properties.setProperty("ambient.reduction", Integer.toString(ambientReductionPercent));

        try {
            Files.createDirectories(CONFIG.getParent());
            try (OutputStream output = Files.newOutputStream(CONFIG)) {
                properties.store(output, "BoostCore client visual settings");
            }
        } catch (IOException exception) {
            System.err.println("[BoostCore] Could not save config: " + exception.getMessage());
        }
    }
}
