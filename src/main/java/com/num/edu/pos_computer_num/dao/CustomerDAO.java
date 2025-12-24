package com.num.edu.pos_computer_num.dao;

import com.num.edu.pos_computer_num.model.Customer;
import com.num.edu.pos_computer_num.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CustomerDAO - COMPLETE WITH ALL CRUD METHODS
 * Including save, create, update, delete, getAll, getById, search, getTotalCount
 */
public class CustomerDAO {

    /**
     * Save customer (create or update based on ID)
     * If customer.getId() == 0, creates new customer
     * Otherwise, updates existing customer
     */
    public void save(Customer customer) throws SQLException {
        if (customer.getId() == 0) {
            create(customer);
        } else {
            update(customer);
        }
    }


    /**
     * Create new customer
     */
    public void create(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers (name, phone, email, address) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getPhone());
            pstmt.setString(3, customer.getEmail());
            pstmt.setString(4, customer.getAddress());

            pstmt.executeUpdate();

            // Get generated ID
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                customer.setId(rs.getInt(1));
            }
        }
    }

    /**
     * Update existing customer
     */
    public void update(Customer customer) throws SQLException {
        String sql = "UPDATE customers SET name = ?, phone = ?, email = ?, address = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getPhone());
            pstmt.setString(3, customer.getEmail());
            pstmt.setString(4, customer.getAddress());
            pstmt.setInt(5, customer.getId());

            pstmt.executeUpdate();
        }
    }

    /**
     * Delete customer by ID
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM customers WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    /**
     * Get all customers
     */
    public List<Customer> getAll() throws SQLException {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY name";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                customers.add(extractCustomer(rs));
            }
        }

        return customers;
    }

    /**
     * Get customer by ID
     */
    public Customer getById(int id) throws SQLException {
        String sql = "SELECT * FROM customers WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractCustomer(rs);
            }
        }

        return null;
    }

    /**
     * Get customer by phone number
     */
    public Customer getByPhone(String phone) throws SQLException {
        String sql = "SELECT * FROM customers WHERE phone = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, phone);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractCustomer(rs);
            }
        }

        return null;
    }

    /**
     * Search customers by keyword
     */
    public List<Customer> search(String keyword) throws SQLException {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers WHERE name LIKE ? OR phone LIKE ? OR email LIKE ? ORDER BY name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                customers.add(extractCustomer(rs));
            }
        }

        return customers;
    }

    /**
     * Get total customer count
     */
    public int getTotalCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM customers";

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
     * Check if customer exists by phone
     */
    public boolean existsByPhone(String phone) throws SQLException {
        String sql = "SELECT COUNT(*) FROM customers WHERE phone = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, phone);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }

        return false;
    }

    /**
     * Get customers with pagination
     */
    public List<Customer> getCustomersWithPagination(int page, int pageSize) throws SQLException {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY name LIMIT ? OFFSET ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, pageSize);
            pstmt.setInt(2, (page - 1) * pageSize);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                customers.add(extractCustomer(rs));
            }
        }

        return customers;
    }


    /**
     * Extract customer from result set
     */
    private Customer extractCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setId(rs.getInt("id"));
        customer.setName(rs.getString("name"));
        customer.setPhone(rs.getString("phone"));
        customer.setEmail(rs.getString("email"));
        customer.setAddress(rs.getString("address"));

        // Handle optional timestamp columns
        try {
            customer.setCreatedAt(rs.getTimestamp("created_at"));
        } catch (SQLException e) {
            // Column might not exist
        }

        try {
            customer.setUpdatedAt(rs.getTimestamp("updated_at"));
        } catch (SQLException e) {
            // Column might not exist
        }

        return customer;
    }
}