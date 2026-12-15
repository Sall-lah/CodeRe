package com.binus.legacystore;

/**
 * Formats customer-facing invoices and payment receipts for completed orders.
 */
public class Invoice {

    private static final String DOUBLE_LINE = "====================================================\n";
    private static final String SINGLE_LINE = "----------------------------------------------------\n";
    private static final int MAX_ITEM_NAME_LENGTH = 28;

    /** Generates a full tax invoice containing billing, shipping, line items, and totals. */
    public String generateInvoice(Order order, Customer customer) {
        StringBuilder sb = new StringBuilder();
        appendStoreHeader(sb, "                   INVOICE                          ", true);
        appendCustomerDetails(sb, order, customer);
        appendTierBanner(sb, customer);
        appendItemsTable(sb, order);
        appendTotals(sb, order);
        appendOrderFooter(sb, order);
        return sb.toString();
    }

    /** Generates a compact payment receipt summarizing items and final total. */
    public String generateReceipt(Order order, Customer customer) {
        StringBuilder sb = new StringBuilder();
        appendStoreHeader(sb, "                  RECEIPT                          ", false);
        sb.append("Receipt #: RCP-").append(order.getOrderId()).append("\n");
        sb.append("Date: ").append(order.getOrderDate()).append("\n");
        sb.append("Customer: ").append(customer.getName()).append("\n");
        sb.append(SINGLE_LINE);
        for (OrderItem item : order.getItems()) {
            sb.append(item.getProductName())
              .append(" x").append(item.getQuantity())
              .append(" = Rp ").append(item.getSubtotal()).append("\n");
        }
        sb.append(SINGLE_LINE);
        sb.append("TOTAL: Rp ").append(order.getTotal()).append("\n");
        sb.append("Payment: ").append(order.getPaymentType()).append("\n");
        sb.append(DOUBLE_LINE);
        sb.append("Thank you!\n");
        return sb.toString();
    }

    private void appendStoreHeader(StringBuilder sb, String titleLine, boolean includeTaxInfo) {
        sb.append(DOUBLE_LINE);
        sb.append("                LEGACY STORE                       \n");
        sb.append("         Jl. Kemanggisan Ilir III No. 45            \n");
        sb.append("              Jakarta Barat 11480                   \n");
        if (includeTaxInfo) {
            sb.append("           Phone: (021) 1234-5678                   \n");
            sb.append("           NPWP: 01.234.567.8-901.000               \n");
        }
        sb.append(DOUBLE_LINE);
        sb.append(titleLine).append("\n");
        sb.append(DOUBLE_LINE);
    }

    private void appendCustomerDetails(StringBuilder sb, Order order, Customer customer) {
        sb.append("Invoice #: INV-").append(order.getOrderId()).append("\n");
        sb.append("Date: ").append(order.getOrderDate()).append("\n\n");
        sb.append("Bill To:\n");
        sb.append("  ").append(customer.getName()).append("\n");
        sb.append("  ").append(customer.getEmail()).append("\n");
        sb.append("  ").append(customer.getPhoneNumber()).append("\n\n");
        sb.append("Shipping Address:\n");
        sb.append(customer.formatShippingAddress());
        sb.append(SINGLE_LINE);
    }

    private void appendTierBanner(StringBuilder sb, Customer customer) {
        if (customer.getCustomerType() == 3) {
            sb.append(">>> VIP CUSTOMER <<<\n");
        } else if (customer.getCustomerType() == 2) {
            sb.append(">>> MEMBER <<<\n");
        } else if (customer.getCustomerType() == 4) {
            sb.append(">>> CORPORATE CUSTOMER <<<\n");
            if (customer.getTaxId() != null) {
                sb.append("Tax ID: ").append(customer.getTaxId()).append("\n");
            }
        }
    }

    private void appendItemsTable(StringBuilder sb, Order order) {
        sb.append("\n");
        sb.append(String.format("%-30s %5s %12s %12s\n", "Item", "Qty", "Unit Price", "Subtotal"));
        sb.append(SINGLE_LINE);
        for (OrderItem item : order.getItems()) {
            sb.append(String.format("%-30s %5d %12.2f %12.2f\n",
                item.getDisplayName(MAX_ITEM_NAME_LENGTH),
                item.getQuantity(), item.getUnitPrice(), item.getSubtotal()));
        }
        sb.append(SINGLE_LINE);
    }

    private void appendTotals(StringBuilder sb, Order order) {
        sb.append(String.format("%-49s %12.2f\n", "Subtotal:", order.getSubtotal()));
        if (order.getDiscount() > 0) {
            sb.append(String.format("%-49s %12.2f\n", "Discount:", -order.getDiscount()));
        }
        sb.append(String.format("%-49s %12.2f\n", "Shipping:", order.getShipping()));
        sb.append(String.format("%-49s %12.2f\n", "Tax (11%):", order.getTax()));
        sb.append(DOUBLE_LINE);
        sb.append(String.format("%-49s %12.2f\n", "TOTAL (IDR):", order.getTotal()));
        sb.append(DOUBLE_LINE);
    }

    private void appendOrderFooter(StringBuilder sb, Order order) {
        sb.append("Payment Method: ").append(order.getPaymentType()).append("\n");
        sb.append("Shipping Method: ").append(order.getShippingMethod()).append("\n");
        sb.append("Status: ").append(order.getStatus()).append("\n");
        if (order.isGift()) {
            sb.append("\n*** GIFT ORDER ***\n");
            sb.append("Gift Message: ").append(order.getGiftMessage()).append("\n");
        }
        sb.append("\nThank you for your business!\n");
        sb.append(DOUBLE_LINE);
    }
}
