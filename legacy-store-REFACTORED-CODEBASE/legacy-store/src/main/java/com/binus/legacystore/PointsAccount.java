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

    int applyPayment(CustomerPolicy policy, double subtotal, int redeemed) {
        balance -= redeemed;
        int earned = (int) Math.floor(subtotal * policy.earningRate() * (doublePoints ? 2 : 1) / EARNING_UNIT);
        balance += earned;
        return earned;
    }

    boolean canRedeem(int requested, double subtotal) {
        double limit = Math.floor(subtotal * MAX_SHARE / BLOCK_VALUE) * REDEMPTION_BLOCK;
        return requested >= 0 && requested <= balance && requested <= limit;
    }

    static double discountFor(int points) {
        return (double) points * BLOCK_VALUE / REDEMPTION_BLOCK;
    }

    void reverse(Order order) {
        balance += order.getPointsRedeemed() - order.getPointsEarned();
    }
}
