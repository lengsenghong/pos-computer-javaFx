package com.num.edu.pos_computer_num.model;

import java.time.LocalDateTime;

/**
 * User model class - COMPLETE WITH PERMISSIONS
 * Represents a system user (ADMIN, MANAGER, CASHIER)
 */
public class User {

    private int id;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String role;      // ADMIN, MANAGER, CASHIER
    private String status;    // ACTIVE, INACTIVE
    private boolean active;   // Alternative to status (true/false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Permission fields
    private boolean canViewSales;
    private boolean canManageProducts;
    private boolean canManageStaff;
    private boolean canManageOrders;
    private boolean canManageCustomers;

    // Constructors
    public User() {
        this.createdAt = LocalDateTime.now();
        this.status = "ACTIVE";
        this.active = true;
        setDefaultPermissions();
    }

    public User(String username, String password, String fullName, String email, String role) {
        this();
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        setDefaultPermissions();
    }

    public User(int id, String username, String fullName, String role) {
        this();
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        setDefaultPermissions();
    }

    /**
     * Set default permissions based on role
     */
    private void setDefaultPermissions() {
        if (this.role == null) {
            this.role = "CASHIER";
        }

        if ("ADMIN".equalsIgnoreCase(this.role)) {
            canViewSales = true;
            canManageProducts = true;
            canManageStaff = true;
            canManageOrders = true;
            canManageCustomers = true;
        } else if ("MANAGER".equalsIgnoreCase(this.role)) {
            canViewSales = true;
            canManageProducts = true;
            canManageStaff = false;
            canManageOrders = true;
            canManageCustomers = true;
        } else {
            // CASHIER defaults
            canViewSales = false;
            canManageProducts = false;
            canManageStaff = false;
            canManageOrders = true;
            canManageCustomers = false;
        }
    }

    // Basic Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
        setDefaultPermissions(); // Auto-update permissions when role changes
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        // Sync with active boolean
        this.active = "ACTIVE".equalsIgnoreCase(status);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        // Sync with status string
        this.status = active ? "ACTIVE" : "INACTIVE";
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Permission Getters and Setters (BOTH naming styles for compatibility)

    // Style 1: canXxx() - used by ManageAccessController
    public boolean canViewSales() {
        return canViewSales;
    }

    public boolean canManageProducts() {
        return canManageProducts;
    }

    public boolean canManageStaff() {
        return canManageStaff;
    }

    public boolean canManageOrders() {
        return canManageOrders;
    }

    public boolean canManageCustomers() {
        return canManageCustomers;
    }

    // Style 2: isCanXxx() - JavaBean standard (used by some frameworks)
    public boolean isCanViewSales() {
        return canViewSales;
    }

    public boolean isCanManageProducts() {
        return canManageProducts;
    }

    public boolean isCanManageStaff() {
        return canManageStaff;
    }

    public boolean isCanManageOrders() {
        return canManageOrders;
    }

    public boolean isCanManageCustomers() {
        return canManageCustomers;
    }

    // Setters
    public void setCanViewSales(boolean canViewSales) {
        this.canViewSales = canViewSales;
    }

    public void setCanManageProducts(boolean canManageProducts) {
        this.canManageProducts = canManageProducts;
    }

    public void setCanManageStaff(boolean canManageStaff) {
        this.canManageStaff = canManageStaff;
    }

    public void setCanManageOrders(boolean canManageOrders) {
        this.canManageOrders = canManageOrders;
    }

    public void setCanManageCustomers(boolean canManageCustomers) {
        this.canManageCustomers = canManageCustomers;
    }

    // Utility methods
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }

    public boolean isManager() {
        return "MANAGER".equalsIgnoreCase(this.role);
    }

    public boolean isCashier() {
        return "CASHIER".equalsIgnoreCase(this.role);
    }

    public boolean hasRole(String role) {
        return this.role != null && this.role.equalsIgnoreCase(role);
    }

    public boolean hasAnyRole(String... roles) {
        if (this.role == null) return false;
        for (String role : roles) {
            if (this.role.equalsIgnoreCase(role)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Check if user has permission for a specific action
     */
    public boolean hasPermission(String permission) {
        if (isAdmin()) {
            return true; // Admins always have all permissions
        }

        switch (permission.toLowerCase()) {
            case "view_sales":
                return canViewSales;
            case "manage_products":
                return canManageProducts;
            case "manage_staff":
                return canManageStaff;
            case "manage_orders":
                return canManageOrders;
            case "manage_customers":
                return canManageCustomers;
            default:
                return false;
        }
    }

    /**
     * Get a display-friendly role name
     */
    public String getRoleDisplay() {
        if (role == null) return "Unknown";
        return role.substring(0, 1).toUpperCase() + role.substring(1).toLowerCase();
    }

    /**
     * Get initials from full name
     */
    public String getInitials() {
        if (fullName == null || fullName.isEmpty()) return "?";
        String[] parts = fullName.split(" ");
        if (parts.length >= 2) {
            return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
        }
        return fullName.substring(0, Math.min(2, fullName.length())).toUpperCase();
    }

    @Override
    public String toString() {
        return fullName + " (" + role + ")";
    }

    /**
     * Detailed string representation
     */
    public String toDetailedString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", role='" + role + '\'' +
                ", status='" + status + '\'' +
                ", active=" + active +
                ", canViewSales=" + canViewSales +
                ", canManageProducts=" + canManageProducts +
                ", canManageStaff=" + canManageStaff +
                ", canManageOrders=" + canManageOrders +
                ", canManageCustomers=" + canManageCustomers +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id == user.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}