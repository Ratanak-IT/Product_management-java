package util;

import model.Product;
import model.Sale;
import org.nocrala.tools.texttablefmt.BorderStyle;
import org.nocrala.tools.texttablefmt.Table;

import java.util.List;
import java.util.Map;

public class DisplayUtil {
    public static void displayTable(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        Table table = new Table(9, BorderStyle.UNICODE_ROUND_BOX_WIDE);
        table.addCell("ID");
        table.addCell("CODE");
        table.addCell("NAME");
        table.addCell("CATEGORY");
        table.addCell("PRICE");
        table.addCell("COST");
        table.addCell("QTY");
        table.addCell("STATUS");
        table.addCell("DESCRIPTION");
        for (Product p : products) {
            table.addCell(p.getProductId().toString());
            table.addCell(p.getProductCode());
            table.addCell(p.getProductName());
            table.addCell(p.getCategory());
            table.addCell("$" + p.getPrice().toString());
            table.addCell("$" + p.getCostPrice().toString());
            table.addCell(p.getQuantity().toString());
            table.addCell(p.isStatus() ? "Active" : "Inactive");
            table.addCell(p.getDescription());

        }
        System.out.println(table.render());
    }

    public static void displayKHQRSummaryTable(Product product, int quantity, double discountPercent, double USD_TO_KHR_RATE) {
        double totalBeforeDiscountUSD = product.getPrice() * quantity;
        double discountAmount = totalBeforeDiscountUSD * (discountPercent / 100.0);
        double finalTotalUSD = totalBeforeDiscountUSD - discountAmount;
        double finalTotalKHR = finalTotalUSD * USD_TO_KHR_RATE;

        // Using your Table class
        Table table = new Table(2,BorderStyle.UNICODE_ROUND_BOX_WIDE); // 2 columns
        table.addCell("Product");
        table.addCell(product.getProductName());

        table.addCell("Code");
        table.addCell(product.getProductCode());

        table.addCell("Quantity");
        table.addCell(String.valueOf(quantity));

        table.addCell("Unit Price (USD)");
        table.addCell(String.format("$%.2f", product.getPrice()));

        table.addCell("Discount");
        table.addCell(String.format("%.2f%% -> $%.2f", discountPercent, discountAmount));

        table.addCell("Total (USD)");
        table.addCell(String.format("$%.2f", finalTotalUSD));

        table.addCell("Total (KHR)");
        table.addCell(String.format("%,.0f KHR", finalTotalKHR));

        table.addCell("Payment");
        table.addCell("Scan KHQR / Cash");

        System.out.println("\nKHQR PAYMENT SUMMARY:");
        System.out.println(table.render());
    }

    /** Display revenue table */
    public static void displayRevenueTable(Map<String, Double> revenue) {
        if (revenue.isEmpty()) {
            System.out.println("No sales data available.");
            return;
        }

        Table table = new Table(2,BorderStyle.UNICODE_ROUND_BOX_WIDE);
        table.addCell("PRODUCT");
        table.addCell("TOTAL REVENUE");

        for (Map.Entry<String, Double> entry : revenue.entrySet()) {
            table.addCell(entry.getKey());
            table.addCell("$" + String.format("%,.2f", entry.getValue()));
        }

        System.out.println("\n--- Total Revenue Per Product ---");
        System.out.println(table.render());
    }
    public static void displaySaleSummary(
            Product product,
            int quantity,
            double discountPercent,
            double USD_TO_KHR_RATE,
            String customer,
            String saler,
            String saleDateTime,
            String paymentMethod
    ) {
        double totalBeforeDiscountUSD = product.getPrice() * quantity;
        double discountAmount = totalBeforeDiscountUSD * (discountPercent / 100.0);
        double finalTotalUSD = totalBeforeDiscountUSD - discountAmount;
        double finalTotalKHR = finalTotalUSD * USD_TO_KHR_RATE;

        // Using your Table class
        Table table = new Table(2,BorderStyle.UNICODE_ROUND_BOX_WIDE); // 2 columns

        table.addCell("Code");
        table.addCell(product.getProductCode());

        table.addCell("Product");
        table.addCell(product.getProductName());

        table.addCell("Quantity");
        table.addCell(String.valueOf(quantity));

        table.addCell("Unit Price (USD)");
        table.addCell(String.format("$%.2f", product.getPrice()));

        table.addCell("Discount");
        table.addCell(String.format("%.2f%% -> $%.2f", discountPercent, discountAmount));

        table.addCell("Total (USD)");
        table.addCell(String.format("$%.2f", finalTotalUSD));

        table.addCell("Total (KHR)");
        table.addCell(String.format("%,.0f KHR", finalTotalKHR));

        table.addCell("Customer");
        table.addCell(customer);

        table.addCell("Saler");
        table.addCell(saler);

        table.addCell("Date/Time");
        table.addCell(saleDateTime);

        table.addCell("Payment");
        table.addCell(paymentMethod);

        System.out.println("\nSALE COMPLETED SUCCESSFULLY:");
        System.out.println(table.render());
    }


}