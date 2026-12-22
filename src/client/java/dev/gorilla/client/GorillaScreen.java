package dev.gorilla.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class GorillaScreen extends Screen {
    private static final int PANEL_WIDTH = 430;
    private static final int PANEL_HEIGHT = 350;
    private final List<Feature> visibleFeatures = new ArrayList<>();

    public GorillaScreen() {
        super(Text.literal("Gorilla Client"));
        visibleFeatures.addAll(FeatureRegistry.all());
    }

    @Override
    protected void init() {
        clearChildren();
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        int columnWidth = 196;
        int rowHeight = 25;

        for (int i = 0; i < visibleFeatures.size(); i++) {
            Feature feature = visibleFeatures.get(i);
            int column = i / 10;
            int row = i % 10;
            int x = left + 18 + column * (columnWidth + 8);
            int y = top + 52 + row * rowHeight;
            addDrawableChild(ButtonWidget.builder(buttonText(feature), button -> {
                feature.toggle();
                ClientConfig.save();
                button.setMessage(buttonText(feature));
            }).dimensions(x, y, columnWidth, 20).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Add Waypoint"), button ->
                        WaypointManager.addCurrent(net.minecraft.client.MinecraftClient.getInstance()))
                .dimensions(left + 18, top + PANEL_HEIGHT - 30, 120, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), button -> close())
                .dimensions(left + PANEL_WIDTH - 92, top + PANEL_HEIGHT - 30, 74, 20)
                .build());
    }

    private static Text buttonText(Feature feature) {
        return Text.literal((feature.isEnabled() ? "§aON  " : "§7OFF ") + "§f" + feature.name());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        context.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF0141420);
        context.fill(left, top, left + PANEL_WIDTH, top + 3, 0xFF9569FF);
        context.drawTextWithShadow(textRenderer, "GORILLA CLIENT", left + 18, top + 15, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Minecraft 1.21.4  •  Right Shift", left + 18, top + 31, 0xFFAAA4B8);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
