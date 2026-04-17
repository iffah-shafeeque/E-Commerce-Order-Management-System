package com.ecommerce;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.model.Order;
import com.ecommerce.service.InventoryService;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.PaymentService;

public class OrderServiceTest {
    
    private InventoryService inventoryService;
    private PaymentService paymentService;
    private OrderService orderService;
    
    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService();
        paymentService = new PaymentService();
        orderService = new OrderService(inventoryService, paymentService);
    }
    
    @Test
    @DisplayName("Test successful order creation and processing")
    void testSuccessfulOrder() throws Exception {
        Map<String, Integer> items = new HashMap<>();
        items.put("P001", 2); // 2 Laptops
        
        Order order = orderService.createOrder("CUST001", items);
        assertNotNull(order);
        assertEquals("CREATED", order.getStatus());
        assertEquals(110000.00, order.getTotalAmount(), 0.01);
        
        Order processedOrder = orderService.processOrder(order, "CREDIT_CARD");
        assertEquals("COMPLETED", processedOrder.getStatus());
        assertNotNull(processedOrder.getPaymentId());
        
        // Verify stock was reduced
        assertEquals(8, inventoryService.getProduct("P001").getStockQuantity());
    }
    
    @Test
    @DisplayName("Test order failure due to insufficient stock")
    void testInsufficientStock() {
        Map<String, Integer> items = new HashMap<>();
        items.put("P001", 100); // 100 Laptops (only 10 available)
        
        assertThrows(InsufficientStockException.class, () -> {
            orderService.createOrder("CUST002", items);
        });
        
        // Verify stock unchanged
        assertEquals(10, inventoryService.getProduct("P001").getStockQuantity());
    }
    
    @Test
    @DisplayName("Test order with non-existent product")
    void testNonExistentProduct() {
        Map<String, Integer> items = new HashMap<>();
        items.put("P999", 1); // Non-existent product
        
        assertThrows(InsufficientStockException.class, () -> {
            orderService.createOrder("CUST003", items);
        });
    }
    
    @Test
    @DisplayName("Test multiple items order")
    void testMultipleItemsOrder() throws Exception {
        Map<String, Integer> items = new HashMap<>();
        items.put("P002", 2); // 2 Smartphones
        items.put("P003", 3); // 3 Headphones
        
        Order order = orderService.createOrder("CUST004", items);
        orderService.processOrder(order, "DEBIT_CARD");
        
        assertEquals("COMPLETED", order.getStatus());
        assertEquals(23, inventoryService.getProduct("P002").getStockQuantity());
        assertEquals(47, inventoryService.getProduct("P003").getStockQuantity());
    }
    
    @Test
    @DisplayName("Test order retrieval")
    void testOrderRetrieval() throws Exception {
        Map<String, Integer> items = new HashMap<>();
        items.put("P004", 1);
        
        Order createdOrder = orderService.createOrder("CUST005", items);
        Order retrievedOrder = orderService.getOrder(createdOrder.getOrderId());
        
        assertNotNull(retrievedOrder);
        assertEquals(createdOrder.getOrderId(), retrievedOrder.getOrderId());
    }
}