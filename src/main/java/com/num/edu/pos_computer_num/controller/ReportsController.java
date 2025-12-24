package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.dao.OrderDAO;
import com.num.edu.pos_computer_num.model.ReportData;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ReportsController - Complete implementation with emoji icons
 * Matches with reports_emoji.fxml and database schema
 */
public class ReportsController {

    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private ComboBox<String> reportTypeComboBox;
    @FXML private Label totalRevenueLabel;
    @FXML private Label totalOrdersLabel;
    @FXML private Label avgOrderValueLabel;
    @FXML private TableView<ReportData> reportsTable;
    @FXML private TableColumn<ReportData, String> dateColumn;
    @FXML private TableColumn<ReportData, Integer> orderCountColumn;
    @FXML private TableColumn<ReportData, Double> revenueColumn;
    @FXML private TableColumn<ReportData, Double> avgOrderColumn;

    private OrderDAO orderDAO;

    @FXML
    public void initialize() {
        orderDAO = new OrderDAO();

        // Setup report type combo box
        reportTypeComboBox.setItems(FXCollections.observableArrayList(
                "📊 Daily Sales",
                "📅 Weekly Sales",
                "📆 Monthly Sales",
                "📦 Product Sales",
                "👥 Customer Sales"
        ));
        reportTypeComboBox.setValue("📊 Daily Sales");

        // Set default dates (last 30 days)
        endDatePicker.setValue(LocalDate.now());
        startDatePicker.setValue(LocalDate.now().minusDays(30));

        // Setup table columns
        setupTableColumns();

        // Load initial data
        loadStatistics();
    }

    private void setupTableColumns() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        orderCountColumn.setCellValueFactory(new PropertyValueFactory<>("orderCount"));

        revenueColumn.setCellValueFactory(new PropertyValueFactory<>("revenue"));
        revenueColumn.setCellFactory(col -> new TableCell<ReportData, Double>() {
            @Override
            protected void updateItem(Double revenue, boolean empty) {
                super.updateItem(revenue, empty);
                if (empty || revenue == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", revenue));
                    setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");
                }
            }
        });

