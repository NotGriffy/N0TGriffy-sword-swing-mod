package dev.notgriffy.swordswing.gui;

import dev.notgriffy.swordswing.SwingConfig;
import dev.notgriffy.swordswing.SwordSwingClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

final class SpeedSlider extends AbstractSliderButton {
    private static final int RANGE = SwingConfig.MAX_SPEED - SwingConfig.MIN_SPEED;

    SpeedSlider(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty(),
                (SwordSwingClient.config().speed - SwingConfig.MIN_SPEED) / (double) RANGE);
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        setMessage(Component.translatable("notgriffy_swing.speed", SwordSwingClient.config().speed));
    }

    @Override
    protected void applyValue() {
        SwordSwingClient.config().setSpeed(SwingConfig.MIN_SPEED + (int) Math.round(value * RANGE));
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        super.onRelease(mouseX, mouseY);
        SwordSwingClient.saveConfig();
    }

    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.drawCenteredString(Minecraft.getInstance().font, getMessage(), getX() + width / 2, getY(), Theme.TEXT);
        int trackY = getY() + height - 6;
        int knobX = getX() + (int) Math.round(value * (width - 6));
        g.fill(getX(), trackY, getX() + width, trackY + 3, Theme.BORDER);
        g.fill(getX(), trackY, knobX + 3, trackY + 3, Theme.PURPLE);
        g.fill(knobX, trackY - 3, knobX + 6, trackY + 6, isHoveredOrFocused() ? Theme.RED : Theme.TEXT);
    }
}
