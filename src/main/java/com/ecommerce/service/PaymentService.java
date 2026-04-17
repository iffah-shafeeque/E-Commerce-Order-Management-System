package com.ecommerce.service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.ecommerce.exception.PaymentFailedException;
import com.ecommerce.model.Payment;

public class PaymentService {
    private Map<String, Payment> paymentRecords;
    
    public PaymentService() {
        this.paymentRecords = new HashMap<>();
    }
    
    public Payment processPayment(String orderId, double amount, String paymentMethod) 
            throws PaymentFailedException {
        
        // Simulate payment processing
        boolean paymentSuccess = simulatePaymentGateway(amount, paymentMethod);
        
        if (!paymentSuccess) {
            throw new PaymentFailedException("Payment failed for order: " + orderId);
        }
        
        // Create payment record
        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8);
        Payment payment = new Payment(paymentId, orderId, amount, paymentMethod);
        payment.setStatus("SUCCESS");
        
        paymentRecords.put(paymentId, payment);
        System.out.println("Payment processed successfully. Payment ID: " + paymentId);
        
        return payment;
    }
    
    private boolean simulatePaymentGateway(double amount, String paymentMethod) {
        // Simulate payment gateway - 90% success rate
        // Fail if amount is too high (simulate risk check)
        if (amount > 100000) {
            System.out.println("Payment declined: Amount exceeds limit");
            return false;
        }
        
        // Simulate random failure (10% chance)
        if (Math.random() < 0.1) {
            System.out.println("Payment declined: Gateway error");
            return false;
        }
        
        return true;
    }
    
    public Payment getPayment(String paymentId) {
        return paymentRecords.get(paymentId);
    }
    
    public void refundPayment(String paymentId) {
        Payment payment = paymentRecords.get(paymentId);
        if (payment != null && "SUCCESS".equals(payment.getStatus())) {
            payment.setStatus("REFUNDED");
            System.out.println("Payment refunded: " + paymentId);
        }
    }
}