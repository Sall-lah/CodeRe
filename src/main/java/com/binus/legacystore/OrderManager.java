package com.binus.legacystore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Coordinates customer orders, delegating inventory, pricing, shipping, payment,
 * and notifications to dedicated collaborator services.
 */
public class OrderManager {

    private final List<Order> orders = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<Product> products = new ArrayList<>();

    private int nextOrderId = 1001;

    private final InventoryManager inventoryManager = new InventoryManager(products);
    private final DiscountCalculator discountCalculator = new DiscountCalculator();
    private final ShippingCalculator shippingCalculator = new ShippingCalculator();
    private final PaymentProcessor paymentProcessor = new PaymentProcessor();
    private final LoyaltyService loyaltyService = new LoyaltyService();
    private final EmailService emailService = new EmailService();
    private final Logger logger = new Logger("[ORDER]");

    /**
     * Convenience overload preserving the legacy 7-parameter signature while delegating to
     * {@link #createOrder(OrderRequest)}.
     */
    public Order createOrder(int customerId,
                             Map<Integer, Integer> productQuantities,
                             String paymentType,
                             String shippingMethod,
                             String couponCode,
                             boolean isGift,
                             String giftMessage) {
        return createOrder(new OrderRequest(
            customerId, productQuantities, paymentType, shippingMethod, couponCode, isGift, giftMessage, 0));
    }

    /**
     * Convenience overload accepting loyalty points to redeem (FR-4).
     */
    public Order createOrder(int customerId,
                             Map<Integer, Integer> productQuantities,
                             String paymentType,
                             String shippingMethod,
                             String couponCode,
                             boolean isGift,
                             String giftMessage,
                             int pointsToRedeem) {
        return createOrder(new OrderRequest(
            customerId, productQuantities, paymentType, shippingMethod, couponCode, isGift, giftMessage, pointsToRedeem));
    }

    /**
     * Creates and processes a customer order from an {@link OrderRequest}, reserving stock,
     * computing totals, charging payment, and rolling back stock on failure.
     */
    public Order createOrder(OrderRequest request) {
        Customer customer = validateActiveCustomer(request.getCustomerId());
        if (customer == null) {
            return null;
        }

        Order order = new Order();
        order.setOrderId(nextOrderId++);
        order.setCustomerId(request.getCustomerId());

        double totalWeight = reserveOrderItems(order, request.getProductQuantities());
        if (order.getItems().isEmpty()) {
            logger.log("ERROR: No valid items in order");
            return null;
        }

        double subtotal = calculateOrderSubtotal(order);
        int pointsToRedeem = request.getPointsToRedeem();
        if (!loyaltyService.isValidRedemption(customer, subtotal, pointsToRedeem)) {
            rollbackReservedItems(order);
            logger.log("ERROR: Invalid loyalty points redemption: " + pointsToRedeem);
            return null;
        }

        double redemptionDiscount = loyaltyService.calculateRedemptionDiscount(pointsToRedeem);
        double discount = discountCalculator.calculateTotalDiscount(
            customer, subtotal, request.getCouponCode(), redemptionDiscount);
        double shipping = calculateShipping(request.getShippingMethod(), totalWeight, request.getCouponCode());
        double tax = calculateTax(subtotal, discount);
        double total = Math.max(0, subtotal - discount) + shipping + tax;

        loyaltyService.deductRedeemedPoints(customer, order, pointsToRedeem);
        if (!paymentProcessor.processPayment(request.getPaymentType(), customer, total)) {
            loyaltyService.restoreRedeemedPoints(customer, order);
            rollbackReservedItems(order);
            logger.log("Payment failed for order");
            return null;
        }

        finalizeOrder(order, customer, subtotal, discount, shipping, tax, total, request);
        return order;
    }

    private Customer validateActiveCustomer(int customerId) {
        Customer customer = findCustomer(customerId);
        if (customer == null) {
            logger.log("ERROR: Customer not found: " + customerId);
            return null;
        }
        if (!customer.isActive()) {
            logger.log("ERROR: Customer is inactive");
            return null;
        }
        return customer;
    }

    private double reserveOrderItems(Order order, Map<Integer, Integer> productQuantities) {
        double totalWeight = 0;
        for (Map.Entry<Integer, Integer> entry : productQuantities.entrySet()) {
            int productId = entry.getKey();
            int quantity = entry.getValue();

            Product product = inventoryManager.findById(productId);
            if (product == null) {
                logger.log("Product not found: " + productId);
                continue;
            }
            if (!product.isAvailable()) {
                logger.log("Product not available: " + product.getName());
                continue;
            }
            if (!inventoryManager.isInStock(productId, quantity)) {
                logger.log("Insufficient stock for: " + product.getName());
                continue;
            }

            order.addItem(new OrderItem(productId, product.getName(), quantity, product.getPrice()));
            totalWeight += product.getWeight() * quantity;
            inventoryManager.reduceStock(productId, quantity);
        }
        return totalWeight;
    }

