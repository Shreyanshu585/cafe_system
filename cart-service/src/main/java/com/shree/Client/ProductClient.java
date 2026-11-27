package com.shree.Client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;

import org.springframework.http.*;

@Component
@RequiredArgsConstructor
public class ProductClient {

    private final RestTemplate restTemplate;

    public JsonNode getProduct(Long productId , String token){

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity= new HttpEntity<>(headers);
        ResponseEntity<JsonNode> response = restTemplate.exchange(
                "http://PRODUCT-SERVICE/api/products/" + productId,
                HttpMethod.GET,
                entity,
                JsonNode.class
        );

        JsonNode product = response.getBody();

        if (product == null || product.isNull()) {
            throw new RuntimeException("Product not found");
        }

        if (product.has("available") && !product.get("available").asBoolean()) {
            throw new RuntimeException("Product is not available");
        }

        return product;
    }

}
