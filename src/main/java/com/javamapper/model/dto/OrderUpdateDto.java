package com.javamapper.model.dto;

import com.javamapper.model.OrderStatus;

public class OrderUpdateDto {

    private String shippingAddress;
    private OrderStatus orderStatus;

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }
}