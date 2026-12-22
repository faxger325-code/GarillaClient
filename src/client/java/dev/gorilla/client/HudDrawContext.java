package dev.gorilla.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

public final class HudDrawContext {
    private static DrawContext current;
    private HudDrawContext() {}

    static void begin(DrawContext context) { current = context; }
    static void end() { current = null; }

    public static void drawText(MinecraftClient client, String text, int x, int y) {
        if (current != null) current.drawTextWithShadow(client.textRenderer, text, x, y, 0xFFF2ECFF);
    }

    public static void drawRightText(MinecraftClient client, String text, int y) {
        if (current == null) return;
        int x = client.getWindow().getScaledWidth() - client.textRenderer.getWidth(text) - 8;
        current.drawTextWithShadow(client.textRenderer, text, x, y, 0xFFDCCBFF);
    }

    public static void drawItem(MinecraftClient client, ItemStack stack, int x, int y) {
        if (current != null) current.drawItem(stack, x, y);
    }

    public static void drawKey(MinecraftClient client, String label, int x, int y, int width, boolean down) {
        if (current == null) return;
        int bg = down ? 0xFF7651B8 : 0xB8201D2B;
        current.fill(x, y, x + width, y + 20, bg);
        drawBorder(x, y, width, 20, 0xFFB99BEE);
        int textWidth = client.textRenderer.getWidth(label);
        current.drawTextWithShadow(client.textRenderer, label, x + (width - textWidth) / 2, y + 6, 0xFFFFFFFF);
    }

    public static void drawTarget(MinecraftClient client, LivingEntity target) {
        if (current == null) return;
        int width = 142;
        int x = (client.getWindow().getScaledWidth() - width) / 2;
        int y = 12;
        current.fill(x, y, x + width, y + 34, 0xD91B1726);
        drawBorder(x, y, width, 34, 0xFF9569FF);
        current.drawTextWithShadow(client.textRenderer, target.getDisplayName(), x + 7, y + 5, 0xFFFFFFFF);
        float max = Math.max(1.0F, target.getMaxHealth());
        float ratio = Math.max(0.0F, Math.min(1.0F, target.getHealth() / max));
        current.fill(x + 7, y + 21, x + width - 7, y + 27, 0xFF493F55);
        int healthColor = FeatureRegistry.enabled("hit_color") && target.hurtTime > 0
                ? 0xFFFF4E6A : 0xFF9B70E8;
        current.fill(x + 7, y + 21, x + 7 + Math.round((width - 14) * ratio), y + 27, healthColor);
        current.drawTextWithShadow(client.textRenderer,
                String.format(java.util.Locale.ROOT, "%.1f / %.1f", target.getHealth(), max),
                x + 7, y + 27, 0xFFE2D8F2);
    }

    public static void drawCrosshair(MinecraftClient client) {
        if (current == null) return;
        int cx = client.getWindow().getScaledWidth() / 2;
        int cy = client.getWindow().getScaledHeight() / 2;
        int color = 0xFFE6D9FF;
        current.fill(cx - 6, cy, cx - 2, cy + 1, color);
        current.fill(cx + 2, cy, cx + 6, cy + 1, color);
        current.fill(cx, cy - 6, cx + 1, cy - 2, color);
        current.fill(cx, cy + 2, cx + 1, cy + 6, color);
    }

    private static void drawBorder(int x, int y, int width, int height, int color) {
        if (current == null || width <= 0 || height <= 0) return;
        current.fill(x, y, x + width, y + 1, color);
        current.fill(x, y + height - 1, x + width, y + height, color);
        current.fill(x, y + 1, x + 1, y + height - 1, color);
        current.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }
}
