package com.binus.legacystore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Order {

    public int orderId;
    public int customerId;
    public Date orderDate;

    private final List<OrderItem> items = new ArrayList<>();

    private int pointsEarned;
    private int pointsRedeemed;
    public double subtotal;
    public double discount;
    public double shipping;
    public double tax;
    public double total;

    public String paymentType;
    public String shippingMethod;
    public String status;

    public boolean isGift;
    public String giftMessage;
    public String giftWrapType;

    public String trackingNumber;
    public Date shippedDate;
    public Date deliveredDate;

    public String couponCode;

    public String salesPersonId;
    public String internalNotes;

    public Order() {
        this.orderDate = new Date();
        this.status = "PENDING";
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    void addItem(OrderItem item) {
        items.add(item);
        subtotal += item.subtotal;
    }

    void redeemPoints(int points) {
        pointsRedeemed = points;
    }

    void recordEarnings(int points) {
        pointsEarned = points;
    }

    public int getPointsEarned() {
        return pointsEarned;
    }

    public int getPointsRedeemed() {
        return pointsRedeemed;
    }

    boolean canCancel() {
        return switch (status) {
            case "CANCELLED", "SHIPPED", "DELIVERED" -> false;
            default -> true;
        };
    }
}
