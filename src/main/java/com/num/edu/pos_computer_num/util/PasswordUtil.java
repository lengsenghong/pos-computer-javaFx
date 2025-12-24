package com.num.edu.pos_computer_num.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Password Utility Class
 * Provides password hashing and verification using BCrypt
 */
public class PasswordUtil {

    // BCrypt work factor (rounds of hashing)
    // 10-12 is recommended for security vs performance balance
    private static final int WORK_FACTOR = 10;

    /**
     * Hash a plain text password using BCrypt
     *
     * @param plainPassword The plain text password to hash
     * @return The BCrypt hashed password
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(WORK_FACTOR));
    }

    /**
     * Verify a plain text password against a hashed password
     *
     * @param plainPassword The plain text password to check
     * @param hashedPassword The hashed password to compare against
     * @return true if the password matches, false otherwise
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            // If BCrypt throws an exception (invalid hash format), return false
            return false;
        }
    }

    /**
     * Check if a password needs rehashing (if using old work factor)
     *
     * @param hashedPassword The hashed password to check
     * @return true if the password needs rehashing, false otherwise
     */
    public static boolean needsRehash(String hashedPassword) {
        try {
            // Extract the work factor from the hash
            String[] parts = hashedPassword.split("\\$");
            if (parts.length < 3) {
                return true;
            }
            int currentWorkFactor = Integer.parseInt(parts[2]);
            return currentWorkFactor < WORK_FACTOR;
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Validate password strength
     *
     * @param password The password to validate
     * @return true if password meets minimum requirements, false otherwise
     */
    public static boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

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

    /**
     * Validate password strength with detailed requirements
     *
     * @param password The password to validate
     * @return PasswordStrength object with validation details
     */
    public static PasswordStrength validatePasswordStrength(String password) {
        PasswordStrength strength = new PasswordStrength();

        if (password == null) {
            strength.isValid = false;
            strength.message = "Password cannot be null";
            return strength;
        }

        // Check length
        if (password.length() < 6) {
            strength.isValid = false;
            strength.message = "Password must be at least 6 characters";
            return strength;
        }

        // Check for letter and digit
        boolean hasLetter = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c)) hasDigit = true;
            if (!Character.isLetterOrDigit(c)) hasSpecial = true;
        }

        if (!hasLetter) {
            strength.isValid = false;
            strength.message = "Password must contain at least one letter";
            return strength;
        }

        if (!hasDigit) {
            strength.isValid = false;
            strength.message = "Password must contain at least one digit";
            return strength;
        }

        // Calculate strength score
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;
        if (hasLetter && hasDigit) score++;
        if (hasSpecial) score++;

        strength.isValid = true;
        strength.score = score;

        if (score >= 4) {
            strength.level = "Strong";
            strength.message = "Password is strong";
        } else if (score >= 2) {
            strength.level = "Medium";
            strength.message = "Password is acceptable";
        } else {
            strength.level = "Weak";
            strength.message = "Password is weak but acceptable";
        }

        return strength;
    }

    /**
     * Inner class to represent password strength
     */
    public static class PasswordStrength {
        public boolean isValid;
        public String message;
        public String level; // Weak, Medium, Strong
        public int score;

        public PasswordStrength() {
            this.isValid = false;
            this.message = "";
            this.level = "Weak";
            this.score = 0;
        }
    }

    /**
     * Generate a random password
     *
     * @param length The length of the password to generate
     * @return A random password
     */
    public static String generateRandomPassword(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        StringBuilder password = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int index = (int) (Math.random() * chars.length());
            password.append(chars.charAt(index));
        }

        return password.toString();
    }
}