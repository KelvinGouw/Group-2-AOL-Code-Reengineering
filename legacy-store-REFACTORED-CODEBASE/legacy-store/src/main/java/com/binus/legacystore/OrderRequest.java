package com.binus.legacystore;

import java.util.Map;

public record OrderRequest(int customerId, Map<Integer, Integer> products,
                           String paymentType, String shippingMethod,
                           String couponCode, boolean gift, String giftMessage) {
    public OrderRequest(int customerId, Map<Integer, Integer> products,
                        String paymentType, String shippingMethod) {
        this(customerId, products, paymentType, shippingMethod, null, false, null);
    }
}
