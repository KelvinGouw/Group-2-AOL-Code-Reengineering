package com.binus.legacystore;

final class PointsAccount {
    private int balance;

    int balance() {
        return balance;
    }

    void earn(CustomerPolicy policy, double subtotal) {
        balance += (int) Math.floor(subtotal * policy.earningRate() / 10_000);
    }
}
