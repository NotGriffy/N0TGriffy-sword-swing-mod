package dev.notgriffy.swordswing.gui;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

final class ThemedButton extends AbstractButton {
    private final int accent;
    private final Runnable action;
    private float hover;
    private long lastFrame = Util.getMillis();

    ThemedButton(int x, int y, int width, int height, Component label, int accent, Runnable action) {
        super(x, y, width, height, label);
        this.accent = accent;
        this.action = action;
    }

    @Override
    public void onPress() {
        action.run();
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long now = Util.getMillis();
        float change = (now - lastFrame) / 120.0F;
        lastFrame = now;
        hover = isHoveredOrFocused() ? Math.min(1.0F, hover + change) : Math.max(0.0F, hover - change);

        g.fill(getX(), getY(), getX() + width, getY() + height, Theme.mix(Theme.BORDER, accent, hover));
        g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1,
                Theme.mix(Theme.BUTTON, accent, hover * 0.22F));
        g.fill(getX() + 1, getY() + 1, getX() + 3, getY() + height - 1, accent);
        g.drawCenteredString(Minecraft.getInstance().font, getMessage(),
                getX() + width / 2, getY() + (height - 8) / 2, Theme.TEXT);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
