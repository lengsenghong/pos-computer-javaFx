package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.dao.CustomerDAO;
import com.num.edu.pos_computer_num.dao.OrderDAO;
import com.num.edu.pos_computer_num.model.CartItem;
import com.num.edu.pos_computer_num.model.Customer;
import com.num.edu.pos_computer_num.model.Order;
import com.num.edu.pos_computer_num.model.OrderItem;
import com.num.edu.pos_computer_num.service.CartService;
import com.num.edu.pos_computer_num.service.SessionManager;
import javafx.animation.FadeTransition;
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
import javafx.util.Duration;

import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * CheckoutController - COMPLETE WITH QR PAYMENT WORKING
 */
public class CheckoutController {

    @FXML private Label cartCountLabel;
    @FXML private VBox cartItemsContainer;
    @FXML private ComboBox<Customer> customerComboBox;
    @FXML private TextField customerNameField;
    @FXML private TextField customerPhoneField;

    // Payment toggles
    @FXML private ToggleButton cashToggle;
    @FXML private ToggleButton cardToggle;
    @FXML private ToggleButton qrToggle;

    // Payment boxes
    @FXML private VBox cashPaymentBox;
    @FXML private VBox cardPaymentBox;
    @FXML private VBox qrPaymentBox;

    // Cash payment fields
    @FXML private TextField cashReceivedField;
    @FXML private Label changeLabel;

    // Card payment fields
    @FXML private TextField cardNumberField;
    @FXML private TextField cardExpiryField;
    @FXML private TextField cardCvvField;

    // QR bank toggles
    @FXML private ToggleButton abaToggle;
    @FXML private ToggleButton acledaToggle;
    @FXML private ToggleButton wingToggle;
    @FXML private ToggleButton khqrToggle;

    // Summary labels
    @FXML private Label subtotalLabel;
    @FXML private Label taxLabel;
    @FXML private Label totalLabel;
    @FXML private Button completeOrderBtn;

    private CartService cartService;
    private CustomerDAO customerDAO;
    private OrderDAO orderDAO;
    private ToggleGroup paymentToggleGroup;
    private ToggleGroup bankToggleGroup;
    private double subtotal = 0.0;
    private double tax = 0.0;
    private double total = 0.0;

    @FXML
    public void initialize() {
        cartService = CartService.getInstance();
        customerDAO = new CustomerDAO();
        orderDAO = new OrderDAO();

        setupPaymentToggle();
        loadCustomers();
        loadCartItems();
        calculateTotals();
        setupValidation();
    }

