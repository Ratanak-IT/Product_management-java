// package dao;
// ProductDAO.java
// Implementation of IProductDAO
// Handles database operations for Product using PostgreSQL
package dao;

import config.DBConnection;
import model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO implements IProductDAO {
    private final Connection conn;

    public ProductDAO() {
        conn = DBConnection.getConn();
    }

    @Override
    public void addProduct(Product p) throws SQLException {
        // Validate product before insertion (basic checks)
        validateProduct(p);

        String sql = """
                INSERT INTO product(product_code, product_name, category, price, cost_price, quantity, status, description)
                VALUES(?,?,?,?,?,?,?,?)
                """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, p.getProductCode());
            stmt.setString(2, p.getProductName());
            stmt.setString(3, p.getCategory());
            stmt.setDouble(4, p.getPrice());
            stmt.setDouble(5, p.getCostPrice());
            stmt.setInt(6, p.getQuantity());
            stmt.setBoolean(7, p.isStatus());
            stmt.setString(8, p.getDescription());
            stmt.executeUpdate();
        }catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
        }
    }

    @Override
    public List<Product> listProducts(int page, int pageSize, String sortBy, boolean asc) throws SQLException {
        // Validate pagination parameters
        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 10; // Default size

        String order = asc ? " ASC" : " DESC";
        String sql = "SELECT * FROM product ORDER BY " + sortBy + order + " LIMIT ? OFFSET ?";
        int offset = (page - 1) * pageSize;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, pageSize);
            stmt.setInt(2, offset);
            try (ResultSet rs = stmt.executeQuery()) {
                List<Product> list = new ArrayList<>();
                while (rs.next()) {
                    Product p = mapResultSetToProduct(rs);
                    list.add(p);
                }
                return list;
            }
        }
    }

    @Override
    public int countProducts() throws SQLException {
        String sql = "SELECT COUNT(*) FROM product";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    @Override
    public Product getProductById(int productId) throws SQLException {
        if (productId <= 0) throw new IllegalArgumentException("Invalid product ID");

        String sql = "SELECT * FROM product WHERE product_id=?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
                return null;
            }
        }
    }

    @Override
    public void updateProduct(Product p) throws SQLException {
        // Validate product before update
        validateProduct(p);

        String sql = """
                UPDATE product
        SET product_name=?, category=?, price=?, cost_price=?, quantity=?, status=?, description=?
        WHERE product_code=?
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, p.getProductName());
            stmt.setString(2, p.getCategory());
            stmt.setDouble(3, p.getPrice());
            stmt.setDouble(4, p.getCostPrice());
            stmt.setInt(5, p.getQuantity());
            stmt.setBoolean(6, p.isStatus());
            stmt.setString(7, p.getDescription());
            stmt.setString(8, p.getProductCode());
            stmt.executeUpdate();
        }
    }
    @Override
    public Product getProductByCode(String code) throws SQLException {

        if (code == null || code.isEmpty()) {
            throw new IllegalArgumentException("Product code cannot be empty");
        }

        String sql = "SELECT * FROM product WHERE product_code = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, code);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }

                return null;
            }
        }
    }


    @Override
    public boolean deleteProduct(int productId) throws SQLException {

        if (productId <= 0) {
            throw new IllegalArgumentException("Invalid product ID");
        }

        String sql = "DELETE FROM product WHERE product_id=?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);

            return stmt.executeUpdate() > 0;
        }
    }



    @Override
    public void updateStock(int productId, int quantitySold) throws SQLException {
        if (productId <= 0 || quantitySold <= 0) {
            throw new IllegalArgumentException("Invalid product ID or quantity (must be positive)");
        }

        String sql = """
        UPDATE product
        SET quantity = quantity - ?,
            status = CASE WHEN quantity - ? <= 0 THEN false ELSE true END
        WHERE product_id = ?
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, quantitySold);
            stmt.setInt(2, quantitySold);
            stmt.setInt(3, productId);
            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Product with ID " + productId + " not found or update failed");
            }
        }
    }

    @Override
    public List<Product> searchByCode(String code) throws SQLException {
        if (code == null || code.isEmpty()) throw new IllegalArgumentException("Search code cannot be empty");

        String sql = "SELECT * FROM product WHERE product_code LIKE ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + code + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                List<Product> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapResultSetToProduct(rs));
                }
                return list;
            }
        }
    }

    @Override
    public List<Product> searchByCategory(String category) throws SQLException {

        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Search category cannot be empty");
        }

        String sql = "SELECT * FROM product WHERE category ILIKE ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + category.trim() + "%");

            try (ResultSet rs = stmt.executeQuery()) {

                List<Product> list = new ArrayList<>();

                while (rs.next()) {
                    list.add(mapResultSetToProduct(rs));
                }

                return list;
            }
        }
    }


    // Helper method to map ResultSet to Product object
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("product_id"));
        p.setProductCode(rs.getString("product_code"));
        p.setProductName(rs.getString("product_name"));
        p.setCategory(rs.getString("category"));
        p.setPrice(rs.getDouble("price"));
        p.setCostPrice(rs.getDouble("cost_price"));
        p.setQuantity(rs.getInt("quantity"));
        p.setStatus(rs.getBoolean("status"));
        p.setDescription(rs.getString("description"));
        return p;
    }

    // Validation helper for product fields
    private void validateProduct(Product p) {
        if (p.getProductCode() == null || p.getProductCode().isEmpty()) throw new IllegalArgumentException("Product code cannot be empty");
        if (p.getProductName() == null || p.getProductName().isEmpty()) throw new IllegalArgumentException("Product name cannot be empty");
        if (p.getCategory() == null || p.getCategory().isEmpty()) throw new IllegalArgumentException("Category cannot be empty");
        if (p.getPrice() <= 0) throw new IllegalArgumentException("Price must be positive");
        if (p.getCostPrice() <= 0) throw new IllegalArgumentException("Cost price must be positive");
        if (p.getQuantity() < 0) throw new IllegalArgumentException("Quantity cannot be negative");
    }
}