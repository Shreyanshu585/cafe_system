package com.shree.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentAnalyticsDTO {
    private Long totalPayments;

    private Long successfulPayments;

    private Long pendingPayments;

    private Long failedPayments;

    private Long refundedPayments;

    private BigDecimal cashPayments;

    private BigDecimal upiPayments;

    private BigDecimal cardPayments;

    private BigDecimal totalCollectedAmount;


}
