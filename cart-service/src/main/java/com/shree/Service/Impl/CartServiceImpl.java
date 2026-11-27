package com.shree.Service.Impl;

import com.shree.DTO.CartDTO;
import com.shree.DTO.CartItemDTO;
import com.shree.Mapper.CartMapper;
import com.shree.Model.Cart;
import com.shree.Model.CartItem;
import com.shree.Repository.CartRepository;
import com.shree.Service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.shree.Client.ProductClient;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    private final CartRepository cartRepository;
    private final ProductClient productClient;
    @Override
    public CartDTO addToCart(
            String userEmail,
            Long productId,
            Integer quantity,
            String token) {

        if (productId == null || quantity == null || quantity <= 0) {
            throw new RuntimeException("Valid product ID and quantity are required");
        }

        JsonNode product = productClient.getProduct(productId, token);

        String productName = product.get("name").asText();
        BigDecimal price = product.get("price").decimalValue();

        Cart cart = cartRepository.findByUserEmail(userEmail)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserEmail(userEmail);
                    newCart.setItems(new ArrayList<>());
                    newCart.setTotalAmount(BigDecimal.ZERO);
                    return cartRepository.save(newCart);
                });

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElse(null);

        if (item != null) {
            item.setQuantity(item.getQuantity() + quantity);
            item.setPrice(price);
            item.setProductName(productName);
            item.setSubtotal(price.multiply(
                    BigDecimal.valueOf(item.getQuantity())));
        } else {
            CartItem newItem = new CartItem();
            newItem.setProductId(productId);
            newItem.setProductName(productName);
            newItem.setPrice(price);
            newItem.setQuantity(quantity);
            newItem.setSubtotal(price.multiply(BigDecimal.valueOf(quantity)));
            newItem.setCart(cart);

            cart.getItems().add(newItem);
        }

        calculateTotal(cart);

        return CartMapper.toDTO(cartRepository.save(cart));
    }

    private void calculateTotal(Cart cart) {

        BigDecimal total= cart.getItems().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO,BigDecimal::add);

        cart.setTotalAmount(total);

    }

    @Override
    public CartDTO getCart(String userEmail) {
        Cart cart = cartRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        return CartMapper.toDTO(cart);
    }

    @Override
    public CartDTO updateQuantity(String userEmail, Long productId, Integer quantity) {
      if(quantity <= 0){
          throw new RuntimeException("Quantity must b greater than zero");
      }
      Cart cart = cartRepository.findByUserEmail(userEmail).orElseThrow(() -> new RuntimeException("Cart not found"));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Product not found in cart")
                );

        item.setQuantity(quantity);

        item.setSubtotal(
                item.getPrice().multiply(
                        BigDecimal.valueOf(quantity)
                )
        );

        calculateTotal(cart);

        return CartMapper.toDTO(cartRepository.save(cart));

    }

    @Override
    public CartDTO removeItem(String userEmail, Long productId) {
       Cart cart = cartRepository.findByUserEmail(userEmail)
               .orElseThrow(() -> new RuntimeException("Cart not found"));

       CartItem item = cart.getItems().stream()
               .filter(i -> i.getProductId().equals(productId))
               .findFirst()
               .orElseThrow(() -> new RuntimeException("Product not found in cart"));


 cart.getItems().remove(item);
       calculateTotal(cart);
        return CartMapper.toDTO(cartRepository.save(cart));
    }

    @Override
    public void clearCart(String userEmail) {
        Cart cart = cartRepository.findByUserEmail(userEmail)
                .orElseThrow(() ->
                        new RuntimeException("Cart not found")
                );
        cart.getItems().clear();
        cart.setTotalAmount(BigDecimal.ZERO);
        cartRepository.save(cart);
    }
}
