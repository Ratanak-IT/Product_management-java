package service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import config.DBConnection;
import dao.ISaleDAO;
import dao.SaleDAO;
import model.Product;
import model.Sale;
import util.BakongVerifier;
import util.DisplayUtil;
import util.KHQRUtil;
import util.TelegramBot;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Map;
import java.util.Scanner;

public class SaleServiceImpl implements ISaleService {

    private final Scanner scanner = new Scanner(System.in);
    private static final double USD_TO_KHR_RATE = 4200;
    private final ISaleDAO saleDAO = new SaleDAO();
    private final IProductService productService = new ProductServiceImpl();

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    @Override
    public void sellProduct(String productCode, int quantity, double discountPercent,
                            String customer, String saler) {

        // 1️⃣ Validate basic inputs
        if (productCode == null || productCode.trim().isEmpty()) {
            System.out.println("× Product code cannot be empty");
            return;
        }

        if (quantity <= 0) {
            System.out.println("× Quantity must be greater than 0");
            return;
        }

        if (discountPercent < 0 || discountPercent > 100) {
            System.out.println("× Discount must be between 0% and 100%");
            return;
        }

        if (customer == null || customer.trim().isEmpty()) {
            System.out.println("× Customer name is required");
            return;
        }

        try {
            // 2️⃣ Find product by code (immediate invalid code check)
            Product product = findProductByCode(productCode.trim());
            if (product == null) {
                System.out.println("× Invalid product code: " + productCode);
                return;
            }

            if (product.getQuantity() < quantity) {
                System.out.println("× Not enough stock. Available: " + product.getQuantity());
                return;
            }

            // 3️⃣ Calculate totals
            double totalBeforeDiscountUSD = product.getPrice() * quantity;
            double discountAmount = totalBeforeDiscountUSD * (discountPercent / 100.0);
            double finalTotalUSD = totalBeforeDiscountUSD - discountAmount;
            double finalTotalKHR = finalTotalUSD * USD_TO_KHR_RATE;

            // 4️⃣ Show summary
            DisplayUtil.displayKHQRSummaryTable(product, quantity, discountPercent, USD_TO_KHR_RATE);

            // 5️⃣ Payment method selection
            String paymentMethod = null;
            while (true) {
                System.out.print("\nPayment method? [1] KHQR  [2] Cash / Other : ");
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

            // 6️⃣ KHQR Payment
            if ("KHQR".equals(paymentMethod)) {
                System.out.println("\nPreparing KHQR payment (" + String.format("%,.0f", finalTotalKHR) + " KHR)...");

                qrString = KHQRUtil.generateKHQR(finalTotalKHR);
                md5Hash = KHQRUtil.getLastGeneratedMD5();

                if (qrString != null && md5Hash != null && !md5Hash.isEmpty()) {
                    displayPaymentScreen(product, quantity, discountPercent, finalTotalUSD, finalTotalKHR, qrString, md5Hash);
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

            // 7️⃣ Cash / fallback confirmation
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

            // 8️⃣ Record sale & update stock
            try {
                Sale sale = new Sale(product.getProductId(), quantity, discountPercent, customer.trim(), saler);
                saleDAO.recordSale(sale);
                System.out.println("→ Sale recorded OK.");
            } catch (Exception ex) {
                System.out.println("× ERROR recording sale: " + ex.getMessage());
                ex.printStackTrace();
                return;
            }

            try {
                productService.updateStock(product.getProductId(), quantity);
                System.out.println("→ Stock updated OK.");
            } catch (Exception ex) {
                System.out.println("× ERROR updating stock: " + ex.getMessage());
                ex.printStackTrace();
                System.out.println("Warning: Sale recorded but stock NOT updated! Manual fix needed.");
            }

            // 9️⃣ Print receipt
            String saleDateTime = LocalDateTime.now().format(DATE_FORMAT);


            DisplayUtil.displaySaleSummary(product, quantity, discountPercent, USD_TO_KHR_RATE,
                    customer, saler, saleDateTime, paymentMethod);

            // 10️⃣ Telegram notification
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
                                      String qrString, String md5) throws Exception {
        DisplayUtil.displayKHQRSummaryTable(product, quantity, discount, USD_TO_KHR_RATE);

        if (qrString != null && qrString.length() > 100) {
            System.out.println("\nKHQR String (copy-paste to QR generator if needed):");
//            System.out.println(qrString.substring(0, 100) + "...");
            displayPaymentScreenSwing(
                    product,
                    quantity,
                    discount,
                    totalUSD,
                    totalKHR,
                    qrString,
                    md5
            );
            System.out.println("(Full string is long — in real app show image instead)");
        }

        if (md5 != null) {
            System.out.println("MD5 for verification: " + md5);
        }
    }

    public static String generateQRBase64(String text, int width, int height)
            throws WriterException, Exception {

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                image.setRGB(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
            }
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "png", baos);

        return Base64.getEncoder().encodeToString(baos.toByteArray());
    }
    public static BufferedImage generateQRImage(String text, int width, int height, ErrorCorrectionLevel h)
            throws WriterException {

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                image.setRGB(x, y, bitMatrix.get(x, y)
                        ? 0xFF000000   // black
                        : 0xFFFFFFFF); // white
            }
        }
        return image;
    }

    private void displayPaymentScreenSwing(
            Product product,
            int quantity,
            double discount,
            double totalUSD,
            double totalKHR,
            String qrString,
            String md5
    ) throws Exception {

        JFrame frame = new JFrame("KHQR Payment");
        frame.setSize(460, 680);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.getContentPane().setBackground(new Color(245, 247, 250)); // light modern bg

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.setBackground(new Color(245, 247, 250));

        // Title - bigger & nicer font
        JLabel title = new JLabel("KHQR PAYMENT REQUEST", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(30, 58, 138)); // deep blue
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);

        panel.add(Box.createVerticalStrut(20));

        // Product info - use monospaced or clean font for alignment
        Font infoFont = new Font("Segoe UI", Font.PLAIN, 15);
        Font boldFont = new Font("Segoe UI", Font.BOLD, 15);

        addInfoLabel(panel, "Product", product.getProductName(), infoFont, boldFont);
        addInfoLabel(panel, "Code   ", product.getProductCode(), infoFont, boldFont);
        addInfoLabel(panel, "Qty    ", String.valueOf(quantity), infoFont, boldFont);
        addInfoLabel(panel, "Price  ", String.format("$%.2f", product.getPrice()), infoFont, boldFont);
        if (discount > 0) {
            addInfoLabel(panel, "Discount", String.format("-$%.2f", discount), infoFont, boldFont);
        }
        panel.add(Box.createVerticalStrut(12));
        JLabel totalLabel = new JLabel(String.format("TOTAL: %,.0f KHR", totalKHR), SwingConstants.CENTER);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalLabel.setForeground(new Color(220, 38, 38)); // nice red for total
        totalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(totalLabel);

        JLabel usdHint = new JLabel(String.format("≈ $%.2f USD", totalUSD), SwingConstants.CENTER);
        usdHint.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        usdHint.setForeground(new Color(107, 114, 128));
        usdHint.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(usdHint);

        panel.add(Box.createVerticalStrut(30));

        // ── QR Code Area ───────────────────────────────
        if (qrString != null && qrString.length() > 50) {  // basic sanity check
            // Optional: use higher error correction so we can safely overlay small logo
            BufferedImage qrImage = generateQRImage(qrString, 320, 320, ErrorCorrectionLevel.H); // ← important

            // Optional: overlay small logo (20-25% size) - very popular look
            // BufferedImage logo = loadYourLogoSomehow(); // e.g. from resources
            // qrImage = overlayLogo(qrImage, logo, 0.22);   // 22% size

            JLabel qrLabel = new JLabel(new ImageIcon(qrImage));
            qrLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            // Nice border + padding around QR
            JPanel qrContainer = new JPanel();
            qrContainer.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 210), 8, true), // rounded feel
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)
            ));
            qrContainer.setBackground(Color.WHITE);
            qrContainer.add(qrLabel);

            panel.add(qrContainer);
        }

        panel.add(Box.createVerticalStrut(20));

        JLabel scanLabel = new JLabel("Scan with ABA · ACLEDA · Wing · Pi Pay · any bank", SwingConstants.CENTER);
        scanLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        scanLabel.setForeground(new Color(75, 85, 99));
        scanLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(scanLabel);

        if (md5 != null && !md5.isBlank()) {
            panel.add(Box.createVerticalStrut(12));
            JLabel md5Label = new JLabel("MD5: " + md5.toUpperCase(), SwingConstants.CENTER);
            md5Label.setFont(new Font("Consolas", Font.PLAIN, 13));
            md5Label.setForeground(new Color(120, 120, 140));
            md5Label.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(md5Label);
        }

        frame.add(panel);

        // Auto-close timer (changed message to 120s)
        int AUTO_CLOSE_MS = 120_000;
        new javax.swing.Timer(AUTO_CLOSE_MS, e -> {
            if (frame.isVisible()) {
                frame.dispose();
                System.out.println("⏱ Payment QR window auto-closed after 120 seconds.");
            }
        }).start();

        frame.setVisible(true);
    }

    // Helper to make aligned info lines look clean
    private void addInfoLabel(JPanel panel, String label, String value, Font normal, Font bold) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        row.setBackground(panel.getBackground());

        JLabel lblKey = new JLabel(label + " : ");
        lblKey.setFont(bold);
        lblKey.setPreferredSize(new Dimension(90, 24));

        JLabel lblVal = new JLabel(value);
        lblVal.setFont(normal);

        row.add(lblKey);
        row.add(lblVal);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(row);
    }

    private boolean confirmPayment(String md5) {

        if (md5 == null || md5.isEmpty()) {
            System.out.println("× No MD5 available for verification");
            return false;
        }

        final int MAX_ATTEMPTS = 120;
        final int SLEEP_SECONDS = 1;

        int totalSeconds = MAX_ATTEMPTS * SLEEP_SECONDS;

        System.out.println("\nPayment polling started (" + totalSeconds + " seconds timeout)");
        System.out.println("→ Please scan the KHQR now with your banking app\n");

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {

            int remainingSeconds =
                    totalSeconds - ((attempt - 1) * SLEEP_SECONDS);

            System.out.print("\r⏳ Waiting for payment... " + remainingSeconds + "s remaining   ");

            // Check Bakong
            boolean paid = BakongVerifier.checkPaymentByMD5(md5);

            if (paid) {
                System.out.println("\n\n✅ PAYMENT CONFIRMED!");
                return true;
            }

            try {
                Thread.sleep(SLEEP_SECONDS * 1000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        System.out.println("\n\n⌛ Payment timeout (60 seconds expired)");
        System.out.println("→ Customer may not have scanned or payment delayed.");

        return false;
    }


    public Product findProductByCode(String code) throws SQLException {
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
            DisplayUtil.displayRevenueTable(revenue);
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
                TelegramBot.sendMessage("📊 Daily Profit Report\nNo sales recorded yet.");
                return;
            }

            StringBuilder report = new StringBuilder();
            report.append("📊 Daily Profit Report\n\n");

            System.out.println("\nDaily Profit Report:");

            profit.forEach((date, amount) -> {
                String line = String.format("%s : $%,.2f%n", date, amount);
                System.out.print("  " + line);
                report.append(line);
            });

            TelegramBot.sendMessage(report.toString());

        } catch (SQLException e) {
            System.out.println("× Error loading profit report: " + e.getMessage());
            TelegramBot.sendMessage("❌ Error loading profit report:\n" + e.getMessage());
        }
    }

}