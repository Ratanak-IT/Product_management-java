package service;

import dao.IProductDAO;
import dao.ProductDAO;
import model.Product;
import util.DisplayUtil;

import java.sql.SQLException;
import java.util.List;

public class ProductService {
    private IProductDAO productDAO;

    public ProductService() {
        this.productDAO = new ProductDAO();
    }

    public void addProduct(Product p) {
        try {
            productDAO.addProduct(p);
            System.out.println("Product added successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void listProducts(int page, int pageSize, String sortBy, boolean asc) {
        try {
            List<Product> products = productDAO.listProducts(page, pageSize, sortBy, asc);
            int total = productDAO.countProducts();
            int totalPages = (int) Math.ceil((double) total / pageSize);
            DisplayUtil.displayTable(products);
            System.out.println("Page " + page + " of " + totalPages + " (Total products: " + total + ")");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Product getProductById(int id) {
        try {
            return productDAO.getProductById(id);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateProduct(Product p) {
        try {
            productDAO.updateProduct(p);
            System.out.println("Product updated successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteProduct(int id) {
        try {
            productDAO.deleteProduct(id);
            System.out.println("Product deleted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateStock(int productId, int quantitySold) {
        try {
            productDAO.updateStock(productId, quantitySold);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void searchByCode(String code) {
        try {
            List<Product> products = productDAO.searchByCode(code);
            DisplayUtil.displayTable(products);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void searchByCategory(String category) {
        try {
            List<Product> products = productDAO.searchByCategory(category);
            DisplayUtil.displayTable(products);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}