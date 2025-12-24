package com.num.edu.pos_computer_num.model;

import java.sql.Timestamp;

/**
 * Product Model - FINAL VERSION
 * Matches database schema with all required fields
 */
public class Product {

    // Database fields
    private int id;
    private String sku;
    private String name;
    private String brand;
    private int categoryId;
    private String categoryName;  // For display (from JOIN)
    private double unitPrice;
    private int stock;
    private String spec;
    private String imagePath;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Constructors
    public Product() {
    }

    public Product(String sku, String name, String brand, int categoryId, double unitPrice, int stock) {
        this.sku = sku;
        this.name = name;
        this.brand = brand;
        this.categoryId = categoryId;
        this.unitPrice = unitPrice;
        this.stock = stock;
        this.status = "ACTIVE";
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    // Alias methods for compatibility
    public double getPrice() {
        return unitPrice;
    }

    public void setPrice(double price) {
        this.unitPrice = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getSpec() {
        return spec;
    }

    public void setSpec(String spec) {
        this.spec = spec;
    }

    // Alias methods for compatibility
    public String getDescription() {
        return spec;
    }

    public void setDescription(String description) {
        this.spec = description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    // Utility methods

    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(status) || "Active".equalsIgnoreCase(status);
    }

    public boolean isLowStock() {
        return stock > 0 && stock <= 10;
    }

    public boolean isOutOfStock() {
        return stock == 0;
    }

    public String getFormattedPrice() {
        return String.format("$%.2f", unitPrice);
    }

    public String getStockStatus() {
        if (stock == 0) return "Out of Stock";
        if (stock <= 10) return "Low Stock";
        return "In Stock";
    }

    public String getStockStatusColor() {
        if (stock == 0) return "#E74C3C";  // Red
        if (stock <= 10) return "#F39C12"; // Orange
        return "#27AE60";                   // Green
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", sku='" + sku + '\'' +
                ", name='" + name + '\'' +
                ", brand='" + brand + '\'' +
                ", categoryId=" + categoryId +
                ", categoryName='" + categoryName + '\'' +
                ", unitPrice=" + unitPrice +
                ", stock=" + stock +
                ", status='" + status + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return id == product.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}