package com.shree.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerAnalyticsDTO {

    private Long totalCustomers;

    private Long activeCustomers;

    private Long repeatCustomers;

    private Long newCustomersToday;

}