    private double calculateOrderSubtotal(Order order) {
        double subtotal = 0;
        for (OrderItem item : order.getItems()) {
            subtotal += item.getSubtotal();
        }
        return subtotal;
    }

    private double calculateShipping(String shippingMethod, double totalWeight, String couponCode) {
        if ("FREESHIP".equals(couponCode)) {
            return 0;
        }
        return shippingCalculator.calculateShipping(shippingMethod, totalWeight);
    }

    private double calculateTax(double subtotal, double discount) {
        return Math.max(0, subtotal - discount) * SystemConstants.TAX_RATE;
    }

    private void rollbackReservedItems(Order order) {
        for (OrderItem item : order.getItems()) {
            inventoryManager.restoreStock(item.getProductId(), item.getQuantity());
        }
    }

    private void finalizeOrder(Order order, Customer customer,
                               double subtotal, double discount, double shipping, double tax, double total,
                               OrderRequest request) {
        order.setSubtotal(subtotal);
        order.setDiscount(discount);
        order.setShipping(shipping);
        order.setTax(tax);
        order.setTotal(total);
        order.setPaymentType(request.getPaymentType());
        order.setShippingMethod(request.getShippingMethod());
        order.setCouponCode(request.getCouponCode());
        order.setOrderStatus(OrderStatus.PAID);
        order.setGift(request.isGift());
        order.setGiftMessage(request.getGiftMessage());

        customer.adjustTotalSpent(total);
        customer.addOrderToHistory(order.getOrderId());
        loyaltyService.awardPointsForOrder(customer, order);
        orders.add(order);

        emailService.sendOrderConfirmation(customer, order);
        logger.log("Order created: " + order.getOrderId() + " for " + customer.getName());
    }

    /** Enables or disables the global double-points promotion (FR-3). */
    public void setDoublePointsEnabled(boolean enabled) {
        loyaltyService.setDoublePointsEnabled(enabled);
    }

    /** Returns whether the global double-points promotion is currently active. */
    public boolean isDoublePointsEnabled() {
        return loyaltyService.isDoublePointsEnabled();
    }

    /** Registers a customer in the store directory. */
    public void addCustomer(Customer c) {
        customers.add(c);
    }

    /** Adds a product to the store catalog. */
    public void addProduct(Product p) {
        products.add(p);
    }

    /** Finds a registered customer by ID, or returns null if absent. */
    public Customer findCustomer(int customerId) {
        for (Customer c : customers) {
            if (c.getId() == customerId) return c;
        }
        return null;
    }

    /** Finds a catalog product by ID through InventoryManager, or returns null if absent. */
    public Product findProduct(int productId) {
        return inventoryManager.findById(productId);
    }

    /** Finds a recorded order by ID, or returns null if absent. */
    public Order findOrder(int orderId) {
        for (Order o : orders) {
            if (o.getOrderId() == orderId) return o;
        }
        return null;
    }

    /** Cancels an unshipped order, restoring reserved stock and reversing customer spend. */
    public boolean cancelOrder(int orderId) {
        Order order = findOrder(orderId);
        if (order == null) {
            logger.log("Order not found: " + orderId);
            return false;
        }
        if (!order.canCancel()) {
            logger.log("Cannot cancel order in status: " + order.getStatus());
            return false;
        }

        rollbackReservedItems(order);

        Customer c = findCustomer(order.getCustomerId());
        if (c != null) {
            c.adjustTotalSpent(-order.getTotal());
            loyaltyService.reversePointsForCancellation(c, order);
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        logger.log("Order cancelled: " + orderId);
        return true;
    }

    /** Marks a PAID order as SHIPPED and sends a shipment notification email. */
    public boolean shipOrder(int orderId, String trackingNumber) {
        Order order = findOrder(orderId);
        if (order == null) return false;
        if (!order.canShip()) {
            logger.log("Order not in PAID status: " + orderId);
            return false;
        }
        order.setOrderStatus(OrderStatus.SHIPPED);
        order.setTrackingNumber(trackingNumber);
        order.setShippedDate(new java.util.Date());
        Customer c = findCustomer(order.getCustomerId());
        if (c != null) {
            emailService.sendShipmentNotification(c, order);
        }
        return true;
    }

    /** Returns an unmodifiable view of all recorded orders. */
    public List<Order> getAllOrders() {
        return Collections.unmodifiableList(orders);
    }

    /** Returns an unmodifiable view of all registered customers. */
    public List<Customer> getAllCustomers() {
        return Collections.unmodifiableList(customers);
    }

    /** Returns an unmodifiable view of all catalog products. */
    public List<Product> getAllProducts() {
        return Collections.unmodifiableList(products);
    }

    /** Recomputes total non-cancelled order value for a customer. */
    public double getCustomerTotalSpent(int customerId) {
        Customer c = findCustomer(customerId);
        if (c == null) return 0;
        double total = 0;
        for (Order o : orders) {
            if (o.getCustomerId() == customerId && !o.isCancelled()) {
                total += o.getTotal();
            }
        }
        return total;
    }
}
