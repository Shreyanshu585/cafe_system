
package com.shree.Client;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PaymentClient {

    private final RestTemplate restTemplate;

    public List<PaymentVerificationResponse> getMyPayments(String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<List<PaymentVerificationResponse>> response =
                restTemplate.exchange(
                        "http://PAYMENT-SERVICE/api/payments/my-payments",
                        HttpMethod.GET,
                        entity,
                        new ParameterizedTypeReference<
                                List<PaymentVerificationResponse>>() {}
                );

        return response.getBody();
    }
}
