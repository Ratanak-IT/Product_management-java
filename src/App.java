// App.java
import model.Product;
import service.AuthService;
import service.ProductService;
import service.SaleService;

import java.util.Scanner;

public class App {

    private static final Scanner sc = new Scanner(System.in);
    private static final ProductService productService = new ProductService();
    private static final SaleService saleService = new SaleService();

    // ─── Pagination & sorting state ───
    private static int currentPage = 1;
    private static final int PAGE_SIZE = 10;
    private static String currentSortField = "product_id";
    private static boolean currentSortAsc = true;

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("   Product & Sales Management System  ");
        System.out.println("=====================================");

        // ─── Login loop ───
        while (!AuthService.isLoggedIn()) {
            System.out.println("\n=== LOGIN ===");
            System.out.print("Username: ");
            String username = sc.nextLine().trim();
            System.out.print("Password: ");
            String password = sc.nextLine().trim();

            if (!AuthService.login(username, password)) {
                System.out.print("Try again? (y/n): ");
                if (!sc.nextLine().trim().equalsIgnoreCase("y")) {
                    System.out.println("Exiting...");
                    return;
                }
            }
        }

        // ─── Main menu loop ───
        int choice;
        do {
            printHeader();

            System.out.println("1.  List Products");
            System.out.println("2.  Sort Product");
            System.out.println("3.  Add Product");
            System.out.println("4.  Update Product");
            System.out.println("5.  Delete Product");
            System.out.println("6.  Search by Code");
            System.out.println("7.  Search by Category");
            System.out.println("8.  Sell Product");
            System.out.println("9.  Total Revenue per Product");
            System.out.println("10. Daily Profit Report");
            System.out.println("0.  Logout & Exit");

            System.out.print("\nEnter choice: ");
            choice = safeReadInt(-1);

            if (AuthService.isAdmin()) {
                handleAdminChoice(choice);
            } else {
                handleSaleChoice(choice);
            }

        } while (choice != 0);

