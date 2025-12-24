package com.num.edu.pos_computer_num.dao;

import com.num.edu.pos_computer_num.model.Order;
import com.num.edu.pos_computer_num.model.OrderItem;
import com.num.edu.pos_computer_num.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * OrderDAO - FINAL VERSION WITH REPORT METHODS
 * Matches your exact table structure:
 * orders: order_code, order_date, customer_id, user_id, subtotal, tax, total,
 *         paid, change_amount, payment_type, order_status, payment_status
 * order_items: order_id, product_id, qty, unit_price, line_total
 */
public class OrderDAO {

    /**
     * Create a new order with items
     */
    public int createOrder(Order order, List<OrderItem> orderItems) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Insert into orders table
            String orderSql = "INSERT INTO orders (order_code, order_date, customer_id, user_id, " +
                    "subtotal, tax, total, paid, change_amount, payment_type, payment_status, order_status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement orderStmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);

            orderStmt.setString(1, order.getOrderNumber());
            orderStmt.setDate(2, Date.valueOf(LocalDate.now()));
            orderStmt.setNull(3, Types.INTEGER); // customer_id null for walk-in
            orderStmt.setInt(4, order.getUserId());
            orderStmt.setDouble(5, order.getSubtotal());
            orderStmt.setDouble(6, order.getTax());
            orderStmt.setDouble(7, order.getTotal());
            orderStmt.setDouble(8, order.getTotal()); // paid = total
            orderStmt.setDouble(9, 0.0); // change_amount = 0
            orderStmt.setString(10, order.getPaymentMethod());
            orderStmt.setString(11, "PAID");
            orderStmt.setString(12, "COMPLETED");

            orderStmt.executeUpdate();

            // Get generated order ID
            ResultSet rs = orderStmt.getGeneratedKeys();
            int orderId = 0;
            if (rs.next()) {
                orderId = rs.getInt(1);
            }

            // Insert into order_items table
            String itemSql = "INSERT INTO order_items (order_id, product_id, qty, unit_price, line_total) " +
                    "VALUES (?, ?, ?, ?, ?)";

            PreparedStatement itemStmt = conn.prepareStatement(itemSql);

            for (OrderItem item : orderItems) {
                itemStmt.setInt(1, orderId);
                itemStmt.setInt(2, item.getProductId());
                itemStmt.setInt(3, item.getQuantity()); // Maps to qty
                itemStmt.setDouble(4, item.getUnitPrice());
                itemStmt.setDouble(5, item.getLineTotal()); // Maps to line_total
                itemStmt.addBatch();
            }

            itemStmt.executeBatch();

            conn.commit();
            return orderId;

        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    /**
     * Get order by ID with items
     */
    public Order getById(int id) throws SQLException {
        String sql = "SELECT o.*, u.full_name as cashier_name FROM orders o " +
                "LEFT JOIN users u ON o.user_id = u.id WHERE o.id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Order order = extractOrderFromResultSet(rs);
                order.setItems(getOrderItems(id));
                return order;
            }
        }
        return null;
    }

    /**
     * Get all orders
     */
    public List<Order> getAll() throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, u.full_name as cashier_name FROM orders o " +
                "LEFT JOIN users u ON o.user_id = u.id ORDER BY o.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                orders.add(extractOrderFromResultSet(rs));
            }
        }
        return orders;
    }

    /**
     * Get orders by date range (for reports)
     */
    public List<Order> getByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, u.full_name as cashier_name FROM orders o " +
                "LEFT JOIN users u ON o.user_id = u.id " +
                "WHERE o.order_date BETWEEN ? AND ? " +
                "ORDER BY o.order_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                orders.add(extractOrderFromResultSet(rs));
            }
        }
        return orders;
    }

    /**
     * Generate next order number
     */
    public String generateOrderNumber() throws SQLException {
        String sql = "SELECT MAX(id) FROM orders";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int lastId = 0;
            if (rs.next()) {
                lastId = rs.getInt(1);
            }
            return String.format("ORD-%06d", lastId + 1);
        }
    }

    /**
     * Get total revenue (all paid orders)
     */
    public double getTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM orders WHERE payment_status = 'PAID'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) return rs.getDouble(1);
            return 0.0;
        }
    }

    /**
     * Get revenue for date range
     */
    public double getRevenueByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM orders " +
                "WHERE order_date BETWEEN ? AND ? AND payment_status = 'PAID'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getDouble(1);
            return 0.0;
        }
    }

    /**
     * Get today's orders count
     */
    public int getTodayOrdersCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE DATE(order_date) = CURDATE()";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
            return 0;
        }
    }

    /**
     * Get today's completed orders count
     */
    public int getTodayCompletedCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders " +
                "WHERE DATE(order_date) = CURDATE() AND order_status = 'COMPLETED'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
            return 0;
        }
    }

    /**
     * Get today's pending orders count
     */
    public int getTodayPendingCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders " +
                "WHERE DATE(order_date) = CURDATE() AND order_status = 'PENDING'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
            return 0;
        }
    }

    /**
     * Get total orders count
     */
    public int getTotalCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) return rs.getInt(1);
            return 0;
        }
    }

    /**
     * Get orders count by date range
     */
    public int getCountByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE order_date BETWEEN ? AND ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
            return 0;
        }
    }

    /**
     * Get order items for an order
     */
    private List<OrderItem> getOrderItems(int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();

        String sql = "SELECT * FROM order_items WHERE order_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setId(rs.getInt("id"));
                item.setOrderId(rs.getInt("order_id"));
                item.setProductId(rs.getInt("product_id"));
                item.setQuantity(rs.getInt("qty")); // YOUR TABLE USES 'qty'
                item.setUnitPrice(rs.getDouble("unit_price"));
                item.setLineTotal(rs.getDouble("line_total"));
                item.setSubtotal(rs.getDouble("line_total")); // Keep in sync

                items.add(item);
            }
        }
        return items;
    }

    /**
     * Extract order from ResultSet
     */
    private Order extractOrderFromResultSet(ResultSet rs) throws SQLException {
        Order order = new Order();

        order.setId(rs.getInt("id"));
        order.setOrderNumber(rs.getString("order_code")); // YOUR TABLE USES 'order_code'
        order.setUserId(rs.getInt("user_id"));

        // Set order date
        Date orderDate = rs.getDate("order_date");
        if (orderDate != null) {
            order.setOrderDate(orderDate.toLocalDate());
        }

        order.setSubtotal(rs.getDouble("subtotal"));
        order.setTax(rs.getDouble("tax"));
        order.setTotal(rs.getDouble("total"));

        order.setPaymentMethod(rs.getString("payment_type")); // YOUR TABLE USES 'payment_type'
        order.setPaymentStatus(rs.getString("payment_status"));
        order.setOrderStatus(rs.getString("order_status"));

        order.setCreatedAt(rs.getTimestamp("created_at"));

        try {
            order.setCashierName(rs.getString("cashier_name"));
        } catch (SQLException e) {
            // cashier_name might not be in result set
        }

        return order;
    }
}