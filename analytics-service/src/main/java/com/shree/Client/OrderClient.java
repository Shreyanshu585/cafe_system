package com.shree.Client;

import com.shree.DTO.OrderDTO;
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
public class OrderClient {

    private final RestTemplate restTemplate;

    public List<OrderDTO> getAllOrders(String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<List<OrderDTO>> response =
                restTemplate.exchange(
                        "http://ORDER-SERVICE/api/orders/admin/all",
                        HttpMethod.GET,
                        entity,
                        new ParameterizedTypeReference<List<OrderDTO>>() {}
                );

        return response.getBody();
    }



}
