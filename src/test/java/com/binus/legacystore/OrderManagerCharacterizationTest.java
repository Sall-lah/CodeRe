package com.binus.legacystore;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Characterization tests locking down the baseline external behavior of OrderManager
 * across all refactoring phases.
 */
class OrderManagerCharacterizationTest {

    private OrderManager manager;
    private Customer regularCustomer;
    private Customer memberCustomer;
    private Customer vipCustomer;
    private Customer corporateCustomer;
    private Product laptop;
    private Product mouse;
    private Product book;

    @BeforeEach
    void setUp() {
        manager = new OrderManager();

        regularCustomer = new Customer(1, "Citra", "citra@example.com", 1);
        memberCustomer = new Customer(2, "Alice", "alice@example.com", 2);
        vipCustomer = new Customer(3, "Bob", "bob@example.com", 3);
        corporateCustomer = new Customer(4, "PT Maju", "corp@example.com", 4);
        corporateCustomer.setTaxId("01.234.567.8-901.000");

        manager.addCustomer(regularCustomer);
        manager.addCustomer(memberCustomer);
        manager.addCustomer(vipCustomer);
        manager.addCustomer(corporateCustomer);

        laptop = new Product(101, "Laptop", 10_000_000, 1, 2.5, 20);
        mouse = new Product(102, "Mouse", 200_000, 1, 0.5, 50);
        book = new Product(201, "Clean Code", 500_000, 2, 1.0, 30);

        manager.addProduct(laptop);
        manager.addProduct(mouse);
        manager.addProduct(book);
    }

    @Test
    void regularCustomerOrderUsesMinimumRegularShippingAndTax() {
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(102, 1);

        Order order = manager.createOrder(1, cart, "CASH", "REGULAR", null, false, null);

        assertNotNull(order);
        assertEquals("PAID", order.getStatus());
        assertEquals(200_000, order.getSubtotal(), 0.01);
        assertEquals(0, order.getDiscount(), 0.01);
        assertEquals(15_000, order.getShipping(), 0.01);
        assertEquals(22_000, order.getTax(), 0.01);
        assertEquals(237_000, order.getTotal(), 0.01);
        assertEquals(49, mouse.getStockQuantity());
        assertEquals(237_000, regularCustomer.getTotalSpent(), 0.01);
        assertTrue(regularCustomer.getOrderHistory().contains(order.getOrderId()));
    }

    @Test
    void memberCustomerGetsFivePercentDiscountAndExpressShipping() {
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(201, 3);

        Order order = manager.createOrder(2, cart, "BANK_TRANSFER", "EXPRESS", null, false, null);

        assertNotNull(order);
        assertEquals(1_500_000, order.getSubtotal(), 0.01);
        assertEquals(75_000, order.getDiscount(), 0.01);
        assertEquals(30_000, order.getShipping(), 0.01);
        assertEquals((1_500_000 - 75_000) * 0.11, order.getTax(), 0.01);
    }

    @Test
    void vipCustomerGetsTenPercentBelowThresholdAndFifteenPercentAbove() {
        Map<Integer, Integer> smallCart = new HashMap<>();
        smallCart.put(201, 1);
        Order smallOrder = manager.createOrder(3, smallCart, "CASH", "PICKUP", null, false, null);
        assertNotNull(smallOrder);
        assertEquals(50_000, smallOrder.getDiscount(), 0.01);
        assertEquals(0, smallOrder.getShipping(), 0.01);

        Map<Integer, Integer> bigCart = new HashMap<>();
        bigCart.put(201, 3);
        Order bigOrder = manager.createOrder(3, bigCart, "CASH", "PICKUP", null, false, null);
        assertNotNull(bigOrder);
        assertEquals(225_000, bigOrder.getDiscount(), 0.01);
    }

