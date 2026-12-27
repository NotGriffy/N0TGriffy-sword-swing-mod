package dev.notgriffy.swordswing.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.notgriffy.swordswing.SwordSwingClient;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Visual only: replaces the first-person sword swing. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class HandRendererMixin {
    /** Zeroes vanilla's swing (third float) so that its transforms do nothing. */
    @ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), ordinal = 2, argsOnly = true)
    private float notgriffy$hideVanillaSwing(float attack,
            PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handState,
            float partialTick, float xRot, InteractionHand hand, float unused, ItemStack stack,
            float equipProgress, PoseStack poseStack, SubmitNodeCollector collector, int light) {
        return SwordSwingClient.overrides(stack) ? 0.0F : attack;
    }

    /** Applies the mod's swing just before the item is drawn. */
    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void notgriffy$applySwing(PlayerRenderState playerState,
            FirstPersonHandsAndItemsRenderState handState, float partialTick, float xRot,
            InteractionHand hand, float attack, ItemStack stack, float equipProgress,
            PoseStack poseStack, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        if (!SwordSwingClient.overrides(stack)) {
            return;
        }
        float progress = SwordSwingClient.progress(hand, partialTick);
        if (progress <= 0.0F) {
            return;
        }
        if (SwordSwingClient.isUpDownMode()) {
            poseStack.translate(0.0F, 0.25F * Mth.sin(progress * Mth.TWO_PI), 0.0F);
            return;
        }

        HumanoidArm mainArm = playerState.avatarRenderState.mainArm;
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? mainArm : mainArm.getOpposite();
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        float root = Mth.sqrt(progress);

        // Same motion as vanilla's swingArm and applyItemArmAttackTransform.
        poseStack.translate(
                side * -0.4F * Mth.sin(root * Mth.PI),
                0.2F * Mth.sin(root * Mth.TWO_PI),
                -0.2F * Mth.sin(progress * Mth.PI));
        float yaw = Mth.sin(progress * progress * Mth.PI);
        float roll = Mth.sin(root * Mth.PI);
        poseStack.rotateDegrees(Axis.YP, side * (45.0F - 20.0F * yaw));
        poseStack.rotateDegrees(Axis.ZP, side * -20.0F * roll);
        poseStack.rotateDegrees(Axis.XP, -80.0F * roll);
        poseStack.rotateDegrees(Axis.YP, side * -45.0F);
    }
}
