package com.ecommerce.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class Order {
    private String orderId;
    private String customerId;
    private Map<String, Integer> items; // productId -> quantity
    private double totalAmount;
    private String status; // PENDING, PROCESSING, COMPLETED, FAILED, CANCELLED
    private LocalDateTime orderDate;
    private String paymentId;
    
    public Order() {
        this.items = new HashMap<>();
        this.orderDate = LocalDateTime.now();
        this.status = "PENDING";
    }
    
    public Order(String orderId, String customerId) {
        this();
        this.orderId = orderId;
        this.customerId = customerId;
    }
    
    // Getters and Setters
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    
    public Map<String, Integer> getItems() { return items; }
    public void setItems(Map<String, Integer> items) { this.items = items; }
    
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    
    public void addItem(String productId, int quantity) {
        this.items.put(productId, quantity);
    }
    
    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", customerId='" + customerId + '\'' +
                ", items=" + items +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                ", orderDate=" + orderDate +
                ", paymentId='" + paymentId + '\'' +
                '}';
    }
}