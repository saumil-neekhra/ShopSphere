package com.shopsphere.order.service;

import com.shopsphere.order.entity.Cart;
import com.shopsphere.order.entity.CartItem;
import com.shopsphere.order.entity.Order;
import com.shopsphere.order.repository.CartItemRepository;
import com.shopsphere.order.repository.CartRepository;
import com.shopsphere.order.repository.OrderItemRepository;
import com.shopsphere.order.repository.OrderRepository;
import com.shopsphere.order.client.CatalogFeignClient;
import com.shopsphere.order.dto.OrderDTO;
import com.shopsphere.common.enums.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    @Mock
    private CartRepository cartRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderItemRepository orderItemRepository;
    @Mock
    private CatalogFeignClient catalogFeignClient;
    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void checkoutStart_Success() {
        Long userId = 1L;
        Cart cart = new Cart();
        cart.setId(100L);
        cart.setUserId(userId);
        
        CartItem item = CartItem.builder()
                .id(1L)
                .cartId(100L)
                .productId(200L)
                .productName("Test Product")
                .unitPrice(new BigDecimal("100.00"))
                .quantity(1)
                .build();

        when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartId(100L)).thenReturn(List.of(item));
        when(orderRepository.save(any())).thenAnswer(i -> {
            Order o = (Order) i.getArguments()[0];
            o.setId(500L); // simulate DB generated ID
            return o;
        });

        OrderDTO result = orderService.checkoutStart(userId);

        assertNotNull(result);
        assertEquals(userId, result.getUserId());
        assertEquals(OrderStatus.DRAFT, result.getStatus());
        verify(orderRepository, times(1)).save(any());
        verify(orderItemRepository, times(1)).save(any());
    }

    @Test
    void getOrderSummary_Success() {
        when(orderRepository.count()).thenReturn(5L);
        when(orderRepository.sumTotalAmount()).thenReturn(new BigDecimal("1500.00"));

        java.util.Map<String, Object> summary = orderService.getOrderSummary();

        assertEquals(5L, summary.get("totalOrders"));
        assertEquals(1500.0, summary.get("totalRevenue"));
    }
}
