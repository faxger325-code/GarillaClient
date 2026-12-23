package dev.gorilla;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.Button;
public class Menu extends Screen {
 public Menu() { super(Component.literal("Gorilla Client")); }
 @Override protected void init() {
  addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose()).bounds(width/2-60,height/2+55,120,20).build());
 }
 @Override public void render(GuiGraphics g, int mx, int my, float delta) {
  g.fill(0,0,width,height,0xCC10101B);
  int x=width/2-145, y=height/2-85;
  g.fill(x,y,x+290,y+175,0xFF211B30);
  g.fill(x,y,x+290,y+3,0xFFA875FF);
  g.drawCenteredString(font,"GORILLA CLIENT",width/2,y+20,0xFFE7D8FF);
  g.drawCenteredString(font,"Minecraft 1.21.11 | Fabric",width/2,y+42,0xFFBDA5DF);
  super.render(g,mx,my,delta);
 }
}
