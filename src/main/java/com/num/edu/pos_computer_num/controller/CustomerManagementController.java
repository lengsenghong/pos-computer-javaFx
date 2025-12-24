package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.dao.CustomerDAO;
import com.num.edu.pos_computer_num.dao.OrderDAO;
import com.num.edu.pos_computer_num.model.Customer;
import com.num.edu.pos_computer_num.model.Order;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * CustomerManagementController - FIXED VERSION
 * All methods corrected
 */
public class CustomerManagementController {

    @FXML private TableView<Customer> customersTable;
    @FXML private TableColumn<Customer, Integer> idColumn;
    @FXML private TableColumn<Customer, String> nameColumn;
    @FXML private TableColumn<Customer, String> phoneColumn;
    @FXML private TableColumn<Customer, String> emailColumn;
    @FXML private TableColumn<Customer, String> addressColumn;
    @FXML private TableColumn<Customer, Integer> ordersColumn;
    @FXML private TableColumn<Customer, Double> totalSpentColumn;
    @FXML private TableColumn<Customer, Void> actionsColumn;

    @FXML private TextField searchField;
    @FXML private Button addCustomerButton;
    @FXML private Label totalCustomersLabel;
    @FXML private Label activeCustomersLabel;
    @FXML private Label topCustomerLabel;

    // Navigation buttons
    @FXML private Button dashboardButton;
    @FXML private Button menuButton;
    @FXML private Button customersButton;
    @FXML private Button logoutButton;

    private CustomerDAO customerDAO;
    private OrderDAO orderDAO;

