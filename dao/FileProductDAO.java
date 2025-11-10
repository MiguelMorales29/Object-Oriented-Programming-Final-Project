package dao;

import model.Product;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileProductDAO implements ProductDAO {
    private static final String FILE_NAME = "jmcm_inventory.dat";
    private List<Product> products;
    private int nextId;
    
    public FileProductDAO() {
        products = new ArrayList<>();
        nextId = 1;
        loadAllProducts(); // Load existing data when created
    }
    
    @Override
    public void addProduct(Product product) {
        product.setId(nextId++);
        products.add(product);
        saveToFile();
    }
    
    @Override
    public void updateProduct(Product product) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == product.getId()) {
                products.set(i, product);
                saveToFile();
                return;
            }
        }
    }
    
    @Override
    public void deleteProduct(int productId) {
        products.removeIf(product -> product.getId() == productId);
        saveToFile();
    }
    
    @Override
    public Product getProductById(int productId) {
        for (Product product : products) {
            if (product.getId() == productId) {
                return product;
            }
        }
        return null;
    }
    
    @Override
    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }
    
    @Override
    public List<Product> searchProducts(String keyword) {
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (product.getName().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(product);
            }
        }
        return result;
    }
    
    @Override
    public void loadAllProducts() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            products = (List<Product>) ois.readObject();
            // Find the highest ID to set nextId
            if (!products.isEmpty()) {
                nextId = products.stream().mapToInt(Product::getId).max().orElse(0) + 1;
            }
            System.out.println("Loaded " + products.size() + " products from file.");
        } catch (FileNotFoundException e) {
            System.out.println("No existing inventory file found. Starting with empty inventory.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading inventory: " + e.getMessage());
            products = new ArrayList<>();
        }
    }
    
    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(products);
            System.out.println("Saved " + products.size() + " products to file.");
        } catch (IOException e) {
            System.out.println("Error saving inventory: " + e.getMessage());
        }
    }
}