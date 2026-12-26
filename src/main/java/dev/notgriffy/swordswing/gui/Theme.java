package dev.notgriffy.swordswing.gui;

final class Theme {
    static final int BACKDROP = 0xB0070509;
    static final int PANEL = 0xF2131019;
    static final int INSET = 0xFF0B090F;
    static final int BUTTON = 0xFF1F1A29;
    static final int BORDER = 0xFF342B45;
    static final int PURPLE = 0xFF9B5CFF;
    static final int RED = 0xFFD9485F;
    static final int TEXT = 0xFFEDE9F5;
    static final int MUTED = 0xFF9990AB;

    private Theme() {
    }

    static int mix(int from, int to, float t) {
        int result = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = (from >>> shift) & 0xFF;
            int b = (to >>> shift) & 0xFF;
            result |= Math.round(a + (b - a) * t) << shift;
        }
        return result;
    }
}
