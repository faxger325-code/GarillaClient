package dev.gorilla.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

public final class FreeLookController {
    private static boolean active;
    private static float yaw;
    private static float pitch;

    private FreeLookController() {}

    public static void tick(MinecraftClient client, boolean requested) {
        if (requested && !active && client.player != null) {
            yaw = client.player.getYaw();
            pitch = client.player.getPitch();
            active = true;
        } else if (!requested) {
            active = false;
        }
    }

    public static boolean isActive() { return active; }
    public static float yaw() { return yaw; }
    public static float pitch() { return pitch; }

    public static void rotate(double deltaX, double deltaY) {
        yaw += (float) (deltaX * 0.15);
        pitch = MathHelper.clamp(pitch + (float) (deltaY * 0.15), -90.0F, 90.0F);
    }
}
