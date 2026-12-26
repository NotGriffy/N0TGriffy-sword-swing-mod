package dev.notgriffy.swordswing.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.notgriffy.swordswing.SwingClock;
import dev.notgriffy.swordswing.SwingConfig;
import dev.notgriffy.swordswing.SwordSwingClient;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Draws a 3D sword with the same swing transforms vanilla 1.21.1 applies in first
 * person, driven by the same SwingClock as the game. The GUI camera is
 * orthographic, so perspective differs slightly from the real view.
 */
final class SwordPreview {
    private static final float PAUSE_TICKS = 8.0F;

    private final SwingClock clock = new SwingClock();
    private final ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
    private long lastFrame = Util.getMillis();
    private float idleTicks = PAUSE_TICKS;

    void restart() {
        clock.stop();
        clock.trigger();
    }

    void render(GuiGraphics g, int x, int y, int width, int height) {
        advance();

        g.enableScissor(x, y, x + width, y + height);
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x + width * 0.55F, y + height * 0.55F, 150.0F);
        float scale = Math.min(width, height) * 0.8F;
        pose.scale(scale, -scale, scale);
        applySwing(pose, clock.progress(0.0F));

        Minecraft client = Minecraft.getInstance();
        client.getItemRenderer().renderStatic(sword, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, g.bufferSource(), client.level, 0);
        g.flush();
        pose.popPose();
        g.disableScissor();
    }

    private void advance() {
        long now = Util.getMillis();
        float ticks = Math.min(now - lastFrame, 100L) / 50.0F;
        lastFrame = now;

        SwingConfig config = SwordSwingClient.config();
        clock.advance(ticks, 6, config.enabled ? config.speed : SwingConfig.DEFAULT_SPEED);
        if (clock.isRunning()) {
            idleTicks = 0.0F;
        } else if ((idleTicks += ticks) >= PAUSE_TICKS) {
            clock.trigger();
        }
    }

    /** Right-hand swing from ItemInHandRenderer, without the fixed arm offset. */
    private static void applySwing(PoseStack pose, float progress) {
        float root = Mth.sqrt(progress);
        pose.translate(
                -0.4F * Mth.sin(root * Mth.PI),
                0.2F * Mth.sin(root * Mth.TWO_PI),
                -0.2F * Mth.sin(progress * Mth.PI));
        float yaw = Mth.sin(progress * progress * Mth.PI);
        float roll = Mth.sin(root * Mth.PI);
        pose.mulPose(Axis.YP.rotationDegrees(45.0F - 20.0F * yaw));
        pose.mulPose(Axis.ZP.rotationDegrees(-20.0F * roll));
        pose.mulPose(Axis.XP.rotationDegrees(-80.0F * roll));
        pose.mulPose(Axis.YP.rotationDegrees(-45.0F));
    }
}
