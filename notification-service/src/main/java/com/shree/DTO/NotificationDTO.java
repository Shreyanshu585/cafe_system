package com.shree.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificationDTO {
    private Long id;

    private String recipientEmail;

    private String title;

    private String message;

    private String notificationType;

    private Long referenceId;

    private Boolean isRead;

    private LocalDateTime createdAt;
}
