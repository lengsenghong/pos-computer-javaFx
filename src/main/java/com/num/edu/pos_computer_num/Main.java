package com.num.edu.pos_computer_num;

import com.num.edu.pos_computer_num.util.DBConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * Main JavaFX Application - UPDATED WITH FULLSCREEN SUPPORT
 * POS Computer System - Professional Point of Sale System
 */
public class Main extends Application {

    private static Stage primaryStage;
    private static final String APP_NAME = "POS Computer System";
    private static final String VERSION = "v2.0";

    // =====================================================
    // START
    // =====================================================
    @Override
    public void start(Stage stage) {
        printBanner();

        primaryStage = stage;

        // Configure stage
        primaryStage.setTitle(APP_NAME + " " + VERSION);
        primaryStage.setMaximized(true);  // Start maximized
        primaryStage.setResizable(true);   // Allow resize

        loadFont();
        testDatabase();

        // Load login screen
        loadScene("/fxml/login.fxml", "Login", 1100, 700);
    }

    // =====================================================
    // STARTUP BANNER
    // =====================================================
    private void printBanner() {
        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║     POS COMPUTER SYSTEM - STARTING        ║");
        System.out.println("╠════════════════════════════════════════════╣");
        System.out.println("║  Version: " + VERSION + "                            ║");
        System.out.println("║  Java:    " + System.getProperty("java.version") + "                          ║");
        System.out.println("║  JavaFX:  " + System.getProperty("javafx.version") + "                         ║");
        System.out.println("║  OS:      " + System.getProperty("os.name") + "                   ║");
        System.out.println("╚════════════════════════════════════════════╝");
    }

    // =====================================================
    // CORE NAVIGATION
    // =====================================================
    private static void loadScene(String fxml, String title, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxml));
            Parent root = loader.load();

            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(
                    Main.class.getResource("/css/styles.css").toExternalForm()
            );

            primaryStage.setTitle(title + " - " + APP_NAME);
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showError("UI Error", "Cannot load screen: " + fxml);
        }
    }

    // =====================================================
    // PUBLIC NAVIGATION API
    // =====================================================
    public static void navigateTo(String fxml, String title, int width, int height) {
        loadScene(fxml, title, width, height);
    }

    public static void showLogin() {
        loadScene("/fxml/login.fxml", "Login", 1100, 700);
    }

    public static void showDashboard() {
        showFullscreen("/fxml/dashboard.fxml", "Dashboard");
    }

    /**
     * Show page in fullscreen/maximized mode
     */
    public static void showFullscreen(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxml));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    Main.class.getResource("/css/styles.css").toExternalForm()
            );

            primaryStage.setScene(scene);
            primaryStage.setTitle(title + " - " + APP_NAME);
            primaryStage.setMaximized(true);  // Maximize window
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showError("UI Error", "Cannot load " + title);
        }
    }

    /**
     * Toggle fullscreen mode
     */
    public static void toggleFullscreen() {
        primaryStage.setFullScreen(!primaryStage.isFullScreen());
    }

    /**
     * Enable fullscreen mode
     */
    public static void enterFullscreen() {
        primaryStage.setFullScreen(true);
    }

    /**
     * Exit fullscreen mode
     */
    public static void exitFullscreen() {
        primaryStage.setFullScreen(false);
    }

    // =====================================================
    // HELPERS
    // =====================================================
    private void loadFont() {
        try {
            Font.loadFont(
                    Main.class.getResourceAsStream("/fonts/MaterialIcons-Regular.ttf"),
                    12
            );
            System.out.println("✓ Font loaded");
        } catch (Exception e) {
            System.out.println("⚠ Font not loaded (using emoji icons)");
        }
    }

    private void testDatabase() {
        try {
            DBConnection.getConnection();
            System.out.println("✓ Database connected");
        } catch (Exception e) {
            System.out.println("⚠ Database connection failed");
            e.printStackTrace();
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static String getAppName() {
        return APP_NAME;
    }

    public static String getVersion() {
        return VERSION;
    }

    // =====================================================
    // ALERTS
    // =====================================================
    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showSuccess(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait()
                .filter(btn -> btn == javafx.scene.control.ButtonType.OK)
                .isPresent();
    }

    // =====================================================
    // MAIN
    // =====================================================
    public static void main(String[] args) {
        launch(args);
    }
}