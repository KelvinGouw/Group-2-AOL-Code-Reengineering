package com.binus.legacystore;

import java.util.List;

public class ReportGenerator {

    public String generateSalesReport(List<Order> orders, List<Customer> customers) {
        return new SalesReport().generate(orders);
    }

    public String generateCustomerReport(List<Customer> customers, List<Order> orders) {
        return new CustomerReport().generate(customers);
    }

    public String generateInventoryReport(List<Product> products) {
        return new InventoryReport().generate(products);
    }

    public String generateLoyaltyReport(List<Customer> customers) {
        return new LoyaltyReport().generate(customers);
    }
}
