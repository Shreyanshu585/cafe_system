
package com.shree.Client;

import com.shree.DTO.ProductDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductClient {

    private final RestTemplate restTemplate;

    public List<ProductDTO> getAllProducts() {

        ResponseEntity<List<ProductDTO>> response =
                restTemplate.exchange(
                        "http://PRODUCT-SERVICE/api/products",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<List<ProductDTO>>() {}
                );

        return response.getBody();
    }
}
