package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.dao.UserDAO;
import com.num.edu.pos_computer_num.model.User;
import com.num.edu.pos_computer_num.service.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * SettingsController - WITH EMOJI ICONS
 * User profile management and settings
 */
public class SettingsController {

    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;
    @FXML private TextField firstNameField;
    @FXML private TextField emailField;
    @FXML private TextField addressField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;

    private UserDAO userDAO;
    private User currentUser;

    @FXML
    public void initialize() {
        userDAO = new UserDAO();
        currentUser = SessionManager.getInstance().getCurrentUser();

        if (currentUser != null) {
            loadUserData();
        } else {
            showError("Error", "No user logged in!");
        }
    }

    /**
     * Load current user data into form
     */
    private void loadUserData() {
        userNameLabel.setText(currentUser.getFullName());
        userRoleLabel.setText(formatRole(currentUser.getRole()));
        firstNameField.setText(currentUser.getFullName());
        emailField.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
        addressField.setText(currentUser.getAddress() != null ? currentUser.getAddress() : "");
    }

    /**
     * Format role display
     */
    private String formatRole(String role) {
        if (role == null) return "User";

        switch (role.toUpperCase()) {
            case "ADMIN":
                return "👑 Administrator";
            case "MANAGER":
                return "📊 Manager";
            case "CASHIER":
                return "💰 Cashier";
            default:
                return role;
        }
    }

    /**
     * Save changes
     */
    @FXML
    private void handleSave() {
        try {
            // Validate inputs
            String newName = firstNameField.getText().trim();
            if (newName.isEmpty()) {
                showError("Validation Error", "Name cannot be empty!");
                return;
            }

            // Update user data
            currentUser.setFullName(newName);
            currentUser.setEmail(emailField.getText().trim());
            currentUser.setAddress(addressField.getText().trim());

            // Update password if provided
            String newPassword = newPasswordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (!newPassword.isEmpty() || !confirmPassword.isEmpty()) {
                if (!newPassword.equals(confirmPassword)) {
                    showError("Password Mismatch", "Passwords do not match!");
                    return;
                }

                if (newPassword.length() < 4) {
                    showError("Weak Password", "Password must be at least 4 characters!");
                    return;
                }

                // Change password
                userDAO.changePassword(currentUser.getId(), newPassword);
                showSuccess("✅ Success", "Password updated successfully!");
            }

            // Save user data
            userDAO.update(currentUser);

            // Update session
            SessionManager.getInstance().setCurrentUser(currentUser);

            // Reload display
            loadUserData();
            newPasswordField.clear();
            confirmPasswordField.clear();

            showSuccess("✅ Success", "Profile updated successfully!");

        } catch (SQLException e) {
            showError("Database Error", "Failed to update profile: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Discard changes
     */
    @FXML
    private void handleDiscard() {
        loadUserData();
        newPasswordField.clear();
        confirmPasswordField.clear();
        showInfo("ℹ️ Info", "Changes discarded.");
    }

    /**
     * Navigate to My Profile (already here)
     */
    @FXML
    private void handleMyProfile() {
        // Already on profile page
    }

    /**
     * Navigate to Manage Access
     */
    @FXML
    private void handleManageAccess() {
        // Check if user is admin
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            showError("Access Denied", "Only administrators can access Manage Access page.");
            return;
        }

        navigateTo("/fxml/manage_access.fxml", "Manage Access", 1600, 900);
    }

    /**
     * Navigation helper
     */
    private void navigateTo(String fxmlPath, String title, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) userNameLabel.getScene().getWindow();
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle(title);

        } catch (Exception e) {
            showError("Navigation Error", "Could not open " + title + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Alert helpers
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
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

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}