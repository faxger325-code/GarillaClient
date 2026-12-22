package dev.gorilla.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GorillaClient implements ClientModInitializer {
    public static final String MOD_ID = "gorilla_client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        FeatureRegistry.registerDefaults();
        LOGGER.info("Gorilla Client {} initialized; {} feature definitions registered.",
                "0.1.0", FeatureRegistry.all().size());
    }
}
