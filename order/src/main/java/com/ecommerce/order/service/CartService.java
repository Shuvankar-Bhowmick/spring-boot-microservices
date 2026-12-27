package com.ecommerce.order.service;

import com.ecommerce.order.dto.request.CartItemRequestDto;
import com.ecommerce.order.dto.response.CartResponseDto;

import java.util.List;

public interface CartService {
    boolean addToCart(String userId, CartItemRequestDto request);

    boolean removeFromCart(String userId, String productId);

    List<CartResponseDto> getCartForUser(String userId);
}
