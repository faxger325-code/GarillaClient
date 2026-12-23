package dev.gorilla;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
public class Gorilla implements ClientModInitializer {
 private boolean down;
 @Override public void onInitializeClient() {
  ClientTickEvents.END_CLIENT_TICK.register(client -> {
   boolean pressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
   if (pressed && !down && client.screen == null) client.setScreen(new Menu());
   down = pressed;
  });
 }
}
