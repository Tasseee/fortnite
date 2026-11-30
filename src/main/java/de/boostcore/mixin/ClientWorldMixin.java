package de.boostcore.mixin;

import de.boostcore.BoostCoreItemSettings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(ClientWorld.class)
public abstract class ClientWorldMixin {
    @Inject(
            method = "addParticleClient(Lnet/minecraft/particle/ParticleEffect;ZZDDDDDD)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void boostcore$filterVisualParticles(
            ParticleEffect effect,
            boolean force,
            boolean canSpawnOnMinimal,
            double x, double y, double z,
            double velocityX, double velocityY, double velocityZ,
            CallbackInfo callback
    ) {
        if (effect.getType() == ParticleTypes.TOTEM_OF_UNDYING) {
            if (!BoostCoreItemSettings.isTotemPopEnabled()) {
                callback.cancel();
                return;
            }

            int amount = BoostCoreItemSettings.getTotemParticlePercent();
            if (amount <= 0 || (amount < 100 &&
                    ThreadLocalRandom.current().nextInt(100) >= amount)) {
                callback.cancel();
            }
            return;
        }

        if (force || canSpawnOnMinimal ||
                !BoostCoreItemSettings.shouldReduceAmbientParticles()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null ||
                client.player.squaredDistanceTo(x, y, z) > 24.0 * 24.0) return;

        int reduction = BoostCoreItemSettings.getAmbientReductionPercent();
        if (reduction > 0 && ThreadLocalRandom.current().nextInt(100) < reduction) {
            callback.cancel();
        }
    }
}
