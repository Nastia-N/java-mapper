package com.javamapper.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javamapper.ValidationUtil;
import com.javamapper.model.Order;
import com.javamapper.model.dto.OrderCreateDto;
import com.javamapper.model.dto.OrderUpdateDto;
import com.javamapper.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    public OrderController(OrderService orderService, ObjectMapper objectMapper) {
        this.orderService = orderService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody String json) throws Exception {
        OrderCreateDto dto = objectMapper.readValue(json, OrderCreateDto.class);
        ValidationUtil.validate(dto);
        Order order = orderService.createOrder(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(@PathVariable Long id, @RequestBody String json) throws Exception {
        OrderUpdateDto dto = objectMapper.readValue(json, OrderUpdateDto.class);
        Order updated = orderService.updateOrder(id, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}