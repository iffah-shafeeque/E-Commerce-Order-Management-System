package com.ecommerce.service;

import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.PaymentFailedException;
import com.ecommerce.model.Order;
import com.ecommerce.model.Payment;
import com.ecommerce.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class OrderService {
    private InventoryService inventoryService;
    private PaymentService paymentService;
    private List<Order> orders;
    
    public OrderService() {
        this.inventoryService = new InventoryService();
        this.paymentService = new PaymentService();
        this.orders = new ArrayList<>();
    }
    
    public OrderService(InventoryService inventoryService, PaymentService paymentService) {
        this.inventoryService = inventoryService;
        this.paymentService = paymentService;
        this.orders = new ArrayList<>();
    }
    
    public Order createOrder(String customerId, Map<String, Integer> items) 
            throws InsufficientStockException {
        
        // Validate stock for all items
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            String productId = entry.getKey();
            int quantity = entry.getValue();
            
            if (!inventoryService.checkStock(productId, quantity)) {
                Product product = inventoryService.getProduct(productId);
                int available = product != null ? product.getStockQuantity() : 0;
                throw new InsufficientStockException(
                    String.format("Insufficient stock for product %s. Available: %d, Required: %d",
                        productId, available, quantity)
                );
            }
        }
        
        // Create order
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        Order order = new Order(orderId, customerId);
        order.setItems(items);
        
        // Calculate total amount
        double totalAmount = calculateTotalAmount(items);
        order.setTotalAmount(totalAmount);
        order.setStatus("CREATED");
        
        orders.add(order);
        System.out.println("Order created: " + orderId + " | Total: ₹" + totalAmount);
        
        return order;
    }
    
    public Order processOrder(Order order, String paymentMethod) 
            throws PaymentFailedException, InsufficientStockException {
        
        // Process payment
        Payment payment = paymentService.processPayment(
            order.getOrderId(), 
            order.getTotalAmount(), 
            paymentMethod
        );
        
        order.setPaymentId(payment.getPaymentId());
        order.setStatus("PAYMENT_COMPLETED");
        
        // Reduce inventory
        for (Map.Entry<String, Integer> entry : order.getItems().entrySet()) {
            inventoryService.reduceStock(entry.getKey(), entry.getValue());
        }
        
        order.setStatus("COMPLETED");
        System.out.println("Order completed successfully: " + order.getOrderId());
        
        return order;
    }
    
    private double calculateTotalAmount(Map<String, Integer> items) {
        double total = 0.0;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            Product product = inventoryService.getProduct(entry.getKey());
            if (product != null) {
                total += product.getPrice() * entry.getValue();
            }
        }
        return total;
    }
    
    public Order getOrder(String orderId) {
        return orders.stream()
            .filter(o -> o.getOrderId().equals(orderId))
            .findFirst()
            .orElse(null);
    }
    
    public List<Order> getAllOrders() {
        return new ArrayList<>(orders);
    }
    
    public void displayOrderSummary() {
        System.out.println("\n=== Order Summary ===");
        for (Order order : orders) {
            System.out.println("Order ID: " + order.getOrderId());
            System.out.println("Customer: " + order.getCustomerId());
            System.out.println("Status: " + order.getStatus());
            System.out.println("Total: ₹" + order.getTotalAmount());
            System.out.println("Items: " + order.getItems());
            System.out.println("---");
        }
        System.out.println("=====================\n");
    }
}