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
        StringBuilder sb = new StringBuilder("LOYALTY REPORT\n");
        for (Customer customer : customers) {
            if (!customer.isActive) continue;
            sb.append(customer.id).append(" - ").append(customer.name)
                    .append(" - Balance: ").append(customer.getLoyaltyPoints())
                    .append(" - Lifetime earned: ").append(customer.getLifetimeEarned())
                    .append(" - Lifetime redeemed: ").append(customer.getLifetimeRedeemed()).append("\n");
        }
        return sb.toString();
    }
}
