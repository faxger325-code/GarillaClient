package dev.gorilla.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class GorillaScreen extends Screen {
    private static final int PANEL_WIDTH = 660;
    private static final int PANEL_HEIGHT = 430;
    private static final String[] CATEGORIES = {"All", "Render", "Camera", "World", "HUD", "Combat"};
    private final String selectedCategory;
    private final List<Feature> visibleFeatures = new ArrayList<>();

    public GorillaScreen() {
        this("All");
    }

    private GorillaScreen(String category) {
        super(Text.literal("Gorilla Client"));
        selectedCategory = category;
        for (Feature feature : FeatureRegistry.all()) {
            if ("All".equals(category) || category.equals(feature.category())) {
                visibleFeatures.add(feature);
            }
        }
    }

    @Override
    protected void init() {
        clearChildren();
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;

        int categoryWidth = 96;
        int categoryGap = 7;
        for (int i = 0; i < CATEGORIES.length; i++) {
            String category = CATEGORIES[i];
            int x = left + 18 + i * (categoryWidth + categoryGap);
            addDrawableChild(ButtonWidget.builder(
                    Text.literal(category.equals(selectedCategory) ? "§d§l" + category : "§7" + category),
                    button -> MinecraftClient.getInstance().setScreen(new GorillaScreen(category)))
                    .dimensions(x, top + 48, categoryWidth, 22).build());
        }

        int columnWidth = 300;
        int rowHeight = 27;
        for (int i = 0; i < visibleFeatures.size(); i++) {
            Feature feature = visibleFeatures.get(i);
            int column = i / 10;
            int row = i % 10;
            int x = left + 18 + column * (columnWidth + 8);
            int y = top + 84 + row * rowHeight;
            addDrawableChild(ButtonWidget.builder(buttonText(feature), button -> {
                feature.toggle();
                ClientConfig.save();
                button.setMessage(buttonText(feature));
            }).dimensions(x, y, columnWidth, 22).build());
        }

        if ("Combat".equals(selectedCategory)) {
            addDrawableChild(ButtonWidget.builder(rangeButtonText(), button -> {
                CombatSettings.cycleRange();
                ClientConfig.save();
                button.setMessage(rangeButtonText());
            }).dimensions(left + 18, top + PANEL_HEIGHT - 62, 190, 22).build());
            addDrawableChild(ButtonWidget.builder(fovButtonText(), button -> {
                CombatSettings.cycleFov();
                ClientConfig.save();
                button.setMessage(fovButtonText());
            }).dimensions(left + 216, top + PANEL_HEIGHT - 62, 190, 22).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("＋  Add Waypoint"), button ->
                        WaypointManager.addCurrent(MinecraftClient.getInstance()))
                .dimensions(left + 18, top + PANEL_HEIGHT - 34, 142, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Close  [ESC]"), button -> close())
                .dimensions(left + PANEL_WIDTH - 116, top + PANEL_HEIGHT - 34, 98, 22).build());
    }

    private static Text buttonText(Feature feature) {
        return Text.literal((feature.isEnabled() ? "§a●  ON   " : "§7○  OFF  ") + "§f" + feature.name());
    }

    private static Text rangeButtonText() {
        return Text.literal("Target range: " + CombatSettings.rangeLabel() + " blocks");
    }

    private static Text fovButtonText() {
        return Text.literal("Target FOV: " + CombatSettings.fovLabel() + "°");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        context.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF00C0A12);
        context.fill(left, top, left + PANEL_WIDTH, top + 3, 0xFF9B5DE5);
        context.fill(left + 1, top + 1, left + PANEL_WIDTH - 1, top + 42, 0xFF171020);
        context.drawTextWithShadow(textRenderer, "GORILLA CLIENT", left + 18, top + 13, 0xFFF7F0FF);
        context.drawTextWithShadow(textRenderer, "1.21.11  •  Right Shift  •  " + selectedCategory,
                left + 18, top + 28, 0xFFBCA8D0);
        context.fill(left + 18, top + 76, left + PANEL_WIDTH - 18, top + 77, 0xFF38264B);
        if (visibleFeatures.isEmpty()) {
            context.drawTextWithShadow(textRenderer, "No modules in this category yet.",
                    left + 22, top + 102, 0xFFAAA0B5);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
