package com.ecommerce;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ecommerce.exception.PaymentFailedException;
import com.ecommerce.model.Payment;
import com.ecommerce.service.PaymentService;

public class PaymentServiceTest {
    
    private PaymentService paymentService;
    
    @BeforeEach
    void setUp() {
        paymentService = new PaymentService();
    }
    
    @Test
    @DisplayName("Test successful payment processing")
    void testSuccessfulPayment() throws PaymentFailedException {
        Payment payment = paymentService.processPayment("ORD001", 5000.00, "CREDIT_CARD");
        
        assertNotNull(payment);
        assertNotNull(payment.getPaymentId());
        assertEquals("SUCCESS", payment.getStatus());
        assertEquals("ORD001", payment.getOrderId());
        assertEquals(5000.00, payment.getAmount(), 0.01);
    }
    
    @Test
    @DisplayName("Test payment retrieval")
    void testGetPayment() throws PaymentFailedException {
        Payment processedPayment = paymentService.processPayment("ORD002", 10000.00, "UPI");
        Payment retrievedPayment = paymentService.getPayment(processedPayment.getPaymentId());
        
        assertNotNull(retrievedPayment);
        assertEquals(processedPayment.getPaymentId(), retrievedPayment.getPaymentId());
    }
    
    @Test
    @DisplayName("Test payment refund")
    void testRefundPayment() throws PaymentFailedException {
        Payment payment = paymentService.processPayment("ORD003", 7500.00, "DEBIT_CARD");
        paymentService.refundPayment(payment.getPaymentId());
        
        Payment refundedPayment = paymentService.getPayment(payment.getPaymentId());
        assertEquals("REFUNDED", refundedPayment.getStatus());
    }
}