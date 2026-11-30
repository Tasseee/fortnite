package de.boostcore.mixin;

import de.boostcore.BoostCoreItemSettings;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Unique
    private static final ThreadLocal<Boolean> BOOSTCORE_DUPLICATING =
            ThreadLocal.withInitial(() -> false);

    @Inject(
            method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("RETURN")
    )
    private void boostcore$scaleAndMultiplyTotemParticles(
            ParticleEffect effect,
            double x, double y, double z,
            double velocityX, double velocityY, double velocityZ,
            CallbackInfoReturnable<Particle> callback
    ) {
        if (effect.getType() != ParticleTypes.TOTEM_OF_UNDYING ||
                !BoostCoreItemSettings.isTotemPopEnabled()) return;

        Particle particle = callback.getReturnValue();
        if (particle != null) {
            particle.scale(BoostCoreItemSettings.getTotemSizePercent() / 100.0F);
        }

        int amount = BoostCoreItemSettings.getTotemParticlePercent();
        if (amount <= 100 || BOOSTCORE_DUPLICATING.get()) return;

        int extra = amount / 100 - 1;
        int remainder = amount % 100;
        if (ThreadLocalRandom.current().nextInt(100) < remainder) extra++;
        if (extra <= 0) return;

        BOOSTCORE_DUPLICATING.set(true);
        try {
            ParticleManager manager = (ParticleManager) (Object) this;
            for (int i = 0; i < extra; i++) {
                double offsetX = ThreadLocalRandom.current().nextDouble(-0.12, 0.12);
                double offsetY = ThreadLocalRandom.current().nextDouble(-0.08, 0.08);
                double offsetZ = ThreadLocalRandom.current().nextDouble(-0.12, 0.12);
                manager.addParticle(effect,
                        x + offsetX, y + offsetY, z + offsetZ,
                        velocityX, velocityY, velocityZ);
            }
        } finally {
            BOOSTCORE_DUPLICATING.set(false);
        }
    }
}
