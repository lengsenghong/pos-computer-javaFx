package com.num.edu.pos_computer_num.model;

/**
 * CartItem Model - CORRECTED VERSION
 * Contains all fields needed by controllers without Product dependency
 */
public class CartItem {
    private int productId;
    private String productName;
    private String productBrand;
    private String productSku;
    private double unitPrice;
    private int quantity;
    private String imagePath;
    private int productStock;
    private double lineTotal;

    // Constructors
    public CartItem() {
    }

    public CartItem(int productId, String productName, String productBrand, String productSku,
                    double unitPrice, int quantity, String imagePath, int productStock) {
        this.productId = productId;
        this.productName = productName;
        this.productBrand = productBrand;
        this.productSku = productSku;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.imagePath = imagePath;
        this.productStock = productStock;
        calculateLineTotal();
    }

    // Constructor from Product
    public CartItem(Product product, int quantity) {
        this.productId = product.getId();
        this.productName = product.getName();
        this.productBrand = product.getBrand();
        this.productSku = product.getSku();
        this.unitPrice = product.getUnitPrice();
        this.quantity = quantity;
        this.imagePath = product.getImagePath();
        this.productStock = product.getStock();
        calculateLineTotal();
    }

    // Calculate line total
    private void calculateLineTotal() {
        this.lineTotal = this.unitPrice * this.quantity;
    }

    // Getters and Setters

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

    public String getProductBrand() {
        return productBrand;
    }

    public void setProductBrand(String productBrand) {
        this.productBrand = productBrand;
    }

    public String getProductSku() {
        return productSku;
    }

    public void setProductSku(String productSku) {
        this.productSku = productSku;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
        calculateLineTotal();
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        calculateLineTotal();
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public int getProductStock() {
        return productStock;
    }

    public void setProductStock(int productStock) {
        this.productStock = productStock;
    }

    public double getLineTotal() {
        return lineTotal;
    }

    // Alias method for compatibility
    public double getSubtotal() {
        return lineTotal;
    }

    // Utility methods

    public String getFormattedUnitPrice() {
        return String.format("$%.2f", unitPrice);
    }

    public String getFormattedLineTotal() {
        return String.format("$%.2f", lineTotal);
    }

    public boolean canAddMore() {
        return quantity < productStock;
    }

    public boolean isInStock() {
        return productStock > 0;
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", lineTotal=" + lineTotal +
                '}';
    }
}