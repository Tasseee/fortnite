package dev.boostcore.items;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;

/** Read-only snapshot helpers for non-combat item and eating status. */
public final class ClientItemState {
    private static long eatingStartedAt = -1L;
    private static boolean wasEating;
    private static boolean wasEatingGoldenApple;
    private static int goldenApples;
    private static int pearls;
    private static boolean totemOffhand;
    private static final ItemStack PEARL_COOLDOWN_PROBE = new ItemStack(Items.ENDER_PEARL);

    private ClientItemState() { }

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            eatingStartedAt = -1L;
            wasEating = false;
            wasEatingGoldenApple = false;
            goldenApples = 0;
            pearls = 0;
            totemOffhand = false;
            return;
        }

        ItemStack used = client.player.getUseItem();
        boolean eating = client.player.isUsingItem() && used.getUseAnimation() == ItemUseAnimation.EAT;
        boolean eatingGapple = eating && (used.is(Items.GOLDEN_APPLE) || used.is(Items.ENCHANTED_GOLDEN_APPLE));
        if (eating && !wasEating) {
            eatingStartedAt = client.level.getGameTime();
        } else if (!eating) {
            eatingStartedAt = -1L;
        }
        wasEating = eating;
        wasEatingGoldenApple = eatingGapple;

        int appleCount = 0;
        int pearlCount = 0;
        for (ItemStack stack : client.player.getInventory().getNonEquipmentItems()) {
            if (stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE)) {
                appleCount += stack.getCount();
            } else if (stack.is(Items.ENDER_PEARL)) {
                pearlCount += stack.getCount();
            }
        }
        ItemStack offhand = client.player.getOffhandItem();
        if (offhand.is(Items.GOLDEN_APPLE) || offhand.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            appleCount += offhand.getCount();
        } else if (offhand.is(Items.ENDER_PEARL)) {
            pearlCount += offhand.getCount();
        }
        goldenApples = appleCount;
        pearls = pearlCount;
        totemOffhand = offhand.is(Items.TOTEM_OF_UNDYING);
    }

    public static boolean isEating() {
        return wasEating;
    }

    public static boolean isEatingGoldenApple() {
        return wasEatingGoldenApple;
    }

    public static double eatingSeconds(Minecraft client) {
        if (eatingStartedAt < 0 || client.level == null) return 0.0;
        return Math.max(0L, client.level.getGameTime() - eatingStartedAt) / 20.0;
    }

    public static int pingMs(Minecraft client) {
        if (client.player == null || client.getConnection() == null || client.hasSingleplayerServer()) return -1;
        PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
        if (info == null) return -1;
        int latency = info.getLatency();
        return latency < 0 ? -1 : latency;
    }

    public static int goldenAppleCount(Minecraft client) {
        return client.player == null ? 0 : goldenApples;
    }

    public static int pearlCount(Minecraft client) {
        return client.player == null ? 0 : pearls;
    }

    /** The fraction comes from the vanilla cooldown manager, not a local timer guess. */
    public static float pearlCooldownRemaining(Minecraft client) {
        if (client.player == null) return 0.0F;
        return client.player.getCooldowns().getCooldownPercent(PEARL_COOLDOWN_PROBE, 0.0F);
    }

    public static boolean hasTotemInOffhand(Minecraft client) {
        return client.player != null && totemOffhand;
    }
}
