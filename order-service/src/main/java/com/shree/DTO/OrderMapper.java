package com.shree.DTO;

import com.shree.Model.Order;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data

public class OrderMapper {

    public static OrderDTO toDTO(Order order){


        List<OrderItemDTO> itemDTOs = order.getItems()
                .stream()
                .map(item -> OrderItemDTO.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .price(item.getPrice())
                        .quantity(item.getQuantity())
                        .subtotal(item.getSubtotal())
                        .build())
                .toList();

        return OrderDTO.builder()
                .id(order.getId())
                .userEmail(order.getUserEmail())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .orderDate(order.getOrderDate())
                .acceptedAt(order.getAcceptedAt())
                .preparingAt(order.getPreparingAt())
                .estimatedReadyAt(order.getEstimatedReadyAt())
                .readyAt(order.getReadyAt())
                .completedAt(order.getCompletedAt())
                .tableSessionId(order.getTableSessionId())
                .tableNumber(order.getTableNumber())
                .items(itemDTOs)
                .build();
    }



}