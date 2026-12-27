package com.ecommerce.order.dto.request;

import lombok.Data;

@Data
public class CartItemRequestDto {
    private String productId;
    private Integer quantity;
}
