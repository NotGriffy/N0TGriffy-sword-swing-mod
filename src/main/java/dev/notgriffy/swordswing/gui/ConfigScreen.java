package dev.notgriffy.swordswing.gui;

import dev.notgriffy.swordswing.SwingConfig;
import dev.notgriffy.swordswing.SwordSwingClient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ConfigScreen extends Screen {
    private static final int WIDTH = 300;
    private static final int HEIGHT = 180;

    private final Screen parent;
    private final SwordPreview preview = new SwordPreview();
    private int left;
    private int top;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("notgriffy_swing.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        int x = left + 12;
        SwingConfig config = SwordSwingClient.config();

        addRenderableWidget(new ThemedButton(x, top + 34, 130, 20, toggleLabel(), Theme.PURPLE, () -> {
            config.enabled = !config.enabled;
            SwordSwingClient.saveConfig();
            rebuildWidgets();
        }));
        addRenderableWidget(new SpeedSlider(x, top + 62, 130, 22));
        addRenderableWidget(new ThemedButton(x, top + 94, 130, 20,
                Component.translatable("notgriffy_swing.preview"), Theme.PURPLE, preview::restart));
        addRenderableWidget(new ThemedButton(x, top + 120, 130, 20,
                Component.translatable("notgriffy_swing.reset"), Theme.RED, () -> {
            config.reset();
            SwordSwingClient.saveConfig();
            rebuildWidgets();
        }));
        addRenderableWidget(new ThemedButton(x, top + 146, 130, 20,
                Component.translatable("notgriffy_swing.close"), Theme.RED, this::onClose));
    }

    private static Component toggleLabel() {
        return Component.translatable(SwordSwingClient.config().enabled
                ? "notgriffy_swing.enabled" : "notgriffy_swing.disabled");
    }

    /** Called by super.render before the widgets are drawn. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, Theme.BACKDROP);
        g.fill(left - 1, top - 1, left + WIDTH + 1, top + HEIGHT + 1, Theme.BORDER);
        g.fill(left, top, left + WIDTH, top + HEIGHT, Theme.PANEL);
        g.fillGradient(left, top, left + WIDTH, top + 2, Theme.PURPLE, Theme.RED);
        g.drawString(font, title, left + 12, top + 14, Theme.TEXT, false);

        int px = left + 154;
        int py = top + 34;
        g.fill(px, py, px + 134, py + 132, Theme.INSET);
        g.drawString(font, Component.translatable("notgriffy_swing.live"), px + 6, py + 6, Theme.MUTED, false);
        preview.render(g, px, py + 18, 134, 114);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        SwordSwingClient.saveConfig();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
