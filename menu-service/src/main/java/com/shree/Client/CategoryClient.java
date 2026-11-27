
package com.shree.Client;


import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;

@Component
@RequiredArgsConstructor
public class CategoryClient {

    private final RestTemplate restTemplate;

    public JsonNode getCategoryById(Long categoryId, String token) {

        String url = "http://CATEGORY-SERVICE/api/categories/{categoryId}";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        return restTemplate.exchange(
                url,
                org.springframework.http.HttpMethod.GET,
                entity,
                JsonNode.class,
                categoryId
        ).getBody();
    }
}
