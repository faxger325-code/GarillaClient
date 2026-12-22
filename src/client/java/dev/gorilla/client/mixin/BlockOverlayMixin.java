package dev.gorilla.client.mixin;

import dev.gorilla.client.FeatureRegistry;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(WorldRenderer.class)
public abstract class BlockOverlayMixin {
    @ModifyVariable(method = "drawBlockOutline", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int gorilla$accentBlockOutline(int originalColor) {
        return FeatureRegistry.enabled("block_overlay") ? 0xD99569FF : originalColor;
    }
}
