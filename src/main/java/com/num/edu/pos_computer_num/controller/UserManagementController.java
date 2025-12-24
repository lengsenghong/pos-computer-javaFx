package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.dao.UserDAO;
import com.num.edu.pos_computer_num.model.User;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * UserManagementController - WITH EMOJI ICONS
 * Grid/Table toggle view for user management
 */
public class UserManagementController {

    @FXML private GridPane usersGrid;
    @FXML private VBox tableContainer;
    @FXML private VBox emptyState;
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> idColumn;
    @FXML private TableColumn<User, String> usernameColumn;
    @FXML private TableColumn<User, String> fullNameColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, String> phoneColumn;
    @FXML private TableColumn<User, String> roleColumn;
    @FXML private TableColumn<User, String> statusColumn;
    @FXML private TableColumn<User, java.time.LocalDateTime> createdColumn;
    @FXML private TableColumn<User, Void> actionColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> roleFilterComboBox;
    @FXML private ComboBox<String> statusFilterComboBox;
    @FXML private Label totalUsersLabel;
    @FXML private Label activeUsersLabel;
    @FXML private Label adminCountLabel;

    @FXML private Button viewToggleBtn;
    @FXML private Label viewToggleLabel;

    private UserDAO userDAO;
    private List<User> allUsers;
    private boolean isGridView = true;

