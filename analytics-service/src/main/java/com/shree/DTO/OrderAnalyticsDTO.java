package com.shree.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderAnalyticsDTO {

    private Long totalOrders;

    private Long pendingOrders;

    private Long confirmedOrders;

    private Long preparingOrders;

    private Long readyOrders;

    private Long completedOrders;

    private Long cancelledOrders;

    private Long rejectedOrders;

}
