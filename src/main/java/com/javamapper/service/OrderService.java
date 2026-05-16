package com.javamapper.service;

import com.javamapper.model.Order;
import com.javamapper.model.dto.OrderCreateDto;
import com.javamapper.model.dto.OrderUpdateDto;

public interface OrderService {
    Order getOrderById(Long id);
    Order createOrder(OrderCreateDto dto);
    Order updateOrder(Long id, OrderUpdateDto dto);
    void deleteOrder(Long id);
}