    @FXML
    public void initialize() {
        userDAO = new UserDAO();
        setupTable();
        setupFilters();
        loadUsers();
        updateStatistics();

        // Add search listener
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> filterUsers());
        }
    }

    @FXML
    private void handleToggleView() {
        isGridView = !isGridView;
        updateView();
    }

    private void updateView() {
        if (isGridView) {
            // Show grid view
            usersGrid.setManaged(true);
            usersGrid.setVisible(true);
            tableContainer.setManaged(false);
            tableContainer.setVisible(false);
            viewToggleLabel.setText("Table View");
            displayUsersGrid();
        } else {
            // Show table view
            usersGrid.setManaged(false);
            usersGrid.setVisible(false);
            tableContainer.setManaged(true);
            tableContainer.setVisible(true);
            viewToggleLabel.setText("Grid View");
        }
    }

    private void displayUsersGrid() {
        usersGrid.getChildren().clear();
        List<User> filtered = getFilteredUsers();

        if (filtered == null || filtered.isEmpty()) {
            usersGrid.setManaged(false);
            usersGrid.setVisible(false);
            emptyState.setManaged(true);
            emptyState.setVisible(true);
            return;
        }

        usersGrid.setManaged(true);
        usersGrid.setVisible(true);
        emptyState.setManaged(false);
        emptyState.setVisible(false);

        int col = 0, row = 0;
        for (User user : filtered) {
            usersGrid.add(createUserCard(user), col, row);
            if (++col >= 3) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createUserCard(User user) {
        VBox card = new VBox(20);
        card.setAlignment(Pos.TOP_CENTER);
        card.setStyle("-fx-background-color: white; " +
                "-fx-background-radius: 20; " +
                "-fx-padding: 30; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0, 0, 4); " +
                "-fx-cursor: hand;");
        card.setPrefWidth(320);
        card.setMaxWidth(320);

        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle(
                "-fx-background-color: white; " +
                        "-fx-background-radius: 20; " +
                        "-fx-padding: 30; " +
                        "-fx-effect: dropshadow(gaussian, rgba(102, 126, 234, 0.25), 25, 0, 0, 8); " +
                        "-fx-cursor: hand; " +
                        "-fx-translate-y: -5;"
        ));

        card.setOnMouseExited(e -> card.setStyle(
                "-fx-background-color: white; " +
                        "-fx-background-radius: 20; " +
                        "-fx-padding: 30; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0, 0, 4); " +
                        "-fx-cursor: hand;"
        ));

        // Avatar with emoji
        StackPane avatar = new StackPane();
        avatar.setStyle(getRoleGradient(user.getRole()) +
                "-fx-background-radius: 50; " +
                "-fx-min-width: 80; " +
                "-fx-min-height: 80;");

        Label initialsLabel = new Label(getInitials(user.getFullName()));
        initialsLabel.setStyle("-fx-text-fill: white; " +
                "-fx-font-size: 28px; " +
                "-fx-font-weight: bold;");
        avatar.getChildren().add(initialsLabel);

        // Name
        Label nameLabel = new Label(user.getFullName());
        nameLabel.setStyle("-fx-font-size: 18px; " +
                "-fx-font-weight: bold; " +
                "-fx-text-fill: #0f172a;");

        // Username
        Label usernameLabel = new Label("@" + user.getUsername());
        usernameLabel.setStyle("-fx-font-size: 13px; " +
                "-fx-text-fill: #64748b;");

        // Info box
        VBox infoBox = new VBox(12);
        infoBox.setAlignment(Pos.CENTER_LEFT);
        infoBox.setStyle("-fx-background-color: #f8fafc; " +
                "-fx-background-radius: 12; " +
                "-fx-padding: 16;");

        // Email (with emoji)
        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            HBox emailRow = new HBox(10);
            emailRow.setAlignment(Pos.CENTER_LEFT);

            Label emailIcon = new Label("📧");
            emailIcon.setStyle("-fx-font-size: 16px;");

            Label emailLabel = new Label(user.getEmail());
            emailLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

            emailRow.getChildren().addAll(emailIcon, emailLabel);
            infoBox.getChildren().add(emailRow);
        }

        // Phone (with emoji)
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            HBox phoneRow = new HBox(10);
            phoneRow.setAlignment(Pos.CENTER_LEFT);

            Label phoneIcon = new Label("📱");
            phoneIcon.setStyle("-fx-font-size: 16px;");

            Label phoneLabel = new Label(user.getPhone());
            phoneLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

            phoneRow.getChildren().addAll(phoneIcon, phoneLabel);
            infoBox.getChildren().add(phoneRow);
        }

        // Badges
        HBox badges = new HBox(10);
        badges.setAlignment(Pos.CENTER);

        Label roleBadge = new Label(user.getRole());
        roleBadge.setStyle(getRoleBadgeStyle(user.getRole()));
        roleBadge.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(roleBadge, Priority.ALWAYS);

        Label statusBadge = new Label(user.getStatus());
        statusBadge.setStyle(getStatusBadgeStyle(user.getStatus()));
        statusBadge.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(statusBadge, Priority.ALWAYS);

        badges.getChildren().addAll(roleBadge, statusBadge);

        // Action buttons (with emoji)
        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER);

        Button editBtn = createActionButton("✏️", "#3b82f6", "Edit", e -> handleEditUser(user));
        Button resetBtn = createActionButton("🔑", "#f59e0b", "Reset", e -> resetPassword(user));
        Button deleteBtn = createActionButton("🗑️", "#ef4444", "Delete", e -> deleteUser(user));

        HBox.setHgrow(editBtn, Priority.ALWAYS);
        HBox.setHgrow(resetBtn, Priority.ALWAYS);
        HBox.setHgrow(deleteBtn, Priority.ALWAYS);

        actions.getChildren().addAll(editBtn, resetBtn, deleteBtn);

        card.getChildren().addAll(avatar, nameLabel, usernameLabel, infoBox, badges, actions);
        return card;
    }

    private Button createActionButton(String emoji, String color, String tooltip,
                                      javafx.event.EventHandler<javafx.event.ActionEvent> handler) {
        Button btn = new Button();

        Label iconLabel = new Label(emoji);
        iconLabel.setStyle("-fx-font-size: 18px;");

        btn.setGraphic(iconLabel);
        btn.setStyle("-fx-background-color: " + color + "; " +
                "-fx-background-radius: 10; " +
                "-fx-padding: 10; " +
                "-fx-cursor: hand;");
        btn.setOnAction(handler);
        btn.setTooltip(new Tooltip(tooltip));
        btn.setMaxWidth(Double.MAX_VALUE);

        return btn;
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.split(" ");
        if (parts.length >= 2) {
            return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
        }
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    private String getRoleGradient(String role) {
        if (role == null) return "-fx-background-color: #667eea;";

        switch (role.toUpperCase()) {
            case "ADMIN":
                return "-fx-background-color: #f093fb;";
            case "MANAGER":
                return "-fx-background-color: #4facfe;";
            default:
                return "-fx-background-color: #667eea;";
        }
    }

    private String getRoleBadgeStyle(String role) {
        String base = "-fx-font-size: 12px; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 8; " +
                "-fx-padding: 8 16; " +
                "-fx-alignment: center;";

        if (role == null) return base + "-fx-background-color: #e0e7ff; -fx-text-fill: #3730a3;";

        switch (role.toUpperCase()) {
            case "ADMIN":
                return base + "-fx-background-color: #fef3c7; -fx-text-fill: #92400e;";
            case "MANAGER":
                return base + "-fx-background-color: #dbeafe; -fx-text-fill: #1e40af;";
            default:
                return base + "-fx-background-color: #e0e7ff; -fx-text-fill: #3730a3;";
        }
    }

    private String getStatusBadgeStyle(String status) {
        String base = "-fx-font-size: 12px; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 8; " +
                "-fx-padding: 8 16; " +
                "-fx-alignment: center;";

        return "ACTIVE".equals(status)
                ? base + "-fx-background-color: #d1fae5; -fx-text-fill: #065f46;"
                : base + "-fx-background-color: #fee2e2; -fx-text-fill: #991b1b;";
    }

    private List<User> getFilteredUsers() {
        if (allUsers == null) return null;

        String searchText = searchField != null ? searchField.getText().toLowerCase() : "";
        String roleFilter = roleFilterComboBox != null ? roleFilterComboBox.getValue() : "All";
        String statusFilter = statusFilterComboBox != null ? statusFilterComboBox.getValue() : "All";

        return allUsers.stream()
                .filter(u -> {
                    boolean matchSearch = searchText.isEmpty() ||
                            u.getUsername().toLowerCase().contains(searchText) ||
                            u.getFullName().toLowerCase().contains(searchText) ||
                            (u.getEmail() != null && u.getEmail().toLowerCase().contains(searchText));

                    boolean matchRole = "All".equals(roleFilter) || roleFilter == null ||
                            roleFilter.equals(u.getRole());

                    boolean matchStatus = "All".equals(statusFilter) || statusFilter == null ||
                            statusFilter.equals(u.getStatus());

                    return matchSearch && matchRole && matchStatus;
                })
                .collect(Collectors.toList());
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        createdColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        createdColumn.setCellFactory(c -> new TableCell<User, java.time.LocalDateTime>() {
            @Override
            protected void updateItem(java.time.LocalDateTime date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(date.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
                }
            }
        });

        statusColumn.setCellFactory(c -> new TableCell<User, String>() {
            @Override
            protected void updateItem(String s, boolean e) {
                super.updateItem(s, e);
                if (e || s == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(s);
                    setStyle(s.equals("ACTIVE")
                            ? "-fx-text-fill: #10b981; -fx-font-weight: bold;"
                            : "-fx-text-fill: #ef4444; -fx-font-weight: bold;");
                }
            }
        });

        roleColumn.setCellFactory(c -> new TableCell<User, String>() {
            @Override
            protected void updateItem(String r, boolean e) {
                super.updateItem(r, e);
                if (e || r == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(r);
                    String color = r.equals("ADMIN") ? "#ef4444" :
                            r.equals("MANAGER") ? "#f59e0b" : "#3b82f6";
                    setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
                }
            }
        });

        // Action column with emoji buttons
        actionColumn.setCellFactory(c -> new TableCell<User, Void>() {
            private final Button editBtn = createTableButton("✏️", "#3b82f6");
            private final Button resetBtn = createTableButton("🔑", "#f59e0b");
            private final Button deleteBtn = createTableButton("🗑️", "#ef4444");
            private final HBox box = new HBox(8, editBtn, resetBtn, deleteBtn);

            {
                box.setAlignment(Pos.CENTER);

                editBtn.setOnAction(e -> {
                    User user = getTableView().getItems().get(getIndex());
                    handleEditUser(user);
                });

                resetBtn.setOnAction(e -> {
                    User user = getTableView().getItems().get(getIndex());
                    resetPassword(user);
                });

                deleteBtn.setOnAction(e -> {
                    User user = getTableView().getItems().get(getIndex());
                    deleteUser(user);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private Button createTableButton(String emoji, String color) {
        Button btn = new Button();
        Label label = new Label(emoji);
        label.setStyle("-fx-font-size: 16px;");
        btn.setGraphic(label);
        btn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");

        // Hover effect
        btn.setOnMouseEntered(e -> label.setStyle("-fx-font-size: 18px;"));
        btn.setOnMouseExited(e -> label.setStyle("-fx-font-size: 16px;"));

        return btn;
    }

    private void setupFilters() {
        roleFilterComboBox.setItems(FXCollections.observableArrayList("All", "ADMIN", "MANAGER", "CASHIER"));
        roleFilterComboBox.setValue("All");

        statusFilterComboBox.setItems(FXCollections.observableArrayList("All", "ACTIVE", "INACTIVE"));
        statusFilterComboBox.setValue("All");

        roleFilterComboBox.setOnAction(e -> filterUsers());
        statusFilterComboBox.setOnAction(e -> filterUsers());
    }

    private void loadUsers() {
        try {
            allUsers = userDAO.getAll();
            updateView();
            usersTable.setItems(FXCollections.observableArrayList(allUsers));
        } catch (SQLException e) {
            showError("Error loading users: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void filterUsers() {
        if (isGridView) {
            displayUsersGrid();
        } else {
            List<User> filtered = getFilteredUsers();
            usersTable.setItems(FXCollections.observableArrayList(
                    filtered != null ? filtered : new java.util.ArrayList<>()
            ));
        }
    }

    private void updateStatistics() {
        if (allUsers == null) return;

        totalUsersLabel.setText(String.valueOf(allUsers.size()));

        long activeCount = allUsers.stream()
                .filter(u -> "ACTIVE".equals(u.getStatus()))
                .count();
        activeUsersLabel.setText(String.valueOf(activeCount));

        long adminCount = allUsers.stream()
                .filter(u -> "ADMIN".equals(u.getRole()))
                .count();
        adminCountLabel.setText(String.valueOf(adminCount));
    }

    @FXML
    private void handleAddUser() {
        showInfo("Add user form coming soon!");
        // Implement add user dialog here
    }

    private void handleEditUser(User user) {
        showInfo("Edit user: " + user.getFullName());
        // Implement edit user dialog here
    }

    private void resetPassword(User user) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reset Password");
        dialog.setHeaderText("Reset password for: " + user.getFullName());
        dialog.setContentText("New Password:");

        dialog.showAndWait().ifPresent(password -> {
            if (!password.isEmpty()) {
                try {
                    userDAO.resetPassword(user.getId(), password);
                    showSuccess("Password reset successfully!");
                } catch (Exception e) {
                    showError("Error: " + e.getMessage());
                }
            }
        });
    }

    private void deleteUser(User user) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete User");
        alert.setHeaderText("Delete " + user.getFullName() + "?");
        alert.setContentText("This action cannot be undone!");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                userDAO.delete(user.getId());
                showSuccess("User deleted successfully!");
                loadUsers();
                updateStatistics();
            } catch (SQLException e) {
                showError("Error: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefresh() {
        loadUsers();
        updateStatistics();
        showSuccess("Refreshed!");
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

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}