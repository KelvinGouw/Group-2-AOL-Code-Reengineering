package com.binus.legacystore;

public class DiscountCalculator {

    public double calculateCustomerDiscount(Customer customer, double subtotal) {
        return customer.policy().discountFor(subtotal);
    }

    public double calculateCouponDiscount(String couponCode, double subtotal, Customer customer) {
        if (couponCode == null || couponCode.isEmpty()) return 0;

        if (couponCode.equals("DISKON10")) {
            return subtotal * 0.10;
        } else if (couponCode.equals("DISKON20")) {
            return subtotal * 0.20;
        } else if (couponCode.equals("FREESHIP")) {
            return 0;
        } else if (couponCode.equals("NEWUSER")) {
            if (customer.yearJoined == java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)) {
                return subtotal * 0.15;
            }
            return 0;
        } else if (couponCode.equals("VIPONLY")) {
            if (customer.policy() == CustomerPolicy.VIP) {
                return subtotal * 0.25;
            }
            return 0;
        } else if (couponCode.equals("CORPORATE5")) {
            if (customer.policy() == CustomerPolicy.CORPORATE) {
                return subtotal * 0.05;
            }
            return 0;
        }
        return 0;
    }

    public double calculateTotalDiscount(Customer customer, double subtotal, String couponCode) {
        return calculateCustomerDiscount(customer, subtotal)
             + calculateCouponDiscount(couponCode, subtotal, customer);
    }

    public boolean isCouponValid(String couponCode) {
        if (couponCode == null) return false;
        return couponCode.equals("DISKON10") || couponCode.equals("DISKON20")
            || couponCode.equals("FREESHIP") || couponCode.equals("NEWUSER")
            || couponCode.equals("VIPONLY") || couponCode.equals("CORPORATE5");
    }

    double checkoutDiscount(Customer customer, Order order) {
        return checkoutDiscount(customer, order.subtotal, order.couponCode)
                + PointsAccount.discountFor(order.getPointsRedeemed());
    }

    // VIPONLY and CORPORATE5 were never accepted by the checkout flow.
    private double checkoutDiscount(Customer customer, double subtotal, String coupon) {
        if ("VIPONLY".equals(coupon) || "CORPORATE5".equals(coupon)) {
            return calculateCustomerDiscount(customer, subtotal);
        }
        return calculateTotalDiscount(customer, subtotal, coupon);
    }
}
