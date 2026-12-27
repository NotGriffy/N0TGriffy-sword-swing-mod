package dev.notgriffy.swordswing;

/**
 * Visual-only swing timer, shared by the in-game hook and the preview.
 * Progress runs from 0 to 1, like vanilla's swing progress. No Minecraft types,
 * and it never touches the player's real swing state.
 */
public final class SwingClock {
    private float progress;
    private float step;
    private boolean running;

    /** Starts a swing. Like vanilla, a running swing restarts only once it is half done. */
    public void trigger() {
        if (!running || progress >= 0.5F) {
            progress = 0.0F;
            running = true;
        }
    }

    /**
     * Advances the swing.
     *
     * @param ticks         elapsed game ticks (may be fractional)
     * @param durationTicks length of one swing at 100% speed
     * @param speedPercent  100 is vanilla speed
     */
    public void advance(float ticks, int durationTicks, int speedPercent) {
        step = speedPercent / 100.0F / Math.max(1, durationTicks);
        if (!running) {
            return;
        }
        progress += step * ticks;
        if (progress >= 1.0F) {
            stop();
        }
    }

    /** Progress extrapolated part of the way into the next tick, for smooth frames. */
    public float progress(float partialTick) {
        if (!running) {
            return 0.0F;
        }
        float value = progress + step * partialTick;
        return value >= 1.0F ? 0.0F : value;
    }

    public void stop() {
        running = false;
        progress = 0.0F;
    }

    public boolean isRunning() {
        return running;
    }
}
