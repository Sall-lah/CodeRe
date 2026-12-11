package com.binus.legacystore;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * TDD unit and integration tests for the Customer Loyalty Points Program (FR-1 through FR-8).
 */
class LoyaltyPointsTest {

    private OrderManager manager;
    private Customer regular;
    private Customer member;
    private Customer vip;
    private Customer corporate;
    private Product item125k;
    private Product item100k;

    @BeforeEach
    void setUp() {
        manager = new OrderManager();

        regular = new Customer(1, "Citra", "citra@example.com", 1);
        member = new Customer(2, "Alice", "alice@example.com", 2);
        vip = new Customer(3, "Bob", "bob@example.com", 3);
        corporate = new Customer(4, "PT Maju", "corp@example.com", 4);

        manager.addCustomer(regular);
        manager.addCustomer(member);
        manager.addCustomer(vip);
        manager.addCustomer(corporate);

        item125k = new Product(101, "Coffee Beans", 125_000, 4, 0.5, 100);
        item100k = new Product(102, "USB Hub", 100_000, 1, 0.3, 100);
        manager.addProduct(item125k);
        manager.addProduct(item100k);
    }

    @Test
    void newCustomerStartsWithZeroLoyaltyPoints() {
        assertEquals(0, regular.getLoyaltyPoints());
        assertEquals(0, member.getLoyaltyPoints());
    }

    @Test
    void paidOrdersEarnPointsByCustomerTypeWithFloorRounding() {
        Map<Integer, Integer> cart125k = new HashMap<>();
        cart125k.put(101, 1); // Rp 125,000

        // REGULAR: floor(125,000 / 10,000 * 1.0) = 12
        Order regOrder = manager.createOrder(1, cart125k, "CASH", "PICKUP", null, false, null);
        assertNotNull(regOrder);
        assertEquals(12, regular.getLoyaltyPoints());

        // MEMBER: floor(125,000 / 10,000 * 1.5) = floor(18.75) = 18
        Order memOrder = manager.createOrder(2, cart125k, "CASH", "PICKUP", null, false, null);
        assertNotNull(memOrder);
        assertEquals(18, member.getLoyaltyPoints());

        // VIP: 10 x 125,000 = 1,250,000 -> floor(1,250,000 / 10,000 * 2.0) = 250
        Map<Integer, Integer> vipCart = new HashMap<>();
        vipCart.put(101, 10);
        Order vipOrder = manager.createOrder(3, vipCart, "CASH", "PICKUP", null, false, null);
        assertNotNull(vipOrder);
        assertEquals(250, vip.getLoyaltyPoints());

        // CORPORATE: floor(125,000 / 10,000 * 1.2) = floor(15.0) = 15
        Order corpOrder = manager.createOrder(4, cart125k, "CASH", "PICKUP", null, false, null);
        assertNotNull(corpOrder);
        assertEquals(15, corporate.getLoyaltyPoints());
    }

    @Test
    void doublePointsToggleDoublesEarnedPoints() {
        manager.setDoublePointsEnabled(true);

        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(102, 2); // Rp 200,000 -> MEMBER normal 30, doubled 60

        Order order = manager.createOrder(2, cart, "CASH", "PICKUP", null, false, null);
        assertNotNull(order);
        assertEquals(60, member.getLoyaltyPoints());
    }
}
