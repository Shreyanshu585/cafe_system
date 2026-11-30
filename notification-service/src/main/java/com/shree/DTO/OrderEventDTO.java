
package com.shree.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEventDTO {

    private Long orderId;

    private String customerEmail;

    private String eventType;

    private String message;

    private LocalDateTime createdAt;
}
