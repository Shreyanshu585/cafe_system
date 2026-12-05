
package com.shree.Client;

import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class OrderClient {

    private final RestTemplate restTemplate;

    public OrderVerificationResponse getOrder(Long orderId, String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<OrderVerificationResponse> response =
                restTemplate.exchange(
                        "http://ORDER-SERVICE/api/orders/" + orderId,
                        HttpMethod.GET,
                        entity,
                        OrderVerificationResponse.class
                );

        return response.getBody();
    }
}
