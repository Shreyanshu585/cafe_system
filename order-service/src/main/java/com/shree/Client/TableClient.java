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
public class TableClient {

    private final RestTemplate restTemplate;


    public Long getActiveSessionId(Long tableId, String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<JsonNode> response = restTemplate.exchange(
                "http://TABLE-SERVICE/api/table-sessions/active/" + tableId,
                HttpMethod.GET,
                entity,
                JsonNode.class
        );

        JsonNode session = response.getBody();

        if (session == null) {
            throw new RuntimeException("Table Service returned an empty response");
        }

        System.out.println("Table Service response: " + session);

        JsonNode sessionIdNode = session.get("sessionId");

        if (sessionIdNode == null || sessionIdNode.isNull()) {
            throw new RuntimeException("Session ID is missing in Table Service response");
        }

        return sessionIdNode.asLong();
    }



}
