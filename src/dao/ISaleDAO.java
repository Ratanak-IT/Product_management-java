
package dao;

import model.Sale;

import java.sql.Date;
import java.sql.SQLException;
import java.util.Map;

public interface ISaleDAO {
    // Records a new sale in the database
    void recordSale(Sale s) throws SQLException;

    // Generates a report of total revenue per product
    Map<String, Double> totalRevenuePerProduct() throws SQLException;

    // Generates a report of daily profit
    Map<Date, Double> dailyProfit() throws SQLException;
}