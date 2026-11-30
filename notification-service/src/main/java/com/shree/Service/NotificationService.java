package com.shree.Service;

import com.shree.DTO.NotificationDTO;

import java.util.List;

public interface NotificationService {

    NotificationDTO createNotification(NotificationDTO notificationDTO);

    List<NotificationDTO> getAllNotifications(String recipientEmail);

    List<NotificationDTO> getUnreadNotifications(String recipientEmail);

    long getUnreadCount(String recipientEmail);

    NotificationDTO markAsRead(Long notificationId, String recipientEmail);

    void markAllAsRead(String recipientEmail);

    void deleteNotification(Long notificationId, String recipientEmail);
}
