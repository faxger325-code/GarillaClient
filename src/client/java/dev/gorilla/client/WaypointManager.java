package dev.gorilla.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class WaypointManager {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("gorilla-waypoints.properties");
    private static final Properties DATA = new Properties();
    private static final List<Waypoint> WAYPOINTS = new ArrayList<>();
    private static boolean loaded;

    private record Waypoint(String name, String dimension, double x, double y, double z) {}

    private WaypointManager() {}

    public static void load() {
        if (loaded) return;
        loaded = true;
        if (Files.exists(FILE)) {
            try (InputStream input = Files.newInputStream(FILE)) {
                DATA.load(input);
            } catch (IOException exception) {
                GorillaClient.LOGGER.error("Could not read waypoint data", exception);
            }
        }
        int count = Integer.parseInt(DATA.getProperty("count", "0"));
        for (int i = 0; i < count; i++) {
            String prefix = "waypoint." + i + ".";
            try {
                WAYPOINTS.add(new Waypoint(
                        DATA.getProperty(prefix + "name", "Waypoint " + (i + 1)),
                        DATA.getProperty(prefix + "dimension", "minecraft:overworld"),
                        Double.parseDouble(DATA.getProperty(prefix + "x", "0")),
                        Double.parseDouble(DATA.getProperty(prefix + "y", "0")),
                        Double.parseDouble(DATA.getProperty(prefix + "z", "0"))
                ));
            } catch (NumberFormatException exception) {
                GorillaClient.LOGGER.warn("Skipping invalid waypoint {}", i);
            }
        }
    }

    public static void addCurrent(MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        load();
        int number = WAYPOINTS.size() + 1;
        WAYPOINTS.add(new Waypoint("Waypoint " + number,
                client.world.getRegistryKey().getValue().toString(),
                client.player.getX(), client.player.getY(), client.player.getZ()));
        save();
    }

    public static void render(MinecraftClient client) {
        if (!FeatureRegistry.enabled("waypoints") || client.player == null || client.world == null) return;
        load();
        int y = 8;
        String dimension = client.world.getRegistryKey().getValue().toString();
        for (Waypoint waypoint : WAYPOINTS) {
            if (!waypoint.dimension().equals(dimension)) continue;
            double distance = Math.sqrt(client.player.squaredDistanceTo(waypoint.x(), waypoint.y(), waypoint.z()));
            String line = waypoint.name() + "  " + MathHelper.floor(distance) + "m";
            HudDrawContext.drawRightText(client, line, y);
            y += 12;
        }
    }

    private static void save() {
        DATA.setProperty("count", Integer.toString(WAYPOINTS.size()));
        for (int i = 0; i < WAYPOINTS.size(); i++) {
            Waypoint waypoint = WAYPOINTS.get(i);
            String prefix = "waypoint." + i + ".";
            DATA.setProperty(prefix + "name", waypoint.name());
            DATA.setProperty(prefix + "dimension", waypoint.dimension());
            DATA.setProperty(prefix + "x", Double.toString(waypoint.x()));
            DATA.setProperty(prefix + "y", Double.toString(waypoint.y()));
            DATA.setProperty(prefix + "z", Double.toString(waypoint.z()));
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                DATA.store(output, "Gorilla Client waypoints");
            }
        } catch (IOException exception) {
            GorillaClient.LOGGER.error("Could not save waypoint data", exception);
        }
    }
}
