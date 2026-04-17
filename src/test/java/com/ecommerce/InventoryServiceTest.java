package com.ecommerce;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.model.Product;
import com.ecommerce.service.InventoryService;

public class InventoryServiceTest {
    
    private InventoryService inventoryService;
    
    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService();
    }
    
    @Test
    @DisplayName("Test product retrieval")
    void testGetProduct() {
        Product product = inventoryService.getProduct("P001");
        assertNotNull(product);
        assertEquals("Laptop", product.getName());
        assertEquals(55000.00, product.getPrice(), 0.01);
        assertEquals(10, product.getStockQuantity());
    }
    
    @Test
    @DisplayName("Test stock check - sufficient stock")
    void testCheckStockSufficient() {
        assertTrue(inventoryService.checkStock("P001", 5));
        assertTrue(inventoryService.checkStock("P001", 10));
    }
    
    @Test
    @DisplayName("Test stock check - insufficient stock")
    void testCheckStockInsufficient() {
        assertFalse(inventoryService.checkStock("P001", 15));
        assertFalse(inventoryService.checkStock("P001", 100));
    }
    
    @Test
    @DisplayName("Test stock check - non-existent product")
    void testCheckStockNonExistent() {
        assertFalse(inventoryService.checkStock("P999", 1));
    }
    
    @Test
    @DisplayName("Test reduce stock successfully")
    void testReduceStockSuccess() throws InsufficientStockException {
        inventoryService.reduceStock("P001", 3);
        assertEquals(7, inventoryService.getProduct("P001").getStockQuantity());
    }
    
    @Test
    @DisplayName("Test reduce stock - insufficient quantity")
    void testReduceStockInsufficient() {
        assertThrows(InsufficientStockException.class, () -> {
            inventoryService.reduceStock("P001", 20);
        });
        assertEquals(10, inventoryService.getProduct("P001").getStockQuantity());
    }
    
    @Test
    @