package com.shree.Client;

import com.shree.Config.RestTemplateConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;

@Component
@RequiredArgsConstructor
public class OrderClient {

    private final RestTemplate restTemplate;


    public JsonNode getOrder(Long orderId, String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<JsonNode> response = restTemplate.exchange(
                "http://ORDER-SERVICE/api/orders/" + orderId,
                HttpMethod.GET,
                entity,
                JsonNode.class
        );

        return response.getBody();
    }



}
