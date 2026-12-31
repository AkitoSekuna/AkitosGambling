package com.akito_sekuna.gambling.roulette;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RouletteWheel {

    private static final Random RANDOM = new Random();

    // Numbers displayed in strict ascending order: 0, 00, then 1-24.
    // Colors for 1-24 match real-world roulette color assignments (12 red / 12 black).
    public static final List<RouletteNumber> WHEEL = new ArrayList<>(List.of(
            new RouletteNumber(0, "green"),
            new RouletteNumber(1, "black"), new RouletteNumber(2, "red"),
            new RouletteNumber(3, "black"), new RouletteNumber(4, "red"),
            new RouletteNumber(5, "black"), new RouletteNumber(6, "red"),
            new RouletteNumber(7, "black"), new RouletteNumber(8, "red"),
            new RouletteNumber(9, "black"), new RouletteNumber(10, "red"),
            new RouletteNumber(11, "black"), new RouletteNumber(12, "red"),
            new RouletteNumber(-1, "green"),
            new RouletteNumber(13, "black"), new RouletteNumber(14, "red"),
            new RouletteNumber(15, "black"), new RouletteNumber(16, "red"),
            new RouletteNumber(17, "black"), new RouletteNumber(18, "red"),
            new RouletteNumber(19, "black"), new RouletteNumber(20, "red"),
            new RouletteNumber(21, "black"), new RouletteNumber(22, "red"),
            new RouletteNumber(23, "black"), new RouletteNumber(24, "red")
    ));

    // RouletteMenu moves the ball one step per tick.
    private static final int STEPS_PER_SECOND = 20;

    // The duration only affects the animation, not the result. Values below 1 count as 1.
    public static SpinPlan plan(int durationSeconds) {
        RouletteNumber result = WHEEL.get(RANDOM.nextInt(WHEEL.size()));
        int targetIndex = WHEEL.indexOf(result);

        // The step count closest to the duration for which
        // (totalSpins - 1) % WHEEL.size() == targetIndex, so the ball always stops
        // on the actual result. This is at most half a loop (0.65s) off the duration.
        int minSpins = Math.max(1, durationSeconds) * STEPS_PER_SECOND - WHEEL.size() / 2;
        int totalSpins = minSpins + Math.floorMod(targetIndex + 1 - minSpins, WHEEL.size());

        return new SpinPlan(totalSpins, result);
    }

    public record SpinPlan(int totalSpins, RouletteNumber result) {}
}
