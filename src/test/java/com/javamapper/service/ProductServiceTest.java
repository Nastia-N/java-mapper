package com.javamapper.service;

import com.javamapper.exception.ResourceNotFoundException;
import com.javamapper.model.Order;
import com.javamapper.model.Product;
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
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setProductId(1L);
        testProduct.setName("Ноутбук");
        testProduct.setDescription("Мощный ноутбук");
        testProduct.setPrice(new BigDecimal("150000.00"));
        testProduct.setQuantityInStock(10);
    }

    @Test
    void getAllProducts_ShouldReturnList() {
        when(productRepository.findAll()).thenReturn(List.of(testProduct));

        List<Product> result = productService.getAllProducts();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Ноутбук", result.getFirst().getName());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void getProductById_WhenExists_ShouldReturnProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        Product result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getProductId());
        assertEquals("Ноутбук", result.getName());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void getProductById_WhenNotFound_ShouldThrowException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(99L));
        verify(productRepository, times(1)).findById(99L);
    }

    @Test
    void createProduct_ShouldSaveAndReturn() {
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        Product result = productService.createProduct(testProduct);

        assertNotNull(result);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void updateProduct_WhenExists_ShouldUpdate() {
        Product updatedDetails = new Product();
        updatedDetails.setName("Ультрабук");
        updatedDetails.setDescription("Тонкий ноутбук");
        updatedDetails.setPrice(new BigDecimal("180000.00"));
        updatedDetails.setQuantityInStock(5);

        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        Product result = productService.updateProduct(1L, updatedDetails);

        assertNotNull(result);
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void deleteProduct_WhenExists_ShouldDeleteAndRemoveFromOrders() {
        Order order = new Order();
        order.setProducts(new java.util.ArrayList<>(List.of(testProduct)));
        order.setTotalPrice(new BigDecimal("150000.00"));

        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(orderRepository.findAll()).thenReturn(List.of(order));
        doNothing().when(productRepository).delete(testProduct);
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        assertDoesNotThrow(() -> productService.deleteProduct(1L));

        verify(productRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).findAll();
        verify(productRepository, times(1)).delete(testProduct);
    }

    @Test
    void deleteProduct_WhenNotFound_ShouldThrowException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.deleteProduct(99L));
        verify(productRepository, never()).delete(any());
    }
}