package com.example.ict602_indassign_syafiq.actions;

public class TariffEngine {
    private static final double RATE_BLOCK_1 = 0.218;
    private static final double RATE_BLOCK_2 = 0.334;
    private static final double RATE_BLOCK_3 = 0.516;
    private static final double RATE_BLOCK_4 = 0.546;

    public static double evaluateBaseCharges(double units) {
        double accumulatedCharges = 0.0;

        if (units <= 200) {
            accumulatedCharges = units * RATE_BLOCK_1;
        } else if (units <= 300) {
            accumulatedCharges = (200 * RATE_BLOCK_1) + ((units - 200) * RATE_BLOCK_2);
        } else if (units <= 600) {
            accumulatedCharges = (200 * RATE_BLOCK_1) + (100 * RATE_BLOCK_2) + ((units - 300) * RATE_BLOCK_3);
        } else {
            accumulatedCharges = (200 * RATE_BLOCK_1) + (100 * RATE_BLOCK_2) + (300 * RATE_BLOCK_3) + ((units - 600) * RATE_BLOCK_4);
        }
        return accumulatedCharges;
    }
    public static double evaluateNetCost(double baseCharges, double rebatePercentage) {
        return baseCharges - (baseCharges * (rebatePercentage / 100.0));
    }
}

