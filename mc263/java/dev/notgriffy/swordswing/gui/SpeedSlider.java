package dev.notgriffy.swordswing.gui;

import dev.notgriffy.swordswing.SwingConfig;
import dev.notgriffy.swordswing.SwordSwingClient;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Uses the vanilla slider look. */
final class SpeedSlider extends AbstractSliderButton {
    private static final int RANGE = SwingConfig.MAX_SPEED - SwingConfig.MIN_SPEED;

    SpeedSlider(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty(),
                (SwordSwingClient.config().speed - SwingConfig.MIN_SPEED) / (double) RANGE);
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        setMessage(SwordSwingClient.isUpDownMode()
                ? Component.translatable("notgriffy_swing.updown")
                : Component.translatable("notgriffy_swing.speed", SwordSwingClient.config().speed));
    }

    @Override
    protected void applyValue() {
        SwordSwingClient.config().setSpeed(SwingConfig.MIN_SPEED + (int) Math.round(value * RANGE));
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        super.onRelease(event);
        SwordSwingClient.saveConfig();
    }
}
