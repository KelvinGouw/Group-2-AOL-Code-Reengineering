package com.binus.legacystore;

final class PointsAccount {
    private static final int EARNING_UNIT = 10_000;
    private static final int REDEMPTION_BLOCK = 100;
    private static final int BLOCK_VALUE = 10_000;
    private static final double MAX_SHARE = 0.5;
    private static boolean doublePoints;

    static void setDoublePoints(boolean active) {
        doublePoints = active;
    }

    private int balance;

    int balance() {
        return balance;
    }

    void earn(CustomerPolicy policy, double subtotal, int redeemed) {
        balance -= redeemed;
        balance += (int) Math.floor(subtotal * policy.earningRate() * (doublePoints ? 2 : 1) / EARNING_UNIT);
    }

    boolean canRedeem(int requested, double subtotal) {
        double limit = Math.floor(subtotal * MAX_SHARE / BLOCK_VALUE) * REDEMPTION_BLOCK;
        return requested >= 0 && requested <= balance && requested <= limit;
    }

    static double discountFor(int points) {
        return (double) points * BLOCK_VALUE / REDEMPTION_BLOCK;
    }
}
