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
}
