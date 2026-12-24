package com.binus.legacystore;

import java.util.ArrayList;
import java.util.List;

public class Customer {

    public int id;
    public String name;
    public String email;
    public String phoneNumber;

    private Address address = new Address(null, null, null, null);

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    private CustomerPolicy policy = CustomerPolicy.UNKNOWN;

    private final PointsAccount points = new PointsAccount();
    private double totalSpent;
    public int yearJoined;
    public boolean isActive;

    public String notes;
    public String referralSource;

    public String taxId;
    public String contactPerson;

    private final List<Integer> orderHistory = new ArrayList<>();

    public Customer() {
    }

    public Customer(int id, String name, String email, int customerType) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.policy = CustomerPolicy.fromCode(customerType);
        this.isActive = true;
        this.yearJoined = 2024;
    }

    public CustomerPolicy policy() {
        return policy;
    }

    public String getCustomerTypeLabel() {
        return policy.name();
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public List<Integer> getOrderHistory() {
        return List.copyOf(orderHistory);
    }

    void recordOrder(Order order) {
        order.recordEarnings(points.applyPayment(policy, order.subtotal, order.getPointsRedeemed()));
        totalSpent += order.total;
        orderHistory.add(order.orderId);
    }

    void reverseOrder(Order order) {
        points.reverse(order);
        totalSpent -= order.total;
    }

    public int getLoyaltyPoints() {
        return points.balance();
    }

    boolean canRedeem(int requested, double subtotal) {
        return points.canRedeem(requested, subtotal);
    }

    public long getLifetimeEarned() {
        return points.lifetimeEarned();
    }

    public long getLifetimeRedeemed() {
        return points.lifetimeRedeemed();
    }
}
