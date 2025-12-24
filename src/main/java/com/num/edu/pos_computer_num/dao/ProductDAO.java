package com.num.edu.pos_computer_num.dao;

import com.num.edu.pos_computer_num.model.Product;
import com.num.edu.pos_computer_num.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Product Data Access Object - FINAL CORRECTED VERSION
 * Matches your actual database schema: sku, brand, unit_price, spec, status
 */
public class ProductDAO {

    /**
     * Get all products with category names
     */
    public List<Product> getAll() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, c.name AS category_name " +
                "FROM products p " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "ORDER BY p.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Product product = extractProductFromResultSet(rs);
                product.setCategoryName(rs.getString("category_name"));
                products.add(product);
            }
        }

        return products;
    }

    /**
     * Get product by ID
     */
    public Product getById(int id) throws SQLException {
        String sql = "SELECT p.*, c.name AS category_name " +
                "FROM products p " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "WHERE p.id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Product product = extractProductFromResultSet(rs);
                product.setCategoryName(rs.getString("category_name"));
                return product;
            }
        }

        return null;
    }


    /**
     * Get products by category ID (int parameter)
     */
    public List<Product> getByCategory(int categoryId) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, c.name AS category_name " +
                "FROM products p " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "WHERE p.category_id = ? " +
                "ORDER BY p.name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, categoryId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Product product = extractProductFromResultSet(rs);
                product.setCategoryName(rs.getString("category_name"));
                products.add(product);
            }
        }

        return products;
    }
    public int getLowStockCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM products WHERE stock <= 10 AND stock > 0";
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
     * Get products by category name (String parameter)
     */
    public List<Product> getByCategory(String categoryName) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, c.name AS category_name " +
                "FROM products p " +
                "INNER JOIN categories c ON p.category_id = c.id " +
                "WHERE c.name = ? " +
                "ORDER BY p.name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, categoryName);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Product product = extractProductFromResultSet(rs);
                product.setCategoryName(rs.getString("category_name"));
                products.add(product);
            }
        }

        return products;
    }

    /**
     * Search products by name, SKU, or brand
     */
    public List<Product> search(String keyword) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, c.name AS category_name " +
                "FROM products p " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "WHERE p.name LIKE ? OR p.sku LIKE ? OR p.brand LIKE ? OR p.spec LIKE ? " +
                "ORDER BY p.name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Product product = extractProductFromResultSet(rs);
                product.setCategoryName(rs.getString("category_name"));
                products.add(product);
            }
        }

        return products;
    }

    /**
     * Save new product
     */
    public int save(Product product) throws SQLException {
        String sql = "INSERT INTO products (sku, name, brand, category_id, unit_price, stock, spec, image_path, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, product.getSku());
            stmt.setString(2, product.getName());
            stmt.setString(3, product.getBrand());
            stmt.setInt(4, product.getCategoryId());
            stmt.setDouble(5, product.getUnitPrice());
            stmt.setInt(6, product.getStock());
            stmt.setString(7, product.getSpec());
            stmt.setString(8, product.getImagePath());
            stmt.setString(9, product.getStatus() != null ? product.getStatus() : "ACTIVE");

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating product failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    product.setId(generatedId);
                    return generatedId;
                } else {
                    throw new SQLException("Creating product failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Update existing product
     */
    public void update(Product product) throws SQLException {
        String sql = "UPDATE products SET sku = ?, name = ?, brand = ?, category_id = ?, " +
                "unit_price = ?, stock = ?, spec = ?, image_path = ?, status = ? " +
                "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getSku());
            stmt.setString(2, product.getName());
            stmt.setString(3, product.getBrand());
            stmt.setInt(4, product.getCategoryId());
            stmt.setDouble(5, product.getUnitPrice());
            stmt.setInt(6, product.getStock());
            stmt.setString(7, product.getSpec());
            stmt.setString(8, product.getImagePath());
            stmt.setString(9, product.getStatus());
            stmt.setInt(10, product.getId());

            stmt.executeUpdate();
        }
    }

    /**
     * Delete product (checks for orders first)
     */
    public void delete(int id) throws SQLException {
        // Check if product is used in any orders
        String checkSql = "SELECT COUNT(*) FROM order_items WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setInt(1, id);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next() && rs.getInt(1) > 0) {
                throw new SQLException("Cannot delete product that has been ordered. Consider marking it as INACTIVE instead.");
            }
        }

        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    /**
     * Update stock quantity
     */
    public void updateStock(int productId, int newStock) throws SQLException {
        String sql = "UPDATE products SET stock = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, newStock);
            stmt.setInt(2, productId);
            stmt.executeUpdate();
        }
    }

    /**
     * Get low stock products
     */
    public List<Product> getLowStock(int threshold) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, c.name AS category_name " +
                "FROM products p " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "WHERE p.stock <= ? AND p.stock > 0 " +
                "ORDER BY p.stock ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, threshold);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Product product = extractProductFromResultSet(rs);
                product.setCategoryName(rs.getString("category_name"));
                products.add(product);
            }
        }

        return products;
    }

    /**
     * Get total products count
     */
    public int getTotalCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM products";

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
     * Get low stock count
     */
    public int getLowStockCount(int i) throws SQLException {
        String sql = "SELECT COUNT(*) FROM products WHERE stock <= 10 AND stock > 0";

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
     * Get active products count
     */
    public int getActiveProductCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM products WHERE status = 'ACTIVE'";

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
     * Extract Product from ResultSet
     */
    private Product extractProductFromResultSet(ResultSet rs) throws SQLException {
        Product product = new Product();

        product.setId(rs.getInt("id"));
        product.setSku(rs.getString("sku"));
        product.setName(rs.getString("name"));
        product.setBrand(rs.getString("brand"));
        product.setCategoryId(rs.getInt("category_id"));
        product.setUnitPrice(rs.getDouble("unit_price"));
        product.setStock(rs.getInt("stock"));
        product.setSpec(rs.getString("spec"));
        product.setImagePath(rs.getString("image_path"));
        product.setStatus(rs.getString("status"));
        product.setCreatedAt(rs.getTimestamp("created_at"));
        product.setUpdatedAt(rs.getTimestamp("updated_at"));

        return product;
    }
}