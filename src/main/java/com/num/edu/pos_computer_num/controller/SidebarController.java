package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.model.User;
import com.num.edu.pos_computer_num.service.SessionManager;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * SidebarController - FIXED VERSION
 * Correct customer path: /fxml/customers.fxml
 */
public class SidebarController {

    @FXML private VBox navigationContainer;
    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;
    @FXML private Button logoutBtn;

    private Button activeButton;
    private User currentUser;

    @FXML
    public void initialize() {
        loadCurrentUser();
        buildNavigationMenu();
        displayUserInfo();
        setActivePage();
        addLogoutAnimation();
    }

    private void loadCurrentUser() {
        currentUser = SessionManager.getInstance().getCurrentUser();

        if (currentUser == null) {
            currentUser = new User();
            currentUser.setFullName("Guest User");
            currentUser.setRole("GUEST");
        }
    }

    private void buildNavigationMenu() {
        if (navigationContainer == null) {
            System.err.println("ERROR: navigationContainer is null!");
            return;
        }

        navigationContainer.getChildren().clear();

        String role = currentUser.getRole();

        if ("ADMIN".equalsIgnoreCase(role) || "MANAGER".equalsIgnoreCase(role)) {
            buildAdminMenu();
        } else if ("CASHIER".equalsIgnoreCase(role)) {
            buildCashierMenu();
        }
    }

    /**
     * ADMIN/MANAGER MENU - FIXED CUSTOMER PATH
     */
    private void buildAdminMenu() {
        addNavButton("📊", "Dashboard", "/fxml/dashboard.fxml", "Dashboard", 1400, 800);
        addNavButton("🗒️", "Menu", "/fxml/menu.fxml", "Menu", 1600, 900);
        addNavButton("👥", "Staff", "/fxml/users.fxml", "Staff Management", 1400, 800);
        addNavButton("📦", "Inventory", "/fxml/admin_products.fxml", "Inventory Management", 1400, 800);
        addNavButton("📈", "Reports", "/fxml/reports.fxml", "Reports & Analytics", 1400, 800);
        addNavButton("🛒", "Orders", "/fxml/orders.fxml", "Order History", 1400, 800);
        addNavButton("👤", "Customers", "/fxml/customers.fxml", "Customer Management", 1400, 800);  // ✅ FIXED
        addNavButton("⚙️", "Settings", "/fxml/settings.fxml", "Settings", 1400, 800);
    }

    private void buildCashierMenu() {
        addNavButton("🗒️", "Menu", "/fxml/menu.fxml", "Menu", 1600, 900);
        addNavButton("📈", "Reports", "/fxml/reports.fxml", "Reports", 1400, 800);
        addNavButton("👤", "Profile", "/fxml/settings.fxml", "My Profile", 1200, 700);
        addNavButton("⚙️", "Settings", "/fxml/settings.fxml", "Settings", 1400, 800);
    }

    private void addNavButton(String emoji, String label, String fxmlPath, String title, int width, int height) {
        Button navButton = new Button();
        navButton.setMaxWidth(Double.MAX_VALUE);
        navButton.getStyleClass().add("sidebar-nav-btn");

        HBox content = new HBox(12);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setStyle("-fx-padding: 2 8;");

        Label iconLabel = new Label(emoji);
        iconLabel.setStyle("-fx-font-size: 20px;");

        Label btnLabel = new Label(label);
        btnLabel.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 14px;");

        content.getChildren().addAll(iconLabel, btnLabel);
        navButton.setGraphic(content);

        navButton.setOnAction(e -> {
            navigateToPage(fxmlPath, title, width, height);
            setActiveButton(navButton, btnLabel);
        });

        addHoverAnimation(navButton);
        navigationContainer.getChildren().add(navButton);
    }

