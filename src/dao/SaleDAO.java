package dao;

import config.DBConnection;
import model.Sale;

import java.sql.*;
import java.sql.Date;
import java.util.*;

public class SaleDAO implements ISaleDAO {
    private Connection conn = DBConnection.getConn();

    @Override
    public void recordSale(Sale s) throws SQLException {
        String sql = "INSERT INTO sales(product_id, quantity, discount, customer, saler) VALUES(?,?,?,?,?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, s.getProductId());
        stmt.setInt(2, s.getQuantity());
        stmt.setDouble(3, s.getDiscount());
        stmt.setString(4, s.getCustomer());
        stmt.setString(5, s.getSaler());
        stmt.executeUpdate();
    }

    @Override
    public Map<String, Double> totalRevenuePerProduct() throws SQLException {
        String sql = "SELECT p.product_name, SUM(s.quantity * p.price - s.discount) AS total_revenue " +
                "FROM sales s JOIN product p ON s.product_id = p.product_id " +
                "GROUP BY p.product_name";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        Map<String, Double> map = new LinkedHashMap<>();
        while (rs.next()) {
            map.put(rs.getString("product_name"), rs.getDouble("total_revenue"));
        }
        return map;
    }

    @Override
    public Map<Date, Double> dailyProfit() throws SQLException {
        String sql = "SELECT DATE(s.sale_date) AS sale_day, SUM((p.price - p.cost_price) * s.quantity - s.discount) AS profit " +
                "FROM sales s JOIN product p ON s.product_id = p.product_id " +
                "GROUP BY DATE(s.sale_date) ORDER BY sale_day";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        Map<Date, Double> map = new LinkedHashMap<>();
        while (rs.next()) {
            map.put(rs.getDate("sale_day"), rs.getDouble("profit"));
        }
        return map;
    }
}