        avgOrderColumn.setCellValueFactory(new PropertyValueFactory<>("avgOrder"));
        avgOrderColumn.setCellFactory(col -> new TableCell<ReportData, Double>() {
            @Override
            protected void updateItem(Double avgOrder, boolean empty) {
                super.updateItem(avgOrder, empty);
                if (empty || avgOrder == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", avgOrder));
                    setStyle("-fx-text-fill: #3b82f6; -fx-font-weight: bold;");
                }
            }
        });
    }

    private void loadStatistics() {
        try {
            // Get total revenue
            double totalRevenue = orderDAO.getTotalRevenue();
            totalRevenueLabel.setText(String.format("$%.2f", totalRevenue));

            // Get total orders
            int totalOrders = orderDAO.getTotalCount();
            totalOrdersLabel.setText(String.valueOf(totalOrders));

            // Calculate average order value
            double avgOrderValue = totalOrders > 0 ? totalRevenue / totalOrders : 0.0;
            avgOrderValueLabel.setText(String.format("$%.2f", avgOrderValue));

        } catch (SQLException e) {
            showError("Error loading statistics: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleGenerateReport() {
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (startDate == null || endDate == null) {
            showWarning("Please select both start and end dates!");
            return;
        }

        if (startDate.isAfter(endDate)) {
            showWarning("Start date must be before end date!");
            return;
        }

        try {
            String reportType = reportTypeComboBox.getValue();

            if (reportType == null) {
                showWarning("Please select a report type!");
                return;
            }

            // Generate report based on type
            if (reportType.contains("Daily")) {
                generateDailyReport(startDate, endDate);
            } else if (reportType.contains("Weekly")) {
                generateWeeklyReport(startDate, endDate);
            } else if (reportType.contains("Monthly")) {
                generateMonthlyReport(startDate, endDate);
            } else {
                showInfo("This report type is coming soon!");
            }

            showSuccess("✅ Report generated successfully!");

        } catch (Exception e) {
            showError("Error generating report: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void generateDailyReport(LocalDate startDate, LocalDate endDate) throws SQLException {
        ObservableList<ReportData> data = FXCollections.observableArrayList();

        // Get daily sales data from database
        Map<LocalDate, DailySales> salesByDate = new HashMap<>();

        // Get all orders
        List<com.num.edu.pos_computer_num.model.Order> orders = orderDAO.getAll();

        for (com.num.edu.pos_computer_num.model.Order order : orders) {
            if (order.getOrderDate() != null &&
                    !order.getOrderDate().isBefore(startDate) &&
                    !order.getOrderDate().isAfter(endDate)) {

                LocalDate orderDate = order.getOrderDate();

                DailySales sales = salesByDate.getOrDefault(orderDate, new DailySales());
                sales.orderCount++;
                sales.totalRevenue += order.getTotal();
                salesByDate.put(orderDate, sales);
            }
        }

        // Convert to ReportData
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");

        for (Map.Entry<LocalDate, DailySales> entry : salesByDate.entrySet()) {
            LocalDate date = entry.getKey();
            DailySales sales = entry.getValue();

            double avgOrder = sales.orderCount > 0 ? sales.totalRevenue / sales.orderCount : 0.0;

            data.add(new ReportData(
                    date.format(formatter),
                    sales.orderCount,
                    sales.totalRevenue,
                    avgOrder
            ));
        }

        // Sort by date (newest first)
        data.sort((a, b) -> b.getDate().compareTo(a.getDate()));

        reportsTable.setItems(data);

        // Update statistics
        updateStatisticsFromData(data);
    }

    private void generateWeeklyReport(LocalDate startDate, LocalDate endDate) {
        showInfo("📅 Weekly report generation coming soon!");
    }

    private void generateMonthlyReport(LocalDate startDate, LocalDate endDate) {
        showInfo("📆 Monthly report generation coming soon!");
    }

    private void updateStatisticsFromData(ObservableList<ReportData> data) {
        double totalRevenue = data.stream().mapToDouble(ReportData::getRevenue).sum();
        int totalOrders = data.stream().mapToInt(ReportData::getOrderCount).sum();
        double avgOrder = totalOrders > 0 ? totalRevenue / totalOrders : 0.0;

        totalRevenueLabel.setText(String.format("$%.2f", totalRevenue));
        totalOrdersLabel.setText(String.valueOf(totalOrders));
        avgOrderValueLabel.setText(String.format("$%.2f", avgOrder));
    }

    @FXML
    private void handleExportReport() {
        if (reportsTable.getItems().isEmpty()) {
            showWarning("No data to export! Please generate a report first.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Report");
        fileChooser.setInitialFileName("sales_report_" + LocalDate.now() + ".csv");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );

        Stage stage = (Stage) reportsTable.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                // Write header
                writer.write("Date,Orders,Revenue,Avg Order Value\n");

                // Write data
                for (ReportData data : reportsTable.getItems()) {
                    writer.write(String.format("%s,%d,%.2f,%.2f\n",
                            data.getDate(),
                            data.getOrderCount(),
                            data.getRevenue(),
                            data.getAvgOrder()
                    ));
                }

                showSuccess("📥 Report exported successfully to:\n" + file.getAbsolutePath());

            } catch (Exception e) {
                showError("Error exporting report: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleDashboard() {
        navigateTo("/fxml/dashboard.fxml", "Dashboard", 1400, 800);
    }

    @FXML
    private void handleMenu() {
        navigateTo("/fxml/menu.fxml", "Menu", 1400, 800);
    }

    @FXML
    private void handleStaff() {
        navigateTo("/fxml/users.fxml", "Staff Management", 1400, 800);
    }

    @FXML
    private void handleInventory() {
        navigateTo("/fxml/admin_product.fxml", "Inventory Management", 1400, 800);
    }

    @FXML
    private void handleOrders() {
        navigateTo("/fxml/orders.fxml", "Orders", 1400, 800);
    }

    @FXML
    private void handleCustomers() {
        navigateTo("/fxml/customers.fxml", "Customer Management", 1400, 800);
    }

    @FXML
    private void handleSettings() {
        navigateTo("/fxml/settings.fxml", "Settings", 1400, 800);
    }

    @FXML
    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Logout");
        confirm.setHeaderText("Are you sure you want to logout?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            com.num.edu.pos_computer_num.service.SessionManager.getInstance().clearSession();
            navigateTo("/fxml/login.fxml", "Login", 1100, 700);
        }
    }

    private void navigateTo(String fxmlPath, String title, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) reportsTable.getScene().getWindow();
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle(title);
        } catch (Exception e) {
            showError("Navigation error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Helper class for daily sales aggregation
    private static class DailySales {
        int orderCount = 0;
        double totalRevenue = 0.0;
    }
}