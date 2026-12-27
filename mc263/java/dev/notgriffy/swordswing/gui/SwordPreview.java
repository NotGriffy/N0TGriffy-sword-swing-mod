package dev.notgriffy.swordswing.gui;

import dev.notgriffy.swordswing.SwingClock;
import dev.notgriffy.swordswing.SwingConfig;
import dev.notgriffy.swordswing.SwordSwingClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Flat item-icon preview that follows the same timer as the game. */
final class SwordPreview {
    private static final float PAUSE_TICKS = 8.0F;

    private final SwingClock clock = new SwingClock();
    private long lastFrame = System.nanoTime();
    private float idleTicks = PAUSE_TICKS;

    void restart() {
        clock.stop();
        clock.trigger();
    }

    void draw(GuiGraphicsExtractor g, int x, int y, int width, int height) {
        advance();
        Minecraft client = Minecraft.getInstance();
        // Item data is only available once a world is loaded.
        if (client.level == null) {
            g.centeredText(client.font, Component.translatable("notgriffy_swing.no_world"),
                    x + width / 2, y + height / 2 - 4, 0xFFAAAAAA);
            return;
        }

        SwingConfig config = SwordSwingClient.config();
        float p = clock.progress(0.0F);
        float root = Mth.sqrt(p);
        float dx = 0.0F;
        float dy;
        float angle = 0.0F;
        if (config.enabled && SwordSwingClient.isUpDownMode()) {
            dy = -22.0F * Mth.sin(p * Mth.TWO_PI);
        } else {
            dx = -28.0F * Mth.sin(root * Mth.PI);
            dy = -12.0F * Mth.sin(root * Mth.TWO_PI);
            angle = -100.0F * Mth.sin(root * Mth.PI);
        }

        g.enableScissor(x, y, x + width, y + height);
        g.pose().pushMatrix();
        g.pose().translate(x + width * 0.6F + dx, y + height * 0.55F + dy);
        g.pose().rotate((float) Math.toRadians(angle));
        g.pose().scale(4.0F, 4.0F);
        g.fakeItem(new ItemStack(Items.DIAMOND_SWORD), -8, -8);
        g.pose().popMatrix();
        g.disableScissor();
    }

    private void advance() {
        long now = System.nanoTime();
        float ticks = Math.min((now - lastFrame) / 50_000_000.0F, 2.0F);
        lastFrame = now;

        boolean enabled = SwordSwingClient.config().enabled;
        clock.advance(ticks, 6, enabled ? SwordSwingClient.clockSpeed() : SwingConfig.DEFAULT_SPEED);
        if (clock.isRunning()) {
            idleTicks = 0.0F;
        } else if ((idleTicks += ticks) >= PAUSE_TICKS) {
            clock.trigger();
        }
    }
}
