package com.shree.Controller;

import com.shree.DTO.CartDTO;
import com.shree.DTO.CartItemDTO;
import com.shree.Service.CartItemService;
import com.shree.Service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cart")
public class CartController {

    private final CartService  cartService;
    private final CartItemService cartItemService;



    @PostMapping("/add")
    public ResponseEntity<CartDTO> addItem(Authentication authentication,
                                           @RequestParam Long productId,
                                           @RequestParam Integer quantity,
                                           @RequestHeader("Authorization") String authorizationHeader){


        String userEmail = authentication.getName();
        String token = authorizationHeader.substring(7);

        return ResponseEntity.ok(
                cartService.addToCart(userEmail, productId, quantity, token)
        );
    }


    @GetMapping
    public ResponseEntity<CartDTO> getCart(Authentication authentication){
        String userEmail = authentication.getName();
        return ResponseEntity.ok(cartService.getCart(userEmail));
    }


    @PutMapping("/update/{productId}")
    private ResponseEntity<CartDTO> updateQuantity(Authentication authentication,
                                                   @PathVariable Long productId,
    @RequestParam Integer quantity)
    { String userEmail = authentication.getName();
        return ResponseEntity.ok(cartItemService.updateItemQuantity(userEmail,productId,quantity));
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<CartDTO> removeItem( Authentication authentication,
                                                @PathVariable Long productId) {
        String userEmail = authentication.getName();
        return ResponseEntity.ok(
                cartItemService.removeItem(userEmail, productId)
        );

    }
    @DeleteMapping("/clear")
    public ResponseEntity<String> clearCart(
            Authentication authentication) {
        String userEmail = authentication.getName();
        cartService.clearCart(userEmail);

        return ResponseEntity.ok("Cart cleared successfully");
    }




}
