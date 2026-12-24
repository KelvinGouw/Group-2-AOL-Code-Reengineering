package com.binus.legacystore;

final class PointsAccount {
    private int balance;

    int balance() {
        return balance;
    }

    void earn(CustomerPolicy policy, double subtotal) {
        double rate = switch (policy) {
            case REGULAR -> 1;
            case MEMBER -> 1.5;
            case VIP -> 2;
            case CORPORATE -> 1.2;
            default -> 0;
        };
        balance += (int) Math.floor(subtotal * rate / 10_000);
    }
}
