package com.shree.DTO;

import com.shree.Model.SessionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class SessionResponse {

    private Long sessionId;

    private Long tableId;

    private String tableNumber;

    private String sessionToken;

    private SessionStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime closedAt;
}
