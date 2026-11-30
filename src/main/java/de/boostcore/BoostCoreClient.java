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

import java.util.Locale;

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
        BoostCoreItemSettings.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.boostcore.open_menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O, KeyBinding.Category.MISC));
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.boostcore.toggle_hud", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F8, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new Dashboard(Tab.FPS));
            }
            while (toggleHudKey.wasPressed()) {
                showFps = !showFps;
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("BoostCore FPS HUD: " + (showFps ? "ON" : "OFF")), true);
                }
            }
        });

        HudElementRegistry.addLast(Identifier.of(MOD_ID, "fps_hud"), (context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            updateFpsSample();
            if (!showFps || client.player == null) return;

            String label = "BOOSTCORE  " + currentFps + " FPS  |  "
                    + String.format(Locale.ROOT, "%.1f", frameTimeMs) + " ms";
            int textWidth = client.textRenderer.getWidth(label);
            int color = currentFps >= 90 ? 0xFF75D7A2 : currentFps >= 45 ? 0xFFFFD27A : 0xFFFF8B8B;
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
        MinecraftClient.getInstance().options.write();
    }

    private static void applyBalanced() {
        var options = MinecraftClient.getInstance().options;
        options.getParticles().setValue(ParticlesMode.DECREASED);
        options.getCloudRenderMode().setValue(CloudRenderMode.FAST);
        options.getAo().setValue(false);
        options.getEntityShadows().setValue(false);
        options.getViewDistance().setValue(Math.min(options.getViewDistance().getValue(), 12));
        options.getSimulationDistance().setValue(Math.min(options.getSimulationDistance().getValue(), 8));
        options.getMaxFps().setValue(120);
        options.write();
    }

    private static void applyMaxFps() {
        var options = MinecraftClient.getInstance().options;
        options.getParticles().setValue(ParticlesMode.MINIMAL);
        options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        options.getAo().setValue(false);
        options.getEntityShadows().setValue(false);
        options.getVignette().setValue(false);
        options.getViewDistance().setValue(Math.min(options.getViewDistance().getValue(), 8));
        options.getSimulationDistance().setValue(Math.min(options.getSimulationDistance().getValue(), 5));
        options.getMaxFps().setValue(260);
        options.write();
    }

    private enum Tab { FPS, ITEMS }

    private static final class Dashboard extends Screen {
        private final Tab tab;
        private int ticks;

        private Dashboard(Tab tab) {
            super(Text.literal("BoostCore"));
            this.tab = tab;
        }

        @Override
        protected void init() {
            int panelWidth = Math.min(540, width - 24);
            int panelHeight = tab == Tab.ITEMS ? 490 : 390;
            int x = (width - panelWidth) / 2;
            int y = Math.max(8, (height - panelHeight) / 2);
            int buttonWidth = (panelWidth - 60) / 2;
            int left = x + 20;
            int right = left + buttonWidth + 20;

            add(left, y + 67, buttonWidth, "FPS / VIDEO", () -> client.setScreen(new Dashboard(Tab.FPS)));
            add(right, y + 67, buttonWidth, "ITEM VISUALS", () -> client.setScreen(new Dashboard(Tab.ITEMS)));

            if (tab == Tab.FPS) {
                initFpsTab(x, y, panelWidth, buttonWidth, left, right);
            } else {
                initItemsTab(x, y, panelWidth, buttonWidth, left, right);
            }
        }

        private void initFpsTab(int x, int y, int panelWidth, int buttonWidth, int left, int right) {
            int top = y + 112;
            add(left, top, buttonWidth, "FPS HUD  " + onOff(showFps), () -> {
                showFps = !showFps;
                refresh();
            });
            add(right, top, buttonWidth, "FPS LIMIT  " + fpsLimitLabel(), () -> {
                cycleFpsLimit();
                refresh();
            });

            add(left, top + 44, buttonWidth, "PARTICLES  " + particlesLabel(), () -> {
                var old = client.options.getParticles().getValue();
                client.options.getParticles().setValue(old == ParticlesMode.MINIMAL
                        ? ParticlesMode.ALL : ParticlesMode.MINIMAL);
                saveOptions();
                refresh();
            });
            add(right, top + 44, buttonWidth, "CLOUDS  " + onOff(
                    client.options.getCloudRenderMode().getValue() != CloudRenderMode.OFF), () -> {
                boolean turnOff = client.options.getCloudRenderMode().getValue() != CloudRenderMode.OFF;
                client.options.getCloudRenderMode().setValue(turnOff ? CloudRenderMode.OFF : CloudRenderMode.FANCY);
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
                applyBalanced();
                refresh();
            });
            add(right, top + 176, buttonWidth, "MAX FPS PROFILE", () -> {
                applyMaxFps();
                refresh();
            });
            add(x + 20, top + 222, panelWidth - 40, "CLOSE", this::close);
        }

        private void initItemsTab(int x, int y, int panelWidth, int buttonWidth, int left, int right) {
            int top = y + 112;

            add(left, top, buttonWidth, moduleLabel(BoostCoreItemSettings.Module.PEARL, "PEARL"), () -> toggle(BoostCoreItemSettings.Module.PEARL));
            add(right, top, buttonWidth, moduleLabel(BoostCoreItemSettings.Module.WINDCHARGE, "WINDCHARGE"), () -> toggle(BoostCoreItemSettings.Module.WINDCHARGE));
            add(left, top + 42, buttonWidth, moduleLabel(BoostCoreItemSettings.Module.COBWEB, "COBWEB"), () -> toggle(BoostCoreItemSettings.Module.COBWEB));
            add(right, top + 42, buttonWidth, moduleLabel(BoostCoreItemSettings.Module.EAT, "EAT / FOOD"), () -> toggle(BoostCoreItemSettings.Module.EAT));
            add(left, top + 84, buttonWidth, moduleLabel(BoostCoreItemSettings.Module.GOLDEN_APPLE, "GOLDEN APPLE"), () -> toggle(BoostCoreItemSettings.Module.GOLDEN_APPLE));
            add(right, top + 84, buttonWidth, "TOTEM POP  " + onOff(BoostCoreItemSettings.isTotemPopEnabled()),
                    () -> {
                        BoostCoreItemSettings.toggleTotemPop();
                        refresh();
                    });

            add(left, top + 138, buttonWidth, "AMBIENT PARTICLES  -" +
                    BoostCoreItemSettings.getAmbientReductionPercent() + "%", () -> {
                BoostCoreItemSettings.cycleAmbientReductionPercent();
                refresh();
            });
            add(right, top + 138, buttonWidth, "TOTEM PARTICLES  " +
                    BoostCoreItemSettings.getTotemParticlePercent() + "%", () -> {
                BoostCoreItemSettings.cycleTotemParticlePercent();
                refresh();
            });
            add(left, top + 180, panelWidth - 40, "TOTEM PARTICLE SIZE  " +
                    BoostCoreItemSettings.getTotemSizePercent() + "%", () -> {
                BoostCoreItemSettings.cycleTotemSizePercent();
                refresh();
            });
            add(x + 20, top + 222, panelWidth - 40, "CLOSE", this::close);
        }

        private void toggle(BoostCoreItemSettings.Module module) {
            BoostCoreItemSettings.setEnabled(module, !BoostCoreItemSettings.isEnabled(module));
            refresh();
        }

        private String moduleLabel(BoostCoreItemSettings.Module module, String name) {
            return name + "  " + onOff(BoostCoreItemSettings.isEnabled(module));
        }

        private void add(int x, int y, int w, String label, Runnable action) {
            addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> action.run())
                    .dimensions(x, y, w, 28).build());
        }

        private void refresh() {
            if (client != null) client.setScreen(new Dashboard(tab));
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
            return MinecraftClient.getInstance().options.getParticles().getValue() == ParticlesMode.MINIMAL
                    ? "MINIMAL" : "STANDARD";
        }

        private static String onOff(boolean enabled) {
            return enabled ? "ON" : "OFF";
        }

        @Override
        public void tick() {
            ticks++;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            renderBackground(context, mouseX, mouseY, delta);
            int panelWidth = Math.min(540, width - 24);
            int panelHeight = tab == Tab.ITEMS ? 490 : 390;
            int x = (width - panelWidth) / 2;
            int y = Math.max(8, (height - panelHeight) / 2);

            context.fill(x + 4, y + 5, x + panelWidth + 4, y + panelHeight + 5, 0x55000000);
            context.fill(x, y, x + panelWidth, y + panelHeight, 0xF00D1420);
            context.fill(x + 1, y + 1, x + panelWidth - 1, y + panelHeight - 1, 0xF0162130);
            int pulse = (int) (190 + 40 * Math.sin(ticks * 0.08));
            context.fill(x, y, x + panelWidth, y + 3, (pulse << 24) | 0x0055B8FF);

            context.drawText(textRenderer, Text.literal("BOOSTCORE"), x + 20, y + 20, 0xFFF0F5FC, false);
            context.drawText(textRenderer,
                    Text.literal(tab == Tab.FPS ? "FPS / VIDEO PERFORMANCE" : "ITEM VISUAL OPTIMIZERS"),
                    x + 20, y + 40, 0xFF9BAAC0, false);

            if (tab == Tab.FPS) {
                context.drawText(textRenderer,
                        Text.literal(currentFps + " FPS  •  " +
                                String.format(Locale.ROOT, "%.1f", frameTimeMs) + " ms/frame"),
                        x + 20, y + 88, 0xFF77D7A5, false);
            } else {
                context.drawText(textRenderer, Text.literal("Client-only particle and visual controls"),
                        x + 20, y + 88, 0xFF77D7A5, false);
                context.drawText(textRenderer, Text.literal("No faster item use, server timing or hit changes."),
                        x + 20, y + panelHeight - 28, 0xFF9BAAC0, false);
            }
            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}
