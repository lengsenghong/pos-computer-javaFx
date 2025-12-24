package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.dao.CustomerDAO;
import com.num.edu.pos_computer_num.model.Customer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CustomerController - FIXED CASTING
 * No ClassCastException - proper Timestamp handling
 */
public class CustomerController {

    @FXML private TableView<Customer> customersTable;
    @FXML private TableColumn<Customer, Integer> idColumn;
    @FXML private TableColumn<Customer, String> nameColumn;
    @FXML private TableColumn<Customer, String> phoneColumn;
    @FXML private TableColumn<Customer, String> emailColumn;
    @FXML private TableColumn<Customer, String> addressColumn;
    @FXML private TableColumn<Customer, Integer> ordersColumn;
    @FXML private TableColumn<Customer, Double> totalSpentColumn;
    @FXML private TableColumn<Customer, Timestamp> createdColumn;  // ✅ FIXED: Changed to Timestamp
    @FXML private TableColumn<Customer, Void> actionsColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;

    @FXML private Label totalCustomersLabel;
    @FXML private Label activeCustomersLabel;
    @FXML private Label monthlyCustomersLabel;

    @FXML private Label paginationLabel;
    @FXML private Label pageLabel;
    @FXML private Button prevButton;
    @FXML private Button nextButton;

    private CustomerDAO customerDAO;
    private List<Customer> allCustomers;
    private ObservableList<Customer> filteredCustomers;

    // Pagination
    private int currentPage = 1;
    private int pageSize = 10;
    private int totalPages = 1;

