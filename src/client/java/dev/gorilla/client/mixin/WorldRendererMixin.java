package dev.gorilla.client.mixin;

import dev.gorilla.client.FeatureRegistry;
import net.minecraft.client.render.Fog;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
    @ModifyVariable(method = "renderMain", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Fog gorilla$removeWorldFog(Fog original) {
        if (!FeatureRegistry.enabled("no_fog")) return original;
        return new Fog(0.0F, 1_000_000.0F, original.shape(),
                original.red(), original.green(), original.blue(), original.alpha());
    }
}
