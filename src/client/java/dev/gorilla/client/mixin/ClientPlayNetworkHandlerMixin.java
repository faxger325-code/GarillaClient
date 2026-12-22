package dev.gorilla.client.mixin;

import dev.gorilla.client.FeatureRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Inject(method = "onEntityStatus", at = @At("TAIL"))
    private void gorilla$totemBurst(EntityStatusS2CPacket packet, CallbackInfo ci) {
        if (!FeatureRegistry.enabled("totem_animation") || packet.getStatus() != 35) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;
        Entity entity = packet.getEntity(client.world);
        if (!(entity instanceof PlayerEntity player)) return;
        for (int i = 0; i < 36; i++) {
            double angle = (Math.PI * 2.0 * i) / 36.0;
            double radius = 0.65 + client.world.getRandom().nextDouble() * 0.25;
            double vx = Math.cos(angle) * 0.12;
            double vz = Math.sin(angle) * 0.12;
            double y = player.getY() + 0.6 + client.world.getRandom().nextDouble() * 1.2;
            client.world.addImportantParticleClient(ParticleTypes.TOTEM_OF_UNDYING, false,
                    player.getX() + Math.cos(angle) * radius, y,
                    player.getZ() + Math.sin(angle) * radius, vx, 0.08, vz);
        }
    }
}
