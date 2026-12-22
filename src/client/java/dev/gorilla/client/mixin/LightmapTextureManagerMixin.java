package dev.gorilla.client.mixin;

import dev.gorilla.client.FeatureRegistry;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightmapTextureManager.class)
public abstract class LightmapTextureManagerMixin {
    @Inject(method = "getBrightness(Lnet/minecraft/world/dimension/DimensionType;I)F",
            at = @At("RETURN"), cancellable = true)
    private static void gorilla$forceFullBright(DimensionType dimensionType, int lightLevel,
                                                CallbackInfoReturnable<Float> cir) {
        if (FeatureRegistry.enabled("fullbright")) cir.setReturnValue(1.0F);
    }
}
