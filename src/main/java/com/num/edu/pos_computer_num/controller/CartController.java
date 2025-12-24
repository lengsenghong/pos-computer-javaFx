package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.model.CartItem;
import com.num.edu.pos_computer_num.service.CartService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.util.List;

/**
 * CartController - FIXED VERSION
 * Works with corrected CartItem (individual fields, no Product object)
 */
public class CartController {

    @FXML private TableView<CartItem> cartTable;
    @FXML private TableColumn<CartItem, Void> imageColumn;
    @FXML private TableColumn<CartItem, String> nameColumn;
    @FXML private TableColumn<CartItem, String> modelColumn;
    @FXML private TableColumn<CartItem, Integer> quantityColumn;
    @FXML private TableColumn<CartItem, Double> priceColumn;
    @FXML private TableColumn<CartItem, Double> totalColumn;
    @FXML private TableColumn<CartItem, Void> actionsColumn;

    @FXML private Label itemCountLabel;
    @FXML private Label subtotalLabel;
    @FXML private Label taxLabel;
    @FXML private Label totalLabel;

    @FXML private Button clearCartButton;
    @FXML private Button continueShoppingButton;
    @FXML private Button proceedCheckoutButton;

    private CartService cartService;

    @FXML
    public void initialize() {
        cartService = CartService.getInstance();
        setupTable();
        loadCart();
        updateTotals();
    }

    private void setupTable() {
        // ✅ FIXED: Product Image Column
        imageColumn.setCellFactory(col -> new TableCell<CartItem, Void>() {
            private final ImageView imageView = new ImageView();

            {
                imageView.setFitWidth(60);
                imageView.setFitHeight(60);
                imageView.setPreserveRatio(true);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    CartItem cartItem = getTableView().getItems().get(getIndex());
                    // ✅ Use getImagePath() directly from CartItem
                    if (cartItem.getImagePath() != null && !cartItem.getImagePath().isEmpty()) {
                        try {
                            imageView.setImage(new Image(cartItem.getImagePath()));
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

        // ✅ FIXED: Product Name
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("productName"));

        // ✅ FIXED: Model/Brand
        modelColumn.setCellValueFactory(new PropertyValueFactory<>("productBrand"));

        // ✅ FIXED: Quantity with +/- buttons
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        quantityColumn.setCellFactory(col -> new TableCell<CartItem, Integer>() {
            private final Button minusBtn = new Button("-");
            private final Label qtyLabel = new Label();
            private final Button plusBtn = new Button("+");
            private final javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(5);

            {
                minusBtn.setStyle("-fx-font-size: 14px; -fx-min-width: 30px; -fx-background-color: #e74c3c; -fx-text-fill: white;");
                plusBtn.setStyle("-fx-font-size: 14px; -fx-min-width: 30px; -fx-background-color: #27ae60; -fx-text-fill: white;");
                qtyLabel.setStyle("-fx-font-size: 14px; -fx-min-width: 40px; -fx-alignment: center; -fx-font-weight: bold;");

                box.setAlignment(javafx.geometry.Pos.CENTER);
                box.getChildren().addAll(minusBtn, qtyLabel, plusBtn);

                minusBtn.setOnAction(e -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    if (item.getQuantity() > 1) {
                        cartService.updateQuantity(item.getProductId(), item.getQuantity() - 1);
                        loadCart();
                    }
                });

                plusBtn.setOnAction(e -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    if (item.getQuantity() < item.getProductStock()) {
                        cartService.updateQuantity(item.getProductId(), item.getQuantity() + 1);
                        loadCart();
                    } else {
                        showError("Cannot add more. Stock limit reached!");
                    }
                });
            }

            @Override
            protected void updateItem(Integer quantity, boolean empty) {
                super.updateItem(quantity, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    qtyLabel.setText(String.valueOf(quantity));
                    setGraphic(box);
                }
            }
        });

        // ✅ FIXED: Unit Price
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        priceColumn.setCellFactory(col -> new TableCell<CartItem, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null ? null : "$" + String.format("%.2f", price));
            }
        });

        // ✅ FIXED: Line Total
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("lineTotal"));
        totalColumn.setCellFactory(col -> new TableCell<CartItem, Double>() {
            @Override
            protected void updateItem(Double total, boolean empty) {
                super.updateItem(total, empty);
                if (empty || total == null) {
                    setText(null);
                } else {
                    setText("$" + String.format("%.2f", total));
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #27AE60;");
                }
            }
        });

        // ✅ FIXED: Actions Column
        actionsColumn.setCellFactory(col -> new TableCell<CartItem, Void>() {
            private final Button removeBtn = new Button("Remove");

            {
                removeBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 5 15;");
                removeBtn.setOnAction(e -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    handleRemoveItem(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : removeBtn);
            }
        });
    }

    private void loadCart() {
        List<CartItem> items = cartService.getCartItems();
        cartTable.setItems(FXCollections.observableArrayList(items));

        itemCountLabel.setText(cartService.getItemCount() + " items");
        updateTotals();

        boolean hasItems = !items.isEmpty();
        clearCartButton.setDisable(!hasItems);
        proceedCheckoutButton.setDisable(!hasItems);
    }

    private void updateTotals() {
        subtotalLabel.setText("$" + String.format("%.2f", cartService.getSubtotal()));
        taxLabel.setText("$" + String.format("%.2f", cartService.getTax()));
        totalLabel.setText("$" + String.format("%.2f", cartService.getTotal()));
    }

    private void handleRemoveItem(CartItem item) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Remove Item");
        confirm.setContentText("Remove " + item.getProductName() + " from cart?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            cartService.removeItem(item.getProductId());
            loadCart();
            showInfo("Item removed from cart");
        }
    }

    @FXML
    private void handleClearCart() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Clear Cart");
        confirm.setContentText("Remove all items from cart?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            cartService.clearCart();
            loadCart();
            showInfo("Cart cleared");
        }
    }

    @FXML
    private void handleContinueShopping() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/menu.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) continueShoppingButton.getScene().getWindow();
            Scene scene = new Scene(root, 1400, 800);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
        } catch (Exception e) {
            showError("Navigation error: " + e.getMessage());
        }
    }

    @FXML
    private void handleProceedCheckout() {
        if (cartService.isEmpty()) {
            showError("Cart is empty!");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/checkout.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) proceedCheckoutButton.getScene().getWindow();
            Scene scene = new Scene(root, 1000, 700);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Checkout");
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    private void showInfo(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }
}