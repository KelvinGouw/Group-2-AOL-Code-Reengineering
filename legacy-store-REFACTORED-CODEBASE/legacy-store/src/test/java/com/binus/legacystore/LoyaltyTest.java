package com.binus.legacystore;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LoyaltyTest {
    private final OrderManager store = new OrderManager();
    private final Customer member = new Customer(1, "Ana", "a@test", 2);

    LoyaltyTest() {
        store.addCustomer(member);
        store.addProduct(new Product(1, "Book", 200_000, 2));
    }

    private Order buy(int quantity) {
        return store.createOrder(new OrderRequest(1, Map.of(1, quantity), "CASH", "PICKUP"));
    }

    @Test
    void newCustomerStartsAtZero() {
        assertEquals(0, member.getLoyaltyPoints());
        assertEquals(0, new Customer().getLoyaltyPoints());
    }

    @ParameterizedTest
    @CsvSource({"1,12", "2,18", "3,25", "4,15"})
    void awardsWholePointsFromSubtotalBeforeTaxShippingAndDiscounts(int type, int expected) {
        Customer customer = new Customer(2, "Ben", "b@test", type);
        store.addCustomer(customer);
        store.addProduct(new Product(2, "Pen", 125_000, 2));
        store.createOrder(2, Map.of(2, 1), "CASH", "EXPRESS", "DISKON20", false, null);
        assertEquals(expected, customer.getLoyaltyPoints());
    }

    @Test
    void onlyPaidOrdersEarnPoints() {
        buy(4);
        assertEquals(120, member.getLoyaltyPoints());
        assertNull(store.createOrder(new OrderRequest(1, Map.of(1, 1), "INVALID", "PICKUP")));
        assertEquals(120, member.getLoyaltyPoints());
    }

    @ParameterizedTest
    @CsvSource({"1,25", "2,37", "3,50", "4,30"})
    void globalPromoDoublesRateBeforeRounding(int type, int expected) {
        OrderManager anotherStore = new OrderManager();
        Customer customer = new Customer(2, "Ben", "b@test", type);
        anotherStore.addCustomer(customer);
        anotherStore.addProduct(new Product(2, "Pen", 125_000, 2));
        try {
            OrderManager.setDoublePoints(true);
            anotherStore.createOrder(new OrderRequest(2, Map.of(2, 1), "CASH", "PICKUP"));
            assertEquals(expected, customer.getLoyaltyPoints());
        } finally {
            OrderManager.setDoublePoints(false);
        }
        buy(1);
        assertEquals(30, member.getLoyaltyPoints());
    }
}
