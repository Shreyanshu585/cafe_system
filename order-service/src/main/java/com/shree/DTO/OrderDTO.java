package com.shree.DTO;

import com.shree.Model.OrderItem;
import com.shree.Model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderDTO {

    private Long id;

    private String userEmail;

    private BigDecimal totalAmount = BigDecimal.ZERO;

    private OrderStatus status =  OrderStatus.PENDING;

    private LocalDateTime orderDate;

    private LocalDateTime acceptedAt;

    private LocalDateTime preparingAt;

    private LocalDateTime estimatedReadyAt;

    private LocalDateTime readyAt;
    private Long tableSessionId;
    private Integer tableNumber;

    private LocalDateTime completedAt;
    private List<OrderItemDTO> items;

}