    @FXML
    public void initialize() {
        customerDAO = new CustomerDAO();
        orderDAO = new OrderDAO();

        setupTable();
        loadCustomers();
        updateStatistics();
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));

        // ✅ FIXED: Orders count column
        ordersColumn.setCellFactory(col -> new TableCell<Customer, Integer>() {
            @Override
            protected void updateItem(Integer count, boolean empty) {
                super.updateItem(count, empty);
                if (empty) {
                    setText(null);
                } else {
                    Customer customer = getTableView().getItems().get(getIndex());
                    try {
                        // ✅ Get all orders and filter by customer name
                        List<Order> orders = orderDAO.getAll();
                        long orderCount = orders.stream()
                                .filter(o -> customer.getName().equals(o.getCustomerName()))
                                .count();
                        setText(String.valueOf(orderCount));
                    } catch (SQLException e) {
                        setText("0");
                    }
                }
            }
        });

        // ✅ FIXED: Total spent column
        totalSpentColumn.setCellFactory(col -> new TableCell<Customer, Double>() {
            @Override
            protected void updateItem(Double spent, boolean empty) {
                super.updateItem(spent, empty);
                if (empty) {
                    setText(null);
                } else {
                    Customer customer = getTableView().getItems().get(getIndex());
                    try {
                        // ✅ Get all orders and filter by customer name
                        List<Order> orders = orderDAO.getAll();
                        double total = orders.stream()
                                .filter(o -> customer.getName().equals(o.getCustomerName()))
                                .filter(o -> "COMPLETED".equals(o.getOrderStatus())) // ✅ FIXED: getOrderStatus()
                                .mapToDouble(Order::getTotal)
                                .sum();
                        setText("$" + String.format("%.2f", total));

                        // Highlight high-value customers
                        if (total > 1000) {
                            setStyle("-fx-text-fill: #27AE60; -fx-font-weight: bold;");
                        } else if (total > 500) {
                            setStyle("-fx-text-fill: #3498DB; -fx-font-weight: bold;");
                        } else {
                            setStyle("");
                        }
                    } catch (SQLException e) {
                        setText("$0.00");
                    }
                }
            }
        });

        // Actions column with buttons
        actionsColumn.setCellFactory(col -> new TableCell<Customer, Void>() {
            private final Button viewBtn = new Button("View");
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");

            {
                viewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 5 10;");
                editBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 5 10;");
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 5 10;");

                viewBtn.setOnAction(e -> handleViewCustomer(getTableView().getItems().get(getIndex())));
                editBtn.setOnAction(e -> handleEditCustomer(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> handleDeleteCustomer(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    javafx.scene.layout.HBox buttons = new javafx.scene.layout.HBox(5);
                    buttons.getChildren().addAll(viewBtn, editBtn, deleteBtn);
                    setGraphic(buttons);
                }
            }
        });
    }

    private void loadCustomers() {
        try {
            List<Customer> customers = customerDAO.getAll();
            customersTable.setItems(FXCollections.observableArrayList(customers));
        } catch (SQLException e) {
            showError("Error loading customers: " + e.getMessage());
        }
    }

    private void updateStatistics() {
        try {
            List<Customer> customers = customerDAO.getAll();
            List<Order> allOrders = orderDAO.getAll();

            totalCustomersLabel.setText(String.valueOf(customers.size()));

            // Count active customers (those with orders)
            int activeCount = 0;
            Customer topCustomer = null;
            double maxSpent = 0;

            for (Customer customer : customers) {
                // ✅ FIXED: Filter orders by customer name
                List<Order> customerOrders = allOrders.stream()
                        .filter(o -> customer.getName().equals(o.getCustomerName()))
                        .collect(Collectors.toList());

                if (!customerOrders.isEmpty()) {
                    activeCount++;

                    // Calculate total spent - ✅ FIXED: getOrderStatus()
                    double totalSpent = customerOrders.stream()
                            .filter(o -> "COMPLETED".equals(o.getOrderStatus()))
                            .mapToDouble(Order::getTotal)
                            .sum();

                    if (totalSpent > maxSpent) {
                        maxSpent = totalSpent;
                        topCustomer = customer;
                    }
                }
            }

            activeCustomersLabel.setText(String.valueOf(activeCount));

            if (topCustomer != null) {
                topCustomerLabel.setText(topCustomer.getName() + " ($" + String.format("%.2f", maxSpent) + ")");
            } else {
                topCustomerLabel.setText("N/A");
            }

        } catch (SQLException e) {
            showError("Error updating statistics: " + e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadCustomers();
            return;
        }

        try {
            List<Customer> customers = customerDAO.getAll();
            List<Customer> filtered = customers.stream()
                    .filter(c ->
                            c.getName().toLowerCase().contains(keyword.toLowerCase()) ||
                                    c.getPhone().contains(keyword) ||
                                    (c.getEmail() != null && c.getEmail().toLowerCase().contains(keyword.toLowerCase()))
                    )
                    .collect(Collectors.toList());

            customersTable.setItems(FXCollections.observableArrayList(filtered));
        } catch (SQLException e) {
            showError("Error searching customers: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddCustomer() {
        showCustomerDialog(null);
    }

    private void handleEditCustomer(Customer customer) {
        showCustomerDialog(customer);
    }

    private void showCustomerDialog(Customer customer) {
        boolean isEdit = (customer != null);

        Dialog<Customer> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Edit Customer" : "Add New Customer");
        dialog.setHeaderText(isEdit ? "Edit customer information" : "Enter customer information");

        ButtonType saveButtonType = new ButtonType(isEdit ? "Save" : "Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField(isEdit ? customer.getName() : "");
        nameField.setPromptText("Full Name *");

        TextField phoneField = new TextField(isEdit ? customer.getPhone() : "");
        phoneField.setPromptText("Phone Number *");

        TextField emailField = new TextField(isEdit ? (customer.getEmail() != null ? customer.getEmail() : "") : "");
        emailField.setPromptText("Email Address");

        TextArea addressArea = new TextArea(isEdit ? (customer.getAddress() != null ? customer.getAddress() : "") : "");
        addressArea.setPromptText("Address");
        addressArea.setPrefRowCount(3);

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Phone:"), 0, 1);
        grid.add(phoneField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Address:"), 0, 3);
        grid.add(addressArea, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    // Validate
                    if (nameField.getText().trim().isEmpty() || phoneField.getText().trim().isEmpty()) {
                        showError("Name and phone are required!");
                        return null;
                    }

                    Customer c = isEdit ? customer : new Customer();
                    c.setName(nameField.getText().trim());
                    c.setPhone(phoneField.getText().trim());
                    c.setEmail(emailField.getText().trim());
                    c.setAddress(addressArea.getText().trim());

                    if (isEdit) {
                        customerDAO.update(c);
                    } else {
                        customerDAO.save(c);
                    }

                    return c;

                } catch (SQLException e) {
                    showError("Database error: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<Customer> result = dialog.showAndWait();
        if (result.isPresent()) {
            loadCustomers();
            updateStatistics();
            showSuccess(isEdit ? "Customer updated successfully!" : "Customer added successfully!");
        }
    }

    private void handleViewCustomer(Customer customer) {
        try {
            // Show customer details and order history
            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Customer Details");
            dialog.setHeaderText(customer.getName());

            VBox content = new VBox(10);
            content.setPadding(new Insets(20));

            // Customer info
            content.getChildren().addAll(
                    new Label("Customer Information:"),
                    new Label("ID: " + customer.getId()),
                    new Label("Name: " + customer.getName()),
                    new Label("Phone: " + customer.getPhone()),
                    new Label("Email: " + (customer.getEmail() != null ? customer.getEmail() : "N/A")),
                    new Label("Address: " + (customer.getAddress() != null ? customer.getAddress() : "N/A")),
                    new Separator()
            );

            // ✅ FIXED: Get orders by filtering all orders
            List<Order> allOrders = orderDAO.getAll();
            List<Order> customerOrders = allOrders.stream()
                    .filter(o -> customer.getName().equals(o.getCustomerName()))
                    .collect(Collectors.toList());

            content.getChildren().add(new Label("Order History (" + customerOrders.size() + " orders):"));

            if (!customerOrders.isEmpty()) {
                TableView<Order> ordersTable = new TableView<>();
                ordersTable.setPrefHeight(200);

                // ✅ FIXED: Use orderNumber instead of orderCode
                TableColumn<Order, String> codeCol = new TableColumn<>("Order Number");
                codeCol.setCellValueFactory(new PropertyValueFactory<>("orderNumber"));

                TableColumn<Order, Double> totalCol = new TableColumn<>("Total");
                totalCol.setCellValueFactory(new PropertyValueFactory<>("total"));
                totalCol.setCellFactory(col -> new TableCell<Order, Double>() {
                    @Override
                    protected void updateItem(Double total, boolean empty) {
                        super.updateItem(total, empty);
                        setText(empty || total == null ? null : "$" + String.format("%.2f", total));
                    }
                });

                // ✅ FIXED: Use orderStatus instead of status
                TableColumn<Order, String> statusCol = new TableColumn<>("Status");
                statusCol.setCellValueFactory(new PropertyValueFactory<>("orderStatus"));

                ordersTable.getColumns().addAll(codeCol, totalCol, statusCol);
                ordersTable.setItems(FXCollections.observableArrayList(customerOrders));

                content.getChildren().add(ordersTable);

                // ✅ FIXED: Use getOrderStatus()
                double totalSpent = customerOrders.stream()
                        .filter(o -> "COMPLETED".equals(o.getOrderStatus()))
                        .mapToDouble(Order::getTotal)
                        .sum();
                content.getChildren().add(new Label("Total Spent: $" + String.format("%.2f", totalSpent)));
            } else {
                content.getChildren().add(new Label("No orders yet"));
            }

            dialog.getDialogPane().setContent(content);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            dialog.showAndWait();

        } catch (SQLException e) {
            showError("Error loading customer details: " + e.getMessage());
        }
    }

    private void handleDeleteCustomer(Customer customer) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete customer: " + customer.getName() + "?");
        confirm.setContentText("This action cannot be undone!");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            try {
                customerDAO.delete(customer.getId());
                loadCustomers();
                updateStatistics();
                showSuccess("Customer deleted successfully!");
            } catch (SQLException e) {
                showError("Error deleting customer: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefresh() {
        loadCustomers();
        updateStatistics();
        showSuccess("Customers refreshed!");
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
    private void handleCustomers() {
        // Already here
    }

    @FXML
    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Logout");
        confirm.setContentText("Logout?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            com.num.edu.pos_computer_num.service.SessionManager.getInstance().clearSession();
            navigateTo("/fxml/login.fxml", "Login", 1100, 700);
        }
    }

    private void navigateTo(String fxmlPath, String title, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) customersTable.getScene().getWindow();
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle(title);
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    private void showSuccess(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}