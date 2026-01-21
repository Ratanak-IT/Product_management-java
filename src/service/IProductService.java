package service;

import model.Product;

import java.util.List;

public interface IProductService {
    void addProduct(Product p);
    List<Product> listProducts(int page, int pageSize, String sortBy, boolean asc);
    int getTotalProductCount();
    Product getProductById(int id);
    Product getProductByCode(String code);
    void updateProduct(Product p);
    void deleteProduct(int id);
    void updateStock(int productId, int quantitySold);
    List<Product> searchByCode(String code);
    List<Product> searchByCategory(String category);
}