package dev.gorilla.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public final class TimeWeatherController {
    private static ClientWorld activeWorld;
    private static long originalTime;
    private static long originalTimeOfDay;
    private static boolean originalRain;
    private static boolean applied;

    private TimeWeatherController() {}

    public static void tick(MinecraftClient client) {
        ClientWorld world = client.world;
        boolean enabled = FeatureRegistry.enabled("time_weather") && world != null;

        if (enabled && (!applied || activeWorld != world)) {
            if (applied && activeWorld != null) restore();
            activeWorld = world;
            originalTime = world.getLevelProperties().getTime();
            originalTimeOfDay = world.getLevelProperties().getTimeOfDay();
            originalRain = world.getLevelProperties().isRaining();
            applied = true;
        }

        if (enabled && activeWorld == world) {
            // Client-side visual override only. The server's world state is not changed.
            world.setTime(originalTime, 6000L, false);
            world.getLevelProperties().setRaining(false);
        } else if (applied) {
            restore();
        }
    }

    private static void restore() {
        if (activeWorld != null) {
            activeWorld.setTime(originalTime, originalTimeOfDay, true);
            activeWorld.getLevelProperties().setRaining(originalRain);
        }
        activeWorld = null;
        applied = false;
    }
}
