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

    private Order redeem(int points, String coupon) {
        return store.createOrder(new OrderRequest(1, Map.of(1, 1), "CASH", "PICKUP",
                coupon, false, null, points));
    }

    @Test
    void redeemsOnlyAfterSuccessfulPayment() {
        buy(4);
        assertNull(redeem(200, null));
        assertNull(redeem(-100, null));
        assertNull(store.createOrder(new OrderRequest(1, Map.of(1, 97), "CASH", "PICKUP",
                null, false, null, 100)));
        store.addProduct(new Product(2, "TV", 30_000_000, 1));
        assertNull(store.createOrder(new OrderRequest(1, Map.of(2, 1), "E_WALLET", "PICKUP",
                null, false, null, 100)));
        assertEquals(120, member.getLoyaltyPoints());
        assertEquals(96, store.findProduct(1).getStockQuantity());
        assertNotNull(redeem(100, null));
        assertEquals(50, member.getLoyaltyPoints());
    }

    @Test
    void capsRedemptionAtHalfTheSubtotalRoundedDownToHundreds() {
        buy(50);
        assertNull(redeem(1100, null));
        store.addProduct(new Product(2, "Bag", 219_999, 1));
        assertNull(store.createOrder(new OrderRequest(1, Map.of(2, 1), "CASH", "PICKUP",
                null, false, null, 1001)));
        assertNotNull(redeem(1000, null));
        assertEquals(530, member.getLoyaltyPoints());
    }

    @Test
    void stacksCouponMembershipAndRedemptionBeforeTax() {
        buy(4);
        Order order = redeem(100, "DISKON10");
        assertEquals(40_000, order.discount);
        assertEquals(17_600, order.tax);
        assertEquals(177_600, order.total);
        assertEquals(50, member.getLoyaltyPoints());
    }

    @Test
    void invoiceShowsOnlyThisOrdersPoints() {
        buy(4);
        Order second = redeem(100, null);
        buy(1);
        String text = new Invoice().generateInvoice(second, member);
        assertTrue(text.contains("Points earned: 30"));
        assertTrue(text.contains("Points redeemed: 100"));
    }

    @Test
    void reversesStoredAmountsExactlyOnceEvenAfterPromoEnds() {
        buy(4);
        Order second;
        try {
            OrderManager.setDoublePoints(true);
            second = redeem(100, null);
        } finally {
            OrderManager.setDoublePoints(false);
        }
        assertEquals(80, member.getLoyaltyPoints());
        assertTrue(store.cancelOrder(second.orderId));
        assertEquals(120, member.getLoyaltyPoints());
        assertFalse(store.cancelOrder(second.orderId));
        assertEquals(120, member.getLoyaltyPoints());
        assertEquals(96, store.findProduct(1).getStockQuantity());
    }

    @Test
    void reportIncludesActiveCustomersAndGrossLifetimeActivity() {
        buy(4);
        Order second = redeem(100, null);
        store.cancelOrder(second.orderId);
        Customer inactive = new Customer(2, "Inactive", "b@test", 3);
        inactive.isActive = false;
        store.addCustomer(inactive);
        store.addCustomer(new Customer(3, "New", "c@test", 1));
        String report = new ReportGenerator().generateLoyaltyReport(store.getAllCustomers());
        assertTrue(report.contains("LOYALTY REPORT"));
        assertTrue(report.contains("Ana - Balance: 120 - Lifetime earned: 150 - Lifetime redeemed: 100"));
        assertTrue(report.contains("New - Balance: 0 - Lifetime earned: 0 - Lifetime redeemed: 0"));
        assertFalse(report.contains("Inactive"));
    }

    @Test
    void canEarnAgainWhenReversalExceedsRemainingBalance() {
        Order first = buy(4);
        redeem(100, null);
        assertTrue(store.cancelOrder(first.orderId));
        assertEquals(-70, member.getLoyaltyPoints());
        assertNull(redeem(1, null));
        assertNotNull(buy(4));
        assertEquals(50, member.getLoyaltyPoints());
    }
}
