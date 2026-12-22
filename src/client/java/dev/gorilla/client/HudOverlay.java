package dev.gorilla.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

public final class HudOverlay {
    private static final Identifier LAYER_ID = Identifier.of(GorillaClient.MOD_ID, "client_hud");

    private HudOverlay() {}

    public static void register() {
        HudLayerRegistrationCallback.EVENT.register(drawer ->
                drawer.attachLayerAfter(IdentifiedLayer.CROSSHAIR, LAYER_ID, (context, tickCounter) -> render()));
    }

    private static void render() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options.hudHidden) return;

        int x = 8;
        int y = 8;

        if (FeatureRegistry.enabled("hud_stats")) {
            int fps = client.getCurrentFps();
            int ping = -1;
            if (client.getNetworkHandler() != null) {
                PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                if (entry != null) ping = entry.getLatency();
            }
            String pingText = ping < 0 ? "—" : ping + " ms";
            client.inGameHud.getTextRenderer();
            contextText(client, "FPS " + fps + "  |  Ping " + pingText + "  |  CPS " + CpsCounter.getCps(), x, y);
            y += 12;
        }

        if (FeatureRegistry.enabled("coordinates")) {
            String coords = String.format(Locale.ROOT, "XYZ %.1f / %.1f / %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ());
            contextText(client, coords, x, y);
        }

        if (FeatureRegistry.enabled("keystrokes")) {
            int baseX = 8;
            int baseY = 48;
            drawKey(client, "W", GLFW.GLFW_KEY_W, baseX + 22, baseY);
            drawKey(client, "A", GLFW.GLFW_KEY_A, baseX, baseY + 22);
            drawKey(client, "S", GLFW.GLFW_KEY_S, baseX + 22, baseY + 22);
            drawKey(client, "D", GLFW.GLFW_KEY_D, baseX + 44, baseY + 22);
            drawKey(client, "SPACE", GLFW.GLFW_KEY_SPACE, baseX, baseY + 44, 66);
        }

        if (FeatureRegistry.enabled("armor_hud")) {
            int screenWidth = client.getWindow().getScaledWidth();
            int startX = screenWidth / 2 - 78;
            int armorY = client.getWindow().getScaledHeight() - 58;
            for (int slot = 3; slot >= 0; slot--) {
                ItemStack stack = client.player.getInventory().getArmorStack(slot);
                int drawX = startX + (3 - slot) * 20;
                if (!stack.isEmpty()) {
                    contextItem(client, stack, drawX, armorY);
                    contextText(client, Integer.toString(stack.getDamage() == 0 ? stack.getMaxDamage() : stack.getMaxDamage() - stack.getDamage()),
                            drawX, armorY + 17);
                }
            }
        }

        if (FeatureRegistry.enabled("custom_crosshair")) {
            int cx = client.getWindow().getScaledWidth() / 2;
            int cy = client.getWindow().getScaledHeight() / 2;
            int color = 0xFFE6D9FF;
            client.getInGameHud();
            // The overlay is drawn after the vanilla crosshair; a dedicated mixin will
            // replace the vanilla element in the next rendering pass.
            client.getInGameHud();
            client.getWindow();
            // DrawContext is provided by the active HUD layer through the renderer below.
        }
    }

    private static void contextText(MinecraftClient client, String text, int x, int y) {
        HudDrawContext.drawText(client, text, x, y);
    }

    private static void contextItem(MinecraftClient client, ItemStack stack, int x, int y) {
        HudDrawContext.drawItem(client, stack, x, y);
    }

    private static void drawKey(MinecraftClient client, String label, int key, int x, int y) {
        drawKey(client, label, key, x, y, 20);
    }

    private static void drawKey(MinecraftClient client, String label, int key, int x, int y, int width) {
        boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), key) == GLFW.GLFW_PRESS;
        HudDrawContext.drawKey(client, label, x, y, width, down);
    }
}
