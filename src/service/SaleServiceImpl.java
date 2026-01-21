package service;

import config.DBConnection;
import dao.ISaleDAO;
import dao.SaleDAO;
import model.Product;
import model.Sale;
import util.BakongVerifier;
import util.KHQRUtil;
import util.TelegramBot;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Scanner;

public class SaleServiceImpl implements ISaleService {

    private final Scanner scanner = new Scanner(System.in);
    private static final double USD_TO_KHR_RATE = 3500;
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
            // 1. Find product & validate
            Product product = findProductByCode(productCode.trim());
            if (product == null) {
                System.out.println("× No product found with code: " + productCode);
                return;
            }

            if (product.getProductId() == null || product.getProductId() <= 0) {
                System.out.println("× Invalid product ID from database (null or <=0): " + product.getProductId());
                return;
            }

            if (product.getQuantity() < quantity) {
                System.out.println("× Not enough stock. Available: " + product.getQuantity());
                return;
            }

            double totalBeforeDiscountUSD = product.getPrice() * quantity;
            if (discount > totalBeforeDiscountUSD) {
                System.out.println("× Discount cannot exceed total price");
                return;
            }

            double finalTotalUSD = totalBeforeDiscountUSD - discount;
            double finalTotalKHR = finalTotalUSD * USD_TO_KHR_RATE;

            // Show summary
            System.out.println("\nSale Summary:");
            System.out.printf("  Product ID  : %d\n", product.getProductId());
            System.out.printf("  Code        : %s\n", product.getProductCode());
            System.out.printf("  Name        : %s\n", product.getProductName());
            System.out.printf("  Quantity    : %d\n", quantity);
            System.out.printf("  Unit Price  : $%.2f\n", product.getPrice());
            System.out.printf("  Discount    : $%.2f\n", discount);
            System.out.printf("  Total USD   : $%.2f\n", finalTotalUSD);
            System.out.printf("  Total KHR   : %,.0f KHR\n", finalTotalKHR);

            // 2. Choose payment method
            String paymentMethod = null;
            while (true) {
                System.out.print("\nPayment method? [1] KHQR (scan QR)  [2] Cash / Other : ");
                String choice = scanner.nextLine().trim().toLowerCase();

                if (choice.equals("1") || choice.equals("khqr") || choice.equals("q")) {
                    paymentMethod = "KHQR";
                    break;
                } else if (choice.equals("2") || choice.equals("cash") || choice.equals("c")) {
                    paymentMethod = "CASH";
                    break;
                } else {
                    System.out.println("Invalid choice. Enter 1 or 2.");
                }
            }

            boolean paymentConfirmed = false;
            String md5Hash = null;
            String qrString = null;

            if ("KHQR".equals(paymentMethod)) {
                System.out.println("\nPreparing KHQR payment (" + String.format("%,.0f", finalTotalKHR) + " KHR)...");

                qrString = KHQRUtil.generateKHQR(finalTotalKHR);
                md5Hash = KHQRUtil.getLastGeneratedMD5();

                if (qrString != null && md5Hash != null && !md5Hash.isEmpty()) {
                    displayPaymentScreen(product, quantity, discount, finalTotalUSD, finalTotalKHR, qrString, md5Hash);
                    System.out.println("→ QR generated. MD5: " + md5Hash);
                    paymentConfirmed = confirmPayment(md5Hash);
                } else {
                    System.out.println("× KHQR generation failed.");
                }

                if (!paymentConfirmed) {
                    System.out.print("KHQR not confirmed. Switch to cash? (y/n): ");
                    String fallback = scanner.nextLine().trim().toLowerCase();
                    if (fallback.equals("y") || fallback.equals("yes")) {
                        paymentMethod = "CASH";
                    } else {
                        System.out.println("× Sale cancelled.");
                        return;
                    }
                }
            }

            // Cash / fallback confirmation
            if ("CASH".equals(paymentMethod)) {
                System.out.printf("→ Pay %,.0f KHR in cash/other.\n", finalTotalKHR);
                System.out.print("Confirm full payment received? (y/n): ");
                String manualConfirm = scanner.nextLine().trim().toLowerCase();

                if (manualConfirm.equals("y") || manualConfirm.equals("yes")) {
                    paymentConfirmed = true;
                    System.out.println("→ Cash payment confirmed.");
                } else {
                    System.out.println("× Sale cancelled.");
                    return;
                }
            }

            if (!paymentConfirmed) {
                System.out.println("× Payment not confirmed. Aborted.");
                return;
            }

            // 3. Record sale & update stock
            System.out.println("\nDEBUG: Starting transaction commit...");
            System.out.println("  Product ID     : " + product.getProductId());
            System.out.println("  Quantity sold  : " + quantity);
            System.out.println("  Discount       : " + discount);

            // Record sale
            try {
                Sale sale = new Sale(product.getProductId(), quantity, discount, customer.trim(), saler);
                saleDAO.recordSale(sale);
                System.out.println("→ Sale recorded OK.");
            } catch (Exception ex) {
                System.out.println("× ERROR recording sale: " + ex.getMessage());
                ex.printStackTrace();
                System.out.println("Sale aborted – check database / DAO implementation.");
                return;
            }

