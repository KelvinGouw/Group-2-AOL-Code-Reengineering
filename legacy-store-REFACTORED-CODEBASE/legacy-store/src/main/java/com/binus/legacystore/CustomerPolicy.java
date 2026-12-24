package com.binus.legacystore;

public enum CustomerPolicy {
    REGULAR(SystemConstants.CUSTOMER_REGULAR, 1, subtotal -> 0),
    MEMBER(SystemConstants.CUSTOMER_MEMBER, 1.5, subtotal -> subtotal * 0.05),
    VIP(SystemConstants.CUSTOMER_VIP, 2, subtotal ->
            subtotal * (subtotal > SystemConstants.VIP_THRESHOLD_HIGH ? 0.15 : 0.10)),
    CORPORATE(SystemConstants.CUSTOMER_CORPORATE, 1.2, subtotal ->
            subtotal * (subtotal > SystemConstants.CORPORATE_THRESHOLD_HIGH ? 0.12 : 0.08)),
    UNKNOWN(0, 0, subtotal -> 0);

    private final int code;
    private final double earningRate;
    private final java.util.function.DoubleUnaryOperator discount;

    CustomerPolicy(int code, double earningRate, java.util.function.DoubleUnaryOperator discount) {
        this.code = code;
        this.earningRate = earningRate;
        this.discount = discount;
    }

    public double discountFor(double subtotal) {
        return discount.applyAsDouble(subtotal);
    }

    static CustomerPolicy fromCode(int code) {
        for (CustomerPolicy policy : values()) {
            if (policy.code == code) return policy;
        }
        return UNKNOWN;
    }

    double earningRate() {
        return earningRate;
    }
}
