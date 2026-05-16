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
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public OrderServiceImpl(OrderRepository orderRepository,
                            CustomerRepository customerRepository,
                            ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    @Override
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден с id: " + id));
    }

    @Override
    public Order createOrder(OrderCreateDto dto) {
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Покупатель не найден с id: " + dto.getCustomerId()));

        List<Product> products = productRepository.findAllById(dto.getProductIds());
        if (products.isEmpty()) {
            throw new RuntimeException("Продукты не найдены");
        }

        for (Product product : products) {
            Integer quantity = product.getQuantityInStock();
            if (quantity == null || quantity <= 0) {
                throw new RuntimeException("Товар '" + product.getName() + "' отсутствует на складе");
            }
        }

        BigDecimal totalPrice = products.stream()
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = new Order();
        order.setCustomer(customer);
        order.setProducts(products);
        order.setOrderDate(LocalDateTime.now());
        order.setShippingAddress(dto.getShippingAddress());
        order.setTotalPrice(totalPrice);
        order.setOrderStatus(OrderStatus.PENDING);

        for (Product product : products) {
            Integer currentQuantity = product.getQuantityInStock();
            if (currentQuantity != null && currentQuantity > 0) {
                product.setQuantityInStock(currentQuantity - 1);
            }
        }
        productRepository.saveAll(products);

        return orderRepository.save(order);
    }

    @Override
    public Order updateOrder(Long id, OrderUpdateDto dto) {
        Order order = getOrderById(id);

        if (dto.getShippingAddress() != null) {
            order.setShippingAddress(dto.getShippingAddress());
        }
        if (dto.getOrderStatus() != null) {
            order.setOrderStatus(dto.getOrderStatus());
        }

        return orderRepository.save(order);
    }

    @Override
    public void deleteOrder(Long id) {
        Order order = getOrderById(id);
        orderRepository.delete(order);
    }
}
