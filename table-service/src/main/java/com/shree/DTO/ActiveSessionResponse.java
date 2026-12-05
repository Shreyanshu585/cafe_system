
package com.shree.DTO;

import com.shree.Model.SessionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActiveSessionResponse {

    private Long sessionId;

    private Long tableId;

    private String tableNumber;

    private String customerEmail;

    private SessionStatus status;

    private LocalDateTime createdAt;
}
