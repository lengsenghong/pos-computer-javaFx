package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.dao.UserDAO;
import com.num.edu.pos_computer_num.model.User;
import com.num.edu.pos_computer_num.service.AuthService;
import com.num.edu.pos_computer_num.service.SessionManager;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.SQLException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private CheckBox rememberMeCheckbox;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private Hyperlink registerLink;

    private AuthService authService;
    private UserDAO userDAO;

    @FXML
    public void initialize() {
        authService = new AuthService();
        userDAO = new UserDAO();
        usernameField.requestFocus();
    }

    @FXML
    private void handleLogin() {
        hideError();

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Validation
        if (username.isEmpty()) {
            showError("Please enter your username");
            usernameField.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            showError("Please enter your password");
            passwordField.requestFocus();
            return;
        }

        try {
            boolean isAuthenticated = authService.authenticate(username, password);

            if (!isAuthenticated) {
                showError("Invalid username or password");
                passwordField.clear();
                passwordField.requestFocus();
                return;
            }

            // Fetch user info
            User user = userDAO.getByUsername(username);
            if (user == null) {
                showError("User not found");
                return;
            }

            if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
                showError("Your account has been deactivated. Contact administrator.");
                return;
            }

            // Save to session
            SessionManager.getInstance().setCurrentUser(user);

            // Handle role navigation
            navigateAfterLogin(user);

        } catch (SQLException e) {
            showError("Login error: " + e.getMessage());
        }
    }

    private void navigateAfterLogin(User user) {
        try {
            String role = user.getRole().trim().toUpperCase();
            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene;
            Parent root;

            switch (role) {
                case "CASHIER":
                    // Cashier goes to MENU PAGE instead of dashboard
                    root = FXMLLoader.load(getClass().getResource("/fxml/menu.fxml"));
                    scene = new Scene(root, 1400, 900);
                    scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
                    stage.setScene(scene);
                    stage.setTitle("Menu - POS System");
                    break;

                default:
                    // Admin / Manager → Dashboard
                    root = FXMLLoader.load(getClass().getResource("/fxml/dashboard.fxml"));
                    scene = new Scene(root, 1400, 800);
                    scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
                    stage.setScene(scene);
                    stage.setTitle("Dashboard - POS System");
                    break;
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("Navigation error: " + e.getMessage());
        }
    }

    @FXML
    private void handleRegister() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/register.fxml"));
            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(root, 1100, 700);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Register - POS System");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error loading registration: " + e.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);

        PauseTransition pause = new PauseTransition(Duration.seconds(5));
        pause.setOnFinished(e -> hideError());
        pause.play();
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}
