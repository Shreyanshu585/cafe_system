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
public class ProductAnalyticsDTO {
    private Long productId;

    private String productName;

    private Integer totalQuantitySold;

    private BigDecimal totalRevenue;


}
