package com.ecommerce.order.dto.response;

import java.math.BigDecimal;

public record CartResponseDto(
        Long id,
        String productId,
        Integer quantity,
        BigDecimal price
) {
}
