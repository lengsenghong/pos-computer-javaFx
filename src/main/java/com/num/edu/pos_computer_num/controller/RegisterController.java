package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.dao.UserDAO;
import com.num.edu.pos_computer_num.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * RegisterController - FIXED (save method returns void)
 */
public class RegisterController {

    @FXML private TextField fullNameField;
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private CheckBox termsCheckbox;
    @FXML private Label errorLabel;
    @FXML private Button registerButton;
    @FXML private Hyperlink loginLink;

    private UserDAO userDAO;

    @FXML
    public void initialize() {
        userDAO = new UserDAO();

        // Hide error label initially
        if (errorLabel != null) {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
    }

    @FXML
    private void handleRegister() {
        // Clear previous error
        hideError();

        // Validate all fields
        if (!validateFields()) {
            return;
        }

        try {
            // Check if username already exists
            if (userDAO.usernameExists(usernameField.getText().trim())) {
                showError("Username already exists! Please choose another.");
                return;
            }

            // Create new user
            User newUser = new User();
            newUser.setFullName(fullNameField.getText().trim());
            newUser.setUsername(usernameField.getText().trim());
            newUser.setEmail(emailField.getText().trim());
            newUser.setRole("CASHIER"); // Default role
            newUser.setStatus("ACTIVE"); // Active by default

            // Save to database (void return type)
            userDAO.save(newUser, passwordField.getText());

            // If no exception thrown, registration was successful
            showSuccessAndRedirect();

        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            showError("Registration failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Validate all input fields
     */
    private boolean validateFields() {
        // Check full name
        if (fullNameField.getText() == null || fullNameField.getText().trim().isEmpty()) {
            showError("Please enter your full name!");
            fullNameField.requestFocus();
            return false;
        }

        if (fullNameField.getText().trim().length() < 3) {
            showError("Full name must be at least 3 characters!");
            fullNameField.requestFocus();
            return false;
        }

        // Check username
        if (usernameField.getText() == null || usernameField.getText().trim().isEmpty()) {
            showError("Please enter a username!");
            usernameField.requestFocus();
            return false;
        }

        if (usernameField.getText().trim().length() < 4) {
            showError("Username must be at least 4 characters!");
            usernameField.requestFocus();
            return false;
        }

        // Check username format (alphanumeric and underscore only)
        if (!usernameField.getText().trim().matches("^[a-zA-Z0-9_]+$")) {
            showError("Username can only contain letters, numbers, and underscores!");
            usernameField.requestFocus();
            return false;
        }

        // Email is optional, but validate if provided
        if (emailField.getText() != null && !emailField.getText().trim().isEmpty()) {
            if (!isValidEmail(emailField.getText().trim())) {
                showError("Please enter a valid email address!");
                emailField.requestFocus();
                return false;
            }
        }

        // Check password
        if (passwordField.getText() == null || passwordField.getText().isEmpty()) {
            showError("Please enter a password!");
            passwordField.requestFocus();
            return false;
        }

        if (passwordField.getText().length() < 6) {
            showError("Password must be at least 6 characters!");
            passwordField.requestFocus();
            return false;
        }

        // Check password confirmation
        if (confirmPasswordField.getText() == null || confirmPasswordField.getText().isEmpty()) {
            showError("Please confirm your password!");
            confirmPasswordField.requestFocus();
            return false;
        }

        if (!passwordField.getText().equals(confirmPasswordField.getText())) {
            showError("Passwords do not match!");
            confirmPasswordField.requestFocus();
            return false;
        }

        // Check terms checkbox
        if (termsCheckbox != null && !termsCheckbox.isSelected()) {
            showError("Please agree to the Terms and Conditions!");
            return false;
        }

        return true;
    }

    /**
     * Validate email format
     */
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    /**
     * Show error message
     */
    private void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setText(message);
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Registration Error");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        }
    }

    /**
     * Hide error message
     */
    private void hideError() {
        if (errorLabel != null) {
            errorLabel.setText("");
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
    }

    /**
     * Show success and redirect to log in
     */
    private void showSuccessAndRedirect() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Registration Successful");
        alert.setHeaderText("Welcome!");
        alert.setContentText("Your account has been created successfully.\nYou can now login with your credentials.");
        alert.showAndWait();

        handleBackToLogin();
    }

    /**
     * Handle back to log in
     */
    @FXML
    private void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) registerButton.getScene().getWindow();
            Scene scene = new Scene(root, 1100, 700);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Login - POS Computer System");
            stage.centerOnScreen();

        } catch (Exception e) {
            showError("Navigation error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}