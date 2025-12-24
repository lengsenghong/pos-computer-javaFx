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

public class ProfileController {

    @FXML private Label usernameLabel;
    @FXML private Label roleLabel;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextArea addressArea;
    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Button saveButton;
    @FXML private Button discardButton;
    @FXML private Button changePasswordButton;

    private UserDAO userDAO;
    private User currentUser;

    @FXML
    public void initialize() {
        userDAO = new UserDAO();
        loadUserProfile();
    }

    private void loadUserProfile() {
        currentUser = SessionManager.getInstance().getCurrentUser();

        if (currentUser != null) {
            usernameLabel.setText(currentUser.getUsername());
            roleLabel.setText(currentUser.getRole());
            fullNameField.setText(currentUser.getFullName());
            emailField.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
            phoneField.setText(currentUser.getPhone() != null ? currentUser.getPhone() : "");
            addressArea.setText(currentUser.getAddress() != null ? currentUser.getAddress() : "");
        }
    }


    @FXML
    private void handleSave() {
        String fullName = fullNameField.getText().trim();

        if (fullName.isEmpty()) {
            showError("Full name cannot be empty!");
            return;
        }

        try {
            currentUser.setFullName(fullName);
            currentUser.setEmail(emailField.getText().trim());
            currentUser.setPhone(phoneField.getText().trim());
            currentUser.setAddress(addressArea.getText().trim());

            userDAO.update(currentUser);
            SessionManager.getInstance().setCurrentUser(currentUser);

            showSuccess("Profile updated successfully!");

        } catch (Exception e) {
            showError("Error updating profile: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDiscard() {
        loadUserProfile();
        currentPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();
        showInfo("Changes discarded");
    }

    @FXML
    private void handleChangePassword() {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showError("Please fill in all password fields");
            return;
        }

        if (newPassword.length() < 6) {
            showError("New password must be at least 6 characters");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            showError("New passwords do not match");
            return;
        }

        try {
            User verifiedUser = userDAO.authenticate(currentUser.getUsername(), currentPassword);

            if (verifiedUser == null) {
                showError("Current password is incorrect");
                return;
            }

            userDAO.changePassword(currentUser.getId(), newPassword);

            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();

            showSuccess("Password changed successfully!");

        } catch (Exception e) {
            showError("Error changing password: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== Navigation Methods (THESE WERE MISSING) ====================

    // ====================== NEW METHODS FOR PROFILE UI ======================

    // Back button (◀)
    @FXML
    private void handleBack() {
        navigateTo("/fxml/dashboard.fxml", "Dashboard - POS System", 1400, 800);
    }

    // Left menu card -> My Profile (reload same page)
    @FXML
    private void handleMyProfile() {
        navigateTo("/fxml/profile.fxml", "My Profile - POS System", 1400, 800);
    }

    // Left menu card -> Manage Access (you can change path later)
    @FXML
    private void handleManageAccess() {
        navigateTo("/fxml/manage_access.fxml", "Manage Access - POS System", 1400, 800);
    }


    @FXML
    private void handleBackToDashboard() {
        navigateTo("fxml/dashboard.fxml", "Dashboard - POS System", 1400, 800);
    }

    @FXML
    private void handleBackToMenu() {
        navigateTo("fxml/menu.fxml", "Menu - POS System", 1400, 800);
    }

    @FXML
    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Logout");
        confirm.setHeaderText("Are you sure you want to logout?");
        confirm.setContentText("You will be returned to the login screen.");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            SessionManager.getInstance().clearSession();
            navigateTo("/fxml/login.fxml", "Login - POS System", 1100, 700);
        }
    }

    // ==================== Utility Methods ====================

    private void navigateTo(String fxmlPath, String title, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) saveButton.getScene().getWindow();
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(getClass().getResource("css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle(title);

        } catch (Exception e) {
            e.printStackTrace();
            showError("Error loading page: " + e.getMessage());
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

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}