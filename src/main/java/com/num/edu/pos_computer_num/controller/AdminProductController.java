package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.dao.CategoryDAO;
import com.num.edu.pos_computer_num.dao.ProductDAO;
import com.num.edu.pos_computer_num.model.Category;
import com.num.edu.pos_computer_num.model.Product;
import com.num.edu.pos_computer_num.model.User;
import com.num.edu.pos_computer_num.service.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AdminProductController - WITH EMOJI ICONS
 * All icons now use emoji for cross-platform compatibility
 */
public class AdminProductController {

    @FXML private TableView<Product> productsTable;
    @FXML private TableColumn<Product, Void> checkColumn;
    @FXML private TableColumn<Product, Integer> numberColumn;
    @FXML private TableColumn<Product, Void> imageColumn;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, String> brandColumn;
    @FXML private TableColumn<Product, String> skuColumn;
    @FXML private TableColumn<Product, Integer> stockColumn;
    @FXML private TableColumn<Product, String> categoryColumn;
    @FXML private TableColumn<Product, Double> priceColumn;
    @FXML private TableColumn<Product, String> statusColumn;
    @FXML private TableColumn<Product, Void> actionsColumn;
    @FXML private Label userAvatarLabel;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilterCombo;
    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private CheckBox selectAllCheckbox;

    @FXML private HBox categoryContainer;
    @FXML private Label allCountLabel;

    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private List<Product> allProducts;
    private List<Category> categories;

    @FXML
    public void initialize() {
        productDAO = new ProductDAO();
        categoryDAO = new CategoryDAO();

        // Set user avatar
        User currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser != null && userAvatarLabel != null) {
            String fullName = currentUser.getFullName();
            if (fullName != null && !fullName.isEmpty()) {
                userAvatarLabel.setText(fullName.substring(0, 1).toUpperCase());
            } else {
                userAvatarLabel.setText("A");
            }
        }

