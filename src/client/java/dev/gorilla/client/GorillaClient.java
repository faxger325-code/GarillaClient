package dev.gorilla.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GorillaClient implements ClientModInitializer {
    public static final String MOD_ID = "gorilla_client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
    private static KeyBinding openMenuKey;
    private static KeyBinding zoomKey;
    private static KeyBinding freelookKey;
    private static boolean zoomApplied;
    private static int previousFov = 70;

    @Override
    public void onInitializeClient() {
        FeatureRegistry.registerDefaults();
        ClientConfig.load();
        WaypointManager.load();
        HudOverlay.register();
        HitEffects.register();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.gorilla_client.open_menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY
        ));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.gorilla_client.zoom", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C, CATEGORY
        ));
        freelookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.gorilla_client.freelook", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_ALT, CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            CpsCounter.tick(client);
            TimeWeatherController.tick(client);
            FreeLookController.tick(client, client.player != null && client.currentScreen == null
                    && FeatureRegistry.enabled("freelook") && freelookKey.isPressed());
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new GorillaScreen());
                } else if (client.currentScreen instanceof GorillaScreen) {
                    client.setScreen(null);
                }
            }

            boolean shouldZoom = client.player != null && client.currentScreen == null
                    && FeatureRegistry.enabled("zoom") && zoomKey.isPressed();
            if (shouldZoom && !zoomApplied) {
                previousFov = client.options.getFov().getValue();
                zoomApplied = true;
            }
            if (shouldZoom) {
                client.options.getFov().setValue(30);
            } else if (zoomApplied) {
                client.options.getFov().setValue(previousFov);
                zoomApplied = false;
            }
        });

        LOGGER.info("Gorilla Client initialized; {} feature definitions registered.",
                FeatureRegistry.all().size());
    }
}
