package com.voidmain.analytics.model;

import java.util.Objects;

public class OrderRecord implements Comparable<OrderRecord> {
    private final String orderId;
    private final String customerName;
    private final String category;
    private final double amount;

    public OrderRecord(String orderId, String customerName, String category, double amount) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID cannot be empty.");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        this.orderId = orderId.trim();
        this.customerName = customerName.trim();
        this.category = category.trim();
        this.amount = amount;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public int compareTo(OrderRecord other) {
        return this.orderId.compareToIgnoreCase(other.orderId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderRecord that)) return false;
        return Objects.equals(orderId, that.orderId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId);
    }

    @Override
    public String toString() {
        return String.format("%s | %-8s | %-11s | $%.2f", orderId, customerName, category, amount);
    }
}