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
 * before any refactoring is performed.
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
        corporateCustomer.taxId = "01.234.567.8-901.000";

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
        cart.put(102, 1); // 200,000, weight 0.5kg -> min REGULAR shipping 15,000

        Order order = manager.createOrder(1, cart, "CASH", "REGULAR", null, false, null);

        assertNotNull(order);
        assertEquals("PAID", order.status);
        assertEquals(200_000, order.subtotal, 0.01);
        assertEquals(0, order.discount, 0.01);
        assertEquals(15_000, order.shipping, 0.01);
        assertEquals(22_000, order.tax, 0.01);
        assertEquals(237_000, order.total, 0.01);
        assertEquals(49, mouse.stockQuantity);
        assertEquals(237_000, regularCustomer.totalSpent, 0.01);
        assertTrue(regularCustomer.orderHistory.contains(order.orderId));
    }

    @Test
    void memberCustomerGetsFivePercentDiscountAndExpressShipping() {
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(201, 3); // 1,500,000, weight 3.0kg -> EXPRESS 30,000

        Order order = manager.createOrder(2, cart, "BANK_TRANSFER", "EXPRESS", null, false, null);

        assertNotNull(order);
        assertEquals(1_500_000, order.subtotal, 0.01);
        assertEquals(75_000, order.discount, 0.01);
        assertEquals(30_000, order.shipping, 0.01);
        assertEquals((1_500_000 - 75_000) * 0.11, order.tax, 0.01);
    }

    @Test
    void vipCustomerGetsTenPercentBelowThresholdAndFifteenPercentAbove() {
        Map<Integer, Integer> smallCart = new HashMap<>();
        smallCart.put(201, 1); // 500,000 <= 1,000,000 -> 10%
        Order smallOrder = manager.createOrder(3, smallCart, "CASH", "PICKUP", null, false, null);
        assertNotNull(smallOrder);
        assertEquals(50_000, smallOrder.discount, 0.01);
        assertEquals(0, smallOrder.shipping, 0.01);

        Map<Integer, Integer> bigCart = new HashMap<>();
        bigCart.put(201, 3); // 1,500,000 > 1,000,000 -> 15%
        Order bigOrder = manager.createOrder(3, bigCart, "CASH", "PICKUP", null, false, null);
        assertNotNull(bigOrder);
        assertEquals(225_000, bigOrder.discount, 0.01);
    }

    @Test
    void corporateCustomerGetsEightPercentBelowThresholdAndTwelvePercentAbove() {
        Map<Integer, Integer> smallCart = new HashMap<>();
        smallCart.put(201, 2); // 1,000,000 <= 5,000,000 -> 8%
        Order smallOrder = manager.createOrder(4, smallCart, "BANK_TRANSFER", "OVERNIGHT", null, false, null);
        assertNotNull(smallOrder);
        assertEquals(80_000, smallOrder.discount, 0.01);
        assertEquals(50_000, smallOrder.shipping, 0.01); // min OVERNIGHT

        Map<Integer, Integer> bigCart = new HashMap<>();
        bigCart.put(101, 1); // 10,000,000 > 5,000,000 -> 12%
        Order bigOrder = manager.createOrder(4, bigCart, "BANK_TRANSFER", "PICKUP", null, false, null);
        assertNotNull(bigOrder);
        assertEquals(1_200_000, bigOrder.discount, 0.01);
    }

    @Test
    void couponsApplyExpectedDiscountsAndFreeShipping() {
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(201, 1); // 500,000

        Order d10 = manager.createOrder(1, cart, "CASH", "PICKUP", "DISKON10", false, null);
        assertEquals(50_000, d10.discount, 0.01);

        Order d20 = manager.createOrder(1, cart, "CASH", "PICKUP", "DISKON20", false, null);
        assertEquals(100_000, d20.discount, 0.01);

        Order freeShip = manager.createOrder(1, cart, "CASH", "OVERNIGHT", "FREESHIP", false, null);
        assertEquals(0, freeShip.shipping, 0.01);

        regularCustomer.yearJoined = Calendar.getInstance().get(Calendar.YEAR);
        Order newUser = manager.createOrder(1, cart, "CASH", "PICKUP", "NEWUSER", false, null);
        assertEquals(75_000, newUser.discount, 0.01);
    }

    @Test
    void paymentFailureOverLimitRestoresReservedStock() {
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(101, 3); // 30,000,000 > E_WALLET limit 20,000,000

        int stockBefore = laptop.stockQuantity;
        Order failed = manager.createOrder(1, cart, "E_WALLET", "PICKUP", null, false, null);

        assertNull(failed);
        assertEquals(stockBefore, laptop.stockQuantity);
    }

    @Test
    void creditCardLimitExceededRestoresStock() {
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(101, 11); // 110,000,000 + tax > 100,000,000

        int stockBefore = laptop.stockQuantity;
        Order failed = manager.createOrder(1, cart, "CREDIT_CARD", "PICKUP", null, false, null);

        assertNull(failed);
        assertEquals(stockBefore, laptop.stockQuantity);
    }

    @Test
    void invalidOrInactiveCustomerAndUnavailableItemsReturnNull() {
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(102, 1);

        assertNull(manager.createOrder(999, cart, "CASH", "PICKUP", null, false, null));

        regularCustomer.isActive = false;
        assertNull(manager.createOrder(1, cart, "CASH", "PICKUP", null, false, null));
        regularCustomer.isActive = true;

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
        assertTrue(paidOrder.isGift);
        assertEquals("Happy birthday!", paidOrder.giftMessage);

        assertTrue(manager.shipOrder(paidOrder.orderId, "JNE999"));
        assertEquals("SHIPPED", paidOrder.status);
        assertEquals("JNE999", paidOrder.trackingNumber);
        assertNotNull(paidOrder.shippedDate);
        assertFalse(manager.cancelOrder(paidOrder.orderId));

        Order cancellable = manager.createOrder(1, cart, "CASH", "PICKUP", null, false, null);
        int stockAfterOrder = mouse.stockQuantity;
        double spentAfterOrder = regularCustomer.totalSpent;

        assertTrue(manager.cancelOrder(cancellable.orderId));
        assertEquals("CANCELLED", cancellable.status);
        assertEquals(stockAfterOrder + 2, mouse.stockQuantity);
        assertEquals(spentAfterOrder - cancellable.total, regularCustomer.totalSpent, 0.01);
        assertFalse(manager.shipOrder(cancellable.orderId, "JNE000"));
    }
}
