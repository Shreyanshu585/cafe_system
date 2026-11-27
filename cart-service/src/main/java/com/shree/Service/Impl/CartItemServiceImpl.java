package com.shree.Service.Impl;

import com.shree.DTO.CartDTO;
import com.shree.Model.Cart;
import com.shree.Model.CartItem;
import com.shree.Repository.CartRepository;
import com.shree.Service.CartItemService;
import com.shree.Service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CartItemServiceImpl implements CartItemService {
    private final CartRepository cartRepository;
    private final CartService cartService;



    @Override
    public CartDTO updateItemQuantity(String userEmail, Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        Cart cart = cartRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Product not found in cart"));

        item.setQuantity(quantity);

        item.setSubtotal(
                item.getPrice().multiply(BigDecimal.valueOf(quantity))
        );

        cart.setTotalAmount(
                cart.getItems().stream()
                        .map(CartItem::getSubtotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));

                cartRepository.save(cart);

        return cartService.getCart(userEmail);
    }

    @Override
    public CartDTO removeItem(String userEmail, Long productId) {
        Cart cart = cartRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Product not found in cart"));

        cart.getItems().remove(item);

        cart.setTotalAmount(
                cart.getItems().stream()
                        .map(CartItem::getSubtotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );

        cartRepository.save(cart);

        return cartService.getCart(userEmail);
    }
}
