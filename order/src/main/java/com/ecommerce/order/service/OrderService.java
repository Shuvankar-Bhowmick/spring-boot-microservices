package com.ecommerce.order.service;

import com.ecommerce.order.dto.response.OrderResponseDto;

public interface OrderService {
    OrderResponseDto placeOrder(String userId);
}
