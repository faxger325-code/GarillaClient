package dev.gorilla.client;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class FeatureRegistry {
    private static final Map<String, Feature> FEATURES = new LinkedHashMap<>();
    private static boolean registered;

    private FeatureRegistry() {}

    public static void registerDefaults() {
        if (registered) return;
        add("custom_hands", "CustomHands", "Render");
        add("glow_hands", "GlowHands", "Render");
        add("chroma_hands", "Chroma Hands", "Render");
        add("zoom", "Zoom", "Camera");
        add("freelook", "Freelook", "Camera");
        add("fullbright", "FullBright", "World");
        add("custom_crosshair", "Custom Crosshair", "HUD");
        add("hud_stats", "FPS / Ping / CPS HUD", "HUD");
        add("keystrokes", "Keystrokes", "HUD");
        add("armor_hud", "Armor HUD", "HUD");
        add("coordinates", "Coordinates", "HUD");
        add("waypoints", "Waypoints", "World");
        add("hit_particles", "Hit Particles", "Combat");
        add("hit_color", "Hit Color", "Combat");
        add("target_selector", "Visible Target Selector", "Combat");
        add("low_fire", "Low Fire", "Render");
        add("target_hud", "Target HUD", "HUD");
        add("time_weather", "Time / Weather Changer", "World");
        add("block_overlay", "Block Overlay", "Render");
        add("totem_animation", "Totem Animation", "Render");
        registered = true;
    }

    private static void add(String id, String name, String category) {
        FEATURES.put(id, new Feature(id, name, category));
    }

    public static Feature get(String id) { return FEATURES.get(id); }
    public static boolean enabled(String id) {
        Feature feature = FEATURES.get(id);
        return feature != null && feature.isEnabled();
    }
    public static Collection<Feature> all() {
        return Collections.unmodifiableCollection(FEATURES.values());
    }
}
