package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import model.Inventory;
import model.Product;

public class MainFrame extends JFrame {
    private JTabbedPane tabbedPane;
    private Inventory inventory;
    private JTable inventoryTable;
    private JLabel summaryLabel;
    private JTextField searchField;
    private JTextField nameField, editNameField;
    private JComboBox<String> categoryCombo, editCategoryCombo;
    private JComboBox<String> currencyCombo, editCurrencyCombo;
    private JTextField quantityField, editQuantityField; // CHANGED FROM SPINNER
    private JTextField priceField, editPriceField; // CHANGED FROM SPINNER
    private int selectedProductId = -1;
    
    // Currency options
    private final String[] CURRENCIES = {"PHP - Philippine Peso (₱)", "USD - US Dollar ($)", 
                                        "EUR - Euro (€)", "JPY - Japanese Yen (¥)", 
                                        "SGD - Singapore Dollar (S$)", "GBP - British Pound (£)"};
    
    public MainFrame() {
        inventory = new Inventory();
        
        // TEMPORARY: If no products exist, add sample JMCM data
        if (inventory.getTotalProducts() == 0) {
            addInitialSampleData();
        }
        
        initializeGUI();
    }
    
    private void addInitialSampleData() {
        // Add JMCM school supplies with realistic Philippine prices
        inventory.addProduct("Blue Ballpen (Box of 10)", "Pens & Pencils", 100, 125.00);
        inventory.addProduct("Math Notebook 100pgs", "Notebooks", 50, 45.75);
        inventory.addProduct("Pencil Eraser", "Pens & Pencils", 80, 8.50);
        inventory.addProduct("Crayons 12-color Set", "Art Supplies", 30, 89.99);
        inventory.addProduct("Bond Paper A4", "Paper", 200, 250.00);
        inventory.addProduct("Yellow Pad", "Paper", 15, 35.50);
        inventory.addProduct("Stapler", "Other", 8, 120.00);
        inventory.addProduct("Scissors", "Other", 25, 65.00);
        inventory.addProduct("Glue Stick", "Art Supplies", 60, 15.25);
        inventory.addProduct("Sharpener", "Pens & Pencils", 45, 12.00);
        
        System.out.println("Added initial JMCM sample data (" + inventory.getTotalProducts() + " products)");
    }
    
