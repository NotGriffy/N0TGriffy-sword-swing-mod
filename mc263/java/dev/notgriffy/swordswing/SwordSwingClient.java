package dev.notgriffy.swordswing;

import com.mojang.blaze3d.platform.InputConstants;
import dev.notgriffy.swordswing.gui.ConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Path;

public final class SwordSwingClient implements ClientModInitializer {
    private static final Path CONFIG_FILE =
            FabricLoader.getInstance().getConfigDir().resolve("notgriffy_swing.json");

    private static final SwingClock MAIN_HAND = new SwingClock();
    private static final SwingClock OFF_HAND = new SwingClock();
    private static SwingConfig config = new SwingConfig();

    private static boolean wasSwinging;
    private static float lastSwing;

    @Override
    public void onInitializeClient() {
        config = SwingConfig.load(CONFIG_FILE);

        KeyMapping openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.notgriffy_swing.open",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RSHIFT,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("notgriffy_swing", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen(new ConfigScreen(null));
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
            wasSwinging = false;
            return;
        }
        if (client.isPaused()) {
            return;
        }
        int duration = swingDuration(player);
        MAIN_HAND.advance(1.0F, duration, clockSpeed());
        OFF_HAND.advance(1.0F, duration, clockSpeed());

        var swing = player.getCurrentSwing();
        float progress = player.getSwingAnimation(1.0F);
        // A new swing either appears from nothing or makes the progress jump back.
        if (swing != null && (!wasSwinging || progress < lastSwing)) {
            (swing.hand() == InteractionHand.OFF_HAND ? OFF_HAND : MAIN_HAND).trigger();
        }
        wasSwinging = swing != null;
        lastSwing = progress;
    }

    private static int swingDuration(LocalPlayer player) {
        if (MobEffectUtil.hasDigSpeed(player)) {
            return 6 - (1 + MobEffectUtil.getDigSpeedAmplification(player));
        }
        MobEffectInstance fatigue = player.getEffect(MobEffects.MINING_FATIGUE);
        return fatigue == null ? 6 : 6 + (1 + fatigue.getAmplifier()) * 2;
    }

    /** At the maximum setting the swing is replaced by an up-down bob. */
    public static boolean isUpDownMode() {
        return config.speed >= SwingConfig.MAX_SPEED;
    }

    /** The bob runs at 150% so that it stays visible. */
    public static int clockSpeed() {
        return isUpDownMode() ? 150 : config.speed;
    }

    /** At 100% vanilla is left untouched. */
    public static boolean overrides(ItemStack stack) {
        return config.enabled && config.speed != SwingConfig.DEFAULT_SPEED && stack.is(ItemTags.SWORDS);
    }

    public static float progress(InteractionHand hand, float partialTick) {
        return (hand == InteractionHand.OFF_HAND ? OFF_HAND : MAIN_HAND).progress(partialTick);
    }

    public static SwingConfig config() {
        return config;
    }

    public static void saveConfig() {
        config.save(CONFIG_FILE);
    }
}
