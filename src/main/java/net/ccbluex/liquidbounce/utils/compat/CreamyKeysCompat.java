package net.ccbluex.liquidbounce.utils.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.phys.BlockHitResult;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.BooleanSupplier;

/** Optional sound feedback for client-generated input. Never sends input to the game. */
public final class CreamyKeysCompat {
    private static final ThreadLocal<Integer> CLICK_DEPTH = ThreadLocal.withInitial(() -> 0);
    private static volatile boolean unavailable;
    private static long lastFallFeedback;

    private CreamyKeysCompat() {}

    private record Bridge(Field config, Field allKeys, Method primary, Method secondary) {}

    private static final class Holder {
        private static final Bridge BRIDGE = findBridge();
    }

    private static Bridge findBridge() {
        try {
            ClassLoader loader = CreamyKeysCompat.class.getClassLoader();
            Class<?> client = Class.forName("me.anchorhelper.creamykeys.client.CreamyKeysClient", false, loader);
            Class<?> handler = Class.forName("me.anchorhelper.creamykeys.client.KeySoundHandler", false, loader);
            Field config = client.getField("CONFIG");
            return new Bridge(config, config.getType().getField("allKeys"),
                handler.getMethod("playPrimary"), handler.getMethod("playSecondary"));
        } catch (ReflectiveOperationException | LinkageError | SecurityException ignored) {
            return null;
        }
    }

    private static void play(boolean keyboard) {
        if (unavailable) return;
        Bridge bridge = Holder.BRIDGE;
        if (bridge == null) return;
        try {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft == null) return;
            if (!minecraft.isSameThread()) {
                minecraft.execute(() -> play(keyboard));
                return;
            }
            Object config = bridge.config().get(null);
            if (config == null || (keyboard && !bridge.allKeys().getBoolean(config))) return;
            (keyboard ? bridge.primary() : bridge.secondary()).invoke(null);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            // An optional sound mod must never interrupt a game action.
            unavailable = true;
        }
    }

    public static void keyPress() {
        play(true);
    }

    /** Packet-only fall handling has no physical key press. Report a brief cue at most twice a second. */
    public static synchronized void fallAction() {
        long now = System.nanoTime();
        if (lastFallFeedback == 0 || now - lastFallFeedback >= 500_000_000L) {
            lastFallFeedback = now;
            keyPress();
        }
    }

    public static void mouseClick() {
        if (CLICK_DEPTH.get() == 0) play(false);
    }

    public static void containerClick(MultiPlayerGameMode mode, int container, int slot, int button,
                                      ContainerInput input, LocalPlayer player) {
        mode.handleContainerInput(container, slot, button, input, player);
        mouseClick();
    }

    public static InteractionResult useItemOn(MultiPlayerGameMode mode, LocalPlayer player,
                                              InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = mode.useItemOn(player, hand, hit);
        if (result.consumesAction()) mouseClick();
        return result;
    }

    public static InteractionResult useItem(MultiPlayerGameMode mode, LocalPlayer player, InteractionHand hand) {
        InteractionResult result = mode.useItem(player, hand);
        if (result.consumesAction()) mouseClick();
        return result;
    }

    /** Coalesce feedback from helpers called inside a scheduled click. */
    public static boolean runClick(BooleanSupplier action) {
        int depth = CLICK_DEPTH.get();
        CLICK_DEPTH.set(depth + 1);
        boolean success = false;
        try {
            success = action.getAsBoolean();
            return success;
        } finally {
            if (depth == 0) {
                CLICK_DEPTH.remove();
                if (success) play(false);
            } else {
                CLICK_DEPTH.set(depth);
            }
        }
    }
}
