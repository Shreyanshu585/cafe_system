package com.shree.DTO;

import com.shree.Model.Notification;

public class NotificationMapper {

public static NotificationDTO toDTO(Notification notification) {

    return NotificationDTO.builder()
            .id(notification.getId())
            .recipientEmail(notification.getRecipientEmail())
            .title(notification.getTitle())
            .message(notification.getMessage())
            .notificationType(notification.getNotificationType())
            .referenceId(notification.getReferenceId())
            .isRead(notification.getIsRead())
            .createdAt(notification.getCreatedAt())
            .build();
}

}