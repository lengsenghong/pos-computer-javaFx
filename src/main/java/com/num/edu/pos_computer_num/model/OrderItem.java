package com.num.edu.pos_computer_num.model;

/**
 * OrderItem Model - COMPLETE VERSION
 * Matches all controller requirements
 */
public class OrderItem {
    private int id;
    private int orderId;
    private int productId;
    private String productName;
    private String productSku;  // Added for OrderDAO
    private int quantity;
    private double unitPrice;
    private double subtotal;    // Used in OrdersController, InvoiceController
    private double lineTotal;   // Used in CheckoutController

    // Constructors
    public OrderItem() {}

    public OrderItem(int productId, String productName, int quantity, double unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = quantity * unitPrice;
        this.lineTotal = quantity * unitPrice;
    }

    // ==================== GETTERS & SETTERS ====================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductSku() {
        return productSku;
    }

    public void setProductSku(String productSku) {
        this.productSku = productSku;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.subtotal = quantity * unitPrice;
        this.lineTotal = quantity * unitPrice;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
        this.subtotal = quantity * unitPrice;
        this.lineTotal = quantity * unitPrice;
    }

    /**
     * Get subtotal (used in OrdersController, InvoiceController)
     */
    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
        this.lineTotal = subtotal; // Keep in sync
    }

    /**
     * Get line total (used in CheckoutController)
     */
    public double getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(double lineTotal) {
        this.lineTotal = lineTotal;
        this.subtotal = lineTotal; // Keep in sync
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "id=" + id +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", subtotal=" + subtotal +
                '}';
    }
}