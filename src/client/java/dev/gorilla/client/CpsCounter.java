package dev.gorilla.client;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CpsCounter {
    private static final Deque<Long> CLICKS = new ArrayDeque<>();
    private static boolean wasDown;

    private CpsCounter() {}

    public static void tick(MinecraftClient client) {
        if (client.getWindow() == null) return;
        boolean down = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (down && !wasDown) CLICKS.addLast(now);
        wasDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000L) CLICKS.removeFirst();
    }

    public static int getCps() {
        long cutoff = System.currentTimeMillis() - 1000L;
        while (!CLICKS.isEmpty() && CLICKS.peekFirst() < cutoff) CLICKS.removeFirst();
        return CLICKS.size();
    }
}
