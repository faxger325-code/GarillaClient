package dev.gorilla.client.mixin;

import dev.gorilla.client.FeatureRegistry;
import dev.gorilla.client.HudOverlay;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void gorilla$replaceVanillaCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (FeatureRegistry.enabled("custom_crosshair")) ci.cancel();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void gorilla$renderClientHud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        HudOverlay.render(context);
    }
}