    private void navigateToPage(String fxmlPath, String title, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) navigationContainer.getScene().getWindow();
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle(title);
        } catch (Exception e) {
            showError("Navigation failed", "Could not open: " + title + "\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setActivePage() {
        if (navigationContainer == null || navigationContainer.getScene() == null) {
            return;
        }

        try {
            String currentTitle = navigationContainer.getScene().getWindow().toString().toLowerCase();

            for (javafx.scene.Node node : navigationContainer.getChildren()) {
                if (node instanceof Button) {
                    Button btn = (Button) node;
                    HBox content = (HBox) btn.getGraphic();
                    if (content != null && content.getChildren().size() > 1) {
                        Label label = (Label) content.getChildren().get(1);
                        String btnText = label.getText().toLowerCase();

                        if (currentTitle.contains(btnText) ||
                                (currentTitle.contains("dashboard") && btnText.equals("dashboard")) ||
                                (currentTitle.contains("menu") && btnText.equals("menu")) ||
                                (currentTitle.contains("staff") && btnText.equals("staff")) ||
                                (currentTitle.contains("inventory") && btnText.equals("inventory")) ||
                                (currentTitle.contains("product") && btnText.equals("inventory")) ||
                                (currentTitle.contains("reports") && btnText.equals("reports")) ||
                                (currentTitle.contains("order") && btnText.equals("orders")) ||
                                (currentTitle.contains("customer") && btnText.equals("customers")) ||
                                (currentTitle.contains("setting") && btnText.equals("settings")) ||
                                (currentTitle.contains("profile") && btnText.equals("profile"))) {

                            setActiveButton(btn, label);
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Could not detect active page: " + e.getMessage());
        }
    }

    private void setActiveButton(Button button, Label label) {
        for (javafx.scene.Node node : navigationContainer.getChildren()) {
            if (node instanceof Button) {
                Button btn = (Button) node;
                btn.getStyleClass().remove("sidebar-nav-btn-active");
                if (!btn.getStyleClass().contains("sidebar-nav-btn")) {
                    btn.getStyleClass().add("sidebar-nav-btn");
                }

                HBox content = (HBox) btn.getGraphic();
                if (content != null && content.getChildren().size() > 1) {
                    Label lbl = (Label) content.getChildren().get(1);
                    lbl.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 14px;");
                }
            }
        }

        button.getStyleClass().remove("sidebar-nav-btn");
        button.getStyleClass().add("sidebar-nav-btn-active");
        label.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        activeButton = button;
        pulseButton(button);
    }

    private void displayUserInfo() {
        if (userNameLabel != null && userRoleLabel != null) {
            userNameLabel.setText(currentUser.getFullName());
            userRoleLabel.setText(formatRole(currentUser.getRole()));
        }
    }

    private String formatRole(String role) {
        if (role == null) return "User";

        switch (role.toUpperCase()) {
            case "ADMIN":
                return "Administrator";
            case "CASHIER":
                return "Cashier";
            case "MANAGER":
                return "Manager";
            default:
                return role.substring(0, 1).toUpperCase() +
                        role.substring(1).toLowerCase();
        }
    }

    @FXML
    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Logout Confirmation");
        confirm.setHeaderText("Are you sure you want to logout?");
        confirm.setContentText("You will be returned to the login page.");

        ButtonType result = confirm.showAndWait().orElse(ButtonType.CANCEL);

        if (result == ButtonType.OK) {
            SessionManager.getInstance().clearSession();

            if (logoutBtn != null) {
                RotateTransition rotate = new RotateTransition(Duration.millis(300), logoutBtn);
                rotate.setByAngle(360);
                rotate.setOnFinished(e -> navigateToLogin());
                rotate.play();
            } else {
                navigateToLogin();
            }
        }
    }

    private void navigateToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) navigationContainer.getScene().getWindow();
            Scene scene = new Scene(root, 1100, 700);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Login - POS System");
        } catch (Exception e) {
            showError("Navigation Error", "Could not return to login page.");
            e.printStackTrace();
        }
    }

    private void addHoverAnimation(Button button) {
        button.setOnMouseEntered(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(150), button);
            scale.setToX(1.02);
            scale.setToY(1.02);
            scale.play();
        });

        button.setOnMouseExited(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(150), button);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });
    }

    private void addLogoutAnimation() {
        if (logoutBtn == null) return;

        logoutBtn.setOnMouseEntered(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(150), logoutBtn);
            scale.setToX(1.03);
            scale.setToY(1.03);
            scale.play();

            TranslateTransition shake = new TranslateTransition(Duration.millis(100), logoutBtn);
            shake.setFromX(0);
            shake.setByX(2);
            shake.setCycleCount(4);
            shake.setAutoReverse(true);
            shake.play();
        });

        logoutBtn.setOnMouseExited(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(150), logoutBtn);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });
    }

    private void pulseButton(Button button) {
        if (button == null) return;

        ScaleTransition pulse = new ScaleTransition(Duration.millis(200), button);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.05);
        pulse.setToY(1.05);
        pulse.setCycleCount(2);
        pulse.setAutoReverse(true);
        pulse.play();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}