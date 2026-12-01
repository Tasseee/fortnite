package dev.boostcore.hud;

import dev.boostcore.BoostCoreClient;
import dev.boostcore.config.BoostConfig;
import dev.boostcore.items.ClientItemState;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public final class BoostHud {
    private static final int TEXT = 0xFFF1F6FF;
    private static final int MUTED = 0xFF9FB2CE;
    private static final int SLOT_SIZE = 20;

    private BoostHud() { }

    public static void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        BoostConfig config = BoostCoreClient.config();
        if (client.player == null || client.level == null || config == null || !config.hudEnabled) return;

        int accent = accentColor(config.hudColor);
        int background = ((config.hudAlpha & 0xFF) << 24) | 0x0B1424;
        graphics.pose().pushMatrix();
        graphics.pose().scale((float) config.hudScale, (float) config.hudScale);

        int x = config.hudX;
        int y = config.hudY;
        int row = 12;
        int height = 13;
        if (config.fpsHud) {
            height += 13;
            if (config.showFrameTime) height += 13;
            if (config.showPing) height += 13;
        }
        if (config.pearlHud) height += 13;
        if (config.eatingHud && ClientItemState.isEating()) height += 13;
        if (config.gappleHud) height += 13;
        if (config.totemHud) height += 13;

        graphics.fill(x - 6, y - 6, x + 180, y + height + 5, background);
        graphics.fill(x - 6, y - 6, x + 180, y - 4, accent);
        graphics.drawString(client.font, "BOOSTCORE", x, y, accent, true);
        y += row + 2;

        if (config.fpsHud) {
            graphics.drawString(client.font, "FPS  " + client.getFps(), x, y, TEXT, true);
            y += row;
            if (config.showFrameTime) {
                double frameMs = Math.max(0.0, client.getFrameTimeNs() / 1_000_000.0);
                graphics.drawString(client.font, "FRAME  " + Math.round(frameMs * 100.0) / 100.0 + " ms", x, y, MUTED, true);
                y += row;
            }
            if (config.showPing) {
                int ping = ClientItemState.pingMs(client);
                graphics.drawString(client.font, ping < 0 ? "PING  --" : "PING  " + ping + " ms", x, y, MUTED, true);
                y += row;
            }
        }

        if (config.pearlHud) {
            float cooldown = ClientItemState.pearlCooldownRemaining(client);
            String cooldownText = cooldown <= 0.01F ? "READY" : Math.round(cooldown * 100.0F) + "% left";
            graphics.drawString(client.font, "PEARL  " + ClientItemState.pearlCount(client) + "  |  " + cooldownText, x, y, TEXT, true);
            y += row;
        }

        if (config.eatingHud && ClientItemState.isEating()) {
            graphics.drawString(client.font,
                    "EATING  " + (Math.round(ClientItemState.eatingSeconds(client) * 10.0) / 10.0) + " s",
                    x, y, accent, true);
            y += row;
        }

        if (config.gappleHud) {
            int gappleCount = ClientItemState.goldenAppleCount(client);
            String state = ClientItemState.isEatingGoldenApple()
                    ? "GAP EATING"
                    : (gappleCount > 0 ? "GAP READY  " + gappleCount : "GAP UNAVAILABLE");
            graphics.drawString(client.font, state, x, y, gappleCount > 0 ? TEXT : MUTED, true);
            y += row;
        }

        if (config.totemHud) {
            boolean hasTotem = ClientItemState.hasTotemInOffhand(client);
            String status = hasTotem ? "TOTEM  OFFHAND" : (config.totemMissingWarning ? "NO TOTEM IN OFFHAND" : "OFFHAND EMPTY");
            graphics.drawString(client.font, status, x, y, hasTotem ? TEXT : 0xFFFFB45C, true);
        }

        graphics.pose().popMatrix();

        boolean peekFromEating = config.inventoryPeekDuringEating && ClientItemState.isEating();
        boolean showInventory = config.inventoryPeek && (BoostCoreClient.inventoryPeekVisible() || peekFromEating);
        if (showInventory) renderInventoryPeek(graphics, client, accent);
    }

    private static int accentColor(int color) {
        return switch (color) {
            case 1 -> 0xFF42D9F5;
            case 2 -> 0xFF9B7BFF;
            case 3 -> 0xFF63D6A4;
            case 4 -> 0xFFFFB45C;
            default -> 0xFF42A5F5;
        };
    }

    private static void renderInventoryPeek(GuiGraphics graphics, Minecraft client, int accent) {
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        int left = (screenWidth - SLOT_SIZE * 9) / 2;
        int top = Math.max(8, screenHeight - SLOT_SIZE * 4 - 20);

        graphics.fill(left - 5, top - 15, left + SLOT_SIZE * 9 + 5, top + SLOT_SIZE * 4 + 5, 0xB90A1322);
        graphics.drawString(client.font, "INVENTORY PEEK  •  READ ONLY", left, top - 12, accent, true);

        var inventoryItems = client.player.getInventory().getNonEquipmentItems();
        for (int slot = 0; slot < Math.min(36, inventoryItems.size()); slot++) {
            int x = left + (slot % 9) * SLOT_SIZE;
            int y = top + (slot / 9) * SLOT_SIZE;
            graphics.fill(x, y, x + 18, y + 18, 0xA52B3B52);
            graphics.fill(x, y, x + 18, y + 1, 0xFF58708F);

            ItemStack stack = inventoryItems.get(slot);
            if (!stack.isEmpty()) {
                graphics.renderItem(stack, x + 1, y + 1);
                graphics.renderItemDecorations(client.font, stack, x + 1, y + 1);
            }
        }
    }
}
