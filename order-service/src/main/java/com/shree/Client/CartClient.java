package com.shree.Client;

import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import org.springframework.http.*;


@Component
@RequiredArgsConstructor
@Builder
public class CartClient {

    private final RestTemplate restTemplate;

    public JsonNode getCart(String token){

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);


        ResponseEntity<JsonNode> response = restTemplate.exchange(
                "http://CART-SERVICE/api/cart",
                HttpMethod.GET,
                entity,JsonNode.class
        );

        JsonNode cart = response.getBody();


        if(cart == null || !cart.has("items")
        || !cart.get("items").isArray()
        || cart.get("items").isEmpty()){
            throw new RuntimeException("Cart is empty");
        }

        return cart;


    }
    public void clearCart(String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        restTemplate.exchange(
                "http://CART-SERVICE/api/cart/clear",
                HttpMethod.DELETE,
                entity,
                Void.class
        );
    }

}
