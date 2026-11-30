package com.shree.Repository;

import com.shree.Model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification,Long > {

    List<Notification> findByRecipientEmailOrderByCreatedAtDesc(
            String recipientEmail);

    List<Notification> findByRecipientEmailAndIsReadFalseOrderByCreatedAtDesc(
            String recipientEmail);

    long countByRecipientEmailAndIsReadFalse(String recipientEmail);
    Optional<Notification> findByIdAndRecipientEmail(
            Long id, String recipientEmail);
}
