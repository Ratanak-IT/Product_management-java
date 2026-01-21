// package dao;
// SaleDAO.java
// Implementation of ISaleDAO
// Handles database operations for Sale using PostgreSQL
package dao;

import config.DBConnection;
import model.Sale;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class SaleDAO implements ISaleDAO {
    private final Connection conn = DBConnection.getConn();

    @Override
    public void recordSale(Sale s) throws SQLException {
        // Validate sale before insertion
        validateSale(s);

        String sql = "INSERT INTO sales(product_id, quantity, discount, customer, saler) VALUES(?,?,?,?,?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, s.getProductId());
            stmt.setInt(2, s.getQuantity());
            stmt.setDouble(3, s.getDiscount());
            stmt.setString(4, s.getCustomer());
            stmt.setString(5, s.getSaler());
            stmt.executeUpdate();
        }
    }

    @Override
    public Map<String, Double> totalRevenuePerProduct() throws SQLException {
        String sql =
                "SELECT p.product_name, " +
                        "SUM((p.price * s.quantity) - ((p.price * s.quantity) * s.discount / 100)) AS total_revenue " +
                        "FROM sales s JOIN product p ON s.product_id = p.product_id " +
                        "GROUP BY p.product_name";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            Map<String, Double> map = new LinkedHashMap<>();
            while (rs.next()) {
                map.put(rs.getString("product_name"), rs.getDouble("total_revenue"));
            }
            return map;
        }
    }

    @Override
    public Map<Date, Double> dailyProfit() throws SQLException {

        String sql =
                "SELECT DATE(s.sale_date) AS sale_day, " +
                        "SUM(((p.price * s.quantity) - ((p.price * s.quantity) * s.discount / 100)) " +
                        "- (p.cost_price * s.quantity)) AS profit " +
                        "FROM sales s JOIN product p ON s.product_id = p.product_id " +
                        "GROUP BY DATE(s.sale_date) ORDER BY sale_day";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            Map<Date, Double> map = new LinkedHashMap<>();
            while (rs.next()) {
                map.put(rs.getDate("sale_day"), rs.getDouble("profit"));
            }
            return map;
        }
    }

    // Validation helper for sale fields
    private void validateSale(Sale s) {
        if (s.getProductId() <= 0) throw new IllegalArgumentException("Invalid product ID");
        if (s.getQuantity() <= 0) throw new IllegalArgumentException("Quantity must be positive");
        if (s.getDiscount() < 0) throw new IllegalArgumentException("Discount cannot be negative");
        if (s.getCustomer() == null || s.getCustomer().isEmpty())
            throw new IllegalArgumentException("Customer cannot be empty");
        if (s.getSaler() == null || s.getSaler().isEmpty()) throw new IllegalArgumentException("Saler cannot be empty");
    }
}