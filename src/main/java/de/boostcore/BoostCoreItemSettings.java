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
        CRYSTAL("crystal"),
        PEARL("pearl"),
        WINDCHARGE("windcharge"),
        COBWEB("cobweb"),
        MACE("mace"),
        EAT("eat"),
        GOLDEN_APPLE("golden_apple"),
        SWORD("sword"),
        ANCHOR("anchor"),
        TOTEM("totem"),
        SPEAR("spear");

        private final String key;

        Module(String key) {
            this.key = key;
        }

        public String key() {
            return key;
        }

        public String displayName() {
            return switch (this) {
                case CRYSTAL -> "CRYSTAL";
                case PEARL -> "PEARL";
                case WINDCHARGE -> "WINDCHARGE";
                case COBWEB -> "COBWEB";
                case MACE -> "MACE";
                case EAT -> "EAT / FOOD";
                case GOLDEN_APPLE -> "GOLDEN APPLE";
                case SWORD -> "SWORD";
                case ANCHOR -> "ANCHOR";
                case TOTEM -> "TOTEM";
                case SPEAR -> "SPEAR";
            };
        }
    }

    private static final Map<Module, Boolean> ENABLED = new EnumMap<>(Module.class);
    private static final Path CONFIG = FabricLoader.getInstance()
            .getConfigDir().resolve("boostcore.properties");

    private static boolean totemPopEnabled = true;
    private static int totemParticlePercent = 100;
    private static int totemSizePercent = 100;
    private static int ambientReductionPercent = 35;
    private static boolean foodStatusHudEnabled = true;
    private static boolean inventoryPeekEnabled = true;

    private BoostCoreItemSettings() {}

    public static void load() {
        Properties properties = new Properties();
        if (Files.exists(CONFIG)) {
            try (InputStream input = Files.newInputStream(CONFIG)) {
                properties.load(input);
            } catch (IOException exception) {
                System.err.println("[BoostCore] Could not read config: " + exception.getMessage());
            }
        }

        for (Module module : Module.values()) {
            boolean defaultValue = module == Module.TOTEM;
            ENABLED.put(module, Boolean.parseBoolean(properties.getProperty(
                    "module." + module.key(), Boolean.toString(defaultValue))));
        }

        totemPopEnabled = Boolean.parseBoolean(properties.getProperty("totem.enabled", "true"));
        totemParticlePercent = clamp(parseInt(properties, "totem.particles", 100), 0, 200);
        totemSizePercent = clamp(parseInt(properties, "totem.size", 100), 25, 200);
        ambientReductionPercent = clamp(parseInt(properties, "ambient.reduction", 35), 0, 90);
        foodStatusHudEnabled = Boolean.parseBoolean(properties.getProperty("food.status_hud", "true"));
        inventoryPeekEnabled = Boolean.parseBoolean(properties.getProperty("inventory.peek_enabled", "true"));
        save();
    }

    public static boolean isEnabled(Module module) {
        return ENABLED.getOrDefault(module, false);
    }

    public static void setEnabled(Module module, boolean enabled) {
        ENABLED.put(module, enabled);
        save();
    }

    public static boolean isTotemPopEnabled() {
        return totemPopEnabled && isEnabled(Module.TOTEM);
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

    public static boolean isInventoryPeekEnabled() {
        return inventoryPeekEnabled;
    }

    public static void toggleInventoryPeekEnabled() {
        inventoryPeekEnabled = !inventoryPeekEnabled;
        save();
    }

    public static boolean isFoodStatusHudEnabled() {
        return foodStatusHudEnabled;
    }

    public static void toggleFoodStatusHud() {
        foodStatusHudEnabled = !foodStatusHudEnabled;
        save();
    }

    public static boolean isUsingGoldenApple() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player != null && client.player.isUsingItem()
                && isGoldenApple(client.player.getActiveItem());
    }

    public static boolean isUsingFood() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player != null && client.player.isUsingItem()
                && isFood(client.player.getActiveItem());
    }

    public static boolean isHoldingGoldenApple() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player != null
                && (isGoldenApple(client.player.getMainHandStack())
                || isGoldenApple(client.player.getOffHandStack()));
    }

    public static boolean isHoldingFood() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player != null
                && (isFood(client.player.getMainHandStack())
                || isFood(client.player.getOffHandStack()));
    }

    public static int getActiveFoodUseTicks() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player != null && client.player.isUsingItem()
                && isFood(client.player.getActiveItem())
                ? Math.max(0, client.player.getItemUseTime()) : 0;
    }

    private static boolean isGoldenApple(ItemStack stack) {
        return isItem(stack, "golden_apple") || isItem(stack, "enchanted_golden_apple");
    }

    public static boolean shouldReduceAmbientParticles() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return false;

        ItemStack main = client.player.getMainHandStack();
        ItemStack off = client.player.getOffHandStack();

        if (isEnabled(Module.CRYSTAL) && (isItem(main, "end_crystal") || isItem(off, "end_crystal"))) return true;
        if (isEnabled(Module.PEARL) && (isItem(main, "ender_pearl") || isItem(off, "ender_pearl"))) return true;
        if (isEnabled(Module.WINDCHARGE) && (isItem(main, "wind_charge") || isItem(off, "wind_charge"))) return true;
        if (isEnabled(Module.COBWEB) && (isItem(main, "cobweb") || isItem(off, "cobweb"))) return true;
        if (isEnabled(Module.MACE) && (isItem(main, "mace") || isItem(off, "mace"))) return true;
        if (isEnabled(Module.SWORD) && (isSword(main) || isSword(off))) return true;
        if (isEnabled(Module.ANCHOR) && (isItem(main, "respawn_anchor") || isItem(off, "respawn_anchor"))) return true;
        if (isEnabled(Module.TOTEM) && (isItem(main, "totem_of_undying") || isItem(off, "totem_of_undying"))) return true;
        if (isEnabled(Module.SPEAR) && (isSpear(main) || isSpear(off))) return true;

        if (client.player.isUsingItem()) {
            ItemStack active = client.player.getActiveItem();
            if (isEnabled(Module.EAT) && isFood(active)) return true;
            if (isEnabled(Module.GOLDEN_APPLE) &&
                    (isItem(active, "golden_apple") || isItem(active, "enchanted_golden_apple"))) return true;
        }

        if (isEnabled(Module.EAT) && (isFood(main) || isFood(off))) return true;
        if (isEnabled(Module.GOLDEN_APPLE) &&
                (isItem(main, "golden_apple") || isItem(off, "golden_apple") ||
                 isItem(main, "enchanted_golden_apple") || isItem(off, "enchanted_golden_apple"))) return true;

        return false;
    }

    private static boolean isFood(ItemStack stack) {
        return !stack.isEmpty() && stack.get(DataComponentTypes.FOOD) != null;
    }

    private static boolean isSword(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String path = Registries.ITEM.getId(stack.getItem()).getPath();
        return path.endsWith("_sword");
    }

    private static boolean isSpear(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String path = Registries.ITEM.getId(stack.getItem()).getPath();
        return path.equals("spear") || path.endsWith("_spear");
    }

    private static boolean isItem(ItemStack stack, String path) {
        return !stack.isEmpty() && Registries.ITEM.getId(stack.getItem()).getPath().equals(path);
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
        properties.setProperty("food.status_hud", Boolean.toString(foodStatusHudEnabled));
        properties.setProperty("inventory.peek_enabled", Boolean.toString(inventoryPeekEnabled));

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