        setupTable();
        loadCategories();
        loadProducts();
        setupFilters();
    }

    private void setupTable() {
        // Checkbox column
        checkColumn.setCellFactory(col -> new TableCell<>() {
            private final CheckBox checkBox = new CheckBox();

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : checkBox);
            }
        });

        // Number column
        numberColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : String.valueOf(getIndex() + 1));
            }
        });

        // Image column
        imageColumn.setCellFactory(col -> new TableCell<>() {
            private final ImageView imageView = new ImageView();
            {
                imageView.setFitWidth(60);
                imageView.setFitHeight(60);
                imageView.setPreserveRatio(true);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                } else {
                    Product product = getTableView().getItems().get(getIndex());
                    if (product != null && product.getImagePath() != null && !product.getImagePath().isEmpty()) {
                        try {
                            imageView.setImage(new Image(product.getImagePath()));
                        } catch (Exception e) {
                            imageView.setImage(new Image("https://via.placeholder.com/60"));
                        }
                    } else {
                        imageView.setImage(new Image("https://via.placeholder.com/60"));
                    }
                    setGraphic(imageView);
                }
            }
        });

        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        brandColumn.setCellValueFactory(new PropertyValueFactory<>("brand"));
        skuColumn.setCellValueFactory(new PropertyValueFactory<>("sku"));

        stockColumn.setCellValueFactory(new PropertyValueFactory<>("stock"));
        stockColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer stock, boolean empty) {
                super.updateItem(stock, empty);
                if (empty || stock == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(stock + " items");
                    if (stock == 0) {
                        setStyle("-fx-text-fill: #E74C3C; -fx-font-weight: bold;");
                    } else if (stock <= 10) {
                        setStyle("-fx-text-fill: #F39C12; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #27AE60;");
                    }
                }
            }
        });

        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("categoryName"));

        priceColumn.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        priceColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null ? null : "$" + String.format("%.2f", price));
            }
        });

        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    setStyle("ACTIVE".equalsIgnoreCase(status) || "Active".equalsIgnoreCase(status)
                            ? "-fx-text-fill: #0ea5e9; -fx-font-weight: bold;"
                            : "-fx-text-fill: #E74C3C;");
                }
            }
        });

        // Actions column with EMOJI ICONS
        actionsColumn.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button();
            private final Button deleteBtn = new Button();
            private final HBox buttons = new HBox(8, editBtn, deleteBtn);

            {
                // Edit button with emoji
                Label editIcon = new Label("✏️");
                editIcon.setStyle("-fx-font-size: 18px;");
                editBtn.setGraphic(editIcon);
                editBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
                editBtn.setTooltip(new Tooltip("Edit Product"));

                // Delete button with emoji
                Label deleteIcon = new Label("🗑️");
                deleteIcon.setStyle("-fx-font-size: 18px;");
                deleteBtn.setGraphic(deleteIcon);
                deleteBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
                deleteBtn.setTooltip(new Tooltip("Delete Product"));

                // Hover effects
                editBtn.setOnMouseEntered(e -> editIcon.setStyle("-fx-font-size: 20px;"));
                editBtn.setOnMouseExited(e -> editIcon.setStyle("-fx-font-size: 18px;"));

                deleteBtn.setOnMouseEntered(e -> deleteIcon.setStyle("-fx-font-size: 20px;"));
                deleteBtn.setOnMouseExited(e -> deleteIcon.setStyle("-fx-font-size: 18px;"));

                editBtn.setOnAction(e -> {
                    if (getIndex() < getTableView().getItems().size()) {
                        handleEditProduct(getTableView().getItems().get(getIndex()));
                    }
                });

                deleteBtn.setOnAction(e -> {
                    if (getIndex() < getTableView().getItems().size()) {
                        handleDeleteProduct(getTableView().getItems().get(getIndex()));
                    }
                });

                buttons.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });
    }

    private void loadCategories() {
        try {
            categories = categoryDAO.getAll();

            int totalProducts = productDAO.getTotalCount();
            if (allCountLabel != null) {
                allCountLabel.setText(totalProducts + " items");
            }

            if (categoryContainer != null) {
                categoryContainer.getChildren().clear();
                for (Category category : categories) {
                    categoryContainer.getChildren().add(createCategoryTile(category));
                }
            }

        } catch (SQLException e) {
            showError("Error loading categories: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private VBox createCategoryTile(Category category) {
        VBox tile = new VBox(10);
        tile.setAlignment(Pos.CENTER);
        tile.setPrefSize(140, 130);
        tile.setStyle("-fx-background-color: white; " +
                "-fx-background-radius: 14; " +
                "-fx-padding: 20; " +
                "-fx-cursor: hand; " +
                "-fx-border-color: #e5e7eb; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 14; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10,0,0,3);");

        // Use EMOJI for category
        Label icon = new Label(getEmojiForCategory(category.getName()));
        icon.setStyle("-fx-font-size: 36px;");

        Label nameLabel = new Label(category.getName());
        nameLabel.setStyle("-fx-text-fill: #1e293b; -fx-font-size: 15px; -fx-font-weight: bold;");

        try {
            int count = productDAO.getByCategory(category.getId()).size();
            Label countLabel = new Label(count + " items");
            countLabel.setStyle("-fx-text-fill: #64748b; -fx-font-size: 13px;");
            tile.getChildren().addAll(icon, nameLabel, countLabel);
        } catch (SQLException e) {
            tile.getChildren().addAll(icon, nameLabel);
        }

        tile.setOnMouseClicked(e -> filterByCategory(category.getName()));

        // Hover effect
        tile.setOnMouseEntered(e -> tile.setStyle(
                "-fx-background-color: #f8fafc; " +
                        "-fx-background-radius: 14; " +
                        "-fx-padding: 20; " +
                        "-fx-cursor: hand; " +
                        "-fx-border-color: #3b82f6; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 14; " +
                        "-fx-effect: dropshadow(gaussian, rgba(59,130,246,0.3), 15,0,0,5);"
        ));

        tile.setOnMouseExited(e -> tile.setStyle(
                "-fx-background-color: white; " +
                        "-fx-background-radius: 14; " +
                        "-fx-padding: 20; " +
                        "-fx-cursor: hand; " +
                        "-fx-border-color: #e5e7eb; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 14; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10,0,0,3);"
        ));

        return tile;
    }

    /**
     * Get emoji icon for category name
     */
    private String getEmojiForCategory(String name) {
        if (name == null) return "📦";

        switch (name.toLowerCase()) {
            case "laptop":
            case "laptops":
                return "💻";
            case "computer":
            case "computers":
            case "desktop":
                return "🖥️";
            case "mouse":
            case "mice":
                return "🖱️";
            case "keyboard":
            case "keyboards":
                return "⌨️";
            case "ssd":
            case "storage":
            case "hard drive":
                return "💾";
            case "ram":
            case "memory":
                return "🔲";
            case "accessory":
            case "accessories":
            case "cable":
            case "cables":
                return "🔌";
            case "monitor":
            case "monitors":
            case "display":
                return "🖥️";
            case "headphone":
            case "headphones":
            case "audio":
                return "🎧";
            case "phone":
            case "smartphone":
            case "mobile":
                return "📱";
            case "tablet":
            case "tablets":
                return "📱";
            case "camera":
            case "cameras":
                return "📷";
            case "printer":
            case "printers":
                return "🖨️";
            case "network":
            case "networking":
            case "router":
                return "🌐";
            case "gaming":
            case "games":
                return "🎮";
            case "software":
                return "💿";
            case "electronics":
                return "⚡";
            case "clothing":
            case "apparel":
                return "👕";
            case "food":
            case "beverage":
            case "drinks":
                return "🍔";
            case "books":
            case "book":
                return "📚";
            case "toys":
            case "toy":
                return "🧸";
            case "sports":
            case "fitness":
                return "⚽";
            case "home":
            case "furniture":
                return "🏠";
            case "garden":
            case "outdoor":
                return "🌱";
            case "tools":
            case "hardware":
                return "🔧";
            default:
                return "📦";
        }
    }

    private void loadProducts() {
        try {
            allProducts = productDAO.getAll();
            productsTable.setItems(FXCollections.observableArrayList(allProducts));
        } catch (SQLException e) {
            showError("Error loading products: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupFilters() {
        try {
            if (categories != null) {
                List<String> categoryNames = categories.stream()
                        .map(Category::getName)
                        .collect(Collectors.toList());
                categoryNames.add(0, "All Categories");
                categoryFilterCombo.setItems(FXCollections.observableArrayList(categoryNames));
                categoryFilterCombo.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        statusFilterCombo.setItems(FXCollections.observableArrayList("All Status", "ACTIVE", "INACTIVE"));
        statusFilterCombo.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleAddCategory() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add New Category");
        dialog.setHeaderText("Create a new category");
        dialog.setContentText("Category Name:");

        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                try {
                    Category category = new Category();
                    category.setName(name.trim());
                    categoryDAO.save(category);
                    showSuccess("Category added successfully!");
                    loadCategories();
                    setupFilters();
                } catch (SQLException e) {
                    showError("Error adding category: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleAddProduct() {
        showProductDialog(null);
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            productsTable.setItems(FXCollections.observableArrayList(allProducts));
            return;
        }

        try {
            productsTable.setItems(FXCollections.observableArrayList(productDAO.search(keyword)));
        } catch (SQLException e) {
            showError("Search error: " + e.getMessage());
        }
    }

    @FXML
    private void handleNavigateToDashboard() {
        navigateTo("/fxml/dashboard.fxml", "Dashboard", 1400, 800);
    }

    @FXML
    private void handleNavigateToMenu() {
        navigateTo("/fxml/menu.fxml", "Menu", 1400, 800);
    }

    @FXML
    private void handleNavigateToStaff() {
        navigateTo("/fxml/users.fxml", "Staff Management", 1400, 800);
    }

    @FXML
    private void handleNavigateToInvoice() {
        navigateTo("/fxml/invoice.fxml", "Invoice Management", 1400, 800);
    }

    @FXML
    private void handleNavigateToReports() {
        navigateTo("/fxml/reports.fxml", "Reports", 1400, 800);
    }

    @FXML
    private void handleNavigateToOrders() {
        navigateTo("/fxml/orders.fxml", "Orders", 1400, 800);
    }

    @FXML
    private void handleNavigateToCustomer() {
        navigateTo("/fxml/customers.fxml", "Customer Management", 1400, 800);
    }

    @FXML
    private void handleNavigateToSettings() {
        navigateTo("/fxml/settings.fxml", "Settings", 1400, 800);
    }

    @FXML
    private void handleCategoryFilter() {
        applyFilters();
    }

    @FXML
    private void handleStatusFilter() {
        applyFilters();
    }

    private void filterByCategory(String categoryName) {
        List<Product> filtered = "All".equals(categoryName) || "All Categories".equals(categoryName)
                ? allProducts
                : allProducts.stream()
                .filter(p -> p.getCategoryName() != null && categoryName.equalsIgnoreCase(p.getCategoryName()))
                .collect(Collectors.toList());

        applyStatusFilter(filtered);
    }

    private void applyFilters() {
        String selectedCategory = categoryFilterCombo.getSelectionModel().getSelectedItem();
        String selectedStatus = statusFilterCombo.getSelectionModel().getSelectedItem();

        List<Product> filtered = allProducts;

        if (selectedCategory != null && !"All Categories".equals(selectedCategory)) {
            String cat = selectedCategory;
            filtered = filtered.stream()
                    .filter(p -> p.getCategoryName() != null && cat.equalsIgnoreCase(p.getCategoryName()))
                    .collect(Collectors.toList());
        }

        if (selectedStatus != null && !"All Status".equals(selectedStatus)) {
            String status = selectedStatus;
            filtered = filtered.stream()
                    .filter(p -> p.getStatus() != null && status.equalsIgnoreCase(p.getStatus()))
                    .collect(Collectors.toList());
        }

        productsTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private void applyStatusFilter(List<Product> products) {
        String selectedStatus = statusFilterCombo.getSelectionModel().getSelectedItem();

        if (selectedStatus != null && !"All Status".equals(selectedStatus)) {
            String status = selectedStatus;
            products = products.stream()
                    .filter(p -> p.getStatus() != null && status.equalsIgnoreCase(p.getStatus()))
                    .collect(Collectors.toList());
        }

        productsTable.setItems(FXCollections.observableArrayList(products));
    }

    private void handleEditProduct(Product product) {
        showProductDialog(product);
    }

    private void handleDeleteProduct(Product product) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete product: " + product.getName() + "?");
        confirm.setContentText("This action cannot be undone!");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                productDAO.delete(product.getId());
                loadProducts();
                loadCategories();
                showSuccess("Product deleted successfully!");
            } catch (SQLException e) {
                showError("Error deleting product: " + e.getMessage());
            }
        }
    }

    private void showProductDialog(Product product) {
        boolean isEdit = (product != null);

        Dialog<Product> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Edit Product" : "Add New Product");
        dialog.setHeaderText(isEdit ? "Edit product information" : "Enter product information");

        ButtonType saveButtonType = new ButtonType(isEdit ? "Save" : "Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField skuField = new TextField(isEdit ? product.getSku() : "");
        TextField nameField = new TextField(isEdit ? product.getName() : "");
        TextField brandField = new TextField(isEdit ? product.getBrand() : "");
        ComboBox<String> categoryCombo = new ComboBox<>();
        TextField priceField = new TextField(isEdit ? String.valueOf(product.getUnitPrice()) : "");
        TextField stockField = new TextField(isEdit ? String.valueOf(product.getStock()) : "");
        TextArea specArea = new TextArea(isEdit && product.getSpec() != null ? product.getSpec() : "");
        TextField imageField = new TextField(isEdit && product.getImagePath() != null ? product.getImagePath() : "");
        ComboBox<String> statusCombo = new ComboBox<>();

        List<String> categoryNames = categories.stream().map(Category::getName).collect(Collectors.toList());
        categoryCombo.setItems(FXCollections.observableArrayList(categoryNames));
        if (isEdit && product.getCategoryName() != null) {
            categoryCombo.setValue(product.getCategoryName());
        } else if (!categoryNames.isEmpty()) {
            categoryCombo.getSelectionModel().selectFirst();
        }

        statusCombo.setItems(FXCollections.observableArrayList("ACTIVE", "INACTIVE"));
        statusCombo.setValue(isEdit && product.getStatus() != null ? product.getStatus() : "ACTIVE");

        specArea.setPrefRowCount(4);

        grid.add(new Label("SKU:"), 0, 0);
        grid.add(skuField, 1, 0);
        grid.add(new Label("Name:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Brand:"), 0, 2);
        grid.add(brandField, 1, 2);
        grid.add(new Label("Category:"), 0, 3);
        grid.add(categoryCombo, 1, 3);
        grid.add(new Label("Price:"), 0, 4);
        grid.add(priceField, 1, 4);
        grid.add(new Label("Stock:"), 0, 5);
        grid.add(stockField, 1, 5);
        grid.add(new Label("Specifications:"), 0, 6);
        grid.add(specArea, 1, 6);
        grid.add(new Label("Image URL:"), 0, 7);
        grid.add(imageField, 1, 7);
        grid.add(new Label("Status:"), 0, 8);
        grid.add(statusCombo, 1, 8);

        Button browseButton = new Button("Browse...");
        browseButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Product Image");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
            );
            File file = fileChooser.showOpenDialog(dialog.getOwner());
            if (file != null) {
                imageField.setText(file.toURI().toString());
            }
        });
        grid.add(browseButton, 2, 7);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    if (skuField.getText().trim().isEmpty() || nameField.getText().trim().isEmpty()) {
                        showError("SKU and Name are required!");
                        return null;
                    }

                    Product p = isEdit ? product : new Product();
                    p.setSku(skuField.getText().trim());
                    p.setName(nameField.getText().trim());
                    p.setBrand(brandField.getText().trim());

                    String selectedCategory = categoryCombo.getValue();
                    if (selectedCategory != null) {
                        categories.stream()
                                .filter(c -> c.getName().equals(selectedCategory))
                                .findFirst()
                                .ifPresent(cat -> p.setCategoryId(cat.getId()));
                    }

                    p.setUnitPrice(Double.parseDouble(priceField.getText().trim()));
                    p.setStock(Integer.parseInt(stockField.getText().trim()));
                    p.setSpec(specArea.getText().trim());
                    p.setImagePath(imageField.getText().trim());
                    p.setStatus(statusCombo.getValue());

                    if (isEdit) {
                        productDAO.update(p);
                    } else {
                        productDAO.save(p);
                    }

                    return p;

                } catch (NumberFormatException e) {
                    showError("Please enter valid numbers for Price and Stock!");
                    return null;
                } catch (Exception e) {
                    showError("Error saving product: " + e.getMessage());
                    e.printStackTrace();
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(p -> {
            loadProducts();
            loadCategories();
            showSuccess(isEdit ? "Product updated successfully!" : "Product added successfully!");
        });
    }

    @FXML
    private void handleBackToDashboard() {
        navigateTo("/fxml/dashboard.fxml", "Dashboard - POS System", 1400, 800);
    }

    @FXML
    private void handleSidebarLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Logout");
        confirm.setHeaderText("Are you sure you want to logout?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            SessionManager.getInstance().clearSession();
            navigateTo("/fxml/login.fxml", "Login - POS System", 1100, 700);
        }
    }

    private void navigateTo(String fxmlPath, String title, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) productsTable.getScene().getWindow();
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle(title);
        } catch (Exception e) {
            showError("Navigation error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showSuccess(String msg) {
        showAlert(Alert.AlertType.INFORMATION, "Success", msg);
    }

    private void showError(String msg) {
        showAlert(Alert.AlertType.ERROR, "Error", msg);
    }

    private void showInfo(String msg) {
        showAlert(Alert.AlertType.INFORMATION, "Information", msg);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}