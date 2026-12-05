package com.shree.Client;

import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class TableClient {

    private final RestTemplate restTemplate;

    public ActiveTableSessionResponse getActiveSession(
            Long tableId, String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<ActiveTableSessionResponse> response =
                restTemplate.exchange(
                        "http://TABLE-SERVICE/api/table-sessions/active/" + tableId,
                        HttpMethod.GET,
                        entity,
                        ActiveTableSessionResponse.class
                );

        ActiveTableSessionResponse session = response.getBody();

        if (session == null || session.getSessionId() == null) {
            throw new RuntimeException("Active table session not found");
        }

        if (session.getTableNumber() == null) {
            throw new RuntimeException("Table number is missing");
        }

        return session;
    }
}