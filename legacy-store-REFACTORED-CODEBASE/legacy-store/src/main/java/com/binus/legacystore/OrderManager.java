package com.binus.legacystore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrderManager {

    private final List<Order> orders = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<Product> products = new ArrayList<>();

    private int nextOrderId = 1001;

    private final InventoryManager inventory = new InventoryManager(products);
    private final ShippingCalculator shipping = new ShippingCalculator();
    private final DiscountCalculator discounts = new DiscountCalculator();
    private final PaymentProcessor payments = new PaymentProcessor();
    private final EmailService emailService = new EmailService();
    private final Logger logger = new Logger("[ORDER]");

    public Order createOrder(int customerId,
                             Map<Integer, Integer> productQuantities,
                             String paymentType,
                             String shippingMethod,
                             String couponCode,
                             boolean isGift,
                             String giftMessage) {

        return createOrder(new OrderRequest(customerId, productQuantities, paymentType,
                shippingMethod, couponCode, isGift, giftMessage));
    }

    public Order createOrder(OrderRequest request) {
        int customerId = request.customerId();
        Customer customer = findCustomer(customerId);
        if (customer == null) {
            logger.log("ERROR: Customer not found: " + customerId);
            return null;
        }
        if (!customer.isActive) {
            logger.log("ERROR: Customer is inactive");
            return null;
        }

        Order order = newOrder(request);
        double weight = reserveItems(order, request.products());
        if (order.getItems().isEmpty()) {
            logger.log("ERROR: No valid items in order");
            return null;
        }

        int points = request.pointsToRedeem();
        if (points < 0 || points > customer.getLoyaltyPoints() || points > Math.floor(order.subtotal / 20000) * 100) {
            restoreItems(order);
            return null;
        }
        order.pointsRedeemed = points;
        calculateTotals(order, customer, weight);
        if (!payments.accepts(order.paymentType, order.total)) {
            restoreItems(order);
            logger.log(payments.supports(order.paymentType) ? "Payment failed for order" : "Unknown payment type: " + order.paymentType);
            return null;
        }
        completeOrder(order, customer);
        return order;
    }

    private Order newOrder(OrderRequest request) {
        Order order = new Order();
        order.orderId = nextOrderId++;
        order.customerId = request.customerId();
        order.paymentType = request.paymentType();
        order.shippingMethod = request.shippingMethod();
        order.couponCode = request.couponCode();
        order.isGift = request.gift();
        order.giftMessage = request.giftMessage();
        return order;
    }

    private double reserveItems(Order order, Map<Integer, Integer> quantities) {
        double totalWeight = 0;
        for (var entry : quantities.entrySet()) {
            Product product = findProduct(entry.getKey());
            int quantity = entry.getValue();
            if (product == null) {
                logger.log("Product not found: " + entry.getKey());
            } else if (!product.isAvailable) {
                logger.log("Product not available: " + product.name);
            } else if (!product.hasStock(quantity)) {
                logger.log("Insufficient stock for: " + product.name);
            } else {
                OrderItem item = new OrderItem(product.productId, product.name, quantity, product.price);
                order.addItem(item);
                totalWeight += product.weight * quantity;
                product.reduceStock(quantity);
            }
        }
        return totalWeight;
    }

    private void restoreItems(Order order) {
        for (OrderItem item : order.getItems()) {
            inventory.restoreStock(item.productId, item.quantity);
        }
    }

    private void calculateTotals(Order order, Customer customer, double weight) {
        order.discount = discounts.checkoutDiscount(customer, order.subtotal, order.couponCode);
        order.shipping = shipping.checkoutShipping(order.shippingMethod, weight, order.couponCode);
        double taxable = order.subtotal - order.discount;
        order.tax = taxable * SystemConstants.TAX_RATE;
        order.total = taxable + order.shipping + order.tax;
    }

    private void completeOrder(Order order, Customer customer) {
        order.status = "PAID";
        customer.recordOrder(order);
        orders.add(order);
        emailService.sendOrderConfirmation(customer, order);
        logger.log("Order created: " + order.orderId + " for " + customer.name);
    }

    public void addCustomer(Customer c) {
        customers.add(c);
    }

    public void addProduct(Product p) {
        products.add(p);
    }

    public Customer findCustomer(int customerId) {
        for (Customer c : customers) {
            if (c.id == customerId) return c;
        }
        return null;
    }

    public Product findProduct(int productId) {
        return inventory.findById(productId);
    }

    public Order findOrder(int orderId) {
        for (Order o : orders) {
            if (o.orderId == orderId) return o;
        }
        return null;
    }

    public boolean cancelOrder(int orderId) {
        Order order = findOrder(orderId);
        if (order == null) {
            logger.log("Order not found: " + orderId);
            return false;
        }
        if (order.status.equals("SHIPPED") || order.status.equals("DELIVERED")) {
            logger.log("Cannot cancel order in status: " + order.status);
            return false;
        }

        restoreItems(order);
        Customer c = findCustomer(order.customerId);
        if (c != null) {
            c.reverseOrder(order);
        }

        order.status = "CANCELLED";
        logger.log("Order cancelled: " + orderId);
        return true;
    }

    public boolean shipOrder(int orderId, String trackingNumber) {
        Order order = findOrder(orderId);
        if (order == null) return false;
        if (!order.status.equals("PAID")) {
            logger.log("Order not in PAID status: " + orderId);
            return false;
        }
        order.status = "SHIPPED";
        order.trackingNumber = trackingNumber;
        order.shippedDate = new java.util.Date();
        Customer c = findCustomer(order.customerId);
        if (c != null) {
            emailService.sendShipmentNotification(c, order);
        }
        return true;
    }

    public List<Order> getAllOrders() {
        return List.copyOf(orders);
    }

    public List<Customer> getAllCustomers() {
        return List.copyOf(customers);
    }

    public List<Product> getAllProducts() {
        return List.copyOf(products);
    }

    public double getCustomerTotalSpent(int customerId) {
        Customer c = findCustomer(customerId);
        if (c == null) return 0;
        double total = 0;
        for (Order o : orders) {
            if (o.customerId == customerId && !o.status.equals("CANCELLED")) {
                total += o.total;
            }
        }
        return total;
    }

    public static void setDoublePoints(boolean active) {
        PointsAccount.setDoublePoints(active);
    }
}
