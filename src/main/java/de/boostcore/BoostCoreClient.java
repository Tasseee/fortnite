package de.boostcore;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class BoostCoreClient implements ClientModInitializer {
    private static final String MOD_ID = "boostcore";
    private static boolean showFps = true;
    private static KeyBinding openMenuKey;
    private static KeyBinding toggleHudKey;

    private static long sampleStart = System.nanoTime();
    private static int sampledFrames;
    private static int currentFps;
    private static double frameTimeMs;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.boostcore.open_menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O, KeyBinding.Category.MISC));
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.boostcore.toggle_hud", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F8, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new Dashboard());
            }
            while (toggleHudKey.wasPressed()) {
                showFps = !showFps;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("BoostCore FPS HUD: " + (showFps ? "ON" : "OFF"), true);
                }
            }
        });

        HudElementRegistry.addLast(Identifier.of(MOD_ID, "fps_hud"), (context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            updateFpsSample();
            if (!showFps || client.player == null) return;

            String label = "BOOSTCORE  " + currentFps + " FPS  |  " + String.format(java.util.Locale.ROOT, "%.1f", frameTimeMs) + " ms";
            int textWidth = client.textRenderer.getWidth(label);
            int color = currentFps >= 90 ? 0xFF75D7A2 : currentFps >= 45 ? 0FFFFD27A : 0xFFFF8B8B;
            context.fill(8, 8, textWidth + 26, 29, 0xD9141E2C);
            context.fill(8, 8, 11, 29, 0xFF55B8FF);
            context.drawText(client.textRenderer, Text.literal(label), 17, 15, color, true);
        });
    }

    private static void updateFpsSample() {
        sampledFrames++;
        long now = System.nanoTime();
        long elapsed = now - sampleStart;
        if (elapsed >= 500_000_000L) {
            currentFps = (int) Math.round(sampledFrames / (elapsed / 1_000_000_000.0));
            frameTimeMs = sampledFrames == 0 ? 0 : elapsed / 1_000_000.0 / sampledFrames;
            sampledFrames = 0;
            sampleStart = now;
        }
    }

    private static void saveOptions() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) client.options.write();
    }

    private static void balancedPreset() {
        MinecraftClient client = MinecraftClient.getInstance();
        var options = client.options;
        options.getParticles().setValue(ParticlesMode.DECREASED);
        options.getCloudRenderMode().setValue(CloudRenderMode.FAST);
        options.getAo().setValue(false);
        options.getEntityShadows().setValue(false);
        options.getWeatherRadius().setValue(Math.min(options.getWeatherRadius().getValue(), 8));
        options.getEntityDistanceScaling().setValue(Math.min(options.getEntityDistanceScaling().getValue(), 0.75));
        options.getViewDistance().setValue(Math.min(options.getViewDistance().getValue(), 12));
        options.getSimulationDistance().setValue(Math.min(options.getSimulationDistance().getValue(), 8));
        options.getMaxFps().setValue(120);
        options.write();
    }

    private static void maxFpsPreset() {
        MinecraftClient client = MinecraftClient.getInstance();
        var options = client.options;
        options.getParticles().setValue(ParticlesMode.MINIMAL);
        options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        options.getAo().setValue(false);
        options.getEntityShadows().setValue(false);
        options.getVignette().setValue(false);
        options.getWeatherRadius().setValue(Math.min(options.getWeatherRadius().getValue(), 4));
        options.getEntityDistanceScaling().setValue(Math.min(options.getEntityDistanceScaling().getValue(), 0.5));
        options.getViewDistance().setValue(Math.min(options.getViewDistance().getValue(), 8));
        options.getSimulationDistance().setValue(Math.min(options.getSimulationDistance().getValue(), 5));
        options.getMaxFps().setValue(260);
        options.write();
    }

    private static final class Dashboard extends Screen {
        private int ticks;

        private Dashboard() {
            super(Text.literal("BoostCore"));
        }

        @Override
        protected void init() {
            int panelWidth = Math.min(540, width - 24);
            int x = (width - panelWidth) / 2;
            int y = Math.max(12, (height - 330) / 2);
            int gap = 10;
            int buttonWidth = (panelWidth - 50 - gap) / 2;
            int left = x + 20;
            int right = left + buttonWidth + gap;
            int top = y + 100;

            add(left, top, buttonWidth, "FPS HUD  " + (showFps ? "ON" : "OFF"), () -> {
                showFps = !showFps;
                refresh();
            });
            add(right, top, buttonWidth, "FPS LIMIT  " + fpsLimitLabel(), () -> {
                cycleFpsLimit();
                refresh();
            });

            add(left, top + 44, buttonWidth, "PARTICLES  " + particlesLabel(), () -> {
                var value = client.options.getParticles().getValue();
                client.options.getParticles().setValue(value == ParticlesMode.MINIMAL ? ParticlesMode.ALL : ParticlesMode.MINIMAL);
                saveOptions();
                refresh();
            });
            add(right, top + 44, buttonWidth, "CLOUDS  " + (client.options.getCloudRenderMode().getValue() == CloudRenderMode.OFF ? "OFF" : "ON"), () -> {
                boolean off = client.options.getCloudRenderMode().getValue() != CloudRenderMode.OFF;
                client.options.getCloudRenderMode().setValue(off ? CloudRenderMode.OFF : CloudRenderMode.FANCY);
                saveOptions();
                refresh();
            });

            add(left, top + 88, buttonWidth, "AMBIENT OCCLUSION  " + onOff(client.options.getAo().getValue()), () -> {
                client.options.getAo().setValue(!client.options.getAo().getValue());
                saveOptions();
                refresh();
            });
            add(right, top + 88, buttonWidth, "ENTITY SHADOWS  " + onOff(client.options.getEntityShadows().getValue()), () -> {
                client.options.getEntityShadows().setValue(!client.options.getEntityShadows().getValue());
                saveOptions();
                refresh();
            });

            add(left, top + 132, buttonWidth, "VIEW DISTANCE  " + client.options.getViewDistance().getValue(), () -> {
                int next = client.options.getViewDistance().getValue() - 2;
                client.options.getViewDistance().setValue(next < 4 ? 16 : next);
                saveOptions();
                refresh();
            });
            add(right, top + 132, buttonWidth, "SIMULATION  " + client.options.getSimulationDistance().getValue(), () -> {
                int next = client.options.getSimulationDistance().getValue() - 1;
                client.options.getSimulationDistance().setValue(next < 4 ? 8 : next);
                saveOptions();
                refresh();
            });

            add(left, top + 176, buttonWidth, "BALANCED PROFILE", () -> {
                balancedPreset();
                refresh();
            });
            add(right, top + 176, buttonWidth, "MAX FPS PROFILE", () -> {
                maxFpsPreset();
                refresh();
            });

            add(x + 20, top + 230, panelWidth - 40, "CLOSE", () -> close());
        }

        private void add(int x, int y, int w, String label, Runnable action) {
            addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> action.run())
                    .dimensions(x, y, w, 28).build());
        }

        private void refresh() {
            if (client != null) client.setScreen(new Dashboard());
        }

        private void cycleFpsLimit() {
            int current = client.options.getMaxFps().getValue();
            int next = current < 100 ? 120 : current < 200 ? 240 : current < 260 ? 260 : 60;
            client.options.getMaxFps().setValue(next);
            saveOptions();
        }

        private String fpsLimitLabel() {
            int value = client.options.getMaxFps().getValue();
            return value >= 260 ? "UNLIMITED" : Integer.toString(value);
        }

        private static String particlesLabel() {
            return MinecraftClient.getInstance().options.getParticles().getValue() == ParticlesMode.MINIMAL ? "MINIMAL" : "FULL";
        }

        private static String onOff(boolean value) {
            return value ? "ON" : "OFF";
        }

        @Override
        public void tick() {
            ticks++;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            renderBackground(context, mouseX, mouseY, delta);
            int panelWidth = Math.min(540, width - 24);
            int panelHeight = 370;
            int x = (width - panelWidth) / 2;
            int y = Math.max(8, (height - panelHeight) / 2);

            context.fill(x + 4, y + 5, x + panelWidth + 4, y + panelHeight + 5, 0x55000000);
            context.fill(x, y, x + panelWidth, y + panelHeight, 0xF00D1420);
            context.fill(x + 1, y + 1, x + panelWidth - 1, y + panelHeight - 1, 0xF0162130);
            int pulse = (int) (190 + 40 * Math.sin(ticks * 0.08));
            context.fill(x, y, x + panelWidth, y + 3, (pulse << 24) | 0x0055B8FF);

            context.drawText(textRenderer, Text.literal("BOOSTCORE"), x + 20, y + 20, 0xFFF0F5FC, false);
            context.drawText(textRenderer, Text.literal("FPS / VIDEO PERFORMANCE"), x + 20, y + 40, 0xFF9BAAC0, false);
            context.drawText(textRenderer, Text.literal(currentFps + " FPS  •  " + String.format(java.util.Locale.ROOT, "%.1f", frameTimeMs) + " ms/frame"),
                    x + 20, y + 67, 0xFF77D7A5, false);
            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}
