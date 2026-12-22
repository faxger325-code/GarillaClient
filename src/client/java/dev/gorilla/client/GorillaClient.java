package dev.gorilla.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GorillaClient implements ClientModInitializer {
    public static final String MOD_ID = "gorilla_client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        FeatureRegistry.registerDefaults();
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.gorilla_client.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.gorilla_client"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new GorillaScreen());
                } else if (client.currentScreen instanceof GorillaScreen) {
                    client.setScreen(null);
                }
            }
        });

        LOGGER.info("Gorilla Client initialized; {} feature definitions registered.",
                FeatureRegistry.all().size());
    }
}
