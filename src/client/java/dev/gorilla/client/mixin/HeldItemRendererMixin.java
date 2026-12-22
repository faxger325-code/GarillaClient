package dev.gorilla.client.mixin;

import dev.gorilla.client.FeatureRegistry;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void gorilla$customHandTransform(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                             Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                             MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                             int light, CallbackInfo ci) {
        if (!FeatureRegistry.enabled("custom_hands")) return;
        matrices.push();
        matrices.translate(0.0F, 0.025F, 0.0F);
        matrices.scale(1.04F, 1.04F, 1.04F);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("TAIL"))
    private void gorilla$restoreHandTransform(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                              Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                              MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                              int light, CallbackInfo ci) {
        if (FeatureRegistry.enabled("custom_hands")) matrices.pop();
    }

    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int gorilla$brightHands(int originalLight) {
        return FeatureRegistry.enabled("glow_hands") ? 0x00F000F0 : originalLight;
    }
}
