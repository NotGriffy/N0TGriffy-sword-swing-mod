package dev.notgriffy.swordswing.mixin;

import dev.notgriffy.swordswing.SwordSwingClient;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    /**
     * Replaces only the swing progress argument (third float) of first-person
     * hand rendering. Attack cooldown, damage and packets are not involved.
     */
    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), ordinal = 2, argsOnly = true)
    private float notgriffy$swingProgress(float swingProgress,
            AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand,
            float unused, ItemStack stack, float equipProgress, PoseStack poseStack,
            MultiBufferSource buffers, int light) {
        return SwordSwingClient.visualProgress(hand, stack, swingProgress, partialTick);
    }
}
