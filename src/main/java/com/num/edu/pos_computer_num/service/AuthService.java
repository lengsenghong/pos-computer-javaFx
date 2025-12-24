package com.num.edu.pos_computer_num.service;

import com.num.edu.pos_computer_num.dao.UserDAO;
import com.num.edu.pos_computer_num.model.User;
import com.num.edu.pos_computer_num.util.PasswordUtil;

import java.sql.SQLException;

/**
 * Authentication Service
 * Handles user authentication and password verification
 */
public class AuthService {

    private UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Authenticate user with username and password
     *
     * @param username The username to authenticate
     * @param password The plain text password
     * @return true if authentication successful, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean authenticate(String username, String password) throws SQLException {
        // Get user from a database
        User user = userDAO.getByUsername(username);

        // If a user doesn't exist, return false
        if (user == null) {
            return false;
        }

        // Check if account is active
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            return false;
        }

        // Verify password using BCrypt
        return PasswordUtil.checkPassword(password, user.getPassword());
    }

    /**
     * Authenticate user and return user object if successful
     *
     * @param username The username to authenticate
     * @param password The plain text password
     * @return User object if authentication successful, null otherwise
     * @throws SQLException if database error occurs
     */
    public User authenticateAndGetUser(String username, String password) throws SQLException {
        User user = userDAO.getByUsername(username);

        if (user == null) {
            return null;
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            return null;
        }

        if (PasswordUtil.checkPassword(password, user.getPassword())) {
            return user;
        }

        return null;
    }

    /**
     * Change user password
     *
     * @param userId The user ID
     * @param currentPassword Current password (plain text)
     * @param newPassword New password (plain text)
     * @return true if password changed successfully, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean changePassword(int userId, String currentPassword, String newPassword) throws SQLException {
        User user = userDAO.getById(userId);

        if (user == null) {
            return false;
        }

        // Verify current password
        if (!PasswordUtil.checkPassword(currentPassword, user.getPassword())) {
            return false;
        }

        // Hash new password
        String hashedPassword = PasswordUtil.hashPassword(newPassword);

        // Update password in database
        user.setPassword(hashedPassword);
        userDAO.update(user);

        return true;
    }

    /**
     * Reset user password (admin function)
     *
     * @param userId The user ID
     * @param newPassword New password (plain text)
     * @return true if password reset successfully, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean resetPassword(int userId, String newPassword) throws SQLException {
        User user = userDAO.getById(userId);

        if (user == null) {
            return false;
        }

        // Hash new password
        String hashedPassword = PasswordUtil.hashPassword(newPassword);

        // Update password in database
        user.setPassword(hashedPassword);
        userDAO.update(user);

        return true;
    }

    /**
     * Validate password strength
     *
     * @param password The password to validate
     * @return true if password meets requirements, false otherwise
     */
    public boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

        // Check for at least one letter and one number
        boolean hasLetter = false;
        boolean hasDigit = false;

        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            }
            if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }

        return hasLetter && hasDigit;
    }
}