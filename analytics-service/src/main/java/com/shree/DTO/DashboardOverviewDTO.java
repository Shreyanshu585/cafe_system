package com.shree.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardOverviewDTO {

    private RevenueAnalyticsDTO revenue;

    private OrderAnalyticsDTO orders;

    private CustomerAnalyticsDTO customers;

    private PaymentAnalyticsDTO payments;


}
