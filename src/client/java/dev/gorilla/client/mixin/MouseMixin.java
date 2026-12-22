package dev.gorilla.client.mixin;

import dev.gorilla.client.FreeLookController;
import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Mouse.class)
public abstract class MouseMixin {
    @Redirect(method = "updateMouse", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;changeLookDirection(DD)V"))
    private void gorilla$separateCameraLook(Entity entity, double deltaX, double deltaY) {
        if (FreeLookController.isActive() && entity instanceof ClientPlayerEntity) {
            FreeLookController.rotate(deltaX, deltaY);
        } else {
            entity.changeLookDirection(deltaX, deltaY);
        }
    }
}
