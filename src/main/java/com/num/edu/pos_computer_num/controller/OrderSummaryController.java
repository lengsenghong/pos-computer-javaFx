package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.model.CartItem;
import com.num.edu.pos_computer_num.service.CartService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.List;

/**
 * OrderSummaryController - CORRECTED
 * Fixed: getBrand() → getProductBrand(), getPrice() → getUnitPrice()
 */
public class OrderSummaryController {

    @FXML private ImageView productImageView;
    @FXML private Label productNameLabel;
    @FXML private Label modelLabel;
    @FXML private Label quantityLabel;
    @FXML private Label totalPriceLabel;
    @FXML private Label totalBillingLabel;

    private CartService cartService;

    @FXML
    public void initialize() {
        cartService = CartService.getInstance();
        loadOrderSummary();
    }

    /**
     * Load order summary from cart
     */
    private void loadOrderSummary() {
        List<CartItem> items = cartService.getItems();

        if (items == null || items.isEmpty()) {
            showEmptyState();
            return;
        }

        // Show first/main item details
        CartItem mainItem = items.get(0);

        // Set product image
        loadProductImage(mainItem);

        // Set product details
        if (productNameLabel != null) {
            productNameLabel.setText(mainItem.getProductName());
        }

        if (modelLabel != null) {
            String brand = mainItem.getProductBrand(); // FIXED: was getBrand()
            modelLabel.setText(brand != null && !brand.isEmpty() ? brand : "Standard Model");
        }

        // Calculate totals from all items
        int totalQuantity = 0;
        double totalPrice = 0.0;

        for (CartItem item : items) {
            totalQuantity += item.getQuantity();
            totalPrice += item.getUnitPrice() * item.getQuantity(); // FIXED: was getPrice()
        }

        // Set quantity and price labels
        if (quantityLabel != null) {
            quantityLabel.setText(String.valueOf(totalQuantity));
        }

        if (totalPriceLabel != null) {
            totalPriceLabel.setText(String.format("$%.0f", totalPrice));
        }

        if (totalBillingLabel != null) {
            totalBillingLabel.setText(String.format("$%.0f/-", totalPrice));
        }
    }

    /**
     * Load product image
     */
    private void loadProductImage(CartItem item) {
        if (productImageView == null) return;

        try {
            String imagePath = item.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                Image image = new Image(imagePath, true); // Background loading
                productImageView.setImage(image);
            } else {
                // Use placeholder
                productImageView.setImage(new Image("https://via.placeholder.com/180x140?text=Product"));
            }
        } catch (Exception e) {
            // Fallback to placeholder
            try {
                productImageView.setImage(new Image("https://via.placeholder.com/180x140?text=No+Image"));
            } catch (Exception ex) {
                System.err.println("Error loading images: " + ex.getMessage());
            }
        }
    }

    /**
     * Show empty state when cart is empty
     */
    private void showEmptyState() {
        if (productNameLabel != null) {
            productNameLabel.setText("No items in cart");
        }
        if (modelLabel != null) {
            modelLabel.setText("-");
        }
        if (quantityLabel != null) {
            quantityLabel.setText("0");
        }
        if (totalPriceLabel != null) {
            totalPriceLabel.setText("$0.00");
        }
        if (totalBillingLabel != null) {
            totalBillingLabel.setText("$0.00/-");
        }

        // Clear image
        if (productImageView != null) {
            try {
                productImageView.setImage(new Image("https://via.placeholder.com/180x140?text=Empty+Cart"));
            } catch (Exception e) {
                productImageView.setImage(null);
            }
        }
    }

    /**
     * Refresh order summary (call when cart changes)
     */
    public void refresh() {
        loadOrderSummary();
    }

    /**
     * Get total billing amount
     */
    public double getTotalBilling() {
        double total = 0.0;
        List<CartItem> items = cartService.getItems();

        if (items != null) {
            for (CartItem item : items) {
                total += item.getUnitPrice() * item.getQuantity(); // FIXED: was getPrice()
            }
        }

        return total;
    }

    /**
     * Get total quantity
     */
    public int getTotalQuantity() {
        int total = 0;
        List<CartItem> items = cartService.getItems();

        if (items != null) {
            for (CartItem item : items) {
                total += item.getQuantity();
            }
        }

        return total;
    }

    /**
     * Update display with specific values (for manual updates)
     */
    public void updateDisplay(String productName, String model, int quantity, double price) {
        if (productNameLabel != null) {
            productNameLabel.setText(productName);
        }
        if (modelLabel != null) {
            modelLabel.setText(model);
        }
        if (quantityLabel != null) {
            quantityLabel.setText(String.valueOf(quantity));
        }
        if (totalPriceLabel != null) {
            totalPriceLabel.setText(String.format("$%.0f", price));
        }
        if (totalBillingLabel != null) {
            totalBillingLabel.setText(String.format("$%.0f/-", price));
        }
    }
}