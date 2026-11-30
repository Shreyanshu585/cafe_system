package com.shree.Service.Impl;

import com.shree.DTO.NotificationDTO;
import com.shree.DTO.NotificationMapper;
import com.shree.Model.Notification;
import com.shree.Repository.NotificationRepository;
import com.shree.Service.NotificationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;

    @Override
    public NotificationDTO createNotification(NotificationDTO notificationDTO) {

        Notification notification = Notification.builder()
                .recipientEmail(notificationDTO.getRecipientEmail())
                .title(notificationDTO.getTitle())
                .message(notificationDTO.getMessage())
                .notificationType(notificationDTO.getNotificationType())
                .referenceId(notificationDTO.getReferenceId())
                .isRead(false)
                .build();

        Notification savedNotification =
                notificationRepository.save(notification);

        return NotificationMapper.toDTO(savedNotification);
    }

    @Override
    public List<NotificationDTO> getAllNotifications(String recipientEmail) {
        return notificationRepository
                .findByRecipientEmailOrderByCreatedAtDesc(recipientEmail)
                .stream()
                .map(NotificationMapper::toDTO)
                .toList();
    }

    @Override
    public List<NotificationDTO> getUnreadNotifications(String recipientEmail) {
        return notificationRepository
                .findByRecipientEmailAndIsReadFalseOrderByCreatedAtDesc(
                        recipientEmail)
                .stream()
                .map(NotificationMapper::toDTO)
                .toList();
    }

    @Override
    public long getUnreadCount(String recipientEmail) {
        return notificationRepository
                .countByRecipientEmailAndIsReadFalse(recipientEmail);
    }

    @Override
    @Transactional
    public NotificationDTO markAsRead(Long notificationId, String recipientEmail) {
        Notification notification = notificationRepository
                .findByIdAndRecipientEmail(notificationId, recipientEmail)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        notification.setIsRead(true);

        return NotificationMapper.toDTO(notificationRepository.save(notification));

    }

    @Override
    @Transactional
    public void markAllAsRead(String recipientEmail) {
        List<Notification> notifications = notificationRepository
                .findByRecipientEmailAndIsReadFalseOrderByCreatedAtDesc(
                        recipientEmail);

        notifications.forEach(notification ->
                notification.setIsRead(true));
    }

    @Override
    public void deleteNotification(Long notificationId, String recipientEmail) {
        Notification notification = notificationRepository
                .findByIdAndRecipientEmail(notificationId, recipientEmail)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        notificationRepository.delete(notification);

    }
}
