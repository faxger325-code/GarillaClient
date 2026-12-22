package dev.gorilla.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public final class HudDrawContext {
    private static DrawContext current;
    private HudDrawContext() {}

    static void begin(DrawContext context) { current = context; }
    static void end() { current = null; }

    public static void drawText(MinecraftClient client, String text, int x, int y) {
        if (current != null) current.drawTextWithShadow(client.textRenderer, text, x, y, 0xFFF2ECFF);
    }

    public static void drawItem(MinecraftClient client, ItemStack stack, int x, int y) {
        if (current != null) current.drawItem(stack, x, y);
    }

    public static void drawKey(MinecraftClient client, String label, int x, int y, int width, boolean down) {
        if (current == null) return;
        int bg = down ? 0xFF7651B8 : 0xB8201D2B;
        current.fill(x, y, x + width, y + 20, bg);
        current.drawBorder(x, y, width, 20, 0xFFB99BEE);
        int textWidth = client.textRenderer.getWidth(label);
        current.drawTextWithShadow(client.textRenderer, label, x + (width - textWidth) / 2, y + 6, 0xFFFFFFFF);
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
}
