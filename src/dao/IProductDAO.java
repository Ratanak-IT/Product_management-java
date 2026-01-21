
package dao;

import model.Product;

import java.sql.SQLException;
import java.util.List;

public interface IProductDAO {
    // Adds a new product to the database
    void addProduct(Product p) throws SQLException;

    // Lists products with pagination and sorting
    List<Product> listProducts(int page, int pageSize, String sortBy, boolean asc) throws SQLException;

    // Retrieves a product by its ID
    Product getProductById(int productId) throws SQLException;

    // Updates an existing product in the database
    void updateProduct(Product p) throws SQLException;

    // Deletes a product by its ID
    boolean deleteProduct(int productId) throws SQLException;


    // Updates the stock quantity after a sale and adjusts status if out of stock
    void updateStock(int productId, int quantitySold) throws SQLException;

    // Searches products by code (partial match)
    List<Product> searchByCode(String code) throws SQLException;

    // Searches products by category (partial match)
    List<Product> searchByCategory(String category) throws SQLException;

    // Counts the total number of products for pagination
    int countProducts() throws SQLException;
    // Retrieves a product by its CODE (exact match)
    Product getProductByCode(String code) throws SQLException;

}