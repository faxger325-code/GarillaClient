package dev.gorilla.client;

import java.util.Locale;

public final class CombatSettings {
    private static double targetRange = 4.5;
    private static double targetFov = 90.0;

    private CombatSettings() {}

    public static double targetRange() { return targetRange; }
    public static double targetFov() { return targetFov; }

    public static void load(String rangeValue, String fovValue) {
        targetRange = parseClamped(rangeValue, 4.5, 2.0, 6.0);
        targetFov = parseClamped(fovValue, 90.0, 20.0, 180.0);
    }

    public static void cycleRange() {
        targetRange = targetRange >= 6.0 ? 2.0 : Math.min(6.0, targetRange + 0.5);
    }

    public static void cycleFov() {
        targetFov = targetFov >= 180.0 ? 20.0 : Math.min(180.0, targetFov + 20.0);
    }

    public static String rangeLabel() {
        return String.format(Locale.ROOT, "%.1f", targetRange);
    }

    public static String fovLabel() {
        return String.format(Locale.ROOT, "%.0f", targetFov);
    }

    private static double parseClamped(String value, double fallback, double min, double max) {
        if (value == null) return fallback;
        try {
            double parsed = Double.parseDouble(value);
            if (!Double.isFinite(parsed)) return fallback;
            return Math.max(min, Math.min(max, parsed));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
