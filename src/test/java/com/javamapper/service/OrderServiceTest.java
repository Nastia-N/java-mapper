package com.javamapper.service;

import com.javamapper.exception.ResourceNotFoundException;
import com.javamapper.model.Customer;
import com.javamapper.model.Order;
import com.javamapper.model.OrderStatus;
import com.javamapper.model.Product;
import com.javamapper.model.dto.OrderCreateDto;
import com.javamapper.model.dto.OrderUpdateDto;
import com.javamapper.repository.CustomerRepository;
import com.javamapper.repository.OrderRepository;
import com.javamapper.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Customer testCustomer;
    private Product testProduct;
    private Order testOrder;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer();
        testCustomer.setCustomerId(1L);
        testCustomer.setFirstName("Иван");
        testCustomer.setLastName("Петров");
        testCustomer.setEmail("ivan@example.com");
        testCustomer.setContactNumber("+7 999 123-45-67");

        testProduct = new Product();
        testProduct.setProductId(1L);
        testProduct.setName("Ноутбук");
        testProduct.setPrice(new BigDecimal("150000.00"));
        testProduct.setQuantityInStock(10);

        testOrder = new Order();
        testOrder.setOrderId(1L);
        testOrder.setCustomer(testCustomer);
        testOrder.setProducts(List.of(testProduct));
        testOrder.setShippingAddress("Москва");
        testOrder.setTotalPrice(new BigDecimal("150000.00"));
        testOrder.setOrderStatus(OrderStatus.PENDING);
    }

    @Test
    void getOrderById_WhenExists_ShouldReturnOrder() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        Order result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getOrderId());
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    void getOrderById_WhenNotFound_ShouldThrowException() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrderById(99L));
    }

    @Test
    void createOrder_ShouldSaveAndReturn() {
        OrderCreateDto dto = new OrderCreateDto();
        dto.setCustomerId(1L);
        dto.setProductIds(List.of(1L));
        dto.setShippingAddress("Москва");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(productRepository.findAllById(List.of(1L))).thenReturn(List.of(testProduct));
        when(productRepository.saveAll(anyList())).thenReturn(List.of(testProduct));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        Order result = orderService.createOrder(dto);

        assertNotNull(result);
        verify(customerRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).findAllById(List.of(1L));
        verify(productRepository, times(1)).saveAll(anyList());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void updateOrder_ShouldUpdateShippingAddress() {
        OrderUpdateDto dto = new OrderUpdateDto();
        dto.setShippingAddress("Санкт-Петербург");

        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        Order result = orderService.updateOrder(1L, dto);

        assertNotNull(result);
        assertEquals("Санкт-Петербург", result.getShippingAddress());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void updateOrder_ShouldUpdateStatus() {
        OrderUpdateDto dto = new OrderUpdateDto();
        dto.setOrderStatus(OrderStatus.PAID);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        Order result = orderService.updateOrder(1L, dto);

        assertNotNull(result);
        assertEquals(OrderStatus.PAID, result.getOrderStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void deleteOrder_WhenExists_ShouldDelete() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        doNothing().when(orderRepository).delete(testOrder);

        assertDoesNotThrow(() -> orderService.deleteOrder(1L));

        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).delete(testOrder);
    }
}