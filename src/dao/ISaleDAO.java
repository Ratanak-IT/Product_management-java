package dao;

import model.Sale;

import java.sql.Date;
import java.sql.SQLException;
import java.util.Map;

public interface ISaleDAO {
    void recordSale(Sale s) throws SQLException;

    Map<String, Double> totalRevenuePerProduct() throws SQLException;

    Map<Date, Double> dailyProfit() throws SQLException;
}