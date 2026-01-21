package service;

import java.sql.Date;
import java.util.Map;

public interface ISaleService {
    void sellProduct(String productCode, int quantity, double discount,
                     String customer, String saler);
    void showTotalRevenuePerProduct();
    void showDailyProfit();

}