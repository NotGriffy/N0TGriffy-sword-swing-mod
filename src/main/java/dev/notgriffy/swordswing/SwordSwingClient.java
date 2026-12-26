package dev.notgriffy.swordswing;

import com.mojang.blaze3d.platform.InputConstants;
import dev.notgriffy.swordswing.gui.ConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Path;

public final class SwordSwingClient implements ClientModInitializer {
    private static final Path CONFIG_FILE =
            FabricLoader.getInstance().getConfigDir().resolve("notgriffy_swing.json");

    private static final SwingClock MAIN_HAND = new SwingClock();
    private static final SwingClock OFF_HAND = new SwingClock();
    private static SwingConfig config = new SwingConfig();

    @Override
    public void onInitializeClient() {
        config = SwingConfig.load(CONFIG_FILE);

        KeyMapping openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.notgriffy_swing.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.notgriffy_swing"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new ConfigScreen(null));
                }
            }
            tick(client);
        });
    }

    private static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) {
            MAIN_HAND.stop();
            OFF_HAND.stop();
            return;
        }
        if (client.isPaused()) {
            return;
        }
        int duration = swingDuration(player);
        MAIN_HAND.advance(1.0F, duration, config.speed);
        OFF_HAND.advance(1.0F, duration, config.speed);
        // swingTime is 0 on the first tick of a new swing.
        if (player.swinging && player.swingTime == 0) {
            (player.swingingArm == InteractionHand.OFF_HAND ? OFF_HAND : MAIN_HAND).trigger();
        }
    }

    /** Mirrors vanilla's haste and mining fatigue adjustment. */
    private static int swingDuration(LocalPlayer player) {
        if (MobEffectUtil.hasDigSpeed(player)) {
            return 6 - (1 + MobEffectUtil.getDigSpeedAmplification(player));
        }
        MobEffectInstance fatigue = player.getEffect(MobEffects.DIG_SLOWDOWN);
        return fatigue == null ? 6 : 6 + (1 + fatigue.getAmplifier()) * 2;
    }

    /** Vanilla swords, modded SwordItem subclasses, and anything tagged as a sword. */
    public static boolean isSword(ItemStack stack) {
        return stack.getItem() instanceof SwordItem || stack.is(ItemTags.SWORDS);
    }

    /** The swing progress to draw for this hand. */
    public static float visualProgress(InteractionHand hand, ItemStack stack, float vanilla, float partialTick) {
        // At 100% vanilla is passed through untouched.
        if (!config.enabled || config.speed == SwingConfig.DEFAULT_SPEED || !isSword(stack)) {
            return vanilla;
        }
        return (hand == InteractionHand.OFF_HAND ? OFF_HAND : MAIN_HAND).progress(partialTick);
    }

    public static SwingConfig config() {
        return config;
    }

    public static void saveConfig() {
        config.save(CONFIG_FILE);
    }
}
