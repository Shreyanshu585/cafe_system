package com.shree.Client;

import com.shree.DTO.PaymentDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PaymentClient {


    private final RestTemplate restTemplate;

    public List<PaymentDTO> getAllPayments(String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<List<PaymentDTO>> response =
                restTemplate.exchange(
                        "http://PAYMENT-SERVICE/api/payments/admin/all",
                        HttpMethod.GET,
                        entity,
                        new ParameterizedTypeReference<List<PaymentDTO>>() {}
                );

        return response.getBody();
    }

}
