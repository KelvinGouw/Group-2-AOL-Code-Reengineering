package com.binus.legacystore;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class PricingTest {
    @ParameterizedTest
    @CsvSource({"CASH,200000000,true", "BANK_TRANSFER,200000000,true", "OTHER,1,false",
            "CREDIT_CARD,100000000,true", "CREDIT_CARD,100000001,false",
            "E_WALLET,20000000,true", "E_WALLET,20000001,false"})
    void paymentLimits(String method, double amount, boolean approved) {
        assertEquals(approved, new PaymentProcessor().processPayment(method, new Customer(), amount));
    }

    @ParameterizedTest
    @CsvSource({"1,100000,0", "2,100000,5000", "3,1000000,100000", "3,1000010,150001.5",
            "4,5000000,400000", "4,5000100,600012", "99,100,0"})
    void discountThresholds(int type, double subtotal, double discount) {
        Customer customer = new Customer(1, "Ana", "a@test", type);
        assertEquals(discount, new DiscountCalculator().calculateCustomerDiscount(customer, subtotal), 0.001);
    }

    @ParameterizedTest
    @CsvSource({"REGULAR,1,15000", "EXPRESS,1,25000", "OVERNIGHT,1,50000", "PICKUP,2,0",
            "REGULAR,4,20000", "EXPRESS,4,40000", "OVERNIGHT,4,80000"})
    void shippingRatesAndMinimums(String method, double weight, int cost) {
        assertEquals(cost, new ShippingCalculator().calculateShipping(method, weight));
    }
}
