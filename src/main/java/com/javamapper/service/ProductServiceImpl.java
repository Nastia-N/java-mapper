package com.javamapper.service;

import com.javamapper.exception.ResourceNotFoundException;
import com.javamapper.model.Order;
import com.javamapper.model.Product;
import com.javamapper.repository.OrderRepository;
import com.javamapper.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public ProductServiceImpl(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Продукт не найден с id: " + id));
    }

    @Override
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    @Override
    public Product updateProduct(Long id, Product productDetails) {
        Product existing = getProductById(id);

        if (productDetails.getPrice() != null && productDetails.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Цена должна быть больше 0");
        }

        if (productDetails.getQuantityInStock() != null) {
            if (productDetails.getQuantityInStock() < 0) {
                throw new RuntimeException("Количество на складе не может быть отрицательным");
            }
            existing.setQuantityInStock(productDetails.getQuantityInStock());
        }

        existing.setName(productDetails.getName());
        existing.setDescription(productDetails.getDescription());
        existing.setPrice(productDetails.getPrice());

        return productRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = getProductById(id);

        List<Order> orders = orderRepository.findAll();
        boolean productInOrder = orders.stream()
                .anyMatch(order -> order.getProducts().contains(product));

        if (productInOrder) {
            for (Order order : orders) {
                if (order.getProducts().remove(product)) {
                    BigDecimal newTotal = order.getProducts().stream()
                            .map(Product::getPrice)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    order.setTotalPrice(newTotal);
                    orderRepository.save(order);
                }
            }
        }

        productRepository.delete(product);
    }
}