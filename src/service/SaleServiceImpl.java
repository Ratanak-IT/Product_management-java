// SaleServiceImpl.java (updated sellProduct method)
package service;

import config.DBConnection;
import dao.ISaleDAO;
import dao.SaleDAO;
import model.Product;
import model.Sale;
import util.TelegramBot;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class SaleServiceImpl implements ISaleService {

    private final ISaleDAO saleDAO = new SaleDAO();
    private final IProductService productService = new ProductServiceImpl();

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void sellProduct(String productCode, int quantity, double discount,
                            String customer, String saler) {

        if (productCode == null || productCode.trim().isEmpty()) {
            System.out.println("× Product code cannot be empty");
            return;
        }
        if (quantity <= 0) {
            System.out.println("× Quantity must be greater than 0");
            return;
        }
        if (discount < 0) {
            System.out.println("× Discount cannot be negative");
            return;
        }
        if (customer == null || customer.trim().isEmpty()) {
            System.out.println("× Customer name is required");
            return;
        }

        try {
            // Find product by code
            Product product = findProductByCode(productCode.trim());
            if (product == null) {
                System.out.println("× No product found with code: " + productCode);
                return;
            }

            if (product.getQuantity() < quantity) {
                System.out.println("× Not enough stock. Available: " + product.getQuantity());
                return;
            }

            double totalBeforeDiscount = product.getPrice() * quantity;
            if (discount > totalBeforeDiscount) {
                System.out.println("× Discount cannot exceed total price");
                return;
            }

            // Record sale
            Sale sale = new Sale(product.getProductId(), quantity, discount,
                    customer.trim(), saler);
            saleDAO.recordSale(sale);

            // Update stock
            productService.updateStock(product.getProductId(), quantity);

            double finalTotal = totalBeforeDiscount - discount;
            String saleDateTime = LocalDateTime.now().format(DATE_FORMAT);

            // Beautiful console output
            System.out.println("\n╔════════════════════════════════════════════════════╗");
            System.out.println("║               SALE COMPLETED SUCCESSFULLY           ║");
            System.out.println("╠════════════════════════════════════════════════════╣");
            System.out.printf("║ Code       : %-38s ║\n", product.getProductCode());
            System.out.printf("║ Product    : %-38s ║\n", product.getProductName());
            System.out.printf("║ Quantity   : %38d ║\n", quantity);
            System.out.printf("║ Unit Price : $%37.2f ║\n", product.getPrice());
            System.out.printf("║ Discount   : $%37.2f ║\n", discount);
            System.out.printf("║ TOTAL      : $%37.2f ║\n", finalTotal);
            System.out.printf("║ Customer   : %-38s ║\n", customer);
            System.out.printf("║ Saler      : %-38s ║\n", saler);
            System.out.printf("║ Date/Time  : %-38s ║\n", saleDateTime);
            System.out.println("╚════════════════════════════════════════════════════╝");

            // Telegram notification
            String telegramMessage = """
                🛍️ SALE SUCCESS
                Code      : %s
                Product   : %s
                Quantity  : %d
                Total     : $%.2f
                Customer  : %s
                Saler     : %s
                Date      : %s
                """.formatted(
                    product.getProductCode(),
                    product.getProductName(),
                    quantity,
                    finalTotal,
                    customer,
                    saler,
                    saleDateTime
            );

            TelegramBot.sendMessage(telegramMessage);

        } catch (SQLException e) {
            System.out.println("× Database error during sale: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Helper method to find product by exact code
    private Product findProductByCode(String code) throws SQLException {
        String sql = "SELECT * FROM product WHERE product_code = ? LIMIT 1";
        try (PreparedStatement stmt = DBConnection.getConn().prepareStatement(sql)) {
            stmt.setString(1, code);
            try (ResultSet rs = stmt.executeQuery()) {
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
            }
        }
        return null;
    }

    @Override
    public void showTotalRevenuePerProduct() {
        try {
            Map<String, Double> revenue = saleDAO.totalRevenuePerProduct();
            if (revenue.isEmpty()) {
                System.out.println("No sales data available yet.");
                return;
            }

            System.out.println("\n╔════════════════════════════════════════════════════╗");
            System.out.println("║          TOTAL REVENUE PER PRODUCT                 ║");
            System.out.println("╠════════════════════════════════════════════════════╣");

            for (Map.Entry<String, Double> entry : revenue.entrySet()) {
                System.out.printf("║ %-35s : $%,12.2f ║\n",
                        entry.getKey(), entry.getValue());
            }

            System.out.println("╚════════════════════════════════════════════════════╝");
        } catch (SQLException e) {
            System.out.println("× Error loading revenue report: " + e.getMessage());
        }
    }

    @Override
    public void showDailyProfit() {
        try {
            var profit = saleDAO.dailyProfit();
            if (profit.isEmpty()) {
                System.out.println("No sales recorded yet.");
                return;
            }
            System.out.println("\nDaily Profit Report:");
            profit.forEach((date, amount) ->
                    System.out.printf("  %s : $%,.2f%n", date, amount));
        } catch (SQLException e) {
            System.out.println("× Error loading profit report: " + e.getMessage());
        }
    }
}