package dev.gorilla.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ClientConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("gorilla-client.properties");
    private static final Properties VALUES = new Properties();

    private ClientConfig() {}

    public static void load() {
        if (Files.exists(FILE)) {
            try (InputStream input = Files.newInputStream(FILE)) {
                VALUES.load(input);
            } catch (IOException exception) {
                GorillaClient.LOGGER.error("Could not read Gorilla Client config", exception);
            }
        }
        for (Feature feature : FeatureRegistry.all()) {
            feature.setEnabled(Boolean.parseBoolean(VALUES.getProperty("module." + feature.id(), "false")));
        }
        CombatSettings.load(VALUES.getProperty("combat.target_range"),
                VALUES.getProperty("combat.target_fov"));
    }

    public static void save() {
        for (Feature feature : FeatureRegistry.all()) {
            VALUES.setProperty("module." + feature.id(), Boolean.toString(feature.isEnabled()));
        }
        VALUES.setProperty("combat.target_range", CombatSettings.rangeLabel());
        VALUES.setProperty("combat.target_fov", CombatSettings.fovLabel());
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                VALUES.store(output, "Gorilla Client configuration");
            }
        } catch (IOException exception) {
            GorillaClient.LOGGER.error("Could not save Gorilla Client config", exception);
        }
    }
}
