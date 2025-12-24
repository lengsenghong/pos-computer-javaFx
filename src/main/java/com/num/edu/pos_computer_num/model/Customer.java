package com.num.edu.pos_computer_num.model;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Customer - COMPLETE MODEL
 * Fixed all methods and added convenience methods
 */
public class Customer {
    private int id;
    private String name;
    private String phone;
    private String email;
    private String address;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private int totalPurchases;  // For order count
    private double totalSpent;

    public Customer() {
    }

    public Customer(int id, String name, String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getTotalPurchases() {
        return totalPurchases;
    }

    public void setTotalPurchases(int totalPurchases) {
        this.totalPurchases = totalPurchases;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(double totalSpent) {
        this.totalSpent = totalSpent;
    }

    /**
     * Convenience method to get createdAt as LocalDateTime
     * This fixes the "Cannot resolve method 'isAfter' in 'Timestamp'" error
     */
    public LocalDateTime getCreatedAtAsLocalDateTime() {
        if (createdAt != null) {
            return createdAt.toLocalDateTime();
        }
        return null;
    }

    /**
     * Convenience method to check if customer was created after a certain date
     */
    public boolean isCreatedAfter(LocalDateTime date) {
        if (createdAt != null && date != null) {
            return createdAt.toLocalDateTime().isAfter(date);
        }
        return false;
    }

    /**
     * Check if customer has any orders
     */
    public boolean hasOrders() {
        return totalPurchases > 0;
    }

    @Override
    public String toString() {
        return name + " - " + phone;
    }
}