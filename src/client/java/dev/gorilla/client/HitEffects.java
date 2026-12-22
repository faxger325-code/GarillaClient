package dev.gorilla.client;

import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.EntityHitResult;

public final class HitEffects {
    private HitEffects() {}

    public static void register() {
        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
            if (clickCount <= 0 || !FeatureRegistry.enabled("hit_particles")
                    || client.world == null || !(client.crosshairTarget instanceof EntityHitResult hit)) {
                return false;
            }
            Entity target = hit.getEntity();
            if (target == player || !target.isAlive()) return false;
            for (int i = 0; i < 7; i++) {
                double ox = (client.world.getRandom().nextDouble() - 0.5) * target.getWidth();
                double oy = client.world.getRandom().nextDouble() * target.getHeight();
                double oz = (client.world.getRandom().nextDouble() - 0.5) * target.getWidth();
                client.world.addParticleClient(ParticleTypes.CRIT,
                        target.getX() + ox, target.getY() + oy, target.getZ() + oz,
                        ox * 0.08, 0.08 + client.world.getRandom().nextDouble() * 0.08, oz * 0.08);
            }
            return false;
        });
    }
}