            // Update stock (positive quantity = deduct)
            try {
                System.out.println("DEBUG: Deducting stock: " + quantity + " for product ID " + product.getProductId());
                productService.updateStock(product.getProductId(), quantity);
                System.out.println("→ Stock updated OK.");
            } catch (Exception ex) {
                System.out.println("× ERROR updating stock: " + ex.getMessage());
                ex.printStackTrace();
                System.out.println("Warning: Sale recorded but stock NOT updated! Manual fix needed.");
            }

            // 4. Receipt
            String saleDateTime = LocalDateTime.now().format(DATE_FORMAT);

            System.out.println("\n╔════════════════════════════════════════════════════╗");
            System.out.println("║          SALE COMPLETED SUCCESSFULLY               ║");
            System.out.println("╠════════════════════════════════════════════════════╣");
            System.out.printf("║ Code         : %-38s ║\n", product.getProductCode());
            System.out.printf("║ Product      : %-38s ║\n", product.getProductName());
            System.out.printf("║ Quantity     : %38d ║\n", quantity);
            System.out.printf("║ Unit Price   : $%37.2f ║\n", product.getPrice());
            System.out.printf("║ Discount     : $%37.2f ║\n", discount);
            System.out.printf("║ TOTAL (USD)  : $%37.2f ║\n", finalTotalUSD);
            System.out.printf("║ TOTAL (KHR)  : %38s KHR ║\n", String.format("%,.0f", finalTotalKHR));
            System.out.printf("║ Customer     : %-38s ║\n", customer);
            System.out.printf("║ Saler        : %-38s ║\n", saler);
            System.out.printf("║ Date/Time    : %-38s ║\n", saleDateTime);
            System.out.printf("║ Payment      : %-38s ║\n", paymentMethod);
            System.out.println("╚════════════════════════════════════════════════════╝");

            // 5. Telegram notification
            try {
                String telegramMessage = """
                    🛍️ SALE SUCCESS
                    Code     : %s
                    Product  : %s
                    Qty      : %d
                    Total USD: $%.2f
                    Total KHR: %,.0f KHR
                    Customer : %s
                    Saler    : %s
                    Date     : %s
                    Payment  : %s
                    """.formatted(
                        product.getProductCode(),
                        product.getProductName(),
                        quantity,
                        finalTotalUSD,
                        finalTotalKHR,
                        customer,
                        saler,
                        saleDateTime,
                        paymentMethod
                );
                TelegramBot.sendMessage(telegramMessage);
            } catch (Exception te) {
                System.out.println("Warning: Telegram failed: " + te.getMessage());
            }

            System.out.println("→ Transaction completed.");

        } catch (SQLException e) {
            System.out.println("× Database error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("× Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void displayPaymentScreen(Product product, int quantity, double discount,
                                      double totalUSD, double totalKHR,
                                      String qrString, String md5) {
        System.out.println("\n╔════════════════════════════════════════════════════╗");
        System.out.println("║              KHQR PAYMENT REQUEST                  ║");
        System.out.println("╠════════════════════════════════════════════════════╣");
        System.out.printf("║ Product   : %-38s ║\n", product.getProductName());
        System.out.printf("║ Code      : %-38s ║\n", product.getProductCode());
        System.out.printf("║ Qty       : %38d ║\n", quantity);
        System.out.printf("║ Price     : $%37.2f ║\n", product.getPrice());
        System.out.printf("║ Discount  : $%37.2f ║\n", discount);
        System.out.printf("║ TOTAL     : %38s KHR ║\n", String.format("%,.0f", totalKHR));
        System.out.println("║                                                    ║");
        System.out.println("║     Scan this QR with ABA / ACLEDA / any bank      ║");
        System.out.println("╚════════════════════════════════════════════════════╝");

        if (qrString != null && qrString.length() > 100) {
            System.out.println("\nKHQR String (copy-paste to QR generator if needed):");
            System.out.println(qrString.substring(0, 100) + "...");
            System.out.println("(Full string is long — in real app show image instead)");
        }

        if (md5 != null) {
            System.out.println("MD5 for verification: " + md5);
        }
    }

    private boolean confirmPayment(String md5) {
        if (md5 == null || md5.isEmpty()) {
            System.out.println("× No MD5 available for verification");
            return false;
        }

        final int MAX_ATTEMPTS = 60;   // ~10 minutes
        final int SLEEP_SECONDS = 10;

        System.out.println("→ Starting payment polling (max " + MAX_ATTEMPTS + " attempts, ~10 min)...");

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            System.out.print("Checking payment... attempt " + attempt + "/" + MAX_ATTEMPTS + "\r");

            if (BakongVerifier.checkPaymentByMD5(md5)) {
                System.out.println("\nPayment confirmed via KHQR!");
                return true;
            }

            try {
                Thread.sleep(SLEEP_SECONDS * 1000L);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                System.out.println("\nPolling interrupted.");
                return false;
            }
        }

        System.out.println("\nPayment not received within time limit.");
        return false;
    }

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