package dao;

import model.Product;
import java.util.List;

public interface ProductDAO {
    void addProduct(Product product);
    void updateProduct(Product product);
    void deleteProduct(int productId);
    Product getProductById(int productId);
    List<Product> getAllProducts();
    List<Product> searchProducts(String keyword);
    void loadAllProducts(); // CHANGED: removed return type
}