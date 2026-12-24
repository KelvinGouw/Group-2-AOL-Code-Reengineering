package com.binus.legacystore;

public class ShippingCalculator {

    public double calculateShipping(String method, double totalWeight) {
        return shippingRate(method, totalWeight, totalWeight * 5000);
    }

    double checkoutShipping(String method, double weight, String coupon) {
        return "FREESHIP".equals(coupon) ? 0 : shippingRate(method, weight, 0);
    }

    private double shippingRate(String method, double weight, double unknownRate) {
        return switch (method) {
            case "REGULAR" -> Math.max(15000, weight * 5000);
            case "EXPRESS" -> Math.max(25000, weight * 10000);
            case "OVERNIGHT" -> Math.max(50000, weight * 20000);
            case "PICKUP" -> 0;
            default -> unknownRate;
        };
    }

    public double calculateShippingForOrder(Order order, java.util.List<Product> productCatalog) {
        double totalWeight = 0;
        for (OrderItem item : order.getItems()) {
            for (Product p : productCatalog) {
                if (p.productId == item.productId) {
                    totalWeight += p.weight * item.quantity;
                    break;
                }
            }
        }
        return calculateShipping(order.shippingMethod, totalWeight);
    }

    public double calculateShippingDetailed(String method, double weight,
                                            String originCity, String destCity,
                                            String destCountry, boolean expedited,
                                            boolean insurance, double declaredValue) {
        double base = calculateShipping(method, weight);

        if (!"Indonesia".equalsIgnoreCase(destCountry)) {
            base = base * 3;
        }

        if (originCity != null && originCity.equalsIgnoreCase(destCity)) {
            base = base * 0.8;
        }

        if (expedited) {
            base = base * 1.5;
        }

        if (insurance) {
            base = base + (declaredValue * 0.01);
        }

        return base;
    }

    public int getEstimatedDeliveryDays(String method) {
        if (method.equals("REGULAR")) return 5;
        if (method.equals("EXPRESS")) return 2;
        if (method.equals("OVERNIGHT")) return 1;
        if (method.equals("PICKUP")) return 0;
        return 7;
    }
}