    private void initializeGUI() {
        setTitle("JMCM School Supplies - Inventory Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Products", createProductsPanel());
        tabbedPane.addTab("Inventory", createInventoryPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
        createMenuBar();
    }
    
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Calculate real statistics
        int lowStockCount = 0;
        int categoryCount = 0;
        java.util.Set<String> categories = new java.util.HashSet<>();
        
        for (Product product : inventory.getAllProducts()) {
            if (product.getQuantity() < 20) {
                lowStockCount++;
            }
            categories.add(product.getCategory());
        }
        categoryCount = categories.size();
        
        // Create stat cards with real data
        JPanel totalProductsCard = createStatCard("Total Products", 
            String.valueOf(inventory.getTotalProducts()), new Color(0, 123, 255));
        JPanel totalValueCard = createStatCard("Total Inventory Value", 
            String.format("₱%.2f", inventory.getTotalInventoryValue()), new Color(40, 167, 69));
        JPanel lowStockCard = createStatCard("Low Stock Items", 
            String.valueOf(lowStockCount), new Color(255, 193, 7));
        JPanel categoriesCard = createStatCard("Categories", 
            String.valueOf(categoryCount), new Color(220, 53, 69));
        
        statsPanel.add(totalProductsCard);
        statsPanel.add(totalValueCard);
        statsPanel.add(lowStockCard);
        statsPanel.add(categoriesCard);
        
        // Low stock warning
        if (lowStockCount > 0) {
            JPanel warningPanel = new JPanel();
            warningPanel.setBackground(new Color(255, 243, 205));
            warningPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            JLabel warningLabel = new JLabel("⚠️ " + lowStockCount + " items are low in stock! Check Inventory.");
            warningLabel.setForeground(new Color(133, 100, 4));
            warningPanel.add(warningLabel);
            panel.add(warningPanel, BorderLayout.SOUTH);
        }
        
        // Refresh button for dashboard
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(new JLabel("JMCM Dashboard", SwingConstants.CENTER), BorderLayout.CENTER);
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> {
            tabbedPane.setComponentAt(0, createDashboardPanel());
            tabbedPane.setSelectedIndex(0);
        });
        headerPanel.add(refreshBtn, BorderLayout.EAST);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(statsPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(color, 2));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(200, 100));
        
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 18));
        valueLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Add Product Form
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("JMCM - Add New Product"));
        
        JLabel nameLabel = new JLabel("Product Name:");
        nameField = new JTextField();
        
        JLabel categoryLabel = new JLabel("Category:");
        categoryCombo = new JComboBox<>(new String[]{
            "Pens & Pencils", "Notebooks", "Art Supplies", "Paper", "Folders & Binders", "Other"
        });
        
        // Custom category field (initially hidden)
        JLabel customCategoryLabel = new JLabel("Custom Category:");
        JTextField customCategoryField = new JTextField();
        customCategoryLabel.setVisible(false);
        customCategoryField.setVisible(false);
        
        JLabel quantityLabel = new JLabel("Quantity:");
        quantityField = new JTextField(); // CHANGED FROM SPINNER
        
        JLabel currencyLabel = new JLabel("Currency:");
        currencyCombo = new JComboBox<>(CURRENCIES);
        
        JLabel priceLabel = new JLabel("Price:");
        priceField = new JTextField(); // CHANGED FROM SPINNER
        
        formPanel.add(nameLabel);
        formPanel.add(nameField);
        formPanel.add(categoryLabel);
        formPanel.add(categoryCombo);
        formPanel.add(customCategoryLabel);
        formPanel.add(customCategoryField);
        formPanel.add(quantityLabel);
        formPanel.add(quantityField);
        formPanel.add(currencyLabel);
        formPanel.add(currencyCombo);
        formPanel.add(priceLabel);
        formPanel.add(priceField);
        
        // Show/hide custom category field based on selection
        categoryCombo.addActionListener(e -> {
            String selected = (String) categoryCombo.getSelectedItem();
            if ("Other".equals(selected)) {
                customCategoryLabel.setVisible(true);
                customCategoryField.setVisible(true);
                customCategoryField.setText("");
                customCategoryField.requestFocus();
            } else {
                customCategoryLabel.setVisible(false);
                customCategoryField.setVisible(false);
                customCategoryField.setText("");
            }
            formPanel.revalidate();
            formPanel.repaint();
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add Product");
        JButton clearButton = new JButton("Clear");
        
        addButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String selectedCategory = (String) categoryCombo.getSelectedItem();
            String customCategory = customCategoryField.getText().trim();
            String quantityText = quantityField.getText().trim();
            String priceText = priceField.getText().trim();
            String currency = (String) currencyCombo.getSelectedItem();
            
            // Validate quantity
            int quantity;
            try {
                quantity = Integer.parseInt(quantityText);
                if (quantity < 0) {
                    JOptionPane.showMessageDialog(this, "Quantity must be a positive number!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid quantity number!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Validate price
            double price;
            try {
                price = Double.parseDouble(priceText);
                if (price <= 0) {
                    JOptionPane.showMessageDialog(this, "Price must be greater than 0!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid price number!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Determine final category
            String finalCategory = selectedCategory;
            if ("Other".equals(selectedCategory)) {
                if (customCategory.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter a custom category name!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                finalCategory = customCategory;
            }
            
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter product name!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            inventory.addProduct(name, finalCategory, quantity, price, currency);
            
            JOptionPane.showMessageDialog(this, 
                "Product '" + name + "' added to JMCM inventory!\nCategory: " + finalCategory + "\nCurrency: " + currency, 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            refreshInventoryTable();
            clearProductForm();
            
            // Reset custom category field
            customCategoryField.setText("");
            if ("Other".equals(selectedCategory)) {
                customCategoryLabel.setVisible(false);
                customCategoryField.setVisible(false);
                categoryCombo.setSelectedIndex(0);
            }
        });
        
        clearButton.addActionListener(e -> {
            nameField.setText("");
            categoryCombo.setSelectedIndex(0);
            customCategoryField.setText("");
            customCategoryLabel.setVisible(false);
            customCategoryField.setVisible(false);
            quantityField.setText("");
            currencyCombo.setSelectedIndex(0);
            priceField.setText("");
        });
        
        buttonPanel.add(addButton);
        buttonPanel.add(clearButton);
        
        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        searchPanel.add(searchField);
        
        JButton searchButton = new JButton("Search");
        JButton clearSearchButton = new JButton("Show All");
        JButton deleteButton = new JButton("Delete Selected");
        JButton editButton = new JButton("Edit Selected");
        
        searchButton.addActionListener(e -> searchProducts());
        clearSearchButton.addActionListener(e -> {
            searchField.setText("");
            refreshInventoryTable();
        });
        deleteButton.addActionListener(e -> deleteSelectedProduct());
        editButton.addActionListener(e -> editSelectedProduct());
        
        searchPanel.add(searchButton);
        searchPanel.add(clearSearchButton);
        searchPanel.add(editButton);
        searchPanel.add(deleteButton);
        
        // Create table FIRST before using it
        inventoryTable = createInventoryTable();
        
        // Add double-click listener for editing
        inventoryTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    editSelectedProduct();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        
        // Summary panel
        JPanel summaryPanel = new JPanel(new FlowLayout());
        summaryLabel = new JLabel();
        updateSummaryLabel();
        summaryPanel.add(summaryLabel);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshInventoryTable());
        summaryPanel.add(refreshButton);
        
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(summaryPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JTable createInventoryTable() {
        // Create initial table with data
        String[] columnNames = {"ID", "Name", "Category", "Quantity", "Price", "Total Value"};
        java.util.List<Product> productList = inventory.getAllProducts();
        Object[][] data = new Object[productList.size()][6];
        
        for (int i = 0; i < productList.size(); i++) {
            Product product = productList.get(i);
            data[i][0] = product.getId();
            data[i][1] = product.getName();
            data[i][2] = product.getCategory();
            data[i][3] = product.getQuantity();
            data[i][4] = product.getPrice();
            data[i][5] = product.getTotalValue();
        }
        
        return new JTable(data, columnNames);
    }
    
    private void clearProductForm() {
        nameField.setText("");
        categoryCombo.setSelectedIndex(0);
        quantityField.setText("");
        currencyCombo.setSelectedIndex(0);
        priceField.setText("");
    }
    
    private void deleteSelectedProduct() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int productId = (int) inventoryTable.getValueAt(selectedRow, 0);
        String productName = (String) inventoryTable.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete '" + productName + "'?", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            inventory.removeProduct(productId);
            JOptionPane.showMessageDialog(this, 
                "Product '" + productName + "' deleted successfully!", 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshInventoryTable();
        }
    }
    
    private void editSelectedProduct() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to edit!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        selectedProductId = (int) inventoryTable.getValueAt(selectedRow, 0);
        String currentName = (String) inventoryTable.getValueAt(selectedRow, 1);
        String currentCategory = (String) inventoryTable.getValueAt(selectedRow, 2);
        int currentQuantity = (int) inventoryTable.getValueAt(selectedRow, 3);
        double currentPrice = (double) inventoryTable.getValueAt(selectedRow, 4);
        
        // Create edit dialog
        JDialog editDialog = new JDialog(this, "Edit Product", true);
        editDialog.setLayout(new BorderLayout(10, 10));
        editDialog.setSize(400, 400);
        editDialog.setLocationRelativeTo(this);
        
        JPanel editPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        
        editPanel.add(new JLabel("Product Name:"));
        editNameField = new JTextField(currentName);
        editPanel.add(editNameField);
        
        editPanel.add(new JLabel("Category:"));
        editCategoryCombo = new JComboBox<>(new String[]{
            "Pens & Pencils", "Notebooks", "Art Supplies", "Paper", "Folders & Binders", "Other"
        });
        
        // Set current category or select "Other" if custom
        boolean isCustomCategory = !java.util.Arrays.asList("Pens & Pencils", "Notebooks", "Art Supplies", "Paper", "Folders & Binders").contains(currentCategory);
        if (isCustomCategory) {
            editCategoryCombo.setSelectedItem("Other");
        } else {
            editCategoryCombo.setSelectedItem(currentCategory);
        }
        
        editPanel.add(editCategoryCombo);
        
        // Custom category field for edit
        editPanel.add(new JLabel("Custom Category:"));
        JTextField editCustomCategoryField = new JTextField(isCustomCategory ? currentCategory : "");
        editPanel.add(editCustomCategoryField);
        
        // Show/hide custom category based on selection
        if (!isCustomCategory) {
            editPanel.getComponent(4).setVisible(false); // Custom category label
            editPanel.getComponent(5).setVisible(false); // Custom category field
        }
        
        editCategoryCombo.addActionListener(e -> {
            String selected = (String) editCategoryCombo.getSelectedItem();
            if ("Other".equals(selected)) {
                editPanel.getComponent(4).setVisible(true);
                editPanel.getComponent(5).setVisible(true);
                editCustomCategoryField.requestFocus();
            } else {
                editPanel.getComponent(4).setVisible(false);
                editPanel.getComponent(5).setVisible(false);
                editCustomCategoryField.setText("");
            }
            editPanel.revalidate();
            editPanel.repaint();
        });
        
        editPanel.add(new JLabel("Quantity:"));
        editQuantityField = new JTextField(String.valueOf(currentQuantity)); // CHANGED FROM SPINNER
        editPanel.add(editQuantityField);
        
        editPanel.add(new JLabel("Currency:"));
        editCurrencyCombo = new JComboBox<>(CURRENCIES);
        editCurrencyCombo.setSelectedIndex(0); // Default to PHP for now
        editPanel.add(editCurrencyCombo);
        
        editPanel.add(new JLabel("Price:"));
        editPriceField = new JTextField(String.valueOf(currentPrice)); // CHANGED FROM SPINNER
        editPanel.add(editPriceField);
        
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("Save Changes");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> {
            String newName = editNameField.getText().trim();
            String selectedCategory = (String) editCategoryCombo.getSelectedItem();
            String customCategory = editCustomCategoryField.getText().trim();
            String quantityText = editQuantityField.getText().trim();
            String priceText = editPriceField.getText().trim();
            String currency = (String) editCurrencyCombo.getSelectedItem();
            
            // Validate quantity
            int newQuantity;
            try {
                newQuantity = Integer.parseInt(quantityText);
                if (newQuantity < 0) {
                    JOptionPane.showMessageDialog(editDialog, "Quantity must be a positive number!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(editDialog, "Please enter a valid quantity number!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Validate price
            double newPrice;
            try {
                newPrice = Double.parseDouble(priceText);
                if (newPrice <= 0) {
                    JOptionPane.showMessageDialog(editDialog, "Price must be greater than 0!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(editDialog, "Please enter a valid price number!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Determine final category
            String finalCategory = selectedCategory;
            if ("Other".equals(selectedCategory)) {
                if (customCategory.isEmpty()) {
                    JOptionPane.showMessageDialog(editDialog, "Please enter a custom category name!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                finalCategory = customCategory;
            }
            
            if (newName.isEmpty()) {
                JOptionPane.showMessageDialog(editDialog, "Product name cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            inventory.updateProduct(selectedProductId, newName, finalCategory, newQuantity, newPrice, currency);
            JOptionPane.showMessageDialog(editDialog, 
                "Product updated successfully!\nNew Category: " + finalCategory + "\nCurrency: " + currency, 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshInventoryTable();
            editDialog.dispose();
        });
        
        cancelButton.addActionListener(e -> editDialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        editDialog.add(editPanel, BorderLayout.CENTER);
        editDialog.add(buttonPanel, BorderLayout.SOUTH);
        editDialog.setVisible(true);
    }
    
    private void searchProducts() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            refreshInventoryTable();
            return;
        }
        
        java.util.List<Product> searchResults = inventory.searchProducts(keyword);
        updateTableWithData(searchResults, "Search Results: " + searchResults.size() + " products found for '" + keyword + "'");
    }
    
    private void refreshInventoryTable() {
        java.util.List<Product> productList = inventory.getAllProducts();
        updateTableWithData(productList, 
            String.format("JMCM - Total Products: %d | Total Inventory Value: ₱%.2f", 
                         inventory.getTotalProducts(), inventory.getTotalInventoryValue()));
    }
    
    private void updateTableWithData(java.util.List<Product> products, String summaryText) {
        String[] columnNames = {"ID", "Name", "Category", "Quantity", "Price", "Total Value"};
        Object[][] data = new Object[products.size()][6];
        
        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);
            data[i][0] = product.getId();
            data[i][1] = product.getName();
            data[i][2] = product.getCategory();
            data[i][3] = product.getQuantity();
            data[i][4] = product.getPrice();
            data[i][5] = product.getTotalValue();
        }
        
        // Check if inventoryTable is not null before setting model
        if (inventoryTable != null) {
            inventoryTable.setModel(new DefaultTableModel(data, columnNames));
        }
        
        if (summaryLabel != null) {
            summaryLabel.setText(summaryText);
        }
    }
    
    private void updateSummaryLabel() {
        String summaryText = String.format("JMCM - Total Products: %d | Total Inventory Value: ₱%.2f", 
                                          inventory.getTotalProducts(), 
                                          inventory.getTotalInventoryValue());
        if (summaryLabel != null) {
            summaryLabel.setText(summaryText);
        }
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("File");
        JMenuItem exportItem = new JMenuItem("Export Report");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        exportItem.addActionListener(e -> exportInventoryReport());
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(exportItem);
        fileMenu.add(new JSeparator());
        fileMenu.add(exitItem);
        
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void exportInventoryReport() {
        try {
            String fileName = "JMCM_Inventory_Report_" + System.currentTimeMillis() + ".txt";
            java.io.PrintWriter writer = new java.io.PrintWriter(fileName);
            
            writer.println("JMCM SCHOOL SUPPLIES - INVENTORY REPORT");
            writer.println("Generated on: " + new java.util.Date());
            writer.println("==============================================");
            writer.println();
            writer.printf("%-5s %-25s %-15s %-10s %-10s %-12s%n", 
                         "ID", "Product Name", "Category", "Quantity", "Price", "Total Value");
            writer.println("----------------------------------------------------------------------------");
            
            for (Product product : inventory.getAllProducts()) {
                writer.printf("%-5d %-25s %-15s %-10d ₱%-9.2f ₱%-11.2f%n",
                             product.getId(),
                             product.getName(),
                             product.getCategory(),
                             product.getQuantity(),
                             product.getPrice(),
                             product.getTotalValue());
            }
            
            writer.println("----------------------------------------------------------------------------");
            writer.printf("TOTAL PRODUCTS: %d%n", inventory.getTotalProducts());
            writer.printf("TOTAL INVENTORY VALUE: ₱%.2f%n", inventory.getTotalInventoryValue());
            
            writer.close();
            
            JOptionPane.showMessageDialog(this,
                "Inventory report exported successfully!\nFile: " + fileName,
                "Export Complete",
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error exporting report: " + e.getMessage(),
                "Export Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
            "JMCM School Supplies Inventory Management System\n" +
            "Version 5.0 - International Edition\n\n" +
            "🌟 Features:\n" +
            "• Complete CRUD Operations (Add, Edit, Delete)\n" +
            "• Multi-Currency Support (PHP, USD, EUR, JPY, SGD, GBP)\n" +
            "• Custom Category Input\n" +
            "• Real-time Search & Filtering\n" +
            "• Automatic Data Persistence\n" +
            "• Export Inventory Reports\n" +
            "• Low Stock Alerts\n" +
            "• Real-time Dashboard Statistics\n\n" +
            "Built with Java Swing - Object Oriented Programming",
            "About JMCM",
            JOptionPane.INFORMATION_MESSAGE);
    }
}