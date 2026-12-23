package com.binus.legacystore;

import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class OutputTest {
    private final Customer customer = new Customer(1, "Ana", "a@test", 4);
    private final Order order = new Order();
    private final ReportGenerator reports = new ReportGenerator();

    @Test
    void invoiceShowsCorporateAndGiftDetailsInOrder() {
        customer.taxId = "ID42";
        order.orderDate = new Date(0);
        order.isGift = true;
        order.giftMessage = "Happy birthday";
        order.items.add(new OrderItem(1, "Bag", 1, 100));
        order.subtotal = 100;
        order.discount = 8;
        order.tax = 10.12;
        order.total = 102.12;
        String invoice = new Invoice().generateInvoice(order, customer);
        int start = 0;
        for (String part : List.of("INV-0", order.orderDate.toString(), "Ana", "CORPORATE CUSTOMER",
                "Tax ID: ID42", "Bag", "Subtotal:", "Discount:", "Shipping:", "Tax (11%):",
                "TOTAL (IDR):", String.format(Locale.getDefault(), "%.2f", order.total), "Happy birthday")) {
            int index = invoice.indexOf(part, start);
            assertTrue(index >= 0, part);
            start = index + part.length();
        }
        assertTrue(new Invoice().generateReceipt(order, customer).contains("Bag x1 = Rp 100.0"));
    }

    @Test
    void salesExcludeCancelledAmountsButListAllOrders() {
        Order cancelled = new Order();
        cancelled.status = "CANCELLED";
        cancelled.total = 200;
        order.total = 150;
        String sales = reports.generateSalesReport(List.of(order, cancelled), List.of(customer));
        assertTrue(sales.contains("SALES REPORT"));
        assertTrue(sales.contains("Total Orders: 1\nTotal Sales: Rp 150.0"));
        assertTrue(sales.contains("CANCELLED"));
        assertTrue(reports.generateSalesReport(List.of(), List.of()).contains("Average Order Value: Rp 0\n"));
    }

    @Test
    void customerAndInventoryReportsKeepTheirTotals() {
        String people = reports.generateCustomerReport(List.of(customer), List.of());
        assertTrue(people.contains("Active Customers: 1"));
        assertTrue(people.contains("Corporate: 1"));
        Product bag = new Product(1, "Bag", 100, 1, 1, 3);
        String stock = reports.generateInventoryReport(List.of(bag));
        assertTrue(stock.contains("Low Stock (<10): 1"));
        assertTrue(stock.contains("Total Inventory Value: Rp 300.0"));
    }
}
