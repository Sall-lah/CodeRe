package com.binus.legacystore;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Characterization tests verifying baseline Invoice and Receipt formatting behavior.
 */
class InvoiceCharacterizationTest {

    private Invoice invoice;
    private Order order;
    private Customer customer;

    @BeforeEach
    void setUp() {
        invoice = new Invoice();

        customer = new Customer(1, "Bob Santoso", "bob@example.com", 3);
        customer.phoneNumber = "0813-1111-2222";
        customer.street = "Jl. Thamrin No. 5";
        customer.city = "Jakarta";
        customer.postalCode = "10310";
        customer.country = "Indonesia";

        order = new Order();
        order.orderId = 1001;
        order.customerId = 1;
        order.items.add(new OrderItem(101, "Super Long Mechanical Keyboard Name Extra", 2, 500_000));
        order.subtotal = 1_000_000;
        order.discount = 100_000;
        order.shipping = 25_000;
        order.tax = 99_000;
        order.total = 1_024_000;
        order.paymentType = "CREDIT_CARD";
        order.shippingMethod = "EXPRESS";
        order.status = "PAID";
        order.isGift = true;
        order.giftMessage = "Enjoy your gift!";
    }

    @Test
    void generateInvoiceIncludesCustomerTierItemsTotalsAndGiftMessage() {
        String output = invoice.generateInvoice(order, customer);

        assertTrue(output.contains("LEGACY STORE"));
        assertTrue(output.contains("Invoice #: INV-1001"));
        assertTrue(output.contains("Bob Santoso"));
        assertTrue(output.contains("Jl. Thamrin No. 5"));
        assertTrue(output.contains(">>> VIP CUSTOMER <<<"));
        assertTrue(output.contains("Super Long Mechanical Keyboa")); // 28-char truncation
        assertTrue(output.contains("Discount:"));
        assertTrue(output.contains("TOTAL (IDR):"));
        assertTrue(output.contains("*** GIFT ORDER ***"));
        assertTrue(output.contains("Enjoy your gift!"));
    }

    @Test
    void generateInvoiceDisplaysCorporateTaxIdAndHidesZeroDiscount() {
        customer.customerType = 4;
        customer.taxId = "01.234.567.8-901.000";
        order.discount = 0;
        order.isGift = false;

        String output = invoice.generateInvoice(order, customer);

        assertTrue(output.contains(">>> CORPORATE CUSTOMER <<<"));
        assertTrue(output.contains("Tax ID: 01.234.567.8-901.000"));
        assertFalse(output.contains("Discount:"));
        assertFalse(output.contains("*** GIFT ORDER ***"));
    }

    @Test
    void generateReceiptIncludesCoreOrderDetails() {
        String receipt = invoice.generateReceipt(order, customer);

        assertTrue(receipt.contains("RECEIPT"));
        assertTrue(receipt.contains("Receipt #: RCP-1001"));
        assertTrue(receipt.contains("Customer: Bob Santoso"));
        assertTrue(receipt.contains("TOTAL: Rp 1024000.0"));
        assertTrue(receipt.contains("Payment: CREDIT_CARD"));
    }
}
