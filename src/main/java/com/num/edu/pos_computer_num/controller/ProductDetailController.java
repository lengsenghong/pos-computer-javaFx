package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.model.CartItem;
import com.num.edu.pos_computer_num.model.Product;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * ProductDetailController - FIXED VERSION
 * Works with existing Product model (unitPrice, spec, imagePath)
 */
public class ProductDetailController {

    @FXML private ImageView productImageView;
    @FXML private Label productNameLabel;
    @FXML private Label originalPriceLabel;
    @FXML private Label salePriceLabel;
    @FXML private Label stockLabel;
    @FXML private ProgressBar stockProgressBar;
    @FXML private TextArea descriptionTextArea;
    @FXML private TextField quantityField;
    @FXML private Button decreaseBtn;
    @FXML private Button increaseBtn;
    @FXML private Label maxPurchaseLabel;

    private Product currentProduct;
    private int maxPurchase = 5;

    // Simple static cart (can be replaced with CartManager later)
    private static List<CartItem> shoppingCart = new ArrayList<>();

    @FXML
    public void initialize() {
        // Set default quantity
        quantityField.setText("1");

        // Add quantity validation
        quantityField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                quantityField.setText(oldVal);
            }
        });
    }

    /**
     * Set product to display
     */
    public void setProduct(Product product) {
        this.currentProduct = product;
        if (product != null) {
            displayProductInfo();
        }
    }

    /**
     * Display product information
     */
    private void displayProductInfo() {
        // Product name
        productNameLabel.setText(currentProduct.getName());

        // Price (no discount - just show unit price)
        originalPriceLabel.setVisible(false);
        salePriceLabel.setText("$" + String.format("%.2f", currentProduct.getUnitPrice()));

        // Stock
        int stock = currentProduct.getStock();
        stockLabel.setText("📦 " + stock + " items in stock");

        // Stock progress (max 100)
        double progress = Math.min(stock / 100.0, 1.0);
        stockProgressBar.setProgress(progress);

        // Stock color
        if (stock < 10) {
            stockLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: 600;");
            stockProgressBar.setStyle("-fx-accent: #ef4444;");
        } else if (stock < 30) {
            stockLabel.setStyle("-fx-text-fill: #f59e0b; -fx-font-weight: 600;");
            stockProgressBar.setStyle("-fx-accent: #f59e0b;");
        } else {
            stockLabel.setStyle("-fx-text-fill: #10b981; -fx-font-weight: 600;");
            stockProgressBar.setStyle("-fx-accent: #10b981;");
        }

        // Description (from spec field)
        if (currentProduct.getSpec() != null && !currentProduct.getSpec().isEmpty()) {
            descriptionTextArea.setText(currentProduct.getSpec());
        } else {
            descriptionTextArea.setText("No description available.");
        }

        // Load image
        loadProductImage();

        // Max purchase
        maxPurchase = Math.min(5, stock);
        maxPurchaseLabel.setText("⚠️ Maximum purchase: " + maxPurchase + " items");
    }

    /**
     * Load product image
     */
    private void loadProductImage() {
        try {
            String imagePath = currentProduct.getImagePath();

            if (imagePath != null && !imagePath.isEmpty()) {
                File imageFile = new File(imagePath);

                if (imageFile.exists()) {
                    Image image = new Image(imageFile.toURI().toString());
                    productImageView.setImage(image);
                } else {
                    // Try loading from resources
                    try {
                        Image image = new Image(getClass().getResourceAsStream(imagePath));
                        productImageView.setImage(image);
                    } catch (Exception e) {
                        productImageView.setImage(null);
                    }
                }
            } else {
                productImageView.setImage(null);
            }
        } catch (Exception e) {
            productImageView.setImage(null);
            e.printStackTrace();
        }
    }

    /**
     * Handle decrease quantity
     */
    @FXML
    private void handleDecrease() {
        try {
            int qty = Integer.parseInt(quantityField.getText());
            if (qty > 1) {
                quantityField.setText(String.valueOf(qty - 1));
            }
        } catch (NumberFormatException e) {
            quantityField.setText("1");
        }
    }

    /**
     * Handle increase quantity
     */
    @FXML
    private void handleIncrease() {
        try {
            int qty = Integer.parseInt(quantityField.getText());
            if (qty < maxPurchase) {
                quantityField.setText(String.valueOf(qty + 1));
            } else {
                showWarning("Maximum Quantity",
                        "⚠️ You can only purchase up to " + maxPurchase + " items.");
            }
        } catch (NumberFormatException e) {
            quantityField.setText("1");
        }
    }

    /**
     * Handle buy now - clear cart and go to checkout
     */
    @FXML
    private void handleBuyNow() {
        try {
            int quantity = getValidatedQuantity();
            if (quantity == 0) return;

            // Clear cart and add this item only
            shoppingCart.clear();

            CartItem item = new CartItem(currentProduct, quantity);
            shoppingCart.add(item);

            // Go to checkout
            navigateTo("/fxml/checkout.fxml", "Checkout", 1600, 900);

        } catch (Exception e) {
            showError("Error", "Failed to process: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handle add to cart
     */
    @FXML
    private void handleAddToCart() {
        try {
            int quantity = getValidatedQuantity();
            if (quantity == 0) return;

            // Check if item already in cart
            boolean found = false;
            for (CartItem cartItem : shoppingCart) {
                if (cartItem.getProductId() == currentProduct.getId()) {
                    // Update quantity
                    cartItem.setQuantity(cartItem.getQuantity() + quantity);
                    found = true;
                    break;
                }
            }

            if (!found) {
                CartItem item = new CartItem(currentProduct, quantity);
                shoppingCart.add(item);
            }

            showSuccess("✅ Added to Cart",
                    quantity + "x " + currentProduct.getName() + " added to cart!");

            // Go back to menu
            handleBack(null);

        } catch (Exception e) {
            showError("Error", "Failed to add to cart: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Get shopping cart (for checkout)
     */
    public static List<CartItem> getShoppingCart() {
        return shoppingCart;
    }

    /**
     * Clear shopping cart
     */
    public static void clearShoppingCart() {
        shoppingCart.clear();
    }

    /**
     * Validate quantity
     */
    private int getValidatedQuantity() {
        try {
            int quantity = Integer.parseInt(quantityField.getText());

            if (quantity < 1) {
                showWarning("Invalid Quantity", "Quantity must be at least 1.");
                quantityField.setText("1");
                return 0;
            }

            if (quantity > maxPurchase) {
                showWarning("Maximum Quantity",
                        "⚠️ You can only purchase up to " + maxPurchase + " items.");
                quantityField.setText(String.valueOf(maxPurchase));
                return 0;
            }

            if (quantity > currentProduct.getStock()) {
                showWarning("Insufficient Stock",
                        "❌ Only " + currentProduct.getStock() + " items available.");
                return 0;
            }

            return quantity;

        } catch (NumberFormatException e) {
            showWarning("Invalid Quantity", "Please enter a valid number.");
            quantityField.setText("1");
            return 0;
        }
    }

    /**
     * Handle back button - return to menu
     */
    @FXML
    public void handleBack(ActionEvent actionEvent) {
        navigateTo("/fxml/menu.fxml", "Menu", 1600, 900);
    }

    /**
     * Navigation helper
     */
    private void navigateTo(String fxmlPath, String title, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) productNameLabel.getScene().getWindow();
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle(title);

        } catch (Exception e) {
            showError("Navigation Error", "Could not open " + title);
            e.printStackTrace();
        }
    }

    /**
     * Alert helpers
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}