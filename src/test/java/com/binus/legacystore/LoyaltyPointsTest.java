package com.binus.legacystore;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void redeemingPointsStacksDiscountWithTierAndCouponAndUpdatesBalance() {
        // Give member 1,500 points first via a Rp 10,000,000 order (10,000,000 / 10,000 * 1.5 = 1,500)
        Product expensive = new Product(103, "Monitor", 10_000_000, 1, 3.0, 10);
        manager.addProduct(expensive);
        Map<Integer, Integer> seedCart = new HashMap<>();
        seedCart.put(103, 1);
        assertNotNull(manager.createOrder(2, seedCart, "BANK_TRANSFER", "PICKUP", null, false, null));
        assertEquals(1_500, member.getLoyaltyPoints());

        // Order subtotal Rp 200,000 -> max redeemable = floor((200,000*0.5)/10,000)*100 = 1,000 pts = Rp 100,000
        // Plus MEMBER 5% (Rp 10,000) + DISKON10 10% (Rp 20,000) = total discount Rp 130,000
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(102, 2);
        Order order = manager.createOrder(2, cart, "CASH", "PICKUP", "DISKON10", false, null, 1_000);

        assertNotNull(order);
        assertEquals(130_000, order.getDiscount(), 0.01);
        assertEquals(1_000, order.getPointsRedeemed());
        assertEquals(30, order.getPointsEarned());
        assertEquals(1_500 - 1_000 + 30, member.getLoyaltyPoints());
    }

    @Test
    void redemptionExceedingFiftyPercentCapOrBalanceRejectsOrderAndRestoresStock() {
        member.getLoyaltyAccount().addEarnedPoints(1_500);

        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(102, 2); // subtotal 200,000 -> max redeemable is 1,000 pts
        int stockBefore = item100k.getStockQuantity();

        // 1,100 exceeds 50% cap (1,000)
        assertNull(manager.createOrder(2, cart, "CASH", "PICKUP", null, false, null, 1_100));
        assertEquals(stockBefore, item100k.getStockQuantity());
        assertEquals(1_500, member.getLoyaltyPoints());

        // 2,000 exceeds customer's balance
        assertNull(manager.createOrder(2, cart, "CASH", "PICKUP", null, false, null, 2_000));
        assertEquals(stockBefore, item100k.getStockQuantity());
        assertEquals(1_500, member.getLoyaltyPoints());
    }

    @Test
    void failedPaymentRestoresRedeemedPointsAndStock() {
        Product expensive = new Product(104, "Workstation", 25_000_000, 1, 5.0, 5);
        manager.addProduct(expensive);
        regular.getLoyaltyAccount().addEarnedPoints(500);

        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(104, 1); // exceeds E_WALLET limit (20,000,000)

        Order failed = manager.createOrder(1, cart, "E_WALLET", "PICKUP", null, false, null, 500);

        assertNull(failed);
        assertEquals(5, expensive.getStockQuantity());
        assertEquals(500, regular.getLoyaltyPoints());
    }

    @Test
    void cancellingOrderRevokesEarnedPointsAndRestoresRedeemedPoints() {
        member.getLoyaltyAccount().addEarnedPoints(500);

        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(102, 2); // subtotal 200,000 -> earns 30 pts, redeems 300 pts
        Order order = manager.createOrder(2, cart, "CASH", "PICKUP", null, false, null, 300);

        assertNotNull(order);
        assertEquals(500 - 300 + 30, member.getLoyaltyPoints());

        assertTrue(manager.cancelOrder(order.getOrderId()));
        assertEquals(500, member.getLoyaltyPoints());
        assertEquals(500, member.getLoyaltyAccount().getLifetimeEarned());
        assertEquals(0, member.getLoyaltyAccount().getLifetimeRedeemed());
    }

    @Test
    void invoiceDisplaysPointsEarnedAndPointsRedeemed() {
        member.getLoyaltyAccount().addEarnedPoints(400);
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(102, 2); // 200,000 -> earns 30 pts, redeems 200 pts

        Order order = manager.createOrder(2, cart, "CASH", "PICKUP", null, false, null, 200);
        String invoiceText = new Invoice().generateInvoice(order, member);

        assertTrue(invoiceText.contains("Points Redeemed: 200"));
        assertTrue(invoiceText.contains("Points Earned: 30"));
    }

    @Test
    void loyaltyReportListsOnlyActiveCustomersWithBalanceEarnedAndRedeemed() {
        member.getLoyaltyAccount().addEarnedPoints(400);
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(102, 2); // earns 30, redeems 200 -> balance 230, earned 430, redeemed 200
        manager.createOrder(2, cart, "CASH", "PICKUP", null, false, null, 200);

        regular.setActive(false);

        String report = new ReportGenerator().generateLoyaltyReport(manager.getAllCustomers());

        assertTrue(report.contains("LOYALTY REPORT"));
        assertTrue(report.contains("Alice"));
        assertTrue(report.contains("Balance: 230"));
        assertTrue(report.contains("Earned: 430"));
        assertTrue(report.contains("Redeemed: 200"));
        assertFalse(report.contains("Citra"));
    }
}
