package com.binus.legacystore;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Characterization tests locking down PaymentProcessor, DiscountCalculator,
 * ShippingCalculator, InventoryManager, and ReportGenerator.
 */
class PaymentAndPricingCharacterizationTest {

    @Test
    void paymentProcessorHandlesAllPaymentTypesAndLimits() {
        PaymentProcessor processor = new PaymentProcessor();
        Customer alice = new Customer(1, "Alice", "alice@example.com", 2);

        assertTrue(processor.processPayment("CASH", alice, 50_000));
        assertTrue(processor.processPayment("BANK_TRANSFER", alice, 500_000_000));
        assertTrue(processor.processPayment("CREDIT_CARD", alice, 100_000_000));
        assertFalse(processor.processPayment("CREDIT_CARD", alice, 100_000_001));
        assertTrue(processor.processPayment("E_WALLET", alice, 20_000_000));
        assertFalse(processor.processPayment("E_WALLET", alice, 20_000_001));
        assertFalse(processor.processPayment("CRYPTO", alice, 10_000));
    }

    @Test
    void discountCalculatorComputesTierAndCouponDiscounts() {
        DiscountCalculator calculator = new DiscountCalculator();
        Customer vip = new Customer(1, "Bob", "bob@example.com", 3);
        Customer corp = new Customer(2, "PT Maju", "corp@example.com", 4);

        assertEquals(100_000, calculator.calculateCustomerDiscount(vip, 1_000_000), 0.01);
        assertEquals(300_000, calculator.calculateCustomerDiscount(vip, 2_000_000), 0.01);
        assertEquals(250_000, calculator.calculateCouponDiscount("VIPONLY", 1_000_000, vip), 0.01);
        assertEquals(0, calculator.calculateCouponDiscount("VIPONLY", 1_000_000, corp), 0.01);
        assertEquals(50_000, calculator.calculateCouponDiscount("CORPORATE5", 1_000_000, corp), 0.01);
        assertTrue(calculator.isCouponValid("DISKON10"));
        assertFalse(calculator.isCouponValid("INVALID"));
    }

    @Test
    void shippingCalculatorComputesRatesMinimumsAndDeliveryDays() {
        ShippingCalculator calculator = new ShippingCalculator();

        assertEquals(15_000, calculator.calculateShipping("REGULAR", 1.0), 0.01);
        assertEquals(25_000, calculator.calculateShipping("REGULAR", 5.0), 0.01);
        assertEquals(25_000, calculator.calculateShipping("EXPRESS", 1.0), 0.01);
        assertEquals(50_000, calculator.calculateShipping("OVERNIGHT", 1.0), 0.01);
        assertEquals(0, calculator.calculateShipping("PICKUP", 10.0), 0.01);
        assertEquals(5, calculator.getEstimatedDeliveryDays("REGULAR"));
        assertEquals(2, calculator.getEstimatedDeliveryDays("EXPRESS"));
        assertEquals(1, calculator.getEstimatedDeliveryDays("OVERNIGHT"));
        assertEquals(0, calculator.getEstimatedDeliveryDays("PICKUP"));
    }

    @Test
    void inventoryManagerTracksStockLevels() {
        Product p1 = new Product(101, "Mouse", 100_000, 1, 0.2, 10);
        InventoryManager inventory = new InventoryManager(new ArrayList<>(Arrays.asList(p1)));

        assertNotNull(inventory.findById(101));
        assertNull(inventory.findById(999));
        assertTrue(inventory.isInStock(101, 10));
        assertFalse(inventory.isInStock(101, 11));

        inventory.reduceStock(101, 4);
        assertEquals(6, inventory.getStockLevel(101));
        inventory.restoreStock(101, 2);
        assertEquals(8, inventory.getStockLevel(101));
    }

    @Test
    void reportGeneratorProducesSalesCustomerAndInventoryReports() {
        ReportGenerator generator = new ReportGenerator();

        Customer alice = new Customer(1, "Alice", "alice@example.com", 2);
        alice.setTotalSpent(500_000);

        Order paid = new Order();
        paid.setOrderId(1001);
        paid.setStatus("PAID");
        paid.setTotal(500_000);

        Order cancelled = new Order();
        cancelled.setOrderId(1002);
        cancelled.setStatus("CANCELLED");
        cancelled.setTotal(300_000);

        Product mouse = new Product(101, "Mouse", 100_000, 1, 0.2, 5);

        List<Order> orders = Arrays.asList(paid, cancelled);
        List<Customer> customers = Arrays.asList(alice);
        List<Product> products = Arrays.asList(mouse);

        String salesReport = generator.generateSalesReport(orders, customers);
        assertTrue(salesReport.contains("SALES REPORT"));
        assertTrue(salesReport.contains("Total Orders: 1"));
        assertTrue(salesReport.contains("Total Sales: Rp 500000.0"));

        String customerReport = generator.generateCustomerReport(customers, orders);
        assertTrue(customerReport.contains("CUSTOMER REPORT"));
        assertTrue(customerReport.contains("Alice (MEMBER)"));

        String inventoryReport = generator.generateInventoryReport(products);
        assertTrue(inventoryReport.contains("INVENTORY REPORT"));
        assertTrue(inventoryReport.contains("Low Stock (<10): 1"));
    }
}
