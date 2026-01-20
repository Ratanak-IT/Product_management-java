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
        String sql = """
                INSERT INTO product(product_code, product_name, category, price, cost_price, quantity, status, description)
                VALUES(?,?,?,?,?,?,?,?)
                """;
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, p.getProductCode());
        stmt.setString(2, p.getProductName());
        stmt.setString(3, p.getCategory());
        stmt.setDouble(4, p.getPrice());
        stmt.setDouble(5, p.getCostPrice());
        stmt.setInt(6, p.getQuantity());
        stmt.setBoolean(7, p.isStatus());
        stmt.setString(8, p.getDescription());
        stmt.executeUpdate();
    }

    @Override
    public List<Product> listProducts(int page, int pageSize, String sortBy, boolean asc) throws SQLException {
        String order = asc ? " ASC" : " DESC";
        String sql = "SELECT * FROM product ORDER BY " + sortBy + order + " LIMIT ? OFFSET ?";
        int offset = (page - 1) * pageSize;
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, pageSize);
        stmt.setInt(2, offset);
        ResultSet rs = stmt.executeQuery();
        List<Product> list = new ArrayList<>();
        while (rs.next()) {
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
            list.add(p);
        }
        return list;
    }

    @Override
    public int countProducts() throws SQLException {
        String sql = "SELECT COUNT(*) FROM product";
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(sql);
        if (rs.next()) {
            return rs.getInt(1);
        }
        return 0;
    }

    @Override
    public Product getProductById(int productId) throws SQLException {
        String sql = "SELECT * FROM product WHERE product_id=?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, productId);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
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
        return null;
    }

    @Override
    public void updateProduct(Product p) throws SQLException {
        String sql = """
                UPDATE product
                SET product_code=?, product_name=?, category=?, price=?, cost_price=?, quantity=?, status=?, description=?
                WHERE product_id=?
                """;
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, p.getProductCode());
        stmt.setString(2, p.getProductName());
        stmt.setString(3, p.getCategory());
        stmt.setDouble(4, p.getPrice());
        stmt.setDouble(5, p.getCostPrice());
        stmt.setInt(6, p.getQuantity());
        stmt.setBoolean(7, p.isStatus());
        stmt.setString(8, p.getDescription());
        stmt.setInt(9, p.getProductId());
        stmt.executeUpdate();
    }

    @Override
    public void deleteProduct(int productId) throws SQLException {
        String sql = "DELETE FROM product WHERE product_id=?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, productId);
        stmt.executeUpdate();
    }

    @Override
    public void updateStock(int productId, int quantitySold) throws SQLException {
        String sql = """
                UPDATE product
                SET quantity = quantity - ?,
                    status = CASE WHEN quantity - ? <= 0 THEN false ELSE true END
                WHERE product_id = ?
                """;
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, quantitySold);
        stmt.setInt(2, quantitySold);
        stmt.setInt(3, productId);
        stmt.executeUpdate();
    }

    @Override
    public List<Product> searchByCode(String code) throws SQLException {
        String sql = "SELECT * FROM product WHERE product_code LIKE ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, "%" + code + "%");
        ResultSet rs = stmt.executeQuery();
        List<Product> list = new ArrayList<>();
        while (rs.next()) {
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
            list.add(p);
        }
        return list;
    }

    @Override
    public List<Product> searchByCategory(String category) throws SQLException {
        String sql = "SELECT * FROM product WHERE category LIKE ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, "%" + category + "%");
        ResultSet rs = stmt.executeQuery();
        List<Product> list = new ArrayList<>();
        while (rs.next()) {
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
            list.add(p);
        }
        return list;
    }
}