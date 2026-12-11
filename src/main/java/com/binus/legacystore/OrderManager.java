package com.binus.legacystore;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Coordinates customer orders, inventory updates, payments, and order lifecycle transitions.
 */
public class OrderManager {

    private final List<Order> orders = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<Product> products = new ArrayList<>();

    private int nextOrderId = 1001;

    private final EmailService emailService = new EmailService();
    private final Logger logger = new Logger("[ORDER]");

    /** Creates and processes a customer order, reserving stock and charging payment. */
    public Order createOrder(int customerId,
                             Map<Integer, Integer> productQuantities,
                             String paymentType,
                             String shippingMethod,
                             String couponCode,
                             boolean isGift,
                             String giftMessage) {

        Customer customer = findCustomer(customerId);
        if (customer == null) {
            logger.log("ERROR: Customer not found: " + customerId);
            return null;
        }
        if (!customer.isActive()) {
            logger.log("ERROR: Customer is inactive");
            return null;
        }

        Order order = new Order();
        order.setOrderId(nextOrderId++);
        order.setCustomerId(customerId);

        double subtotal = 0;
        double totalWeight = 0;

        for (Map.Entry<Integer, Integer> entry : productQuantities.entrySet()) {
            int productId = entry.getKey();
            int quantity = entry.getValue();

            Product product = findProduct(productId);
            if (product == null) {
                logger.log("Product not found: " + productId);
                continue;
            }
            if (!product.isAvailable()) {
                logger.log("Product not available: " + product.getName());
                continue;
            }
            if (product.getStockQuantity() < quantity) {
                logger.log("Insufficient stock for: " + product.getName());
                continue;
            }

            OrderItem item = new OrderItem(productId, product.getName(), quantity, product.getPrice());
            order.addItem(item);

            subtotal += item.getSubtotal();
            totalWeight += product.getWeight() * quantity;

            product.adjustStock(-quantity);
        }

        if (order.getItems().isEmpty()) {
            logger.log("ERROR: No valid items in order");
            return null;
        }

        double discount = 0;
        if (customer.getCustomerType() == 1) {
            discount = 0;
        } else if (customer.getCustomerType() == 2) {
            discount = subtotal * 0.05;
        } else if (customer.getCustomerType() == 3) {
            discount = subtotal * 0.10;
            if (subtotal > 1000000) {
                discount = subtotal * 0.15;
            }
        } else if (customer.getCustomerType() == 4) {
            discount = subtotal * 0.08;
            if (subtotal > 5000000) {
                discount = subtotal * 0.12;
            }
        }

        if (couponCode != null && !couponCode.isEmpty()) {
            if (couponCode.equals("DISKON10")) {
                discount += subtotal * 0.10;
            } else if (couponCode.equals("DISKON20")) {
                discount += subtotal * 0.20;
            } else if (couponCode.equals("FREESHIP")) {
                // free shipping handled below
            } else if (couponCode.equals("NEWUSER")) {
                if (customer.getYearJoined() == Calendar.getInstance().get(Calendar.YEAR)) {
                    discount += subtotal * 0.15;
                }
            }
        }

        double shipping = 0;
        if (shippingMethod.equals("REGULAR")) {
            shipping = totalWeight * 5000;
            if (shipping < 15000) shipping = 15000;
        } else if (shippingMethod.equals("EXPRESS")) {
            shipping = totalWeight * 10000;
            if (shipping < 25000) shipping = 25000;
        } else if (shippingMethod.equals("OVERNIGHT")) {
            shipping = totalWeight * 20000;
            if (shipping < 50000) shipping = 50000;
        } else if (shippingMethod.equals("PICKUP")) {
            shipping = 0;
        }
        if (couponCode != null && couponCode.equals("FREESHIP")) {
            shipping = 0;
        }

        double tax = (subtotal - discount) * SystemConstants.TAX_RATE;
        double total = subtotal - discount + shipping + tax;

        boolean paymentSuccess = false;
        if (paymentType.equals("CASH")) {
            paymentSuccess = true;
        } else if (paymentType.equals("CREDIT_CARD")) {
            paymentSuccess = total <= 100000000;
        } else if (paymentType.equals("BANK_TRANSFER")) {
            paymentSuccess = true;
        } else if (paymentType.equals("E_WALLET")) {
            paymentSuccess = total <= 20000000;
        } else {
            logger.log("Unknown payment type: " + paymentType);
            return null;
        }

        if (!paymentSuccess) {
            for (OrderItem item : order.getItems()) {
                Product p = findProduct(item.getProductId());
                if (p != null) {
                    p.adjustStock(item.getQuantity());
                }
            }
            logger.log("Payment failed for order");
            return null;
        }

        order.setSubtotal(subtotal);
        order.setDiscount(discount);
        order.setShipping(shipping);
        order.setTax(tax);
        order.setTotal(total);
        order.setPaymentType(paymentType);
        order.setShippingMethod(shippingMethod);
        order.setCouponCode(couponCode);
        order.setStatus("PAID");
        order.setGift(isGift);
        order.setGiftMessage(giftMessage);

        customer.adjustTotalSpent(total);
        customer.addOrderToHistory(order.getOrderId());

        orders.add(order);

        emailService.sendOrderConfirmation(customer, order);

        logger.log("Order created: " + order.getOrderId() + " for " + customer.getName());
        return order;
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

    /** Finds a catalog product by ID, or returns null if absent. */
    public Product findProduct(int productId) {
        for (Product p : products) {
            if (p.getProductId() == productId) return p;
        }
        return null;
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
        if (order.getStatus().equals("SHIPPED") || order.getStatus().equals("DELIVERED")) {
            logger.log("Cannot cancel order in status: " + order.getStatus());
            return false;
        }

        for (OrderItem item : order.getItems()) {
            Product p = findProduct(item.getProductId());
            if (p != null) {
                p.adjustStock(item.getQuantity());
            }
        }

        Customer c = findCustomer(order.getCustomerId());
        if (c != null) {
            c.adjustTotalSpent(-order.getTotal());
        }

        order.setStatus("CANCELLED");
        logger.log("Order cancelled: " + orderId);
        return true;
    }

    /** Marks a PAID order as SHIPPED and sends a shipment notification email. */
    public boolean shipOrder(int orderId, String trackingNumber) {
        Order order = findOrder(orderId);
        if (order == null) return false;
        if (!order.getStatus().equals("PAID")) {
            logger.log("Order not in PAID status: " + orderId);
            return false;
        }
        order.setStatus("SHIPPED");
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
            if (o.getCustomerId() == customerId && !o.getStatus().equals("CANCELLED")) {
                total += o.getTotal();
            }
        }
        return total;
    }
}
