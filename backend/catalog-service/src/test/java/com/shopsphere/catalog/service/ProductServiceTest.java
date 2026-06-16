package com.shopsphere.catalog.service;

import com.shopsphere.catalog.entity.Product;
import com.shopsphere.catalog.repository.ProductRepository;
import com.shopsphere.common.dto.ProductDTO;
import com.shopsphere.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private ProductService productService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getProductById_Success() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Test Product");

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductDTO result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
    }

    @Test
    void getProductById_NotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(1L));
    }

    @Test
    void updateStock_Decrease_NoAlert() {
        Product product = new Product();
        product.setId(1L);
        product.setStockQuantity(20); // Threshold is 10

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenReturn(product);

        productService.updateStock(1L, -5); // 20 -> 15 (still above 10)

        assertEquals(15, product.getStockQuantity());
        verify(productRepository, times(1)).save(any());
        verify(rabbitTemplate, never()).convertAndSend(anyString(), anyString(), any(Object.class));
    }

    @Test
    void updateStock_Decrease_TriggerAlert() {
        Product product = new Product();
        product.setId(1L);
        product.setStockQuantity(12); // Threshold is 10

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenReturn(product);

        productService.updateStock(1L, -5); // 12 -> 7 (crosses 10)

        assertEquals(7, product.getStockQuantity());
        // Use any(Object.class) to avoid ambiguity in convertAndSend
        verify(rabbitTemplate, times(1)).convertAndSend(anyString(), eq("stock.low-alert"), any(Object.class));
    }
}
