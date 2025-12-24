package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.dao.OrderDAO;
import com.num.edu.pos_computer_num.model.Order;
import com.num.edu.pos_computer_num.model.OrderItem;
import com.num.edu.pos_computer_num.service.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * OrdersController - WITH EMOJI ICONS
 * View and manage all orders
 */
public class OrdersController {

    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, String> orderNumberColumn;
    @FXML private TableColumn<Order, String> customerColumn;
    @FXML private TableColumn<Order, String> cashierColumn;
    @FXML private TableColumn<Order, Double> totalColumn;
    @FXML private TableColumn<Order, String> paymentMethodColumn;
    @FXML private TableColumn<Order, String> paymentStatusColumn;
    @FXML private TableColumn<Order, String> orderStatusColumn;
    @FXML private TableColumn<Order, String> dateColumn;
    @FXML private TableColumn<Order, Void> actionColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilterComboBox;
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;

    @FXML private Label totalOrdersLabel;
    @FXML private Label completedOrdersLabel;
    @FXML private Label pendingOrdersLabel;
    @FXML private Label totalRevenueLabel;

    private OrderDAO orderDAO;
    private List<Order> allOrders;

    @FXML
    public void initialize() {
        orderDAO = new OrderDAO();

        setupTable();
        setupFilters();
        loadOrders();
        updateStatistics();

        // Search listener
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> filterOrders());
        }
    }

    /**
     * Setup table columns
     */
    private void setupTable() {
        orderNumberColumn.setCellValueFactory(new PropertyValueFactory<>("orderNumber"));
        customerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        cashierColumn.setCellValueFactory(new PropertyValueFactory<>("cashierName"));
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("total"));
        paymentMethodColumn.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        paymentStatusColumn.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        orderStatusColumn.setCellValueFactory(new PropertyValueFactory<>("orderStatus"));

        // Format date
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        dateColumn.setCellFactory(column -> new TableCell<Order, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() >= getTableView().getItems().size()) {
                    setText(null);
                } else {
                    Order order = getTableView().getItems().get(getIndex());
                    if (order != null && order.getCreatedAt() != null) {
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm");
                        setText(order.getCreatedAt().toLocalDateTime().format(formatter));
                    }
                }
            }
        });

        // Format total
        totalColumn.setCellFactory(column -> new TableCell<Order, Double>() {
            @Override
            protected void updateItem(Double total, boolean empty) {
                super.updateItem(total, empty);
                if (empty || total == null) {
                    setText(null);
                } else {
                    setText("$" + String.format("%.2f", total));
                    setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");
                }
            }
        });

        // Color payment status
        paymentStatusColumn.setCellFactory(column -> new TableCell<Order, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    if ("PAID".equals(status)) {
                        setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #f59e0b; -fx-font-weight: bold;");
                    }
                }
            }
        });

        // Color order status
        orderStatusColumn.setCellFactory(column -> new TableCell<Order, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    if ("COMPLETED".equals(status)) {
                        setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");
                    } else if ("PENDING".equals(status)) {
                        setStyle("-fx-text-fill: #f59e0b; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
                    }
                }
            }
        });

        // Action buttons with emoji
        actionColumn.setCellFactory(column -> new TableCell<Order, Void>() {
            private final Button viewBtn = new Button("👁️ View");
            private final Button printBtn = new Button("🖨️ Print");
            private final HBox buttons = new HBox(5, viewBtn, printBtn);

            {
                buttons.setAlignment(Pos.CENTER);

                viewBtn.setStyle("-fx-background-color: #3b82f6; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 11px; " +
                        "-fx-padding: 6 12; " +
                        "-fx-background-radius: 6; " +
                        "-fx-cursor: hand;");

                printBtn.setStyle("-fx-background-color: #10b981; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 11px; " +
                        "-fx-padding: 6 12; " +
                        "-fx-background-radius: 6; " +
                        "-fx-cursor: hand;");

                viewBtn.setOnAction(e -> {
                    if (getIndex() < getTableView().getItems().size()) {
                        Order order = getTableView().getItems().get(getIndex());
                        viewOrderDetails(order);
                    }
                });

                printBtn.setOnAction(e -> {
                    if (getIndex() < getTableView().getItems().size()) {
                        Order order = getTableView().getItems().get(getIndex());
                        printInvoice(order);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });
    }

    /**
     * Setup filter dropdowns
     */
    private void setupFilters() {
        statusFilterComboBox.setItems(FXCollections.observableArrayList(
                "All", "PENDING", "COMPLETED", "CANCELLED"
        ));
        statusFilterComboBox.setValue("All");

        statusFilterComboBox.setOnAction(e -> filterOrders());
        fromDatePicker.setOnAction(e -> filterOrders());
        toDatePicker.setOnAction(e -> filterOrders());
    }

    /**
     * Load all orders
     */
    private void loadOrders() {
        try {
            allOrders = orderDAO.getAll();
            ordersTable.setItems(FXCollections.observableArrayList(allOrders));
        } catch (SQLException e) {
            showError("Error loading orders: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Filter orders based on search and filters
     */
    private void filterOrders() {
        if (allOrders == null) return;

        String searchText = searchField != null ? searchField.getText().toLowerCase() : "";
        String statusFilter = statusFilterComboBox != null ? statusFilterComboBox.getValue() : "All";
        LocalDate fromDate = fromDatePicker != null ? fromDatePicker.getValue() : null;
        LocalDate toDate = toDatePicker != null ? toDatePicker.getValue() : null;

        List<Order> filtered = allOrders.stream()
                .filter(order -> {
                    // Search filter
                    boolean matchesSearch = searchText.isEmpty() ||
                            (order.getOrderNumber() != null && order.getOrderNumber().toLowerCase().contains(searchText)) ||
                            (order.getCustomerName() != null && order.getCustomerName().toLowerCase().contains(searchText)) ||
                            (order.getCashierName() != null && order.getCashierName().toLowerCase().contains(searchText));

                    // Status filter
                    boolean matchesStatus = "All".equals(statusFilter) ||
                            (order.getOrderStatus() != null && statusFilter.equals(order.getOrderStatus()));

                    // Date filter
                    boolean matchesDate = true;
                    if (order.getOrderDate() != null) {
                        LocalDate orderDate = order.getOrderDate();
                        if (fromDate != null && orderDate.isBefore(fromDate)) {
                            matchesDate = false;
                        }
                        if (toDate != null && orderDate.isAfter(toDate)) {
                            matchesDate = false;
                        }
                    }

                    return matchesSearch && matchesStatus && matchesDate;
                })
                .collect(Collectors.toList());

        ordersTable.setItems(FXCollections.observableArrayList(filtered));
    }

    /**
     * Update statistics labels
     */
    private void updateStatistics() {
        try {
            if (allOrders == null || allOrders.isEmpty()) {
                totalOrdersLabel.setText("0");
                completedOrdersLabel.setText("0");
                pendingOrdersLabel.setText("0");
                totalRevenueLabel.setText("$0.00");
                return;
            }

            int total = allOrders.size();
            long completed = allOrders.stream()
                    .filter(o -> "COMPLETED".equals(o.getOrderStatus()))
                    .count();
            long pending = allOrders.stream()
                    .filter(o -> "PENDING".equals(o.getOrderStatus()))
                    .count();
            double revenue = allOrders.stream()
                    .filter(o -> "COMPLETED".equals(o.getOrderStatus()))
                    .mapToDouble(Order::getTotal)
                    .sum();

            totalOrdersLabel.setText(String.valueOf(total));
            completedOrdersLabel.setText(String.valueOf(completed));
            pendingOrdersLabel.setText(String.valueOf(pending));
            totalRevenueLabel.setText("$" + String.format("%.2f", revenue));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * View order details
     */
    private void viewOrderDetails(Order order) {
        try {
            // Load full order with items
            Order fullOrder = orderDAO.getById(order.getId());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Order Details");
            alert.setHeaderText("📋 Order #" + fullOrder.getOrderNumber());

            StringBuilder content = new StringBuilder();
            content.append("👤 Customer: ").append(fullOrder.getCustomerName() != null ? fullOrder.getCustomerName() : "Walk-in").append("\n");
            content.append("📱 Phone: ").append(fullOrder.getCustomerPhone() != null ? fullOrder.getCustomerPhone() : "N/A").append("\n");
            content.append("👨‍💼 Cashier: ").append(fullOrder.getCashierName() != null ? fullOrder.getCashierName() : "Unknown").append("\n");
            content.append("💳 Payment: ").append(fullOrder.getPaymentMethod()).append("\n");
            content.append("📊 Status: ").append(fullOrder.getOrderStatus()).append("\n\n");

            content.append("🛒 Items:\n");
            content.append("─────────────────────────────\n");

            if (fullOrder.getItems() != null && !fullOrder.getItems().isEmpty()) {
                for (OrderItem item : fullOrder.getItems()) {
                    content.append(item.getProductName())
                            .append(" x").append(item.getQuantity())
                            .append(" = $").append(String.format("%.2f", item.getSubtotal()))
                            .append("\n");
                }
            }

            content.append("─────────────────────────────\n");
            content.append("💵 Subtotal: $").append(String.format("%.2f", fullOrder.getSubtotal())).append("\n");
            content.append("📊 Tax: $").append(String.format("%.2f", fullOrder.getTax())).append("\n");
            content.append("💰 Total: $").append(String.format("%.2f", fullOrder.getTotal())).append("\n");

            alert.setContentText(content.toString());
            alert.showAndWait();

        } catch (SQLException e) {
            showError("Error loading order details: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Print invoice
     */
    private void printInvoice(Order order) {
        try {
            Order fullOrder = orderDAO.getById(order.getId());

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/invoice.fxml"));
            Parent root = loader.load();

            InvoiceController controller = loader.getController();
            controller.setOrder(fullOrder);

            Stage stage = new Stage();
            stage.setTitle("🖨️ Invoice - " + fullOrder.getOrderNumber());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root, 900, 700));
            stage.showAndWait();

        } catch (Exception e) {
            showError("Error opening invoice: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRefresh() {
        loadOrders();
        updateStatistics();
        showSuccess("✅ Orders refreshed!");
    }

    @FXML
    private void handleClearFilters() {
        if (searchField != null) searchField.clear();
        if (statusFilterComboBox != null) statusFilterComboBox.setValue("All");
        if (fromDatePicker != null) fromDatePicker.setValue(null);
        if (toDatePicker != null) toDatePicker.setValue(null);
        filterOrders();
        showSuccess("🗑️ Filters cleared!");
    }

    // Navigation methods
    @FXML
    private void handleDashboard() {
        navigateTo("/fxml/dashboard.fxml", "Dashboard", 1400, 800);
    }

    @FXML
    private void handleMenu() {
        navigateTo("/fxml/menu.fxml", "Menu", 1600, 900);
    }

    @FXML
    private void handleOrders() {
        // Already on orders page
    }

    @FXML
    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Logout");
        confirm.setHeaderText("🔐 Confirm Logout");
        confirm.setContentText("Are you sure you want to logout?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            SessionManager.getInstance().clearSession();
            navigateTo("/fxml/login.fxml", "Login", 1100, 700);
        }
    }

    private void navigateTo(String fxmlPath, String title, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) ordersTable.getScene().getWindow();
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle(title);

        } catch (Exception e) {
            showError("Navigation error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}