        AuthService.logout();
        System.out.println("\nGoodbye!");
        sc.close();
    }

    private static void printHeader() {
        System.out.println("\n──────────────────────────────────────────────");
        System.out.printf(" Logged in as: %s (%s)\n",
                AuthService.getCurrentUser().getUsername(),
                AuthService.getCurrentUser().getRole());
        System.out.println("──────────────────────────────────────────────");
    }

    private static void handleAdminChoice(int choice) {
        switch (choice) {
            case 1  -> showProductList();
            case 2  -> changeSortAndShowList();
            case 3  -> addProduct();
            case 4  -> updateProduct();
            case 5  -> deleteProduct();
            case 6  -> searchByCode();
            case 7  -> searchByCategory();
            case 8  -> sellProduct();
            case 9  -> saleService.showTotalRevenue();
            case 10 -> saleService.showDailyProfit();
            case 0  -> {}
            default -> System.out.println("Invalid choice.");
        }
    }

    private static void handleSaleChoice(int choice) {
        switch (choice) {
            case 1  -> showProductList();
            case 2  -> changeSortAndShowList();
            case 8  -> sellProduct();
            case 0  -> {}
            default -> System.out.println("Invalid choice. (Limited access)");
        }
    }

    // ─────────────────────────────────────────────
    //  1. List Products  +  navigation loop
    // ─────────────────────────────────────────────

    private static void showProductList() {
        boolean browsing = true;
        while (browsing) {
            System.out.println("\nProducts (Page " + currentPage + ")   Sort: " +
                    currentSortField.toUpperCase().replace("_", " ") +
                    (currentSortAsc ? " ▲ ASC" : " ▼ DESC"));

            productService.listProducts(currentPage, PAGE_SIZE, currentSortField, currentSortAsc);

            System.out.println("\n  n → Next    p → Previous    s → Sort    q → Quit to menu");
            System.out.print("→ ");
            String cmd = sc.nextLine().trim().toLowerCase();

            switch (cmd) {
                case "n" -> currentPage++;
                case "p" -> { if (currentPage > 1) currentPage--; else System.out.println("Already page 1."); }
                case "s" -> changeSortAndShowList();
                case "q" -> browsing = false;
                default  -> System.out.println("Unknown command.");
            }
        }
    }

    // ─────────────────────────────────────────────
    //  2. Sort Product  → change + auto show list
    // ─────────────────────────────────────────────

    private static void changeSortAndShowList() {
        System.out.println("\nSort by:");
        System.out.println("  1. Product Name");
        System.out.println("  2. Price");
        System.out.println("  3. Quantity");
        System.out.println("  4. Status");
        System.out.println("  5. ID (default)");
        System.out.print("→ ");

        int opt = safeReadInt(5);
        switch (opt) {
            case 1 -> currentSortField = "product_name";
            case 2 -> currentSortField = "price";
            case 3 -> currentSortField = "quantity";
            case 4 -> currentSortField = "status";
            default -> currentSortField = "product_id";
        }

        System.out.print("Ascending? (y/n): ");
        currentSortAsc = sc.nextLine().trim().toLowerCase().startsWith("y");

        System.out.println("Sorting updated. Showing list...");
        showProductList();
    }

    // ─────────────────────────────────────────────
    //  3. Add Product
    // ─────────────────────────────────────────────

    private static void addProduct() {
        if (!AuthService.isAdmin()) { System.out.println("Admin only"); return; }

        System.out.println("\nAdd Product");
        System.out.print("Code        : "); String code = sc.nextLine().trim();
        System.out.print("Name        : "); String name = sc.nextLine().trim();
        System.out.print("Category    : "); String cat  = sc.nextLine().trim();
        System.out.print("Price       : "); double price = safeReadDouble(0);
        System.out.print("Cost Price  : "); double cost  = safeReadDouble(0);
        System.out.print("Quantity    : "); int qty   = safeReadInt(0);
        System.out.print("Status      : "); boolean status = safeReadBoolean(true);
        System.out.print("Description : "); String desc = sc.nextLine().trim();

        Product p = new Product(code, name, cat, price, cost, qty, status, desc);
        productService.addProduct(p);
    }

    // ─────────────────────────────────────────────
    //  4. Update Product
    // ─────────────────────────────────────────────

    private static void updateProduct() {
        if (!AuthService.isAdmin()) { System.out.println("Admin only"); return; }

        System.out.print("Product ID: ");
        int id = safeReadInt(-1);
        Product p = productService.getProductById(id);
        if (p == null) { System.out.println("Not found"); return; }

        System.out.println("\nUpdate (leave blank = keep current)");

        String input;
        System.out.print("Code        (" + p.getProductCode() + "): "); input = sc.nextLine().trim(); if (!input.isEmpty()) p.setProductCode(input);
        System.out.print("Name        (" + p.getProductName() + "): "); input = sc.nextLine().trim(); if (!input.isEmpty()) p.setProductName(input);
        System.out.print("Category    (" + p.getCategory()    + "): "); input = sc.nextLine().trim(); if (!input.isEmpty()) p.setCategory(input);
        System.out.print("Price       (" + p.getPrice()       + "): "); input = sc.nextLine().trim(); if (!input.isEmpty()) p.setPrice(Double.parseDouble(input));
        System.out.print("Cost Price  (" + p.getCostPrice()   + "): "); input = sc.nextLine().trim(); if (!input.isEmpty()) p.setCostPrice(Double.parseDouble(input));
        System.out.print("Quantity    (" + p.getQuantity()    + "): "); input = sc.nextLine().trim(); if (!input.isEmpty()) p.setQuantity(Integer.parseInt(input));
        System.out.print("Status      (" + p.isStatus()       + "): "); input = sc.nextLine().trim(); if (!input.isEmpty()) p.setStatus(Boolean.parseBoolean(input));
        System.out.print("Description (" + p.getDescription() + "): "); input = sc.nextLine().trim(); if (!input.isEmpty()) p.setDescription(input);

        productService.updateProduct(p);
    }

    // ─────────────────────────────────────────────
    //  5. Delete Product
    // ─────────────────────────────────────────────

    private static void deleteProduct() {
        if (!AuthService.isAdmin()) { System.out.println("Admin only"); return; }
        System.out.print("Product ID: ");
        int id = safeReadInt(-1);
        productService.deleteProduct(id);
    }

    // ─────────────────────────────────────────────
    //  6 & 7. Search
    // ─────────────────────────────────────────────

    private static void searchByCode() {
        System.out.print("Code (partial): ");
        productService.searchByCode(sc.nextLine().trim());
    }

    private static void searchByCategory() {
        System.out.print("Category (partial): ");
        productService.searchByCategory(sc.nextLine().trim());
    }

    // ─────────────────────────────────────────────
    //  8. Sell Product
    // ─────────────────────────────────────────────

    private static void sellProduct() {
        System.out.print("Product ID   : "); int pid = safeReadInt(-1);
        System.out.print("Quantity     : "); int qty = safeReadInt(1);
        System.out.print("Discount     : "); double disc = safeReadDouble(0);
        System.out.print("Customer     : "); String cust = sc.nextLine().trim();

        String saler = AuthService.getCurrentUser().getUsername();

        saleService.sellProduct(pid, qty, disc, cust, saler);
    }

    // ─────────────────────────────────────────────
    //  Safe input helpers
    // ─────────────────────────────────────────────

    private static int safeReadInt(int fallback) {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (Exception e) { return fallback; }
    }

    private static double safeReadDouble(double fallback) {
        try { return Double.parseDouble(sc.nextLine().trim()); }
        catch (Exception e) { return fallback; }
    }

    private static boolean safeReadBoolean(boolean fallback) {
        String s = sc.nextLine().trim().toLowerCase();
        if (s.isEmpty()) return fallback;
        return s.equals("true") || s.equals("yes") || s.equals("y") || s.equals("t");
    }
}