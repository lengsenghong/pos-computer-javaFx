package com.num.edu.pos_computer_num.dao;

import com.num.edu.pos_computer_num.model.User;
import com.num.edu.pos_computer_num.util.DBConnection;
import com.num.edu.pos_computer_num.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * User Data Access Object
 * Handles all database operations for User entity
 */
public class UserDAO {

    /**
     * Get all users from database
     */
    public List<User> getAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
        }

        return users;
    }

    /**
     * Get user by ID with permissions
     */
    public User getById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }

        return null;
    }


    /**
     * Get user by username
     */
    public User getByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        }

        return null;
    }

    /**
     * Get users by role
     */
    public List<User> getByRole(String role) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, role);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
        }

        return users;
    }

    /**
     * Check if username exists
     */
    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }

        return false;
    }

    /**
     * Check if email exists
     */
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }

        return false;
    }

    /**
     * Save new user (without password parameter - password already hashed in User object)
     */
    public void save(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password, full_name, email, phone, address, role, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword()); // Already hashed
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getPhone());
            stmt.setString(6, user.getAddress());
            stmt.setString(7, user.getRole());
            stmt.setString(8, user.getStatus());

            stmt.executeUpdate();

            // Get generated ID
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                user.setId(rs.getInt(1));
            }
        }
    }

    /**
     * Save new user with plain text password (will be hashed)
     */
    public void save(User user, String plainPassword) throws SQLException {
        String sql = "INSERT INTO users (username, password, full_name, email, phone, address, role, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, PasswordUtil.hashPassword(plainPassword)); // Hash password here
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getPhone());
            stmt.setString(6, user.getAddress());
            stmt.setString(7, user.getRole());
            stmt.setString(8, user.isActive() ? "ACTIVE" : "INACTIVE");

            stmt.executeUpdate();

            // Get generated ID
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                user.setId(rs.getInt(1));
            }
        }
    }

    /**
     * Update existing user
     */
    public void update(User user) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, email = ?, phone = ?, address = ?, " +
                "role = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPhone());
            stmt.setString(4, user.getAddress());
            stmt.setString(5, user.getRole());
            stmt.setString(6, user.getStatus());
            stmt.setInt(7, user.getId());

            stmt.executeUpdate();
        }
    }

    /**
     * Delete user by ID
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    /**
     * Change user password
     */
    public void changePassword(int userId, String newPassword) throws SQLException {
        String sql = "UPDATE users SET password = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, PasswordUtil.hashPassword(newPassword));
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }

    /**
     * Change user role
     */
    public void changeRole(int userId, String newRole) throws SQLException {
        String sql = "UPDATE users SET role = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newRole);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }

    /**
     * Set user active/inactive status
     */
    public void setActive(int userId, boolean active) throws SQLException {
        String sql = "UPDATE users SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, active ? "ACTIVE" : "INACTIVE");
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }

    /**
     * Search users by username, full name, or email
     */
    public List<User> search(String keyword) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE username LIKE ? OR full_name LIKE ? OR email LIKE ? " +
                "ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
        }

        return users;
    }

    /**
     * Authenticate user (for login and password verification)
     */
    public User authenticate(String username, String plainPassword) throws SQLException {
        User user = getByUsername(username);

        if (user == null) {
            return null;
        }

        // Verify password
        if (PasswordUtil.checkPassword(plainPassword, user.getPassword())) {
            return user;
        }

        return null;
    }

    /**
     * Get total user count
     */
    public int getTotalCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    /**
     * Get active user count
     */
    public int getActiveCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE status = 'ACTIVE'";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }


    /**
     * Extract User object from ResultSet
     */
    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();

        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setAddress(rs.getString("address"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }

        // Permissions
        user.setCanViewSales(rs.getBoolean("can_view_sales"));
        user.setCanManageProducts(rs.getBoolean("can_manage_products"));
        user.setCanManageStaff(rs.getBoolean("can_manage_staff"));
        user.setCanManageOrders(rs.getBoolean("can_manage_orders"));
        user.setCanManageCustomers(rs.getBoolean("can_manage_customers"));

        return user;
    }

    /**
     * Map ResultSet to User with permissions
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setAddress(rs.getString("address"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getString("status"));

        // Set permissions
        user.setCanViewSales(rs.getBoolean("can_view_sales"));
        user.setCanManageProducts(rs.getBoolean("can_manage_products"));
        user.setCanManageStaff(rs.getBoolean("can_manage_staff"));
        user.setCanManageOrders(rs.getBoolean("can_manage_orders"));
        user.setCanManageCustomers(rs.getBoolean("can_manage_customers"));

        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        if (rs.getTimestamp("updated_at") != null) {
            user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }

        return user;
    }



    public void resetPassword(int id, String password) {

    }
    public void updateAccess(User user) throws SQLException {
        String sql = """
            UPDATE users SET 
                role = ?, 
                can_view_sales = ?, 
                can_manage_products = ?, 
                can_manage_staff = ?, 
                can_manage_orders = ?, 
                can_manage_customers = ?, 
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getRole());
            stmt.setBoolean(2, user.canViewSales());
            stmt.setBoolean(3, user.canManageProducts());
            stmt.setBoolean(4, user.canManageStaff());
            stmt.setBoolean(5, user.canManageOrders());
            stmt.setBoolean(6, user.canManageCustomers());
            stmt.setInt(7, user.getId());

            stmt.executeUpdate();
        }
    }
    /**
     * Update user role and permissions
     */
    public void updateRoleAndPermissions(User user) throws SQLException {
        String sql = "UPDATE users SET " +
                "role = ?, " +
                "can_view_sales = ?, " +
                "can_manage_products = ?, " +
                "can_manage_staff = ?, " +
                "can_manage_orders = ?, " +
                "can_manage_customers = ?, " +
                "updated_at = NOW() " +
                "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getRole());
            stmt.setBoolean(2, user.isCanViewSales());
            stmt.setBoolean(3, user.isCanManageProducts());
            stmt.setBoolean(4, user.isCanManageStaff());
            stmt.setBoolean(5, user.isCanManageOrders());
            stmt.setBoolean(6, user.isCanManageCustomers());
            stmt.setInt(7, user.getId());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Updating user permissions failed, no rows affected.");
            }
        }
    }

}