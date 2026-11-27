package com.shree.Client;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
@RequiredArgsConstructor
@Component
public class PaymentClient {
    private final RestTemplate restTemplate;

    public JsonNode getAllPayments(String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<JsonNode> response =
                restTemplate.exchange(
                        "http://PAYMENT-SERVICE/api/payments/admin/all",
                        HttpMethod.GET,
                        entity,
                        JsonNode.class
                );

        return response.getBody();
    }




}
