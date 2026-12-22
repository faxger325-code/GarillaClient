package dev.gorilla.client.mixin;

import dev.gorilla.client.FeatureRegistry;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public abstract class InGameOverlayRendererMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void gorilla$lowerFireOverlay(MatrixStack matrices,
                                                  VertexConsumerProvider vertexConsumers,
                                                  CallbackInfo ci) {
        if (FeatureRegistry.enabled("low_fire")) {
            matrices.translate(0.0D, -0.32D, 0.0D);
        }
    }
}
