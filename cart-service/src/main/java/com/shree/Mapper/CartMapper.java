package com.shree.Mapper;

import com.shree.DTO.CartDTO;
import com.shree.DTO.CartItemDTO;
import com.shree.Model.Cart;
import lombok.Builder;
import lombok.Data;

@Data

public class CartMapper {

public static CartDTO toDTO(Cart cart){
     return CartDTO.builder()
             .id(cart.getId())
            .userEmail(cart.getUserEmail())
            .totalAmount(cart.getTotalAmount())
            .items(cart.getItems().stream()
                        .map(item -> CartItemDTO.builder()
            .id(item.getId())
            .productId(item.getProductId())
            .productName(item.getProductName())
            .price(item.getPrice())
            .quantity(item.getQuantity())
            .subtotal(item.getSubtotal())
            .build())
            .toList())
            .build();
}
}
