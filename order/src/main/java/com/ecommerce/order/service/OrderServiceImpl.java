package com.ecommerce.order.service;

import com.ecommerce.order.dto.OrderItemDto;
import com.ecommerce.order.dto.response.OrderResponseDto;
import com.ecommerce.order.model.CartItem;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.model.OrderItem;
import com.ecommerce.order.repository.CartItemRepository;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public OrderResponseDto placeOrder(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID must not be blank");
        }

        try {
            Long.parseLong(userId);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("User ID must be a valid number", ex);
        }


        /*// Fetch the user
        var user = userRepository.findById(parsedUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        */
        // Fetch the cart items for the user
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cannot place an order with an empty cart");
        }
        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(BigDecimal.ZERO);

        List<CartItem> sortedCartItems = cartItems.stream()
                .sorted(Comparator.comparing(CartItem::getProductId,
                        Comparator.nullsFirst(String::compareTo)))
                .toList();

        for (CartItem cartItem : sortedCartItems) {
            String productId = cartItem.getProductId();
            if (productId == null || productId.isBlank()) {
                throw new IllegalStateException("Cart item product ID must not be blank");
            }

            Integer quantity = cartItem.getQuantity();
            if (quantity == null || quantity <= 0) {
                throw new IllegalStateException("Cart item quantity must be greater than zero");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProductId(productId);
            orderItem.setQuantity(quantity);
            // a hardcoded value as long as we don't have access to the product service in this context.
            // We will fetch the price from the product service later.
            orderItem.setPrice(BigDecimal.valueOf(100));
            order.getItems().add(orderItem);
            order.setTotalAmount(order.getTotalAmount()
                    .add(orderItem.getPrice().multiply(BigDecimal.valueOf(quantity))));
        }

        // Save the order and clear the cart
        Order savedOrder = orderRepository.save(order);
        cartItemRepository.deleteAll(cartItems);

        return toOrderResponseDto(savedOrder);
    }

    private OrderResponseDto toOrderResponseDto(Order order) {
        OrderResponseDto response = new OrderResponseDto();
        response.setId(order.getId());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());
        response.setItems(order.getItems().stream()
                .map(this::toOrderItemDto)
                .toList());
        return response;
    }

    private OrderItemDto toOrderItemDto(OrderItem item) {
        OrderItemDto response = new OrderItemDto();
        response.setId(item.getId());
        response.setProductId(item.getProductId());
        response.setQuantity(item.getQuantity());
        response.setPrice(item.getPrice());
        return response;
    }
}
