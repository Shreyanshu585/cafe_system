package com.shree.DTO;

import com.shree.Service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = "cafe.notification.queue")
    public void receiveOrderEvent(OrderEventDTO event) {

        System.out.println(
                "Received order event: " + event.getEventType()
        );

        NotificationDTO notification = NotificationDTO.builder()
                .recipientEmail(event.getCustomerEmail())
                .title(getTitle(event.getEventType()))
                .message(event.getMessage())
                .notificationType(event.getEventType())
                .referenceId(event.getOrderId())
                .isRead(false)
                .build();

        notificationService.createNotification(notification);

        System.out.println(
                "Notification saved for: " + event.getCustomerEmail()
        );
    }

    private String getTitle(String eventType) {

        return switch (eventType) {
            case "ORDER_PLACED" -> "Order Placed";
            case "ORDER_CONFIRMED" -> "Order Confirmed";
            case "ORDER_REJECTED" -> "Order Rejected";
            case "ORDER_PREPARING" -> "Order Preparing";
            case "ORDER_READY" -> "Order Ready";
            case "ORDER_COMPLETED" -> "Order Completed";
            case "ORDER_CANCELLED" -> "Order Cancelled";
            default -> "Order Update";
        };
    }
}



