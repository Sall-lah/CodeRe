package com.binus.legacystore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a store customer with encapsulated profile, address, and order history data.
 */
public class Customer {

    private int id;
    private String name;
    private String email;
    private String phoneNumber;

    private String street;
    private String city;
    private String postalCode;
    private String country;

    private int customerType;

    private double totalSpent;
    private int yearJoined;
    private boolean isActive;

    private String taxId;
    private String contactPerson;

    private final List<Integer> orderHistory = new ArrayList<>();
    private final LoyaltyAccount loyaltyAccount = new LoyaltyAccount();

    /** Creates an empty customer record for manual population. */
    public Customer() {
    }

    /**
     * Creates an active customer with default join year so new-user coupon eligibility can be checked.
     */
    public Customer(int id, String name, String email, int customerType) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.customerType = customerType;
        this.isActive = true;
        this.yearJoined = 2024;
    }

    /** Returns the customer identifier used to link orders. */
    public int getId() {
        return id;
    }

    /** Sets the customer identifier. */
    public void setId(int id) {
        this.id = id;
    }

    /** Returns the customer display name for invoices and emails. */
    public String getName() {
        return name;
    }

    /** Sets the customer display name. */
    public void setName(String name) {
        this.name = name;
    }

    /** Returns the customer email address for notifications. */
    public String getEmail() {
        return email;
    }

    /** Sets the customer email address. */
    public void setEmail(String email) {
        this.email = email;
    }

    /** Returns the phone number printed on billing documents. */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /** Sets the customer phone number. */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /** Returns the street line of the shipping address. */
    public String getStreet() {
        return street;
    }

    /** Sets the street line of the shipping address. */
    public void setStreet(String street) {
        this.street = street;
    }

    /** Returns the city of the shipping address. */
    public String getCity() {
        return city;
    }

    /** Sets the city of the shipping address. */
    public void setCity(String city) {
        this.city = city;
    }

    /** Returns the postal code of the shipping address. */
    public String getPostalCode() {
        return postalCode;
    }

    /** Sets the postal code of the shipping address. */
    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    /** Returns the country of the shipping address. */
    public String getCountry() {
        return country;
    }

    /** Sets the country of the shipping address. */
    public void setCountry(String country) {
        this.country = country;
    }

    /** Returns the numeric customer tier code used for pricing rules. */
    public int getCustomerType() {
        return customerType;
    }

    /** Sets the numeric customer tier code. */
    public void setCustomerType(int customerType) {
        this.customerType = customerType;
    }

    /** Returns cumulative spending across non-cancelled orders. */
    public double getTotalSpent() {
        return totalSpent;
    }

    /** Sets cumulative spending; kept package/public for order reconciliation and test setup. */
    public void setTotalSpent(double totalSpent) {
        this.totalSpent = totalSpent;
    }

    /** Adds or subtracts an order total from cumulative spending so accounting stays centralized. */
    public void adjustTotalSpent(double delta) {
        this.totalSpent += delta;
    }

    /** Returns the calendar year the customer joined for NEWUSER coupon checks. */
    public int getYearJoined() {
        return yearJoined;
    }

    /** Sets the calendar year the customer joined. */
    public void setYearJoined(int yearJoined) {
        this.yearJoined = yearJoined;
    }

    /** Returns whether the customer account is allowed to place orders. */
    public boolean isActive() {
        return isActive;
    }

    /** Activates or deactivates the customer account. */
    public void setActive(boolean active) {
        this.isActive = active;
    }

    /** Returns the corporate tax ID (NPWP) when applicable. */
    public String getTaxId() {
        return taxId;
    }

    /** Sets the corporate tax ID (NPWP). */
    public void setTaxId(String taxId) {
        this.taxId = taxId;
    }

    /** Returns the primary contact person for corporate accounts. */
    public String getContactPerson() {
        return contactPerson;
    }

    /** Sets the primary contact person for corporate accounts. */
    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    /** Returns an unmodifiable view of placed order IDs so external callers cannot corrupt history. */
    public List<Integer> getOrderHistory() {
        return Collections.unmodifiableList(orderHistory);
    }

    /** Records a completed order ID in the customer's history. */
    public void addOrderToHistory(int orderId) {
        this.orderHistory.add(orderId);
    }

    /** Returns the customer's current loyalty points balance (FR-1). */
    public int getLoyaltyPoints() {
        return loyaltyAccount.getBalance();
    }

    /** Returns the encapsulated loyalty account tracking balance and lifetime statistics. */
    public LoyaltyAccount getLoyaltyAccount() {
        return loyaltyAccount;
    }

    /**
     * Formats the customer's shipping address block so document generators do not reach into
     * individual address fields (eliminates Feature Envy).
     */
    public String formatShippingAddress() {
        return "  " + street + "\n"
             + "  " + city + ", " + postalCode + "\n"
             + "  " + country + "\n";
    }

    /** Returns the strongly typed CustomerType strategy for this customer, or null if unknown. */
    public CustomerType getCustomerTypeEnum() {
        return CustomerType.fromCode(customerType);
    }

    /** Returns the human-readable label for this customer's tier. */
    public String getCustomerTypeLabel() {
        CustomerType type = getCustomerTypeEnum();
        return type != null ? type.getLabel() : "UNKNOWN";
    }
}
