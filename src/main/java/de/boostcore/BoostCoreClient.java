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
    private static boolean showPing = true;
    private static boolean showInventoryPeek;
    private static KeyBinding openMenuKey;
    private static KeyBinding toggleHudKey;
    private static KeyBinding toggleInventoryPeekKey;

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
        toggleInventoryPeekKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.boostcore.inventory_peek", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_I, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new Dashboard(Tab.FPS));
            }
            while (toggleHudKey.wasPressed()) {
                showFps = !showFps;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("BoostCore FPS HUD: " + (showFps ? "ON" : "OFF")), true);
                }
            }
            while (toggleInventoryPeekKey.wasPressed()) {
                if (client.currentScreen == null && BoostCoreItemSettings.isInventoryPeekEnabled()) {
                    showInventoryPeek = !showInventoryPeek;
                }
            }
        });

        HudElementRegistry.addLast(Identifier.of(MOD_ID, "inventory_peek"), (context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!showInventoryPeek || !BoostCoreItemSettings.isInventoryPeekEnabled()
                    || client.player == null || client.currentScreen != null) return;
            renderInventoryPeek(context, client);
        });

        HudElementRegistry.addLast(Identifier.of(MOD_ID, "fps_hud"), (context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            updateFpsSample();
            if (!showFps || client.player == null) return;

            String label = "BOOSTCORE  " + currentFps + " FPS  |  "
                    + String.format(Locale.ROOT, "%.1f", frameTimeMs) + " ms"
                    + (showPing ? "  |  " + pingLabel(client) : "");
            int textWidth = client.textRenderer.getWidth(label);
            int color = currentFps >= 90 ? 0xFF75D7A2 : currentFps >= 45 ? 0xFFFFD27A : 0xFFFF8B8B;
            context.fill(8, 8, textWidth + 26, 29, 0xD9141E2C);
            context.fill(8, 8, 11, 29, 0xFF55B8FF);
            context.drawText(client.textRenderer, Text.literal(label), 17, 15, color, true);

            String foodStatus = foodStatusLabel();
            if (foodStatus != null) {
                int foodWidth = client.textRenderer.getWidth(foodStatus);
                context.fill(8, 33, foodWidth + 26, 54, 0xD9141E2C);
                context.fill(8, 33, 11, 54, 0xFFFFC45C);
                context.drawText(client.textRenderer, Text.literal(foodStatus), 17, 40, 0xFFFFE2A3, true);
            }
        });
    }

    private static void renderInventoryPeek(DrawContext context, MinecraftClient client) {
        final int x = 8;
        final int y = 62;
        final int panelWidth = 196;
        final int panelHeight = 104;

        context.fill(x, y, x + panelWidth, y + panelHeight, 0xD9141E2C);
        context.fill(x, y, x + 3, y + panelHeight, 0xFF55B8FF);
        context.drawText(client.textRenderer, Text.literal("INVENTORY PEEK  •  READ ONLY  •  I"),
                x + 8, y + 7, 0xFFE5EDF8, true);

        var inventory = client.player.getInventory();
        for (int row = 0; row < 4; row++) {
            for (int column = 0; column < 9; column++) {
                int slot = row == 3 ? column : 9 + row * 9 + column;
                int slotX = x + 8 + column * 20;
                int slotY = y + 22 + row * 20;
                context.fill(slotX - 1, slotY - 1, slotX + 17, slotY + 17, 0x663B4D63);
                var stack = inventory.getStack(slot);
                if (!stack.isEmpty()) {
                    context.drawItem(stack, slotX, slotY);
                    context.drawStackOverlay(client.textRenderer, stack, slotX, slotY);
                }
            }
        }
    }

    private static String foodStatusLabel() {
        if (!BoostCoreItemSettings.isFoodStatusHudEnabled()) return null;

        if (BoostCoreItemSettings.isUsingGoldenApple()
                && BoostCoreItemSettings.isEnabled(BoostCoreItemSettings.Module.GOLDEN_APPLE)) {
            return "GAP EATING  " + String.format(Locale.ROOT, "%.1f", 
                    BoostCoreItemSettings.getActiveFoodUseTicks() / 20.0) + "s";
        }
        if (BoostCoreItemSettings.isUsingFood()
                && BoostCoreItemSettings.isEnabled(BoostCoreItemSettings.Module.EAT)) {
            return "FOOD EATING  " + String.format(Locale.ROOT, "%.1f",
                    BoostCoreItemSettings.getActiveFoodUseTicks() / 20.0) + "s";
        }
        if (BoostCoreItemSettings.isHoldingGoldenApple()
                && BoostCoreItemSettings.isEnabled(BoostCoreItemSettings.Module.GOLDEN_APPLE)) {
            return "GAP READY";
        }
        if (BoostCoreItemSettings.isHoldingFood()
                && BoostCoreItemSettings.isEnabled(BoostCoreItemSettings.Module.EAT)) {
            return "FOOD READY";
        }
        return null;
    }

    private static String pingLabel(MinecraftClient client) {
        int ping = getPingMs(client);
        return ping < 0 ? "PING --" : "PING " + ping + " ms";
    }

    private static int getPingMs(MinecraftClient client) {
        if (client.player == null || client.getNetworkHandler() == null) return -1;
        var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return entry == null ? -1 : Math.max(0, entry.getLatency());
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
        options.getVignette().setValue(false);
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

    private static void applyLowLatency() {
        var options = MinecraftClient.getInstance().options;
        options.getEnableVsync().setValue(false);
        options.getMaxFps().setValue(260);
        options.getParticles().setValue(ParticlesMode.MINIMAL);
        options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        options.getAo().setValue(false);
        options.getEntityShadows().setValue(false);
        options.getVignette().setValue(false);
        options.getViewDistance().setValue(Math.min(options.getViewDistance().getValue(), 8));
        options.getSimulationDistance().setValue(Math.min(options.getSimulationDistance().getValue(), 5));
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
            int panelWidth = Math.min(560, width - 24);
            int panelHeight = tab == Tab.ITEMS ? 520 : 430;
            int x = (width - panelWidth) / 2;
            int y = Math.max(8, (height - panelHeight) / 2);
            int buttonWidth = (panelWidth - 60) / 2;
            int left = x + 20;
            int right = left + buttonWidth + 20;

            add(left, y + 61, buttonWidth, "FPS / VIDEO", () -> client.setScreen(new Dashboard(Tab.FPS)));
            add(right, y + 61, buttonWidth, "ITEM OPTIMIZERS", () -> client.setScreen(new Dashboard(Tab.ITEMS)));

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

            add(left, top + 40, buttonWidth, "PARTICLES  " + particlesLabel(), () -> {
                ParticlesMode old = client.options.getParticles().getValue();
                ParticlesMode next = old == ParticlesMode.ALL ? ParticlesMode.DECREASED
                        : old == ParticlesMode.DECREASED ? ParticlesMode.MINIMAL : ParticlesMode.ALL;
                client.options.getParticles().setValue(next);
                saveOptions();
                refresh();
            });
            add(right, top + 40, buttonWidth, "CLOUDS  " + cloudLabel(), () -> {
                CloudRenderMode old = client.options.getCloudRenderMode().getValue();
                CloudRenderMode next = old == CloudRenderMode.OFF ? CloudRenderMode.FAST
                        : old == CloudRenderMode.FAST ? CloudRenderMode.FANCY : CloudRenderMode.OFF;
                client.options.getCloudRenderMode().setValue(next);
                saveOptions();
                refresh();
            });

            add(left, top + 80, buttonWidth, "AMBIENT OCCLUSION  " + onOff(client.options.getAo().getValue()), () -> {
                client.options.getAo().setValue(!client.options.getAo().getValue());
                saveOptions();
                refresh();
            });
            add(right, top + 80, buttonWidth, "ENTITY SHADOWS  " + onOff(client.options.getEntityShadows().getValue()), () -> {
                client.options.getEntityShadows().setValue(!client.options.getEntityShadows().getValue());
                saveOptions();
                refresh();
            });

            add(left, top + 120, buttonWidth, "VIGNETTE  " + onOff(client.options.getVignette().getValue()), () -> {
                client.options.getVignette().setValue(!client.options.getVignette().getValue());
                saveOptions();
                refresh();
            });
            add(right, top + 120, buttonWidth, "VIEW DISTANCE  " + client.options.getViewDistance().getValue(), () -> {
                int next = client.options.getViewDistance().getValue() - 2;
                client.options.getViewDistance().setValue(next < 4 ? 16 : next);
                saveOptions();
                refresh();
            });

            add(left, top + 160, buttonWidth, "SIMULATION  " + client.options.getSimulationDistance().getValue(), () -> {
                int next = client.options.getSimulationDistance().getValue() - 1;
                client.options.getSimulationDistance().setValue(next < 4 ? 8 : next);
                saveOptions();
                refresh();
            });
            add(right, top + 160, buttonWidth, "BALANCED PROFILE", () -> {
                applyBalanced();
                refresh();
            });

            add(left, top + 200, buttonWidth, "MAX FPS PROFILE", () -> {
                applyMaxFps();
                refresh();
            });
            add(right, top + 200, buttonWidth, "LOW LATENCY PROFILE", () -> {
                applyLowLatency();
                refresh();
            });
            add(left, top + 240, buttonWidth, "PING HUD  " + onOff(showPing), () -> {
                showPing = !showPing;
                refresh();
            });
            add(right, top + 240, buttonWidth, "VSYNC  " + onOff(client.options.getEnableVsync().getValue()), () -> {
                client.options.getEnableVsync().setValue(!client.options.getEnableVsync().getValue());
                saveOptions();
                refresh();
            });
            add(x + 20, top + 280, panelWidth - 40, "CLOSE", this::close);
        }

        private void initItemsTab(int x, int y, int panelWidth, int buttonWidth, int left, int right) {
            int top = y + 108;
            BoostCoreItemSettings.Module[] modules = BoostCoreItemSettings.Module.values();

            for (int index = 0; index < modules.length; index++) {
                BoostCoreItemSettings.Module module = modules[index];
                int column = index % 2;
                int row = index / 2;
                int buttonX = column == 0 ? left : right;
                int buttonY = top + row * 34;
                add(buttonX, buttonY, buttonWidth,
                        module.displayName() + "  " + onOff(BoostCoreItemSettings.isEnabled(module)),
                        () -> toggle(module));
            }

            int settingsTop = top + 6 * 34 + 8;
            add(left, settingsTop, buttonWidth,
                    "TOTEM POP  " + onOff(BoostCoreItemSettings.isTotemPopEnabled()), () -> {
                        BoostCoreItemSettings.toggleTotemPop();
                        refresh();
                    });
            add(right, settingsTop, buttonWidth,
                    "TOTEM PARTICLES  " + BoostCoreItemSettings.getTotemParticlePercent() + "%", () -> {
                        BoostCoreItemSettings.cycleTotemParticlePercent();
                        refresh();
                    });
            add(left, settingsTop + 36, panelWidth - 40,
                    "TOTEM PARTICLE SIZE  " + BoostCoreItemSettings.getTotemSizePercent() + "%", () -> {
                        BoostCoreItemSettings.cycleTotemSizePercent();
                        refresh();
                    });
            add(left, settingsTop + 72, panelWidth - 40,
                    "FOOD / GAP STATUS HUD  " + onOff(BoostCoreItemSettings.isFoodStatusHudEnabled()), () -> {
                        BoostCoreItemSettings.toggleFoodStatusHud();
                        refresh();
                    });
            add(left, settingsTop + 108, panelWidth - 40,
                    "INVENTORY PEEK  " + onOff(BoostCoreItemSettings.isInventoryPeekEnabled()), () -> {
                        BoostCoreItemSettings.toggleInventoryPeekEnabled();
                        if (!BoostCoreItemSettings.isInventoryPeekEnabled()) showInventoryPeek = false;
                        refresh();
                    });
            add(x + 20, settingsTop + 144, panelWidth - 40, "CLOSE", this::close);
        }

        private void toggle(BoostCoreItemSettings.Module module) {
            BoostCoreItemSettings.setEnabled(module, !BoostCoreItemSettings.isEnabled(module));
            refresh();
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
            int next = current < 100 ? 120 : current < 140 ? 165
                    : current < 180 ? 240 : current < 260 ? 260 : 60;
            client.options.getMaxFps().setValue(next);
            saveOptions();
        }

        private String fpsLimitLabel() {
            int value = client.options.getMaxFps().getValue();
            return value >= 260 ? "UNLIMITED" : Integer.toString(value);
        }

        private static String particlesLabel() {
            return switch (MinecraftClient.getInstance().options.getParticles().getValue()) {
                case ALL -> "ALL";
                case DECREASED -> "DECREASED";
                case MINIMAL -> "MINIMAL";
            };
        }

        private static String cloudLabel() {
            return switch (MinecraftClient.getInstance().options.getCloudRenderMode().getValue()) {
                case OFF -> "OFF";
                case FAST -> "FAST";
                case FANCY -> "FANCY";
            };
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
            int panelWidth = Math.min(560, width - 24);
            int panelHeight = tab == Tab.ITEMS ? 520 : 430;
            int x = (width - panelWidth) / 2;
            int y = Math.max(8, (height - panelHeight) / 2);

            context.fill(x + 4, y + 5, x + panelWidth + 4, y + panelHeight + 5, 0x55000000);
            context.fill(x, y, x + panelWidth, y + panelHeight, 0xF00D1420);
            context.fill(x + 1, y + 1, x + panelWidth - 1, y + panelHeight - 1, 0xF0162130);
            int pulse = (int) (190 + 40 * Math.sin(ticks * 0.08));
            context.fill(x, y, x + panelWidth, y + 3, (pulse << 24) | 0x0055B8FF);

            context.drawText(textRenderer, Text.literal("BOOSTCORE"), x + 20, y + 18, 0xFFF0F5FC, false);
            context.drawText(textRenderer,
                    Text.literal(tab == Tab.FPS ? "FPS / VIDEO PERFORMANCE" : "ITEM OPTIMIZERS + FOOD / INVENTORY HUD"),
                    x + 20, y + 37, 0xFF9BAAC0, false);

            if (tab == Tab.FPS) {
                context.drawText(textRenderer,
                        Text.literal(currentFps + " FPS  •  " +
                                String.format(Locale.ROOT, "%.1f", frameTimeMs) + " ms/frame  •  " +
                                pingLabel(client)),
                        x + 20, y + 88, 0xFF77D7A5, false);
            } else {
                context.drawText(textRenderer, Text.literal("Client-side visual / particle-load optimizations"),
                        x + 20, y + 82, 0xFF77D7A5, false);
                context.drawText(textRenderer, Text.literal("No attack automation, server timing changes or hit overrides."),
                        x + 20, y + panelHeight - 16, 0xFF9BAAC0, false);
            }
            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}
