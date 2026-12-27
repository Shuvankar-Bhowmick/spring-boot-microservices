package com.ecommerce.order.service;

import com.ecommerce.order.dto.request.CartItemRequestDto;
import com.ecommerce.order.dto.response.CartResponseDto;
import com.ecommerce.order.model.CartItem;
import com.ecommerce.order.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartItemRepository;
//    private final UserRepository userRepository;
//    private final ProductRepository productRepository;

    @Override
    public boolean addToCart(String userId, CartItemRequestDto request) {
        // perform validations first

/*        // validate the productId and quantity in the request
        var product = productRepository.findById(request.getProductId());
        if (product.isEmpty()) {
            return false;
        }

        if (product.get().getStockQuantity() < request.getQuantity()) {
            return false;
        }

        var user = userRepository.findById(Long.valueOf(userId));
        if (user.isEmpty()) {
            return false;
        }*/


        // process the user cart now
        var existingCartItem = cartItemRepository.findByUserIdAndProductId(userId, request.getProductId());
        if (existingCartItem != null) {
            // update the quantity of the existing cart item
            existingCartItem.setQuantity(existingCartItem.getQuantity() + request.getQuantity());
            // set a hardcoded value as the product service is not accessible in this context.
            // In a real-world scenario, you would fetch the price from the product service which we will do later.
            existingCartItem.setPrice(BigDecimal.valueOf(1000));
            cartItemRepository.save(existingCartItem);
        } else {
            // create a new cart item
            var newCartItem = new CartItem();
            newCartItem.setUserId(userId);
            newCartItem.setProductId(request.getProductId());
            newCartItem.setQuantity(request.getQuantity());
            newCartItem.setPrice(BigDecimal.valueOf(1000)); // Hardcoded price for now
            cartItemRepository.save(newCartItem);
        }
        return true;
    }

    @Override
    public boolean removeFromCart(String userId, String productId) {
        /*var product = productRepository.findById(productId);
        if (product.isEmpty()) {
            return false;
        }

        var user = userRepository.findById(Long.valueOf(userId));
        if (user.isEmpty()) {
            return false;
        }*/

        var cartItem = cartItemRepository.findByUserIdAndProductId(userId, productId);
        if (cartItem == null) {
            return false;
        }

        cartItemRepository.delete(cartItem);
        return true;
    }

    @Override
    public List<CartResponseDto> getCartForUser(String userId) {
        /*var user = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        return cartItemRepository.findByUser(user).stream()
                .map(this::toCartResponseDto)
                .toList();*/
        return cartItemRepository.findByUserId(userId).stream()
                .map(this::toCartResponseDto)
                .toList();
    }

    private CartResponseDto toCartResponseDto(CartItem cartItem) {
        return new CartResponseDto(
                cartItem.getId(),
                cartItem.getProductId(),
                cartItem.getQuantity(),
                cartItem.getPrice()
        );
    }
}
