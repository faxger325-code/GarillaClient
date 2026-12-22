package dev.gorilla.client.mixin;

import dev.gorilla.client.FeatureRegistry;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void gorilla$replaceVanillaCrosshair(CallbackInfo ci) {
        if (FeatureRegistry.enabled("custom_crosshair")) ci.cancel();
    }
}
