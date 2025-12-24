package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.dao.UserDAO;
import com.num.edu.pos_computer_num.model.User;
import com.num.edu.pos_computer_num.service.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

/**
 * ManageAccessController - COMPLETE WITH EMOJI
 * Admin-only page for managing user roles and permissions
 */
public class ManageAccessController {

    @FXML private ListView<User> userListView;
    @FXML private Label selectedUserLabel;
    @FXML private ComboBox<String> roleComboBox;

    @FXML private CheckBox canViewSales;
    @FXML private CheckBox canManageProducts;
    @FXML private CheckBox canManageStaff;
    @FXML private CheckBox canManageOrders;
    @FXML private CheckBox canManageCustomers;

    private UserDAO userDAO;
    private User currentUser;
    private User selectedUser;

    @FXML
    public void initialize() {
        userDAO = new UserDAO();
        currentUser = SessionManager.getInstance().getCurrentUser();

        // Check if user is admin
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            showError("Access Denied", "Only administrators can access this page.");
            return;
        }

        setupRoleComboBox();
        setupUserList();
        loadUsers();
        setupPermissionListeners();
    }

    /**
     * Setup role dropdown
     */
    private void setupRoleComboBox() {
        roleComboBox.setItems(FXCollections.observableArrayList(
                "👑 ADMIN",
                "📊 MANAGER",
                "💰 CASHIER"
        ));

        roleComboBox.setOnAction(e -> {
            if (selectedUser != null) {
                updatePermissionsBasedOnRole();
            }
        });
    }

    /**
     * Setup user list with custom cells
     */
    private void setupUserList() {
        userListView.setCellFactory(list -> new ListCell<User>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                if (empty || user == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    HBox card = createUserCard(user);
                    setGraphic(card);
                    setText(null);
                }
            }
        });

        userListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedUser = newVal;
                loadUserPermissions();
            }
        });
    }

    /**
     * Create user card for list
     */
    private HBox createUserCard(User user) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: white; " +
                "-fx-background-radius: 10; " +
                "-fx-padding: 15; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 8, 0, 0, 2);");
        card.setPadding(new Insets(12));

        // Avatar
        Label avatar = new Label(getRoleEmoji(user.getRole()));
        avatar.setStyle("-fx-font-size: 24px; " +
                "-fx-background-color: " + getRoleColor(user.getRole()) + "; " +
                "-fx-background-radius: 50; " +
                "-fx-min-width: 40; " +
                "-fx-min-height: 40; " +
                "-fx-alignment: center;");

        // Info
        VBox info = new VBox(4);
        Label nameLabel = new Label(user.getFullName());
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label roleLabel = new Label(user.getRole());
        roleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        info.getChildren().addAll(nameLabel, roleLabel);

        card.getChildren().addAll(avatar, info);

        // Hover effect
        card.setOnMouseEntered(e ->
                card.setStyle("-fx-background-color: #f8fafc; " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 15; " +
                        "-fx-cursor: hand; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 12, 0, 0, 4);")
        );
        card.setOnMouseExited(e ->
                card.setStyle("-fx-background-color: white; " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 15; " +
                        "-fx-cursor: hand; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 8, 0, 0, 2);")
        );

        return card;
    }

    /**
     * Load all users
     */
    private void loadUsers() {
        try {
            List<User> users = userDAO.getAll();
            userListView.setItems(FXCollections.observableArrayList(users));
        } catch (SQLException e) {
            showError("Error", "Failed to load users: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Load permissions for selected user
     */
    private void loadUserPermissions() {
        if (selectedUser == null) return;

        selectedUserLabel.setText(selectedUser.getFullName() + " - " + selectedUser.getRole());

        // Set role
        String role = selectedUser.getRole();
        if ("ADMIN".equalsIgnoreCase(role)) {
            roleComboBox.setValue("👑 ADMIN");
        } else if ("MANAGER".equalsIgnoreCase(role)) {
            roleComboBox.setValue("📊 MANAGER");
        } else {
            roleComboBox.setValue("💰 CASHIER");
        }

        updatePermissionsBasedOnRole();
    }

    /**
     * Update permissions based on role
     */
    private void updatePermissionsBasedOnRole() {
        String role = roleComboBox.getValue();

        if (role == null) return;

        if (role.contains("ADMIN")) {
            // Admin has all permissions
            canViewSales.setSelected(true);
            canManageProducts.setSelected(true);
            canManageStaff.setSelected(true);
            canManageOrders.setSelected(true);
            canManageCustomers.setSelected(true);

            // Disable checkboxes (admin always has full access)
            setPermissionsDisabled(true);

        } else if (role.contains("MANAGER")) {
            // Manager has most permissions except staff
            canViewSales.setSelected(true);
            canManageProducts.setSelected(true);
            canManageStaff.setSelected(false);
            canManageOrders.setSelected(true);
            canManageCustomers.setSelected(true);

            setPermissionsDisabled(false);

        } else { // CASHIER
            // Cashier has limited permissions
            canViewSales.setSelected(false);
            canManageProducts.setSelected(false);
            canManageStaff.setSelected(false);
            canManageOrders.setSelected(true);
            canManageCustomers.setSelected(false);

            setPermissionsDisabled(false);
        }
    }

    /**
     * Setup permission change listeners
     */
    private void setupPermissionListeners() {
        // You can add listeners here if you want custom behavior
        // when permissions are manually changed
    }

    /**
     * Save access changes
     */
    @FXML
    private void handleSaveAccess() {
        if (selectedUser == null) {
            showWarning("No User Selected", "Please select a user first.");
            return;
        }

        // Prevent admins from removing their own admin role
        if (selectedUser.getId() == currentUser.getId() &&
                !roleComboBox.getValue().contains("ADMIN")) {
            showError("Access Denied", "You cannot remove your own admin role!");
            return;
        }

        try {
            // Extract role from combo box value
            String newRole = extractRole(roleComboBox.getValue());

            // Confirm change
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirm Role Change");
            confirm.setHeaderText("Change " + selectedUser.getFullName() + "'s role?");
            confirm.setContentText("New role: " + newRole + "\n\nThis will take effect immediately.");

            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                // Update user role
                selectedUser.setRole(newRole);
                userDAO.update(selectedUser);

                showSuccess("✅ Success",
                        selectedUser.getFullName() + "'s role has been updated to " + newRole);

                // Reload users
                loadUsers();
            }

        } catch (SQLException e) {
            showError("Error", "Failed to update user: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Extract role name from emoji + text
     */
    private String extractRole(String comboValue) {
        if (comboValue == null) return "CASHIER";

        if (comboValue.contains("ADMIN")) return "ADMIN";
        if (comboValue.contains("MANAGER")) return "MANAGER";
        return "CASHIER";
    }

    /**
     * Get emoji for role
     */
    private String getRoleEmoji(String role) {
        if (role == null) return "👤";

        switch (role.toUpperCase()) {
            case "ADMIN":
                return "👑";
            case "MANAGER":
                return "📊";
            case "CASHIER":
                return "💰";
            default:
                return "👤";
        }
    }

    /**
     * Get color for role
     */
    private String getRoleColor(String role) {
        if (role == null) return "#94a3b8";

        switch (role.toUpperCase()) {
            case "ADMIN":
                return "#f093fb";
            case "MANAGER":
                return "#4facfe";
            case "CASHIER":
                return "#667eea";
            default:
                return "#94a3b8";
        }
    }

    /**
     * Enable/disable permission checkboxes
     */
    private void setPermissionsDisabled(boolean disabled) {
        canViewSales.setDisable(disabled);
        canManageProducts.setDisable(disabled);
        canManageStaff.setDisable(disabled);
        canManageOrders.setDisable(disabled);
        canManageCustomers.setDisable(disabled);
    }

    /**
     * Show alerts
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