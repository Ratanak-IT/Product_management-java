package service;

import dao.IProductDAO;
import dao.ISaleDAO;
import dao.ProductDAO;
import dao.SaleDAO;
import model.Product;
import model.Sale;
import util.TelegramBot;

import java.sql.SQLException;

public class SaleService {
    private IProductDAO productDAO;
    private ISaleDAO saleDAO;

    public SaleService() {
        this.productDAO = new ProductDAO();
        this.saleDAO = new SaleDAO();
    }

    public void sellProduct(int productId, int quantity, double discount, String customer, String saler) {
        try {
            Product product = productDAO.getProductById(productId);
            if (product == null) {
                System.out.println("Product not found!");
                return;
            }
            if (product.getQuantity() < quantity) {
                System.out.println("Not enough stock!");
                return;
            }
            // Record sale
            Sale sale = new Sale(productId, quantity, discount, customer, saler);
            saleDAO.recordSale(sale);
            // Update stock
            productDAO.updateStock(productId, quantity);
            double totalPrice = product.getPrice() * quantity - discount;
            // Telegram notification
            String msg = "✅ Sale Success!\nProduct: " + product.getProductName() + "\nQuantity: " + quantity + "\nTotal: $" + totalPrice;
            TelegramBot.sendMessage(msg);
            System.out.println("Sale recorded successfully! Total: $" + totalPrice);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void showTotalRevenue() {
        try {
            saleDAO.totalRevenuePerProduct().forEach((k, v) -> System.out.println(k + " : $" + v));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void showDailyProfit() {
        try {
            saleDAO.dailyProfit().forEach((k, v) -> System.out.println(k + " : $" + v));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}