package com.shree.Service;

import com.shree.DTO.CartDTO;
import com.shree.DTO.CartItemDTO;

public interface CartService {

    CartDTO addToCart(String userEmail, Long productId, Integer quantity, String token);
    CartDTO getCart(String userEmail);

    CartDTO updateQuantity(String userEmail, Long productId, Integer quantity);

    CartDTO removeItem(String userEmail, Long productId);

    void clearCart(String userEmail);

}
