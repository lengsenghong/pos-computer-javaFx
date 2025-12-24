package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.dao.CategoryDAO;
import com.num.edu.pos_computer_num.dao.ProductDAO;
import com.num.edu.pos_computer_num.model.CartItem;
import com.num.edu.pos_computer_num.model.Category;
import com.num.edu.pos_computer_num.model.Product;
import com.num.edu.pos_computer_num.service.CartService;
import com.num.edu.pos_computer_num.service.SessionManager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MenuController {

    @FXML private TextField searchField;
    @FXML private Label cartCountLabel;
    @FXML private HBox categoryTilesContainer;
    @FXML private FlowPane productsContainer;

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final CartService cartService = CartService.getInstance();

    private List<Product> allProducts = new ArrayList<>();
    private List<Category> allCategories = new ArrayList<>();

    private String activeCategory = "All";

    // ============================================================
    // INITIALIZE
    // ============================================================

    @FXML
    public void initialize() {
        loadCategories();
        loadProducts();
        updateCartBadge();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
    }

    // ============================================================
    // CATEGORY TILES
    // ============================================================

    private void loadCategories() {
        try {
            allCategories = categoryDAO.getAll();
        } catch (Exception ignored) {}

        categoryTilesContainer.getChildren().clear();

        // ALL tile
        int totalCount = 0;
        try { totalCount = productDAO.getTotalCount(); } catch (Exception ignored) {}

        categoryTilesContainer.getChildren().add(createCategoryTile("All", totalCount));

        // Real categories
        for (Category c : allCategories) {
            int count = 0;
            try { count = productDAO.getByCategory(c.getId()).size(); } catch (Exception ignored) {}
            categoryTilesContainer.getChildren().add(createCategoryTile(c.getName(), count));
        }

        highlightActiveCategory();
    }

    private VBox createCategoryTile(String name, int count) {

        VBox tile = new VBox(5);
        tile.setAlignment(Pos.CENTER);
        tile.setPrefSize(140, 70);

        Label title = new Label(name);
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Label countLabel = new Label(count + " items");
        countLabel.setStyle("-fx-font-size: 12px;");

        tile.getChildren().addAll(title, countLabel);

        tile.setOnMouseClicked(e -> {
            activeCategory = name;
            highlightActiveCategory();
            applyFilters();
        });

        return tile;
    }

    private void highlightActiveCategory() {
        categoryTilesContainer.getChildren().forEach(node -> {
            VBox tile = (VBox) node;

            Label title = (Label) tile.getChildren().get(0);
            Label count = (Label) tile.getChildren().get(1);

            boolean active = title.getText().equalsIgnoreCase(activeCategory);

            if (active) {
                tile.setStyle("-fx-background-color: #0ea5e9; -fx-background-radius: 10;");
                title.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
                count.setStyle("-fx-text-fill: white;");
            } else {
                tile.setStyle("-fx-background-color: #dbeafe; -fx-background-radius: 10;");
                title.setStyle("-fx-text-fill: #1e3a8a; -fx-font-weight: bold;");
                count.setStyle("-fx-text-fill: #1e3a8a;");
            }
        });
    }

    // ============================================================
    // PRODUCT LIST
    // ============================================================

    private void loadProducts() {
        try {
            allProducts = productDAO.getAll();
            renderProducts(allProducts);
        } catch (Exception e) {
            showError("Failed to load products");
        }
    }

    private void renderProducts(List<Product> products) {
        productsContainer.getChildren().clear();

        for (Product product : products) {
            productsContainer.getChildren().add(createProductCard(product));
        }
    }

    private VBox createProductCard(Product product) {

        VBox card = new VBox(10);
        card.setPrefWidth(250);
        card.setStyle("""
                -fx-background-color: white;
                -fx-background-radius: 12;
                -fx-padding: 15;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);
                """);

        // Image
        ImageView img = new ImageView();
        img.setFitWidth(180);
        img.setFitHeight(120);
        img.setPreserveRatio(true);

        try {
            img.setImage(new Image(product.getImagePath(), true));
        } catch (Exception e) {
            img.setImage(new Image("https://via.placeholder.com/160"));
        }

        // Name
        Label name = new Label(product.getName());
        name.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        name.setWrapText(true);

        // Brand
        Label brand = new Label(product.getBrand());
        brand.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12px;");
        brand.setWrapText(true);

        // Stock indicator
        Label stock;
        if (product.getStock() == 0) {
            stock = new Label("Out of stock");
            stock.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
        } else if (product.getStock() <= 10) {
            stock = new Label(product.getStock() + " left");
            stock.setStyle("-fx-text-fill: #f59e0b; -fx-font-weight: bold;");
        } else {
            stock = new Label(product.getStock() + " in stock");
            stock.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
        }

        // Price
        Label price = new Label("$" + String.format("%.2f", product.getUnitPrice()));
        price.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Buttons
        HBox actionBox = new HBox(10);
        actionBox.setAlignment(Pos.CENTER);

        Button buyBtn = new Button("Buy");
        buyBtn.setStyle("""
                -fx-background-color: #16a34a;
                -fx-text-fill: white;
                -fx-background-radius: 8;
                -fx-padding: 6 20;
                """);
        buyBtn.setOnAction(e -> handleBuy(product));

        Button cartBtn = new Button("Add to Cart");
        cartBtn.setStyle("""
                -fx-background-color: #0ea5e9;
                -fx-text-fill: white;
                -fx-background-radius: 8;
                -fx-padding: 6 20;
                """);
        cartBtn.setOnAction(e -> handleAddToCart(product));

        if (product.getStock() == 0) {
            buyBtn.setDisable(true);
            cartBtn.setDisable(true);
        }

        actionBox.getChildren().addAll(buyBtn, cartBtn);

        card.getChildren().addAll(img, name, brand, stock, price, actionBox);

        // Open detail page
        card.setOnMouseClicked(e -> openProductDetail(product));

        return card;
    }

    // ============================================================
    // FILTER SYSTEM
    // ============================================================

    private void applyFilters() {

        String keyword = searchField.getText().toLowerCase().trim();

        List<Product> filtered = new ArrayList<>();

        for (Product p : allProducts) {

            boolean matchesCategory =
                    activeCategory.equalsIgnoreCase("All") ||
                            p.getCategoryName().equalsIgnoreCase(activeCategory);

            boolean matchesSearch =
                    keyword.isEmpty() ||
                            p.getName().toLowerCase().contains(keyword) ||
                            p.getBrand().toLowerCase().contains(keyword);

            if (matchesCategory && matchesSearch) filtered.add(p);
        }

        renderProducts(filtered);
    }

    // ============================================================
    // CART
    // ============================================================

    private void updateCartBadge() {
        int count = cartService.getItemCount();
        cartCountLabel.setVisible(count > 0);
        cartCountLabel.setText(String.valueOf(count));
    }

    private void handleAddToCart(Product p) {
        if (p.getStock() == 0) {
            showError("Out of stock.");
            return;
        }

        cartService.addItem(new CartItem(
                p.getId(), p.getName(), p.getBrand(), p.getSku(),
                p.getUnitPrice(), 1, p.getImagePath(), p.getStock()
        ));

        updateCartBadge();
        showInfo("Added to cart: " + p.getName());
    }

    private void handleBuy(Product p) {
        if (p.getStock() == 0) { showError("Out of stock!"); return; }

        cartService.clearCart();
        handleAddToCart(p);
        openCheckout();
    }

    @FXML
    private void handleCart() {
        if (cartService.isEmpty()) {
            showInfo("Cart is empty.");
            return;
        }
        openCheckout();
    }

    private void openCheckout() {
        try {

            URL url = getClass().getResource("/fxml/checkout.fxml");
            if (url == null) { showError("checkout.fxml not found!"); return; }

            Parent root = FXMLLoader.load(url);
            Stage stage = new Stage();
            stage.setScene(new Scene(root, 1200, 800));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Checkout");
            stage.showAndWait();

            updateCartBadge();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Failed to open checkout.");
        }
    }

    // ============================================================
    // PRODUCT DETAIL PAGE
    // ============================================================

    private void openProductDetail(Product product) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/product_detail.fxml"));
            Parent root = loader.load();

            ProductDetailController controller = loader.getController();
            controller.setProduct(product);

            Stage stage = new Stage();
            stage.setScene(new Scene(root, 650, 900));
            stage.setTitle("Product Detail");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            updateCartBadge();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Cannot open product detail.");
        }
    }

    // ============================================================
    // NAVIGATION (DASHBOARD, PROFILE...)
    // ============================================================

    @FXML
    private void handleDashboard() { navigate("/fxml/dashboard.fxml", "Dashboard", 1400, 900); }

    @FXML
    private void handleProfile() { navigate("/fxml/profile.fxml", "Profile", 1200, 800); }

    @FXML
    private void handleOrders() { navigate("/fxml/orders.fxml", "Orders", 1400, 800); }

    @FXML
    private void handleSettings() { navigate("/fxml/settings.fxml", "Settings", 1400, 800); }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().clearSession();
        navigate("/fxml/login.fxml", "Login", 1100, 700);
    }

    private void navigate(String fxmlPath, String title, int width, int height) {
        try {

            URL url = getClass().getResource(fxmlPath);
            if (url == null) {
                showError("FXML missing: " + fxmlPath);
                return;
            }

            Parent root = FXMLLoader.load(url);

            Stage stage = (Stage) searchField.getScene().getWindow();
            Scene scene = new Scene(root, width, height);

            scene.getStylesheets().add(
                    getClass().getResource("/css/styles.css").toExternalForm()
            );

            stage.setScene(scene);
            stage.setTitle(title);

        } catch (Exception e) {
            e.printStackTrace();
            showError("Navigation failed!");
        }
    }

    // ============================================================
    // UTILITIES
    // ============================================================

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.show();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.show();
    }
}
