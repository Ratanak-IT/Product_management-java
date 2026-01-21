package service;

import dao.IProductDAO;
import dao.ProductDAO;
import model.Product;
import util.DisplayUtil;

import java.sql.SQLException;
import java.util.List;

public class ProductServiceImpl implements IProductService {

    private final IProductDAO productDAO = new ProductDAO();

    @Override
    public void addProduct(Product p) {
        try {
            productDAO.addProduct(p);
            System.out.println("→ Product added successfully!");
        } catch (SQLException e) {
            System.out.println("× Failed to add product: " + e.getMessage());
        }
    }

    @Override
    public List<Product> listProducts(int page, int pageSize, String sortBy, boolean asc) {
        try {
            // Normalize pagination
            page = Math.max(1, page);
            pageSize = Math.max(1, pageSize);

            List<Product> products = productDAO.listProducts(page, pageSize, sortBy, asc);
            DisplayUtil.displayTable(products);
            return products;
        } catch (SQLException e) {
            System.out.println("× Error listing products: " + e.getMessage());
            return List.of();
        }
    }

    @Override
    public int getTotalProductCount() {
        try {
            return productDAO.countProducts();
        } catch (SQLException e) {
            System.out.println("× Error counting products: " + e.getMessage());
            return 0;
        }
    }

    @Override
    public Product getProductById(int id) {
        try {
            return productDAO.getProductById(id);
        } catch (SQLException e) {
            System.out.println("× Error fetching product: " + e.getMessage());
            return null;
        }
    }

    @Override
    public Product getProductByCode(String code) {
        try {
            return productDAO.getProductByCode(code);
        } catch (SQLException e) {
            System.out.println("× Error fetching product: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void updateProduct(Product p) {
        try {
            productDAO.updateProduct(p);
            System.out.println("→ Product updated successfully!");
        } catch (SQLException e) {
            System.out.println("× Failed to update product: " + e.getMessage());
        }
    }


    @Override
    public void deleteProduct(int id) {

        try {

            if (id <= 0) {
                System.out.println("Invalid product ID!");
                return;
            }

            boolean deleted = productDAO.deleteProduct(id);

            if (deleted) {
                System.out.println("→ Product deleted successfully!");
            } else {
                System.out.println("× Product not found!");
            }

        } catch (IllegalArgumentException e) {

            System.out.println("× " + e.getMessage());

        } catch (SQLException e) {

            System.out.println("× Database error: " + e.getMessage());
        }
    }



    @Override
    public void updateStock(int productId, int quantitySold) {
        try {
            productDAO.updateStock(productId, quantitySold);
        } catch (SQLException e) {
            System.out.println("× Failed to update stock: " + e.getMessage());
        }
    }

    @Override
    public List<Product> searchByCode(String code) {
        try {
            List<Product> results = productDAO.searchByCode(code);
            DisplayUtil.displayTable(results);
            return results;
        } catch (SQLException e) {
            System.out.println("× Search error: " + e.getMessage());
            return List.of();
        }
    }

    @Override
    public List<Product> searchByCategory(String category) {
        try {
            List<Product> results = productDAO.searchByCategory(category);
            DisplayUtil.displayTable(results);
            return results;
        } catch (SQLException e) {
            System.out.println("× Search error: " + e.getMessage());
            return List.of();
        }
    }
}