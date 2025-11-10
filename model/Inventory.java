package model;

import dao.ProductDAO;
import dao.FileProductDAO;
import java.util.List;

public class Inventory {
    private ProductDAO productDAO;
    
    public Inventory() {
        this.productDAO = new FileProductDAO(); // Use file-based storage
    }
    
    // Add product with currency
    public void addProduct(String name, String category, int quantity, double price, String currency) {
        Product product = new Product(0, name, category, quantity, price, currency); // ID will be set by DAO
        productDAO.addProduct(product);
    }
    
    // Overloaded method for backward compatibility (uses default PHP currency)
    public void addProduct(String name, String category, int quantity, double price) {
        addProduct(name, category, quantity, price, "PHP - Philippine Peso (₱)");
    }
    
    // Remove product by ID
    public boolean removeProduct(int id) {
        Product product = productDAO.getProductById(id);
        if (product != null) {
            productDAO.deleteProduct(id);
            return true;
        }
        return false;
    }
    
    // Update product with currency
    public boolean updateProduct(int id, String name, String category, int quantity, double price, String currency) {
        Product product = productDAO.getProductById(id);
        if (product != null) {
            product.setName(name);
            product.setCategory(category);
            product.setQuantity(quantity);
            product.setPrice(price);
            product.setCurrency(currency);
            productDAO.updateProduct(product);
            return true;
        }
        return false;
    }
    
    // Overloaded method for backward compatibility (preserves existing currency)
    public boolean updateProduct(int id, String name, String category, int quantity, double price) {
        Product product = productDAO.getProductById(id);
        if (product != null) {
            // Preserve the existing currency
            String existingCurrency = product.getCurrency();
            product.setName(name);
            product.setCategory(category);
            product.setQuantity(quantity);
            product.setPrice(price);
            product.setCurrency(existingCurrency);
            productDAO.updateProduct(product);
            return true;
        }
        return false;
    }
    
    // Get all products
    public List<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }
    
    // Search products by name
    public List<Product> searchProducts(String keyword) {
        return productDAO.searchProducts(keyword);
    }
    
    // Get total inventory value (returns in default currency - PHP)
    public double getTotalInventoryValue() {
        double total = 0;
        for (Product product : getAllProducts()) {
            total += product.getTotalValue();
        }
        return total;
    }
    
    // Get total number of products
    public int getTotalProducts() {
        return getAllProducts().size();
    }
    
    // Get products by currency
    public List<Product> getProductsByCurrency(String currencyCode) {
        return getAllProducts().stream()
                .filter(product -> product.getCurrencyCode().equals(currencyCode))
                .collect(java.util.stream.Collectors.toList());
    }
    
    // Get available currencies in inventory
    public java.util.Set<String> getAvailableCurrencies() {
        java.util.Set<String> currencies = new java.util.HashSet<>();
        for (Product product : getAllProducts()) {
            currencies.add(product.getCurrency());
        }
        return currencies;
    }
}