    @Test
    void corporateCustomerGetsEightPercentBelowThresholdAndTwelvePercentAbove() {
        Map<Integer, Integer> smallCart = new HashMap<>();
        smallCart.put(201, 2);
        Order smallOrder = manager.createOrder(4, smallCart, "BANK_TRANSFER", "OVERNIGHT", null, false, null);
        assertNotNull(smallOrder);
        assertEquals(80_000, smallOrder.getDiscount(), 0.01);
        assertEquals(50_000, smallOrder.getShipping(), 0.01);

        Map<Integer, Integer> bigCart = new HashMap<>();
        bigCart.put(101, 1);
        Order bigOrder = manager.createOrder(4, bigCart, "BANK_TRANSFER", "PICKUP", null, false, null);
        assertNotNull(bigOrder);
        assertEquals(1_200_000, bigOrder.getDiscount(), 0.01);
    }

    @Test
    void couponsApplyExpectedDiscountsAndFreeShipping() {
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(201, 1);

        Order d10 = manager.createOrder(1, cart, "CASH", "PICKUP", "DISKON10", false, null);
        assertEquals(50_000, d10.getDiscount(), 0.01);

        Order d20 = manager.createOrder(1, cart, "CASH", "PICKUP", "DISKON20", false, null);
        assertEquals(100_000, d20.getDiscount(), 0.01);

        Order freeShip = manager.createOrder(1, cart, "CASH", "OVERNIGHT", "FREESHIP", false, null);
        assertEquals(0, freeShip.getShipping(), 0.01);

        regularCustomer.setYearJoined(Calendar.getInstance().get(Calendar.YEAR));
        Order newUser = manager.createOrder(1, cart, "CASH", "PICKUP", "NEWUSER", false, null);
        assertEquals(75_000, newUser.getDiscount(), 0.01);
    }

    @Test
    void paymentFailureOverLimitRestoresReservedStock() {
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(101, 3);

        int stockBefore = laptop.getStockQuantity();
        Order failed = manager.createOrder(1, cart, "E_WALLET", "PICKUP", null, false, null);

        assertNull(failed);
        assertEquals(stockBefore, laptop.getStockQuantity());
    }

    @Test
    void creditCardLimitExceededRestoresStock() {
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(101, 11);

        int stockBefore = laptop.getStockQuantity();
        Order failed = manager.createOrder(1, cart, "CREDIT_CARD", "PICKUP", null, false, null);

        assertNull(failed);
        assertEquals(stockBefore, laptop.getStockQuantity());
    }

    @Test
    void invalidOrInactiveCustomerAndUnavailableItemsReturnNull() {
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(102, 1);

        assertNull(manager.createOrder(999, cart, "CASH", "PICKUP", null, false, null));

        regularCustomer.setActive(false);
        assertNull(manager.createOrder(1, cart, "CASH", "PICKUP", null, false, null));
        regularCustomer.setActive(true);

        Map<Integer, Integer> overStockCart = new HashMap<>();
        overStockCart.put(102, 999);
        assertNull(manager.createOrder(1, overStockCart, "CASH", "PICKUP", null, false, null));
    }

    @Test
    void shipOrderAndCancelOrderFollowStatusRules() {
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(102, 2);

        Order paidOrder = manager.createOrder(1, cart, "CASH", "REGULAR", null, true, "Happy birthday!");
        assertNotNull(paidOrder);
        assertTrue(paidOrder.isGift());
        assertEquals("Happy birthday!", paidOrder.getGiftMessage());

        assertTrue(manager.shipOrder(paidOrder.getOrderId(), "JNE999"));
        assertEquals("SHIPPED", paidOrder.getStatus());
        assertEquals("JNE999", paidOrder.getTrackingNumber());
        assertNotNull(paidOrder.getShippedDate());
        assertFalse(manager.cancelOrder(paidOrder.getOrderId()));

        Order cancellable = manager.createOrder(1, cart, "CASH", "PICKUP", null, false, null);
        int stockAfterOrder = mouse.getStockQuantity();
        double spentAfterOrder = regularCustomer.getTotalSpent();

        assertTrue(manager.cancelOrder(cancellable.getOrderId()));
        assertEquals("CANCELLED", cancellable.getStatus());
        assertEquals(stockAfterOrder + 2, mouse.getStockQuantity());
        assertEquals(spentAfterOrder - cancellable.getTotal(), regularCustomer.getTotalSpent(), 0.01);
        assertFalse(manager.shipOrder(cancellable.getOrderId(), "JNE000"));
    }
}
