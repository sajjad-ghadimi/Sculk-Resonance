package com.knightlypixels.sculkresonance.soulbar;


public class SoulDataClient {
    private static int soulAmount = 0;
    private static int displayTicks = 0;

    public static void setSoul(int amount) {
        soulAmount = Math.min(100, Math.max(0, amount));
        displayTicks = 100;
    }

    public static int getSoul() {
        return soulAmount;
    }

    public static boolean shouldRender() {
        return displayTicks > 0;
    }

    public static void tick() {
        if (displayTicks > 0) {
            displayTicks--;
        }
    }
}