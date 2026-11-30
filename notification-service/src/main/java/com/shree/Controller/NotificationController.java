package com.shree.Controller;

import com.shree.DTO.NotificationDTO;
import com.shree.Service.NotificationService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<NotificationDTO> createNotification(
            Authentication authentication,
            @RequestBody NotificationDTO notificationDTO) {

        notificationDTO.setRecipientEmail(authentication.getName());

        return ResponseEntity.ok(
                notificationService.createNotification(notificationDTO));
    }
    @GetMapping
    public ResponseEntity<List<NotificationDTO>> getAllNotifications(
            Authentication authentication) {

        return ResponseEntity.ok(
                notificationService.getAllNotifications(authentication.getName()));
    }

    @GetMapping("/unread")
    public ResponseEntity<List<NotificationDTO>> getUnreadNotifications(
            Authentication authentication) {

        return ResponseEntity.ok(
                notificationService.getUnreadNotifications(authentication.getName()));
    }

    // Get unread notification count
    @GetMapping("/unread/count")
    public ResponseEntity<Long> getUnreadCount(
            Authentication authentication) {

        return ResponseEntity.ok(
                notificationService.getUnreadCount(authentication.getName()));
    }

    // Mark one notification as read
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<NotificationDTO> markAsRead(
            @PathVariable Long notificationId,
            Authentication authentication) {

        return ResponseEntity.ok(
                notificationService.markAsRead(
                        notificationId, authentication.getName()));
    }

    // Mark all notifications as read
    @PutMapping("/read-all")
    public ResponseEntity<String> markAllAsRead(
            Authentication authentication) {

        notificationService.markAllAsRead(authentication.getName());

        return ResponseEntity.ok("All notifications marked as read");
    }

    // Delete notification
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<String> deleteNotification(
            @PathVariable Long notificationId,
            Authentication authentication) {

        notificationService.deleteNotification(
                notificationId, authentication.getName());

        return ResponseEntity.ok("Notification deleted successfully");
    }


}
