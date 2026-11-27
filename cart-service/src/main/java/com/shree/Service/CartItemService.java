package com.shree.Service;

import com.shree.DTO.CartDTO;

public interface CartItemService {
    CartDTO updateItemQuantity(
            String userEmail,
            Long productId,
            Integer quantity
    );

    CartDTO removeItem(
            String userEmail,
            Long productId
    );
}
