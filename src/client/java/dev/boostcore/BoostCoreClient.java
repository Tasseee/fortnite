package dev.boostcore;

import com.mojang.blaze3d.platform.InputConstants;
import dev.boostcore.config.BoostConfig;
import dev.boostcore.gui.BoostCoreScreen;
import dev.boostcore.hud.BoostHud;
import dev.boostcore.items.ClientItemState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CloudStatus;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class BoostCoreClient implements ClientModInitializer {
    private static BoostConfig config;
    private static KeyMapping openMenuKey;
    private static KeyMapping inventoryPeekKey;
    private static boolean inventoryPeekVisible;
    private static PerformanceSnapshot originalPerformance;
    private static boolean performanceApplied;

    @Override
    public void onInitializeClient() {
        config = BoostConfig.load();

        KeyMapping.Category keyCategory = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("boostcore", "main"));
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.boostcore.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                keyCategory
        ));
        inventoryPeekKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.boostcore.toggle_inventory",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_I,
                keyCategory
        ));

        applyPerformanceSettings(Minecraft.getInstance());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                client.setScreen(new BoostCoreScreen(client.screen));
            }
            while (inventoryPeekKey.consumeClick()) {
                inventoryPeekVisible = !inventoryPeekVisible;
            }
            ClientItemState.tick(client);
        });

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("boostcore", "main_hud"),
                BoostHud::render
        );
    }

    public static BoostConfig config() {
        return config;
    }

    public static boolean inventoryPeekVisible() {
        return inventoryPeekVisible;
    }

    public static void setInventoryPeekVisible(boolean visible) {
        inventoryPeekVisible = visible;
    }

    public static void applyPerformanceSettings(Minecraft client) {
        if (client == null || config == null || !config.performance) return;
        if (!performanceApplied) {
            originalPerformance = new PerformanceSnapshot(
                    client.options.enableVsync().get(),
                    client.options.framerateLimit().get(),
                    client.options.renderDistance().get(),
                    client.options.simulationDistance().get(),
                    client.options.entityShadows().get(),
                    client.options.ambientOcclusion().get(),
                    client.options.cloudStatus().get()
            );
        }
        client.options.enableVsync().set(config.vsync);
        client.options.framerateLimit().set(config.fpsCap);
        client.options.renderDistance().set(config.renderDistance);
        client.options.simulationDistance().set(config.simulationDistance);
        client.options.entityShadows().set(config.entityShadows);
        client.options.ambientOcclusion().set(config.ambientOcclusion);
        client.options.cloudStatus().set(config.clouds ? CloudStatus.FANCY : CloudStatus.OFF);
        client.options.save();
        performanceApplied = true;
    }

    public static void restorePerformanceSettings(Minecraft client) {
        if (client == null || originalPerformance == null || !performanceApplied) return;
        client.options.enableVsync().set(originalPerformance.vsync());
        client.options.framerateLimit().set(originalPerformance.fpsCap());
        client.options.renderDistance().set(originalPerformance.renderDistance());
        client.options.simulationDistance().set(originalPerformance.simulationDistance());
        client.options.entityShadows().set(originalPerformance.entityShadows());
        client.options.ambientOcclusion().set(originalPerformance.ambientOcclusion());
        client.options.cloudStatus().set(originalPerformance.clouds());
        client.options.save();
        performanceApplied = false;
        originalPerformance = null;
    }

    private record PerformanceSnapshot(
            boolean vsync,
            int fpsCap,
            int renderDistance,
            int simulationDistance,
            boolean entityShadows,
            boolean ambientOcclusion,
            CloudStatus clouds
    ) { }

    public static void applyProfile(String profile, Minecraft client) {
        config.performance = true;
        config.profile = profile;
        switch (profile) {
            case "LOW_LATENCY" -> {
                config.vsync = false;
                config.fpsCap = 240;
                config.renderDistance = 8;
                config.simulationDistance = 6;
                config.entityShadows = false;
                config.ambientOcclusion = false;
                config.clouds = false;
            }
            case "MAX_FPS" -> {
                config.vsync = false;
                config.fpsCap = 260;
                config.renderDistance = 6;
                config.simulationDistance = 4;
                config.entityShadows = false;
                config.ambientOcclusion = false;
                config.clouds = false;
            }
            default -> {
                config.profile = "BALANCED";
                config.vsync = true;
                config.fpsCap = 144;
                config.renderDistance = 12;
                config.simulationDistance = 8;
                config.entityShadows = true;
                config.ambientOcclusion = true;
                config.clouds = true;
            }
        }
        applyPerformanceSettings(client);
        config.save();
    }
}
