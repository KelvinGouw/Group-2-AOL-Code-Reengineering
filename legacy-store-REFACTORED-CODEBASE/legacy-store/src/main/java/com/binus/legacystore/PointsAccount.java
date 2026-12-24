package com.binus.legacystore;

final class PointsAccount {
    static boolean doublePoints;
    private int balance;

    int balance() {
        return balance;
    }

    void earn(CustomerPolicy policy, double subtotal) {
        balance += (int) Math.floor(subtotal * policy.earningRate() * (doublePoints ? 2 : 1) / 10_000);
    }
}
