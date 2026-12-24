package com.binus.legacystore;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CheckoutTest {
    private final OrderManager store = new OrderManager();
    private final Customer member = new Customer(1, "Ana", "ana@example.com", 2);
    private final Product book = new Product(10, "Book", 200_000, 2, 2, 3);

    CheckoutTest() {
        store.addCustomer(member);
        store.addProduct(book);
    }

    private Order buy(String method, String shipping, String coupon) {
        return store.createOrder(1, Map.of(10, 1), method, shipping, coupon, false, null);
    }

    @Test
    void chargesTaxAfterBothDiscountsAndRecordsPurchase() {
        Order order = buy("CASH", "REGULAR", "DISKON10");
        assertEquals(200_000, order.subtotal);
        assertEquals(30_000, order.discount);
        assertEquals(18_700, order.tax);
        assertEquals(15_000, order.shipping);
        assertEquals(203_700, order.total);
        assertEquals("PAID", order.status);
        assertEquals(order.total, member.getTotalSpent());
        assertEquals(order.orderId, member.getOrderHistory().get(0));
        assertEquals(2, book.getStockQuantity());
    }

    @Test
    void skipsInvalidLinesAndCancelsOnlyPurchasedItems() {
        Product unavailable = new Product(11, "Other", 400, 1);
        unavailable.isAvailable = false;
        store.addProduct(unavailable);
        Order order = store.createOrder(1, Map.of(10, 2, 11, 1, 99, 3), "CASH", "PICKUP", null, false, null);
        assertEquals(1, order.getItems().size());
        assertEquals(1, book.getStockQuantity());
        assertTrue(store.cancelOrder(order.orderId));
        assertEquals(3, book.getStockQuantity());
        assertEquals(0, member.getTotalSpent());
        assertEquals(0, store.getCustomerTotalSpent(1));
    }

    @Test
    void rejectsMissingCustomersAndEmptyOrders() {
        assertNull(store.createOrder(9, Map.of(10, 1), "CASH", "PICKUP", null, false, null));
        assertNull(store.createOrder(1, Map.of(10, 4), "CASH", "PICKUP", null, false, null));
        member.isActive = false;
        assertNull(buy("CASH", "PICKUP", null));
        assertTrue(store.getAllOrders().isEmpty());
        assertEquals(3, book.getStockQuantity());
    }

    @Test
    void declinedPaymentRestoresStock() {
        store.addProduct(new Product(12, "Expensive", 30_000_000, 1));
        assertNull(store.createOrder(1, Map.of(12, 1), "E_WALLET", "PICKUP", null, false, null));
        assertEquals(100, store.findProduct(12).getStockQuantity());
        assertTrue(member.getOrderHistory().isEmpty());
    }

    @Test
    void shippedOrderCannotBeCancelledOrShippedAgain() {
        Order order = buy("BANK_TRANSFER", "EXPRESS", "FREESHIP");
        assertEquals(0, order.shipping);
        assertTrue(store.shipOrder(order.orderId, "TRACK"));
        assertFalse(store.cancelOrder(order.orderId));
        assertFalse(store.shipOrder(order.orderId, "OTHER"));
        assertEquals("TRACK", order.trackingNumber);
    }

    @ParameterizedTest
    @CsvSource({"3,VIPONLY,20000,50000", "4,CORPORATE5,16000,10000"})
    void keepsCheckoutAndStandaloneRulesDistinct(int type, String code, int discount, int coupon) {
        Customer customer = new Customer(2, "Ben", "b@test", type);
        store.addCustomer(customer);
        Order order = store.createOrder(2, Map.of(10, 1), "CASH", "OTHER", code, false, null);
        assertEquals(discount, order.discount);
        assertEquals(coupon, new DiscountCalculator().calculateCouponDiscount(code, 200_000, customer));
        assertEquals(0, order.shipping);
        assertEquals(10_000, new ShippingCalculator().calculateShipping("OTHER", 2));
    }

    @Test
    void unknownPaymentDoesNotConsumeStock() {
        assertNull(buy("UNKNOWN", "PICKUP", null));
        assertEquals(3, book.getStockQuantity());
    }
}
