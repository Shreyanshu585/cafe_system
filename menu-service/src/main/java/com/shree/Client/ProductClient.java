
package com.shree.Client;

import com.shree.Config.MenuServiceTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;

@Component
@RequiredArgsConstructor
public class ProductClient {

    private final RestTemplate restTemplate;
    private final MenuServiceTokenProvider tokenProvider;

    // Internal service authentication
    public JsonNode getProductById(Long productId) {

        String token = tokenProvider.generateToken();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        return restTemplate.exchange(
                "http://PRODUCT-SERVICE/api/products/{productId}",
                HttpMethod.GET,
                entity,
                JsonNode.class,
                productId
        ).getBody();
    }

    // Admin/customer JWT authentication
    public JsonNode getProductById(Long productId, String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        return restTemplate.exchange(
                "http://PRODUCT-SERVICE/api/products/{productId}",
                HttpMethod.GET,
                entity,
                JsonNode.class,
                productId
        ).getBody();
    }
}
