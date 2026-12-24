package com.binus.legacystore;

final class PointsAccount {
    private static final int EARNING_UNIT = 10_000;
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
}
