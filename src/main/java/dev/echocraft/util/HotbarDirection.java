package dev.echocraft.util;

public final class HotbarDirection {
    private HotbarDirection() {}

    /** True if the shortest way from one slot to another (with wrap-around) goes right. */
    public static boolean isRight(int from, int to) {
        return Math.floorMod(to - from, 9) <= 4;
    }
}
