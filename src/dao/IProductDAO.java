package dao;

import model.Product;

import java.sql.SQLException;
import java.util.List;

public interface IProductDAO {
    void addProduct(Product p) throws SQLException;

    List<Product> listProducts(int page, int pageSize, String sortBy, boolean asc) throws SQLException;

    Product getProductById(int productId) throws SQLException;

    void updateProduct(Product p) throws SQLException;

    void deleteProduct(int productId) throws SQLException;

    void updateStock(int productId, int quantitySold) throws SQLException;

    List<Product> searchByCode(String code) throws SQLException;

    List<Product> searchByCategory(String category) throws SQLException;

    int countProducts() throws SQLException;
}