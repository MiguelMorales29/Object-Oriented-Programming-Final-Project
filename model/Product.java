package model;

import java.io.Serializable;
import java.text.NumberFormat;
import java.util.Locale;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private String name;
    private String category;
    private int quantity;
    private double price;
    private String currency; // New field for currency
    
    // Currency formatters
    private static final NumberFormat pesoFormat = NumberFormat.getCurrencyInstance(new Locale("tl", "PH"));
    private static final NumberFormat dollarFormat = NumberFormat.getCurrencyInstance(Locale.US);
    private static final NumberFormat euroFormat = NumberFormat.getCurrencyInstance(Locale.GERMANY);
    private static final NumberFormat yenFormat = NumberFormat.getCurrencyInstance(Locale.JAPAN);
    private static final NumberFormat sgdFormat = NumberFormat.getCurrencyInstance(new Locale("en", "SG"));
    private static final NumberFormat poundFormat = NumberFormat.getCurrencyInstance(Locale.UK);
    
    // Constructor with currency
    public Product(int id, String name, String category, int quantity, double price, String currency) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.currency = currency;
    }
    
    // Default constructor (for backward compatibility)
    public Product(int id, String name, String category, int quantity, double price) {
        this(id, name, category, quantity, price, "PHP - Philippine Peso (₱)");
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    
    // Extract currency code (e.g., "PHP" from "PHP - Philippine Peso (₱)")
    public String getCurrencyCode() {
        if (currency != null && currency.contains(" - ")) {
            return currency.split(" - ")[0];
        }
        return "PHP"; // Default to PHP
    }
    
    // Extract currency symbol (e.g., "₱" from "PHP - Philippine Peso (₱)")
    public String getCurrencySymbol() {
        if (currency != null && currency.contains("(") && currency.contains(")")) {
            int start = currency.indexOf("(") + 1;
            int end = currency.indexOf(")");
            return currency.substring(start, end);
        }
        return "₱"; // Default to Peso symbol
    }
    
    // Calculate total value
    public double getTotalValue() {
        return quantity * price;
    }
    
    // Get appropriate formatter based on currency
    private NumberFormat getFormatter() {
        String code = getCurrencyCode();
        switch (code) {
            case "USD": return dollarFormat;
            case "EUR": return euroFormat;
            case "JPY": return yenFormat;
            case "SGD": return sgdFormat;
            case "GBP": return poundFormat;
            default: return pesoFormat; // PHP and any others
        }
    }
    
    // Format price with correct currency
    public String getPriceFormatted() {
        return getFormatter().format(price);
    }
    
    // Format total value with correct currency
    public String getTotalValueFormatted() {
        return getFormatter().format(getTotalValue());
    }
    
    // Get formatted string for display
    public String getDisplayString() {
        return String.format("ID: %d | %s | %s | Qty: %d | Price: %s", 
                           id, name, category, quantity, getPriceFormatted());
    }
    
    // Get display string with currency info
    public String getDisplayStringWithCurrency() {
        return String.format("ID: %d | %s | %s | Qty: %d | %s", 
                           id, name, category, quantity, getPriceFormatted());
    }
    
    @Override
    public String toString() {
        return "Product [id=" + id + ", name=" + name + ", category=" + category + 
               ", quantity=" + quantity + ", price=" + getPriceFormatted() + 
               ", currency=" + getCurrencyCode() + "]";
    }
}