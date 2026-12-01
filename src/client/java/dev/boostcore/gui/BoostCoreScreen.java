package dev.boostcore.gui;

import dev.boostcore.BoostCoreClient;
import dev.boostcore.config.BoostConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class BoostCoreScreen extends Screen {
    private static final int BLUE = 0xFF42A5F5;
    private static final int PANEL = 0xF00D1728;
    private static final int MUTED = 0xFF9FB2CE;

    private final Screen parent;
    private int buttonWidth = 154;

    public BoostCoreScreen(Screen parent) {
        super(Component.literal("BoostCore"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        BoostConfig config = BoostCoreClient.config();
        int columnWidth = Math.min(154, (this.width - 44) / 3);
        this.buttonWidth = columnWidth;
        int gap = 8;
        int total = columnWidth * 3 + gap * 2;
        int startX = (this.width - total) / 2;
        int startY = 70;

        addToggle(startX, startY, "FPS HUD", () -> config.fpsHud, value -> config.fpsHud = value);
        addToggle(startX, startY + 22, "PERFORMANCE", () -> config.performance, value -> {
            config.performance = value;
            if (value) BoostCoreClient.applyPerformanceSettings(Minecraft.getInstance());
            else BoostCoreClient.restorePerformanceSettings(Minecraft.getInstance());
        });
        addToggle(startX, startY + 44, "PEARL STATUS", () -> config.pearlHud, value -> config.pearlHud = value);
        addToggle(startX, startY + 66, "EATING STATUS", () -> config.eatingHud, value -> config.eatingHud = value);
        addToggle(startX, startY + 88, "GAPPLE HUD", () -> config.gappleHud, value -> config.gappleHud = value);
        addToggle(startX, startY + 110, "INVENTORY PEEK", () -> config.inventoryPeek, value -> config.inventoryPeek = value);
        addToggle(startX, startY + 132, "TOTEM STATUS", () -> config.totemHud, value -> config.totemHud = value);
        addAction(startX, startY + 154, () -> "HUD ALPHA  " + config.hudAlpha, () -> {
            int[] values = {96, 128, 160, 190, 224, 255};
            config.hudAlpha = nextValue(values, config.hudAlpha);
        });

        int secondX = startX + columnWidth + gap;
        addToggle(secondX, startY, "HUD ENABLED", () -> config.hudEnabled, value -> config.hudEnabled = value);
        addToggle(secondX, startY + 22, "FRAME TIME", () -> config.showFrameTime, value -> config.showFrameTime = value);
        addToggle(secondX, startY + 44, "SERVER PING", () -> config.showPing, value -> config.showPing = value);
        addToggle(secondX, startY + 66, "PEEK WHILE EATING", () -> config.inventoryPeekDuringEating, value -> config.inventoryPeekDuringEating = value);
        addToggle(secondX, startY + 88, "TOTEM WARNING", () -> config.totemMissingWarning, value -> config.totemMissingWarning = value);
        addAction(secondX, startY + 110, () -> "PROFILE  " + config.profile,
                () -> cycleProfile(config));
        addAction(secondX, startY + 132, () -> "FPS CAP  " + config.fpsCap,
                () -> cycleFpsCap(config));
        addAction(secondX, startY + 154, () -> "HUD SCALE  " + config.hudScale, () -> {
            double[] values = {0.75, 1.0, 1.25, 1.5, 1.75, 2.0};
            config.hudScale = nextValue(values, config.hudScale);
        });

        int thirdX = secondX + columnWidth + gap;
        addToggle(thirdX, startY, "VSYNC", () -> config.vsync, value -> {
            config.vsync = value;
            Minecraft.getInstance().options.enableVsync().set(value);
        });
        addAction(thirdX, startY + 22, () -> "VIEW DIST.  " + config.renderDistance,
                () -> cycleRenderDistance(config));
        addAction(thirdX, startY + 44, () -> "SIM DIST.  " + config.simulationDistance,
                () -> cycleSimulationDistance(config));
        addToggle(thirdX, startY + 66, "ENTITY SHADOWS", () -> config.entityShadows, value -> {
            config.entityShadows = value;
            Minecraft.getInstance().options.entityShadows().set(value);
        });
        addToggle(thirdX, startY + 88, "AMBIENT OCCLUSION", () -> config.ambientOcclusion, value -> {
            config.ambientOcclusion = value;
            Minecraft.getInstance().options.ambientOcclusion().set(value);
        });
        addToggle(thirdX, startY + 110, "CLOUDS", () -> config.clouds, value -> {
            config.clouds = value;
            Minecraft.getInstance().options.cloudStatus().set(value ? net.minecraft.client.CloudStatus.FANCY : net.minecraft.client.CloudStatus.OFF);
            BoostCoreClient.applyPerformanceSettings(Minecraft.getInstance());
        });
        addAction(thirdX, startY + 132, () -> "HUD POSITION  " + config.hudX + "," + config.hudY,
                () -> cycleHudPosition(config));
        addAction(thirdX, startY + 154, () -> "HUD COLOR  " + colorName(config.hudColor),
                () -> config.hudColor = (config.hudColor + 1) % 5);

        int bottomY = Math.min(this.height - 28, startY + 179);
        addRenderableWidget(Button.builder(Component.literal("DONE"), button -> onClose())
                .bounds(this.width / 2 - 54, bottomY, 108, 20)
                .build());
    }

    private void addToggle(int x, int y, String name, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        addRenderableWidget(Button.builder(Component.literal(toggleLabel(name, getter.get())), button -> {
            boolean next = !getter.get();
            setter.accept(next);
            BoostCoreClient.config().save();
            button.setMessage(Component.literal(toggleLabel(name, getter.get())));
            Minecraft client = Minecraft.getInstance();
            if (name.equals("PERFORMANCE") || name.equals("VSYNC") || name.equals("CLOUDS")) {
                BoostCoreClient.applyPerformanceSettings(client);
            }
        }).bounds(x, y, buttonWidth, 20).build());
    }

    private void addAction(int x, int y, Supplier<String> label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label.get()), button -> {
            action.run();
            BoostCoreClient.config().save();
            BoostCoreClient.applyPerformanceSettings(Minecraft.getInstance());
            button.setMessage(Component.literal(label.get()));
        }).bounds(x, y, buttonWidth, 20).build());
    }

    private static String colorName(int color) {
        return switch (color) {
            case 1 -> "CYAN";
            case 2 -> "VIOLET";
            case 3 -> "MINT";
            case 4 -> "AMBER";
            default -> "BLUE";
        };
    }

    private static String toggleLabel(String name, boolean enabled) {
        return name + "  " + (enabled ? "ON" : "OFF");
    }

    private static void cycleProfile(BoostConfig config) {
        String next = switch (config.profile) {
            case "BALANCED" -> "LOW_LATENCY";
            case "LOW_LATENCY" -> "MAX_FPS";
            default -> "BALANCED";
        };
        BoostCoreClient.applyProfile(next, Minecraft.getInstance());
    }

    private static void cycleHudPosition(BoostConfig config) {
        int[][] positions = {{8, 8}, {8, 60}, {8, 120}, {8, 180}, {280, 8}, {520, 8}, {280, 120}};
        for (int index = 0; index < positions.length; index++) {
            if (positions[index][0] == config.hudX && positions[index][1] == config.hudY) {
                int[] next = positions[(index + 1) % positions.length];
                config.hudX = next[0];
                config.hudY = next[1];
                return;
            }
        }
        config.hudX = positions[0][0];
        config.hudY = positions[0][1];
    }

    private static void cycleFpsCap(BoostConfig config) {
        int[] values = {60, 120, 144, 165, 240, 260};
        config.fpsCap = nextValue(values, config.fpsCap);
        Minecraft.getInstance().options.framerateLimit().set(config.fpsCap);
    }

    private static void cycleRenderDistance(BoostConfig config) {
        config.renderDistance = config.renderDistance >= 32 ? 4 : Math.min(32, config.renderDistance + 2);
        Minecraft.getInstance().options.renderDistance().set(config.renderDistance);
    }

    private static void cycleSimulationDistance(BoostConfig config) {
        config.simulationDistance = config.simulationDistance >= 16 ? 4 : Math.min(16, config.simulationDistance + 2);
        Minecraft.getInstance().options.simulationDistance().set(config.simulationDistance);
    }

    private static int nextValue(int[] values, int current) {
        for (int index = 0; index < values.length; index++) {
            if (values[index] == current) return values[(index + 1) % values.length];
        }
        return values[0];
    }

    private static double nextValue(double[] values, double current) {
        for (int index = 0; index < values.length; index++) {
            if (Double.compare(values[index], current) == 0) return values[(index + 1) % values.length];
        }
        return values[0];
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(0, 0, this.width, this.height, 0xB908101D);

        int panelWidth = Math.min(510, this.width - 24);
        int left = (this.width - panelWidth) / 2;
        graphics.fill(left, 18, left + panelWidth, this.height - 14, PANEL);
        graphics.fill(left, 18, left + panelWidth, 21, BLUE);
        graphics.drawCenteredString(this.font, "BOOSTCORE", this.width / 2, 29, 0xFFF4F8FF);
        graphics.drawCenteredString(this.font, "CLIENT PERFORMANCE  /  ITEM STATUS  /  HUD", this.width / 2, 43, MUTED);
        int columnWidth = Math.min(154, (this.width - 44) / 3);
        int gap = 8;
        int total = columnWidth * 3 + gap * 2;
        int startX = (this.width - total) / 2;
        graphics.drawString(this.font, "MODULES", startX, 56, BLUE, false);
        graphics.drawString(this.font, "ITEM HUD", startX + columnWidth + gap, 56, BLUE, false);
        graphics.drawString(this.font, "GRAPHICS", startX + (columnWidth + gap) * 2, 56, BLUE, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().options.save();
        BoostCoreClient.config().save();
        Minecraft.getInstance().setScreen(parent);
    }
}
