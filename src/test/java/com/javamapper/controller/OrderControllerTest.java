package com.javamapper.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javamapper.model.Order;
import com.javamapper.model.OrderStatus;
import com.javamapper.model.dto.OrderCreateDto;
import com.javamapper.model.dto.OrderUpdateDto;
import com.javamapper.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    private Order testOrder;

    @BeforeEach
    void setUp() {
        testOrder = new Order();
        testOrder.setOrderId(1L);
        testOrder.setShippingAddress("Москва");
        testOrder.setTotalPrice(new BigDecimal("150000.00"));
        testOrder.setOrderStatus(OrderStatus.PENDING);
    }

    @Test
    void getOrderById_ShouldReturnOrder() throws Exception {
        when(orderService.getOrderById(1L)).thenReturn(testOrder);

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(1));

        verify(orderService, times(1)).getOrderById(1L);
    }

    @Test
    void createOrder_ShouldReturnCreated() throws Exception {
        OrderCreateDto dto = new OrderCreateDto();
        dto.setCustomerId(1L);
        dto.setProductIds(List.of(1L));
        dto.setShippingAddress("Москва");

        String json = objectMapper.writeValueAsString(dto);
        when(orderService.createOrder(any(OrderCreateDto.class))).thenReturn(testOrder);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value(1));

        verify(orderService, times(1)).createOrder(any(OrderCreateDto.class));
    }

    @Test
    void updateOrder_ShouldReturnUpdated() throws Exception {
        OrderUpdateDto dto = new OrderUpdateDto();
        dto.setOrderStatus(OrderStatus.PAID);

        String json = objectMapper.writeValueAsString(dto);
        when(orderService.updateOrder(eq(1L), any(OrderUpdateDto.class))).thenReturn(testOrder);

        mockMvc.perform(put("/api/orders/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        verify(orderService, times(1)).updateOrder(eq(1L), any(OrderUpdateDto.class));
    }

    @Test
    void deleteOrder_ShouldReturnNoContent() throws Exception {
        doNothing().when(orderService).deleteOrder(1L);

        mockMvc.perform(delete("/api/orders/1"))
                .andExpect(status().isNoContent());

        verify(orderService, times(1)).deleteOrder(1L);
    }
}