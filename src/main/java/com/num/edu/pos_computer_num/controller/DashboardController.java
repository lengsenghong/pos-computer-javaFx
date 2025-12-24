package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.Main;
import com.num.edu.pos_computer_num.dao.CustomerDAO;
import com.num.edu.pos_computer_num.dao.OrderDAO;
import com.num.edu.pos_computer_num.dao.ProductDAO;
import com.num.edu.pos_computer_num.model.User;
import com.num.edu.pos_computer_num.service.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * DashboardController - WITH REAL DATABASE DATA
 * Displays actual statistics from database
 */
public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label dateLabel;
    @FXML private Label totalSalesLabel;
    @FXML private Label todayOrdersLabel;
    @FXML private Label totalCustomersLabel;
    @FXML private Label totalProductsLabel;
    @FXML private Label completedOrdersLabel;
    @FXML private Label pendingOrdersLabel;
    @FXML private Label lowStockLabel;

    private OrderDAO orderDAO;
    private CustomerDAO customerDAO;
    private ProductDAO productDAO;

    @FXML
    public void initialize() {
        // Initialize DAOs
        orderDAO = new OrderDAO();
        customerDAO = new CustomerDAO();
        productDAO = new ProductDAO();

        // Load user info
        loadUserInfo();

        // Load real data from database
        loadDashboardData();
    }

    /**
     * Load current user information
     */
    private void loadUserInfo() {
        try {
            User currentUser = SessionManager.getInstance().getCurrentUser();

            if (currentUser != null) {
                String greeting = getGreeting();
                welcomeLabel.setText(greeting + ", " + currentUser.getFullName() + "!");
            } else {
                welcomeLabel.setText("Welcome back!");
            }

            // Set current date
            LocalDate today = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH);
            dateLabel.setText(today.format(formatter));

        } catch (Exception e) {
            System.err.println("Error loading user info: " + e.getMessage());
            welcomeLabel.setText("Welcome back!");
            dateLabel.setText(LocalDate.now().toString());
        }
    }

    /**
     * Get time-based greeting
     */
    private String getGreeting() {
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 12) {
            return "Good morning";
        } else if (hour < 18) {
            return "Good afternoon";
        } else {
            return "Good evening";
        }
    }

    /**
     * Load all dashboard data from database
     */
    private void loadDashboardData() {
        // Run in background to avoid blocking UI
        new Thread(() -> {
            try {
                // Get total revenue (all time)
                double totalRevenue = orderDAO.getTotalRevenue();

                // Get today's orders count
                int todayOrders = orderDAO.getTodayOrdersCount();

                // Get total customers
                int totalCustomers = customerDAO.getTotalCount();

                // Get total products
                int totalProducts = productDAO.getTotalCount();

                // Get today's completed orders
                int completedOrders = orderDAO.getTodayCompletedCount();

                // Get today's pending orders
                int pendingOrders = orderDAO.getTodayPendingCount();

                // Get low stock items count (stock < 10)
                int lowStock = productDAO.getLowStockCount();

                // Update UI on JavaFX thread
                Platform.runLater(() -> {
                    totalSalesLabel.setText("$" + String.format("%,.2f", totalRevenue));
                    todayOrdersLabel.setText(String.valueOf(todayOrders));
                    totalCustomersLabel.setText(String.valueOf(totalCustomers));
                    totalProductsLabel.setText(String.valueOf(totalProducts));
                    completedOrdersLabel.setText(String.valueOf(completedOrders));
                    pendingOrdersLabel.setText(String.valueOf(pendingOrders));
                    lowStockLabel.setText(String.valueOf(lowStock));
                });

            } catch (SQLException e) {
                System.err.println("Error loading dashboard data: " + e.getMessage());
                e.printStackTrace();

                // Show error on UI
                Platform.runLater(() -> {
                    showError("Error loading dashboard data: " + e.getMessage());

                    // Set default values
                    totalSalesLabel.setText("$0.00");
                    todayOrdersLabel.setText("0");
                    totalCustomersLabel.setText("0");
                    totalProductsLabel.setText("0");
                    completedOrdersLabel.setText("0");
                    pendingOrdersLabel.setText("0");
                    lowStockLabel.setText("0");
                });
            }
        }).start();
    }

    /**
     * Refresh dashboard data
     */
    public void refreshData() {
        loadDashboardData();
    }

    // ========================================
    // NAVIGATION HANDLERS
    // ========================================

    @FXML
    private void handleMenu() {
        navigateTo("/fxml/menu.fxml", "Menu", 1600, 900);
    }

    @FXML
    private void handleProducts() {
        navigateTo("/fxml/admin_products.fxml", "Products Management", 1600, 900);
    }

    @FXML
    private void handleReports() {
        navigateTo("/fxml/reports.fxml", "Reports & Analytics", 1400, 800);
    }

    @FXML
    private void handleCustomers() {
        navigateTo("/fxml/customers.fxml", "Customer Management", 1600, 900);
    }

    @FXML
    private void handleOrders() {
        navigateTo("/fxml/orders.fxml", "Order History", 1400, 800);
    }

    @FXML
    private void handleStaff() {
        navigateTo("/fxml/users.fxml", "Staff Management", 1600, 900);
    }

    @FXML
    private void handleSettings() {
        navigateTo("/fxml/settings.fxml", "Settings", 1400, 800);
    }

    /**
     * Navigate to specified page
     */
    private void navigateTo(String fxmlPath, String title, int width, int height) {
        try {
            Main.navigateTo(fxmlPath, title, width, height);
        } catch (Exception e) {
            showError("Navigation error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Show error alert
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Show success alert
     */
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}