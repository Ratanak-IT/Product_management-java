// App.java

import kh.gov.nbc.bakong_khqr.model.IndividualInfo;
import model.Product;
import service.AuthService;
import service.ProductServiceImpl;
import service.SaleServiceImpl;

import java.sql.SQLException;
import java.util.Scanner;

public class App {

    private static final Scanner sc = new Scanner(System.in);
    private static final ProductServiceImpl productService = new ProductServiceImpl();
    private static final SaleServiceImpl saleService = new SaleServiceImpl();

    // ─── Pagination & sorting state ───
    private static int currentPage = 1;
    private static final int PAGE_SIZE = 10;
    private static String currentSortField = "product_id";
    private static boolean currentSortAsc = true;

    public static void main(String[] args) {

        System.out.println("=====================================");
        System.out.println("   Product & Sales Management System  ");
        System.out.println("=====================================");

        System.out.println();
        // ─── Login loop ───
        while (!AuthService.isLoggedIn()) {
            System.out.println("\n===== LOGIN =====");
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

            if (AuthService.isAdmin()) {
                showAdminMenu();
            } else {
                showSaleMenu();
            }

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

    private static void showAdminMenu() {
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
    }

    private static void showSaleMenu() {
        System.out.println("1.  List Products");
        System.out.println("2.  Sort Product");
        System.out.println("3.  Search by Code");
        System.out.println("4.  Search by Category");
        System.out.println("5.  Sell Product");
        System.out.println("0.  Logout & Exit");
    }

    private static void handleAdminChoice(int choice) {
        switch (choice) {
            case 1 -> showProductList();
            case 2 -> changeSortAndShowList();
            case 3 -> addProduct();
            case 4 -> updateProduct();
            case 5 -> deleteProduct();
            case 6 -> searchByCode();
            case 7 -> searchByCategory();
            case 8 -> sellProduct();
            case 9 -> saleService.showTotalRevenuePerProduct();
            case 10 -> saleService.showDailyProfit();
            case 0 -> {
            }
            default -> System.out.println("Invalid choice.");
        }
    }

    private static void handleSaleChoice(int choice) {
        switch (choice) {
            case 1 -> showProductList();
            case 2 -> changeSortAndShowList();
            case 3 -> searchByCode();
            case 4 -> searchByCategory();
            case 5 -> sellProduct();
            case 0 -> {
            }
            default -> System.out.println("Invalid choice. Please select a valid option.");
        }
    }

    // ─────────────────────────────────────────────
    //  List Products + navigation loop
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
                case "p" -> {
                    if (currentPage > 1) currentPage--;
                    else System.out.println("Already page 1.");
                }
                case "s" -> changeSortAndShowList();
                case "q" -> browsing = false;
                default -> System.out.println("Unknown command.");
            }
        }
    }

    // ─────────────────────────────────────────────
    //  Sort Product → change + auto show list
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
    //  Add Product (Admin only)
    // ─────────────────────────────────────────────

    private static void addProduct() {

        if (!AuthService.isAdmin()) {
            System.out.println("Admin only");
            return;
        }

        System.out.println("\nAdd Product");

        // ---------- CODE (REQUIRED) ----------
        String code;
        while (true) {
            System.out.print("Code        : ");
            code = sc.nextLine().trim();
            if (!code.isEmpty()) break;
            System.out.println("Code is required!");
        }

        // ---------- NAME (REQUIRED) ----------
        String name;
        while (true) {
            System.out.print("Name        : ");
            name = sc.nextLine().trim();
            if (!name.isEmpty()) break;
            System.out.println("Name is required!");
        }

        // ---------- CATEGORY (OPTIONAL) ----------
        System.out.print("Category    : ");
        String cat = sc.nextLine().trim();
        if (cat.isEmpty()) cat = "N/A";

        // ---------- PRICE (REQUIRED) ----------
        double price;
        while (true) {
            System.out.print("Price       : ");
            price = safeReadDouble(0);
            if (price > 0) break;
            System.out.println("Price must be greater than 0!");
        }

        // ---------- COST PRICE (REQUIRED + VALIDATION) ----------
        double cost;
        while (true) {
            System.out.print("Cost Price  : ");
            cost = safeReadDouble(0);

            if (cost <= 0) {
                System.out.println("Cost price must be greater than 0!");
            }
            else if (cost > price) {
                System.out.println("Cost price cannot be greater than selling price!");
            }
            else {
                break;
            }
        }

        // ---------- QUANTITY (REQUIRED) ----------
        int qty;
        while (true) {
            System.out.print("Quantity    : ");
            qty = safeReadInt(0);
            if (qty >= 0) break;
            System.out.println("Quantity cannot be negative!");
        }

        // ---------- STATUS (AUTO) ----------
        boolean status = qty > 0;

        // ---------- DESCRIPTION (OPTIONAL) ----------
        System.out.print("Description : ");
        String desc = sc.nextLine().trim();
        if (desc.isEmpty()) desc = "No description";

        // ---------- CREATE PRODUCT ----------
        Product p = new Product(code, name, cat, price, cost, qty, status, desc);

        productService.addProduct(p);
    }


    // ─────────────────────────────────────────────
    //  Update Product (Admin only)
    // ─────────────────────────────────────────────

    private static void updateProduct() {

        if (!AuthService.isAdmin()) {
            System.out.println("Admin only");
            return;
        }

        System.out.print("Product Code: ");
        String code = sc.nextLine().trim();

        if (code.isEmpty()) {
            System.out.println("Code is required!");
            return;
        }

        Product p = productService.getProductByCode(code);

        if (p == null) {
            System.out.println("Product not found!");
            return;
        }

        System.out.println("\nUpdate (Press Enter to keep current value)");

        String input;

        // ---------- NAME ----------
        System.out.print("Name (" + p.getProductName() + "): ");
        input = sc.nextLine().trim();
        if (!input.isEmpty()) p.setProductName(input);

        // ---------- CATEGORY ----------
        System.out.print("Category (" + p.getCategory() + "): ");
        input = sc.nextLine().trim();
        if (!input.isEmpty()) p.setCategory(input);

        // ---------- PRICE ----------
        System.out.print("Price (" + p.getPrice() + "): ");
        input = sc.nextLine().trim();
        if (!input.isEmpty()) {
            double price = Double.parseDouble(input);
            if (price <= 0) {
                System.out.println("Invalid price!");
                return;
            }
            p.setPrice(price);
        }

        // ---------- COST PRICE ----------
        System.out.print("Cost Price (" + p.getCostPrice() + "): ");
        input = sc.nextLine().trim();
        if (!input.isEmpty()) {

            double cost = Double.parseDouble(input);

            if (cost <= 0) {
                System.out.println("Invalid cost price!");
                return;
            }

            if (cost > p.getPrice()) {
                System.out.println("Cost price cannot be greater than price!");
                return;
            }

            p.setCostPrice(cost);
        }

        // ---------- QUANTITY ----------
        System.out.print("Quantity (" + p.getQuantity() + "): ");
        input = sc.nextLine().trim();
        if (!input.isEmpty()) {

            int qty = Integer.parseInt(input);

            if (qty < 0) {
                System.out.println("Quantity cannot be negative!");
                return;
            }

            p.setQuantity(qty);

            // auto status
            p.setStatus(qty > 0);
        }

        // ---------- DESCRIPTION ----------
        System.out.print("Description (" + p.getDescription() + "): ");
        input = sc.nextLine().trim();
        if (!input.isEmpty()) p.setDescription(input);

        // ---------- SAVE ----------
        productService.updateProduct(p);
    }


    // ─────────────────────────────────────────────
    //  Delete Product (Admin only)
    // ─────────────────────────────────────────────

    private static void deleteProduct() {

        if (!AuthService.isAdmin()) {
            System.out.println("Admin only");
            return;
        }

        System.out.print("Product ID: ");
        int id = safeReadInt(-1);

        if (id <= 0) {
            System.out.println("Invalid ID!");
            return;
        }

        System.out.print("Confirm delete (Y/N): ");
        String confirm = sc.nextLine();

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Delete cancelled.");
            return;
        }

        productService.deleteProduct(id);
    }


    // ─────────────────────────────────────────────
    //  Search by Code
    // ─────────────────────────────────────────────

    private static void searchByCode() {
        System.out.print("Code (partial): ");
        productService.searchByCode(sc.nextLine().trim());
    }

    // ─────────────────────────────────────────────
    //  Search by Category
    // ─────────────────────────────────────────────

    private static void searchByCategory() {
        System.out.print("Category (partial): ");
        productService.searchByCategory(sc.nextLine().trim());
    }

    // ─────────────────────────────────────────────
    //  Sell Product
    // ─────────────────────────────────────────────

    private static void sellProduct() {
        System.out.print("Product Code : ");
        String code = sc.nextLine().trim();
        if (code.isEmpty()) {
            System.out.println("× Code cannot be empty");
            return;
        }

        // --- Instant check for invalid code ---
        Product product;
        try {
            product = saleService.findProductByCode(code); // call the method that queries DB
            if (product == null) {
                System.out.println("× Invalid code: No product found with code '" + code + "'. Sale aborted.");
                return; // stop immediately
            }
        } catch (SQLException e) {
            System.out.println("× Database error: " + e.getMessage());
            return;
        }

        // --- If code is valid, continue asking other info ---
        System.out.print("Quantity     : ");
        int qty = safeReadInt(-1);
        if (qty <= 0) {
            System.out.println("× Quantity must be positive");
            return;
        }

        System.out.print("Discount (%) : ");
        double disc = safeReadDouble(-1);
        if (disc < 0) {
            System.out.println("× Discount cannot be negative");
            return;
        }

        System.out.print("Customer     : ");
        String cust = sc.nextLine().trim();
        if (cust.isEmpty()) {
            System.out.println("× Customer name is required");
            return;
        }

        String saler = AuthService.getCurrentUser().getUsername();

        // --- Call service to sell ---
        saleService.sellProduct(code, qty, disc, cust, saler);
    }


    // ─────────────────────────────────────────────
    //  Safe input helpers
    // ─────────────────────────────────────────────

    private static int safeReadInt(int fallback) {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private static double safeReadDouble(double fallback) {
        try {
            return Double.parseDouble(sc.nextLine().trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private static boolean safeReadBoolean(boolean fallback) {
        String s = sc.nextLine().trim().toLowerCase();
        if (s.isEmpty()) return fallback;
        return s.equals("true") || s.equals("yes") || s.equals("y") || s.equals("t");
    }
}