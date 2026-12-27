package dev.notgriffy.swordswing.gui;

import dev.notgriffy.swordswing.SwingConfig;
import dev.notgriffy.swordswing.SwordSwingClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Vanilla-style options screen: standard background, buttons and slider. */
public final class ConfigScreen extends Screen {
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
        left = width / 2 - 155;
        top = height / 2 - 70;
        SwingConfig config = SwordSwingClient.config();

        addRenderableWidget(Button.builder(Component.translatable(config.enabled
                ? "notgriffy_swing.enabled" : "notgriffy_swing.disabled"), button -> {
            config.enabled = !config.enabled;
            SwordSwingClient.saveConfig();
            rebuildWidgets();
        }).bounds(left, top, 150, 20).build());
        addRenderableWidget(new SpeedSlider(left, top + 24, 150, 20));
        addRenderableWidget(Button.builder(Component.translatable("notgriffy_swing.preview"),
                button -> preview.restart()).bounds(left, top + 48, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("notgriffy_swing.reset"), button -> {
            config.reset();
            SwordSwingClient.saveConfig();
            rebuildWidgets();
        }).bounds(left, top + 72, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - 100, top + 122, 200, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        g.centeredText(font, title, width / 2, top - 24, 0xFFFFFFFF);
        int x = left + 160;
        g.fill(x, top, x + 150, top + 92, 0x99000000);
        g.outline(x, top, 150, 92, 0xFFA0A0A0);
        preview.draw(g, x + 1, top + 1, 148, 90);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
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