    @FXML
    public void initialize() {
        customerDAO = new CustomerDAO();

        setupTable();
        setupFilters();
        loadCustomers();
        updateStatistics();
        updatePagination();

        // Search listener
        if (searchField != null) {
            searchField.textProperty().addListener((obs, old, newVal) -> {
                currentPage = 1;
                filterAndPaginate();
            });
        }
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        ordersColumn.setCellValueFactory(new PropertyValueFactory<>("totalPurchases"));
        totalSpentColumn.setCellValueFactory(new PropertyValueFactory<>("totalSpent"));

        // Format total spent
        totalSpentColumn.setCellFactory(col -> new TableCell<Customer, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText("$" + String.format("%.2f", amount));
                    setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");
                }
            }
        });

        // ✅ FIXED: Format created date with proper Timestamp handling
        createdColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        createdColumn.setCellFactory(col -> new TableCell<Customer, Timestamp>() {  // ✅ Timestamp type
            @Override
            protected void updateItem(Timestamp timestamp, boolean empty) {  // ✅ Timestamp parameter
                super.updateItem(timestamp, empty);
                if (empty || timestamp == null) {
                    setText(null);
                } else {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
                    LocalDateTime dateTime = timestamp.toLocalDateTime();  // ✅ Convert here
                    setText(dateTime.format(formatter));
                }
            }
        });

        // Actions column with emoji buttons
        actionsColumn.setCellFactory(col -> new TableCell<Customer, Void>() {
            private final Button editBtn = new Button("✏️");
            private final Button deleteBtn = new Button("🗑️");
            private final HBox buttons = new HBox(8, editBtn, deleteBtn);

            {
                buttons.setAlignment(Pos.CENTER);

                editBtn.setStyle("-fx-background-color: #3b82f6; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-radius: 6; " +
                        "-fx-padding: 6 12; " +
                        "-fx-cursor: hand;");
                editBtn.setTooltip(new Tooltip("Edit Customer"));

                deleteBtn.setStyle("-fx-background-color: #ef4444; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-radius: 6; " +
                        "-fx-padding: 6 12; " +
                        "-fx-cursor: hand;");
                deleteBtn.setTooltip(new Tooltip("Delete Customer"));

                editBtn.setOnAction(e -> {
                    if (getIndex() < getTableView().getItems().size()) {
                        Customer customer = getTableView().getItems().get(getIndex());
                        handleEditCustomer(customer);
                    }
                });

                deleteBtn.setOnAction(e -> {
                    if (getIndex() < getTableView().getItems().size()) {
                        Customer customer = getTableView().getItems().get(getIndex());
                        handleDeleteCustomer(customer);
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

    private void setupFilters() {
        filterCombo.setItems(FXCollections.observableArrayList(
                "📊 All Customers",
                "✅ Active Only",
                "🛒 With Orders",
                "📅 This Month"
        ));
        filterCombo.setValue("📊 All Customers");
    }

    private void loadCustomers() {
        try {
            allCustomers = customerDAO.getAll();
            filteredCustomers = FXCollections.observableArrayList(allCustomers);
            filterAndPaginate();
        } catch (SQLException e) {
            showError("Error loading customers: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void filterAndPaginate() {
        if (allCustomers == null) return;

        String searchText = searchField != null ? searchField.getText().toLowerCase() : "";
        String filter = filterCombo != null ? filterCombo.getValue() : "📊 All Customers";

        // Filter customers
        List<Customer> tempList = allCustomers.stream()
                .filter(customer -> {
                    // Search filter
                    boolean matchesSearch = searchText.isEmpty() ||
                            (customer.getName() != null && customer.getName().toLowerCase().contains(searchText)) ||
                            (customer.getEmail() != null && customer.getEmail().toLowerCase().contains(searchText)) ||
                            (customer.getPhone() != null && customer.getPhone().toLowerCase().contains(searchText));

                    // Category filter
                    boolean matchesFilter = true;
                    if (filter != null) {
                        if (filter.contains("With Orders")) {
                            matchesFilter = customer.getTotalPurchases() > 0;
                        } else if (filter.contains("This Month")) {
                            LocalDateTime monthAgo = LocalDateTime.now().minusMonths(1);
                            matchesFilter = customer.getCreatedAt() != null &&
                                    customer.isCreatedAfter(monthAgo);
                        }
                    }

                    return matchesSearch && matchesFilter;
                })
                .collect(Collectors.toList());

        filteredCustomers = FXCollections.observableArrayList(tempList);

        // Calculate pagination
        totalPages = (int) Math.ceil((double) filteredCustomers.size() / pageSize);
        if (totalPages == 0) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        // Get page data
        int start = (currentPage - 1) * pageSize;
        int end = Math.min(start + pageSize, filteredCustomers.size());

        List<Customer> pageData = filteredCustomers.subList(start, end);
        customersTable.setItems(FXCollections.observableArrayList(pageData));

        updatePagination();
    }

    private void updatePagination() {
        if (paginationLabel != null && pageLabel != null) {
            int total = filteredCustomers != null ? filteredCustomers.size() : 0;
            int showing = customersTable.getItems().size();

            paginationLabel.setText("Showing " + showing + " of " + total + " customers");
            pageLabel.setText("Page " + currentPage + " of " + totalPages);
        }

        if (prevButton != null) {
            prevButton.setDisable(currentPage <= 1);
        }

        if (nextButton != null) {
            nextButton.setDisable(currentPage >= totalPages);
        }
    }

    private void updateStatistics() {
        if (allCustomers == null) return;

        int total = allCustomers.size();
        long active = allCustomers.stream()
                .filter(c -> c.getTotalPurchases() > 0)
                .count();

        LocalDateTime monthAgo = LocalDateTime.now().minusMonths(1);
        long monthly = allCustomers.stream()
                .filter(c -> c.getCreatedAt() != null && c.isCreatedAfter(monthAgo))
                .count();

        if (totalCustomersLabel != null) {
            totalCustomersLabel.setText(String.valueOf(total));
        }
        if (activeCustomersLabel != null) {
            activeCustomersLabel.setText(String.valueOf(active));
        }
        if (monthlyCustomersLabel != null) {
            monthlyCustomersLabel.setText(String.valueOf(monthly));
        }
    }

    @FXML
    private void handleAddCustomer() {
        Dialog<Customer> dialog = new Dialog<>();
        dialog.setTitle("➕ Add Customer");
        dialog.setHeaderText("Enter customer information");

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone Number");
        TextField emailField = new TextField();
        emailField.setPromptText("Email Address");
        TextArea addressField = new TextArea();
        addressField.setPromptText("Full Address");
        addressField.setPrefRowCount(3);

        grid.add(new Label("👤 Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("📱 Phone:"), 0, 1);
        grid.add(phoneField, 1, 1);
        grid.add(new Label("📧 Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("🏠 Address:"), 0, 3);
        grid.add(addressField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButton) {
                try {
                    Customer customer = new Customer();
                    customer.setName(nameField.getText().trim());
                    customer.setPhone(phoneField.getText().trim());
                    customer.setEmail(emailField.getText().trim());
                    customer.setAddress(addressField.getText().trim());

                    if (customer.getName().isEmpty()) {
                        showError("Name is required!");
                        return null;
                    }

                    customerDAO.save(customer);
                    return customer;
                } catch (SQLException e) {
                    showError("Error saving customer: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(c -> {
            loadCustomers();
            updateStatistics();
            showSuccess("✅ Customer added successfully!");
        });
    }

    private void handleEditCustomer(Customer customer) {
        Dialog<Customer> dialog = new Dialog<>();
        dialog.setTitle("✏️ Edit Customer");
        dialog.setHeaderText("Update customer: " + customer.getName());

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(customer.getName());
        TextField phoneField = new TextField(customer.getPhone());
        TextField emailField = new TextField(customer.getEmail());
        TextArea addressField = new TextArea(customer.getAddress());
        addressField.setPrefRowCount(3);

        grid.add(new Label("👤 Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("📱 Phone:"), 0, 1);
        grid.add(phoneField, 1, 1);
        grid.add(new Label("📧 Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("🏠 Address:"), 0, 3);
        grid.add(addressField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButton) {
                try {
                    customer.setName(nameField.getText().trim());
                    customer.setPhone(phoneField.getText().trim());
                    customer.setEmail(emailField.getText().trim());
                    customer.setAddress(addressField.getText().trim());

                    customerDAO.update(customer);
                    return customer;
                } catch (SQLException e) {
                    showError("Error updating customer: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(c -> {
            loadCustomers();
            showSuccess("✅ Customer updated successfully!");
        });
    }

    private void handleDeleteCustomer(Customer customer) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Customer");
        confirm.setHeaderText("Delete " + customer.getName() + "?");
        confirm.setContentText("🗑️ This action cannot be undone!");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                customerDAO.delete(customer.getId());
                loadCustomers();
                updateStatistics();
                showSuccess("✅ Customer deleted successfully!");
            } catch (SQLException e) {
                showError("Error deleting customer: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleSearch() {
        currentPage = 1;
        filterAndPaginate();
    }

    @FXML
    private void handleFilter() {
        currentPage = 1;
        filterAndPaginate();
    }

    @FXML
    private void handleRefresh() {
        loadCustomers();
        updateStatistics();
        showSuccess("🔄 Refreshed!");
    }

    @FXML
    private void handlePrevPage() {
        if (currentPage > 1) {
            currentPage--;
            filterAndPaginate();
        }
    }

    @FXML
    private void handleNextPage() {
        if (currentPage < totalPages) {
            currentPage++;
            filterAndPaginate();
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