    /**
     * Setup payment toggle with listeners
     */
    private void setupPaymentToggle() {
        // Create payment method toggle group
        paymentToggleGroup = new ToggleGroup();
        cashToggle.setToggleGroup(paymentToggleGroup);
        cardToggle.setToggleGroup(paymentToggleGroup);
        qrToggle.setToggleGroup(paymentToggleGroup);
        cashToggle.setSelected(true);

        // Create bank selection toggle group
        bankToggleGroup = new ToggleGroup();
        abaToggle.setToggleGroup(bankToggleGroup);
        acledaToggle.setToggleGroup(bankToggleGroup);
        wingToggle.setToggleGroup(bankToggleGroup);
        khqrToggle.setToggleGroup(bankToggleGroup);
        abaToggle.setSelected(true); // Default to ABA

        // Listen for payment method changes
        paymentToggleGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == cashToggle) {
                showCashPayment();
            } else if (newToggle == cardToggle) {
                showCardPayment();
            } else if (newToggle == qrToggle) {
                showQRPayment();
            }
        });
    }

    /**
     * Show cash payment box
     */
    private void showCashPayment() {
        fadeIn(cashPaymentBox);
        fadeOut(cardPaymentBox);
        fadeOut(qrPaymentBox);

        cashToggle.setStyle("-fx-background-color: #38bdf8; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 14; -fx-font-size: 13px; -fx-font-weight: bold;");
        cardToggle.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #0f172a; -fx-background-radius: 10; -fx-padding: 14; -fx-font-size: 13px;");
        qrToggle.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #0f172a; -fx-background-radius: 10; -fx-padding: 14; -fx-font-size: 13px;");
    }

    /**
     * Show card payment box
     */
    private void showCardPayment() {
        fadeOut(cashPaymentBox);
        fadeIn(cardPaymentBox);
        fadeOut(qrPaymentBox);

        cashToggle.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #0f172a; -fx-background-radius: 10; -fx-padding: 14; -fx-font-size: 13px;");
        cardToggle.setStyle("-fx-background-color: #38bdf8; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 14; -fx-font-size: 13px; -fx-font-weight: bold;");
        qrToggle.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #0f172a; -fx-background-radius: 10; -fx-padding: 14; -fx-font-size: 13px;");
    }

    /**
     * Show QR payment box
     */
    private void showQRPayment() {
        fadeOut(cashPaymentBox);
        fadeOut(cardPaymentBox);
        fadeIn(qrPaymentBox);

        cashToggle.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #0f172a; -fx-background-radius: 10; -fx-padding: 14; -fx-font-size: 13px;");
        cardToggle.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #0f172a; -fx-background-radius: 10; -fx-padding: 14; -fx-font-size: 13px;");
        qrToggle.setStyle("-fx-background-color: #38bdf8; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 14; -fx-font-size: 13px; -fx-font-weight: bold;");
    }

    /**
     * Get selected payment method
     */
    private String getPaymentMethod() {
        if (cashToggle.isSelected()) {
            return "CASH";
        } else if (cardToggle.isSelected()) {
            return "CARD";
        } else if (qrToggle.isSelected()) {
            // Get selected bank
            if (abaToggle.isSelected()) return "QR_ABA";
            if (acledaToggle.isSelected()) return "QR_ACLEDA";
            if (wingToggle.isSelected()) return "QR_WING";
            if (khqrToggle.isSelected()) return "QR_KHQR";
            return "QR_ABA"; // Default
        }
        return "CASH";
    }

    private void setupValidation() {
        cashReceivedField.textProperty().addListener((obs, oldVal, newVal) -> calculateChange());
    }

    private void loadCustomers() {
        try {
            List<Customer> customers = customerDAO.getAll();
            customerComboBox.getItems().clear();
            customerComboBox.getItems().addAll(customers);

            customerComboBox.setCellFactory(param -> new ListCell<Customer>() {
                @Override
                protected void updateItem(Customer item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getName() + " - " + item.getPhone());
                }
            });

            customerComboBox.setButtonCell(new ListCell<Customer>() {
                @Override
                protected void updateItem(Customer item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "Select customer" : item.getName() + " - " + item.getPhone());
                }
            });

        } catch (SQLException e) {
            showError("Error loading customers: " + e.getMessage());
        }
    }

    private void loadCartItems() {
        cartItemsContainer.getChildren().clear();
        List<CartItem> items = cartService.getItems();

        if (items.isEmpty()) {
            VBox emptyState = createEmptyState();
            cartItemsContainer.getChildren().add(emptyState);
            if (completeOrderBtn != null) completeOrderBtn.setDisable(true);
            return;
        }

        if (completeOrderBtn != null) completeOrderBtn.setDisable(false);
        cartCountLabel.setText(items.size() + " item" + (items.size() != 1 ? "s" : ""));

        for (CartItem item : items) {
            cartItemsContainer.getChildren().add(createCartItemCard(item));
        }
    }

    private VBox createEmptyState() {
        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-padding: 80; -fx-background-color: white; -fx-background-radius: 12;");

        Label icon = new Label("🛒");
        icon.setStyle("-fx-font-size: 64px;");

        Label msg = new Label("Your cart is empty");
        msg.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #64748b;");

        Label hint = new Label("Add items from the menu to get started");
        hint.setStyle("-fx-font-size: 14px; -fx-text-fill: #94a3b8;");

        box.getChildren().addAll(icon, msg, hint);
        return box;
    }

    private HBox createCartItemCard(CartItem item) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: white; -fx-padding: 18; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 8, 0, 0, 2);");

        ImageView imageView = createProductImage(item);
        VBox infoBox = createProductInfo(item);
        HBox.setHgrow(infoBox, Priority.ALWAYS);
        VBox quantityBox = createQuantityControls(item);
        VBox totalBox = createLineTotal(item);
        Button removeBtn = createRemoveButton(item);

        card.getChildren().addAll(imageView, infoBox, quantityBox, totalBox, removeBtn);
        return card;
    }

    private ImageView createProductImage(CartItem item) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(80);
        imageView.setFitHeight(80);
        imageView.setPreserveRatio(true);
        imageView.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 1);");

        try {
            String imagePath = item.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                    imageView.setImage(new Image(imageFile.toURI().toString()));
                } else {
                    // Try as resource
                    try {
                        imageView.setImage(new Image(imagePath));
                    } catch (Exception ex) {
                        // No image available
                    }
                }
            }
        } catch (Exception e) {
            // No image
        }

        return imageView;
    }

    private VBox createProductInfo(CartItem item) {
        VBox infoBox = new VBox(8);
        infoBox.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(item.getProductName());
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(280);

        Label priceLabel = new Label("$" + String.format("%.2f", item.getUnitPrice()) + " each");
        priceLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        infoBox.getChildren().addAll(nameLabel, priceLabel);
        return infoBox;
    }

    private VBox createQuantityControls(CartItem item) {
        VBox quantityBox = new VBox(8);
        quantityBox.setAlignment(Pos.CENTER);

        Label qtyLabel = new Label("Quantity");
        qtyLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        HBox qtyControls = new HBox(8);
        qtyControls.setAlignment(Pos.CENTER);

        Button minusBtn = new Button("−");
        minusBtn.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #0f172a; " +
                "-fx-background-radius: 8; -fx-min-width: 35; -fx-min-height: 35; " +
                "-fx-font-size: 18px; -fx-font-weight: bold; -fx-cursor: hand;");
        minusBtn.setOnAction(e -> updateQuantity(item, -1));

        Label qtyValueLabel = new Label(String.valueOf(item.getQuantity()));
        qtyValueLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-min-width: 40; -fx-alignment: center;");

        Button plusBtn = new Button("+");
        plusBtn.setStyle("-fx-background-color: #38bdf8; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-min-width: 35; -fx-min-height: 35; " +
                "-fx-font-size: 18px; -fx-font-weight: bold; -fx-cursor: hand;");
        plusBtn.setOnAction(e -> updateQuantity(item, 1));

        qtyControls.getChildren().addAll(minusBtn, qtyValueLabel, plusBtn);
        quantityBox.getChildren().addAll(qtyLabel, qtyControls);

        return quantityBox;
    }

    private VBox createLineTotal(CartItem item) {
        VBox totalBox = new VBox(8);
        totalBox.setAlignment(Pos.CENTER_RIGHT);
        totalBox.setMinWidth(120);

        Label totalLabel = new Label("Total");
        totalLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        Label lineTotalLabel = new Label("$" + String.format("%.2f", item.getLineTotal()));
        lineTotalLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #22c55e;");

        totalBox.getChildren().addAll(totalLabel, lineTotalLabel);
        return totalBox;
    }

    private Button createRemoveButton(CartItem item) {
        Button removeBtn = new Button("✕");
        removeBtn.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #ef4444; " +
                "-fx-background-radius: 8; -fx-min-width: 35; -fx-min-height: 35; " +
                "-fx-font-size: 16px; -fx-font-weight: bold; -fx-cursor: hand;");
        removeBtn.setOnAction(e -> removeItem(item));
        return removeBtn;
    }

    private void updateQuantity(CartItem item, int change) {
        int newQuantity = item.getQuantity() + change;

        if (newQuantity <= 0) {
            removeItem(item);
            return;
        }

        cartService.updateQuantity(item.getProductId(), newQuantity);
        loadCartItems();
        calculateTotals();
    }

    private void removeItem(CartItem item) {
        cartService.removeItem(item.getProductId());
        loadCartItems();
        calculateTotals();
    }

    private void calculateTotals() {
        subtotal = cartService.getSubtotal();
        tax = subtotal * 0.10;
        total = subtotal + tax;

        subtotalLabel.setText("$" + String.format("%.2f", subtotal));
        taxLabel.setText("$" + String.format("%.2f", tax));
        totalLabel.setText("$" + String.format("%.2f", total));
    }

    private void calculateChange() {
        try {
            String cashText = cashReceivedField.getText().trim().replace("$", "");
            if (cashText.isEmpty()) {
                changeLabel.setText("$0.00");
                return;
            }

            double cashReceived = Double.parseDouble(cashText);
            double change = cashReceived - total;

            if (change < 0) {
                changeLabel.setText("-$" + String.format("%.2f", Math.abs(change)));
                changeLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #ef4444;");
            } else {
                changeLabel.setText("$" + String.format("%.2f", change));
                changeLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #22c55e;");
            }
        } catch (NumberFormatException e) {
            changeLabel.setText("Invalid");
        }
    }

    @FXML
    private void handleAddCustomer() {
        String name = customerNameField.getText().trim();
        String phone = customerPhoneField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            showWarning("Please enter customer name and phone!");
            return;
        }

        try {
            Customer customer = new Customer();
            customer.setName(name);
            customer.setPhone(phone);
            customer.setEmail("");
            customer.setAddress("");

            customerDAO.create(customer);
            showSuccess("Customer added!");
            loadCustomers();
            customerComboBox.getSelectionModel().selectLast();
            customerNameField.clear();
            customerPhoneField.clear();

        } catch (SQLException e) {
            showError("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleCompleteOrder() {
        Customer selectedCustomer = customerComboBox.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null) {
            showWarning("Please select a customer!");
            return;
        }

        if (cartService.isEmpty()) {
            showWarning("Cart is empty!");
            return;
        }

        String paymentMethod = getPaymentMethod();

        // Validate payment method
        if (paymentMethod.equals("CASH")) {
            try {
                double cashReceived = Double.parseDouble(cashReceivedField.getText().trim().replace("$", ""));
                if (cashReceived < total) {
                    showWarning("Insufficient payment!");
                    return;
                }
            } catch (NumberFormatException e) {
                showWarning("Please enter valid cash amount!");
                return;
            }
        }

        if (completeOrderBtn != null) completeOrderBtn.setDisable(true);

        try {
            Order order = new Order();
            order.setOrderNumber(orderDAO.generateOrderNumber());
            order.setOrderDate(LocalDate.now());
            order.setCustomerName(selectedCustomer.getName());
            order.setCustomerPhone(selectedCustomer.getPhone());
            order.setCustomerEmail(selectedCustomer.getEmail() != null ? selectedCustomer.getEmail() : "");
            order.setSubtotal(subtotal);
            order.setTax(tax);
            order.setTotal(total);
            order.setPaymentMethod(paymentMethod);  // Now includes QR_ABA, QR_ACLEDA, etc.
            order.setOrderStatus("COMPLETED");
            order.setUserId(SessionManager.getInstance().getCurrentUser().getId());

            List<OrderItem> orderItems = new ArrayList<>();
            for (CartItem cartItem : cartService.getItems()) {
                OrderItem orderItem = new OrderItem();
                orderItem.setProductId(cartItem.getProductId());
                orderItem.setProductName(cartItem.getProductName());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setUnitPrice(cartItem.getUnitPrice());
                orderItem.setLineTotal(cartItem.getLineTotal());
                orderItems.add(orderItem);
            }

            int orderId = orderDAO.createOrder(order, orderItems);
            order.setId(orderId);
            order.setItems(orderItems);

            cartService.clearCart();
            showSuccess("Order completed!\nOrder #" + order.getOrderNumber());
            openInvoiceModal(order);
            handleBack();

        } catch (SQLException e) {
            showError("Error: " + e.getMessage());
            if (completeOrderBtn != null) completeOrderBtn.setDisable(false);
        }
    }

    private void openInvoiceModal(Order order) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/invoice.fxml"));
            Parent root = loader.load();

            InvoiceController controller = loader.getController();
            controller.setOrder(order);

            Stage stage = new Stage();
            stage.setTitle("Invoice - Order #" + order.getOrderNumber());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root, 850, 1000));
            stage.showAndWait();

        } catch (Exception e) {
            showError("Error opening invoice: " + e.getMessage());
        }
    }

    @FXML
    private void handleClearCart() {
        if (cartService.isEmpty()) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Clear cart?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            cartService.clearCart();
            loadCartItems();
            calculateTotals();
        }
    }

    @FXML
    private void handleBack() {
        try {
            Stage stage = (Stage) cartItemsContainer.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void fadeIn(VBox box) {
        box.setVisible(true);
        box.setManaged(true);
        box.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(300), box);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private void fadeOut(VBox box) {
        FadeTransition fade = new FadeTransition(Duration.millis(200), box);
        fade.setFromValue(1);
        fade.setToValue(0);
        fade.setOnFinished(e -> {
            box.setVisible(false);
            box.setManaged(false);
        });
        fade.play();
    }

    private void showSuccess(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).showAndWait();
    }

    private void showWarning(String msg) {
        new Alert(Alert.AlertType.WARNING, msg).showAndWait();
    }
}