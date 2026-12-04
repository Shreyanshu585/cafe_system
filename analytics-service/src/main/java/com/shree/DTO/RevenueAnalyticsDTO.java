package com.shree.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RevenueAnalyticsDTO {

    private BigDecimal todayRevenue;

    private BigDecimal weeklyRevenue;

    private BigDecimal monthlyRevenue;

    private BigDecimal totalRevenue;

    private BigDecimal cashRevenue;

    private BigDecimal onlineRevenue;

    private BigDecimal refundedAmount;


}
