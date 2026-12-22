package dev.gorilla.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

public final class HudOverlay {
    private static final Identifier LAYER_ID = Identifier.of(GorillaClient.MOD_ID, "client_hud");

    private HudOverlay() {}

    public static void register() {
        HudLayerRegistrationCallback.EVENT.register(drawer ->
                drawer.attachLayerAfter(IdentifiedLayer.CROSSHAIR, LAYER_ID, (context, tickCounter) -> {
                    HudDrawContext.begin(context);
                    try {
                        render();
                    } finally {
                        HudDrawContext.end();
                    }
                }));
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
            HudDrawContext.drawText(client, "FPS " + fps + "  |  Ping " + pingText + "  |  CPS " + CpsCounter.getCps(), x, y);
            y += 12;
        }

        if (FeatureRegistry.enabled("coordinates")) {
            String coords = String.format(Locale.ROOT, "XYZ %.1f / %.1f / %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ());
            HudDrawContext.drawText(client, coords, x, y);
        }

        if (FeatureRegistry.enabled("keystrokes")) {
            int bx = 8, by = 48;
            drawKey(client, "W", GLFW.GLFW_KEY_W, bx + 22, by);
            drawKey(client, "A", GLFW.GLFW_KEY_A, bx, by + 22);
            drawKey(client, "S", GLFW.GLFW_KEY_S, bx + 22, by + 22);
            drawKey(client, "D", GLFW.GLFW_KEY_D, bx + 44, by + 22);
            drawKey(client, "SPACE", GLFW.GLFW_KEY_SPACE, bx, by + 44, 66);
        }

        if (FeatureRegistry.enabled("armor_hud")) {
            int startX = client.getWindow().getScaledWidth() / 2 - 78;
            int armorY = client.getWindow().getScaledHeight() - 58;
            for (int slot = 3; slot >= 0; slot--) {
                ItemStack stack = client.player.getInventory().getArmorStack(slot);
                int drawX = startX + (3 - slot) * 20;
                if (!stack.isEmpty()) {
                    HudDrawContext.drawItem(client, stack, drawX, armorY);
                    HudDrawContext.drawText(client,
                            Integer.toString(stack.getMaxDamage() - stack.getDamage()), drawX, armorY + 17);
                }
            }
        }

        if (FeatureRegistry.enabled("custom_crosshair")) HudDrawContext.drawCrosshair(client);

        if (FeatureRegistry.enabled("target_hud")
                && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target) {
            HudDrawContext.drawTarget(client, target);
        }
        WaypointManager.render(client);
    }

    private static void drawKey(MinecraftClient client, String label, int key, int x, int y) {
        drawKey(client, label, key, x, y, 20);
    }

    private static void drawKey(MinecraftClient client, String label, int key, int x, int y, int width) {
        boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), key) == GLFW.GLFW_PRESS;
        HudDrawContext.drawKey(client, label, x, y, width, down);
    }
}
