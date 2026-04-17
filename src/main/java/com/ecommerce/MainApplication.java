package com.ecommerce;

import java.util.HashMap;
import java.util.Map;

import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.model.Order;
import com.ecommerce.service.InventoryService;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.PaymentService;

public class MainApplication {
    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("  E-COMMERCE ORDER MANAGEMENT SYSTEM");
        System.out.println("=========================================\n");
        
        InventoryService inventoryService = new InventoryService();
        PaymentService paymentService = new PaymentService();
        OrderService orderService = new OrderService(inventoryService, paymentService);
        
        // Display initial inventory
        inventoryService.displayInventory();
        
        // Test Case 1: Successful Order
        System.out.println("TEST CASE 1: Processing successful order");
        System.out.println("----------------------------------------");
        try {
            Map<String, Integer> items1 = new HashMap<>();
            items1.put("P001", 2); // 2 Laptops
            items1.put("P005", 3); // 3 Mice
            
            Order order1 = orderService.createOrder("CUST001", items1);
            orderService.processOrder(order1, "CREDIT_CARD");
            System.out.println("✓ Order processed successfully\n");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage() + "\n");
        }
        
        // Test Case 2: Insufficient Stock
        System.out.println("TEST CASE 2: Order with insufficient stock");
        System.out.println("-------------------------------------------");
        try {
            Map<String, Integer> items2 = new HashMap<>();
            items2.put("P001", 100); // 100 Laptops (only 8 left now)
            
            Order order2 = orderService.createOrder("CUST002", items2);
            orderService.processOrder(order2, "DEBIT_CARD");
            System.out.println("✓ Order processed successfully\n");
        } catch (InsufficientStockException e) {
            System.out.println("✗ Stock Error: " + e.getMessage() + "\n");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage() + "\n");
        }
        
        // Test Case 3: Another Successful Order
        System.out.println("TEST CASE 3: Processing another order");
        System.out.println("--------------------------------------");
        try {
            Map<String, Integer> items3 = new HashMap<>();
            items3.put("P002", 1); // 1 Smartphone
            items3.put("P003", 2); // 2 Headphones
            items3.put("P004", 1); // 1 Keyboard
            
            Order order3 = orderService.createOrder("CUST003", items3);
            orderService.processOrder(order3, "UPI");
            System.out.println("✓ Order processed successfully\n");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage() + "\n");
        }
        
        // Display final inventory
        inventoryService.displayInventory();
        
        // Display order summary
        orderService.displayOrderSummary();
        
        System.out.println("=========================================");
        System.out.println("  System is running on port 8080");
        System.out.println("  Press Ctrl+C to stop");
        System.out.println("=========================================\n");
        
        // Keep application running
        try {
            Thread.sleep(Long.MAX_VALUE);
        } catch (InterruptedException e) {
            System.out.println("Shutting down...");
        }
    }
}