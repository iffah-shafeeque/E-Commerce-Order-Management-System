package com.ecommerce.service;

import java.util.HashMap;
import java.util.Map;

import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.model.Product;

public class InventoryService {
    private Map<String, Product> inventory;
    
    public InventoryService() {
        this.inventory = new HashMap<>();
        initializeInventory();
    }
    
    private void initializeInventory() {
        // Add sample products
        inventory.put("P001", new Product("P001", "Laptop", 55000.00, 10));
        inventory.put("P002", new Product("P002", "Smartphone", 25000.00, 25));
        inventory.put("P003", new Product("P003", "Headphones", 2500.00, 50));
        inventory.put("P004", new Product("P004", "Keyboard", 1500.00, 30));
        inventory.put("P005", new Product("P005", "Mouse", 800.00, 40));
    }
    
    public Product getProduct(String productId) {
        return inventory.get(productId);
    }
    
    public boolean checkStock(String productId, int requiredQuantity) {
        Product product = inventory.get(productId);
        return product != null && product.getStockQuantity() >= requiredQuantity;
    }
    
    public void reduceStock(String productId, int quantity) throws InsufficientStockException {
        Product product = inventory.get(productId);
        
        if (product == null) {
            throw new InsufficientStockException("Product not found: " + productId);
        }
        
        if (product.getStockQuantity() < quantity) {
            throw new InsufficientStockException(
                String.format("Insufficient stock for product %s. Available: %d, Required: %d",
                    productId, product.getStockQuantity(), quantity)
            );
        }
        
        product.reduceStock(quantity);
        System.out.println("Stock reduced for " + productId + ". New stock: " + product.getStockQuantity());
    }
    
    public void addStock(String productId, int quantity) {
        Product product = inventory.get(productId);
        if (product != null) {
            product.increaseStock(quantity);
        }
    }
    
    public void displayInventory() {
        System.out.println("\n=== Current Inventory ===");
        for (Product product : inventory.values()) {
            System.out.println(product.getName() + " (ID: " + product.getProductId() + 
                             ") - Stock: " + product.getStockQuantity() + 
                             " - Price: Rs." + product.getPrice());
        }
        System.out.println("==========================\n");
    }
}